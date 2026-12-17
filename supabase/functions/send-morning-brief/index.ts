// Sends the 8am (EAT) morning-brief push notification to every registered
// device, via Firebase Cloud Messaging's HTTP v1 API.
//
// Scheduled by supabase/migrations/20261205000000_schedule_morning_brief.sql
// (05:00 UTC = 08:00 EAT, pg_cron + pg_net, same pattern as the collector).
//
// Env vars: SUPABASE_URL and SUPABASE_SERVICE_ROLE_KEY are injected
// automatically. FCM_SERVICE_ACCOUNT_JSON must be set manually to the raw
// contents of the service account key file downloaded from
// Firebase Console -> Project settings -> Service accounts -> Generate new
// private key (never paste it in chat, just in your own terminal):
//   supabase secrets set FCM_SERVICE_ACCOUNT_JSON="$(cat service-account.json)"

const SUPABASE_URL = Deno.env.get("SUPABASE_URL")!;
const SERVICE_ROLE_KEY = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!;
const SERVICE_ACCOUNT_JSON = Deno.env.get("FCM_SERVICE_ACCOUNT_JSON") ?? "";

const LOOKBACK_HOURS = 24;

interface ServiceAccount {
  project_id: string;
  client_email: string;
  private_key: string;
}

interface DeviceRow {
  fcm_token: string;
  profiles: { default_country: string } | null;
}

function pemToArrayBuffer(pem: string): ArrayBuffer {
  const b64 = pem
    .replace(/-----BEGIN PRIVATE KEY-----/, "")
    .replace(/-----END PRIVATE KEY-----/, "")
    .replace(/\s/g, "");
  const binary = atob(b64);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i++) bytes[i] = binary.charCodeAt(i);
  return bytes.buffer;
}

function base64url(input: ArrayBuffer | string): string {
  const bytes = typeof input === "string" ? new TextEncoder().encode(input) : new Uint8Array(input);
  let binary = "";
  for (const b of bytes) binary += String.fromCharCode(b);
  return btoa(binary).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");
}

/** Mints a short-lived Google OAuth2 access token from a service account,
 * via the JWT-bearer flow — signature verified against OpenSSL during
 * development, see project notes. */
async function getGoogleAccessToken(account: ServiceAccount): Promise<string> {
  const key = await crypto.subtle.importKey(
    "pkcs8",
    pemToArrayBuffer(account.private_key),
    { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" },
    false,
    ["sign"],
  );

  const now = Math.floor(Date.now() / 1000);
  const header = { alg: "RS256", typ: "JWT" };
  const claims = {
    iss: account.client_email,
    scope: "https://www.googleapis.com/auth/firebase.messaging",
    aud: "https://oauth2.googleapis.com/token",
    exp: now + 3600,
    iat: now,
  };
  const signingInput = `${base64url(JSON.stringify(header))}.${base64url(JSON.stringify(claims))}`;
  const signature = await crypto.subtle.sign(
    "RSASSA-PKCS1-v1_5",
    key,
    new TextEncoder().encode(signingInput),
  );
  const jwt = `${signingInput}.${base64url(signature)}`;

  const res = await fetch("https://oauth2.googleapis.com/token", {
    method: "POST",
    headers: { "content-type": "application/x-www-form-urlencoded" },
    body: new URLSearchParams({
      grant_type: "urn:ietf:params:oauth:grant-type:jwt-bearer",
      assertion: jwt,
    }),
  });
  if (!res.ok) throw new Error(`Google OAuth token exchange failed: ${res.status} ${await res.text()}`);
  const data = await res.json();
  return data.access_token as string;
}

async function fetchDevices(): Promise<DeviceRow[]> {
  const res = await fetch(
    `${SUPABASE_URL}/rest/v1/devices?select=fcm_token,profiles(default_country)`,
    {
      headers: {
        apikey: SERVICE_ROLE_KEY,
        Authorization: `Bearer ${SERVICE_ROLE_KEY}`,
      },
    },
  );
  if (!res.ok) throw new Error(`Failed to load devices: ${res.status} ${await res.text()}`);
  return await res.json();
}

/** Count of fresh stories relevant to a country (country-specific + the
 * continent/world rows every country sees), without fetching the rows. */
async function storyCountFor(country: string, since: string): Promise<number> {
  const encodedCountry = country.replace(" ", "%20");
  const res = await fetch(
    `${SUPABASE_URL}/rest/v1/stories?select=id&or=(country.eq.${encodedCountry},country.is.null)&published_at=gte.${encodeURIComponent(since)}`,
    {
      headers: {
        apikey: SERVICE_ROLE_KEY,
        Authorization: `Bearer ${SERVICE_ROLE_KEY}`,
        Prefer: "count=exact",
        Range: "0-0",
      },
    },
  );
  const contentRange = res.headers.get("content-range"); // "0-0/42"
  const total = contentRange?.split("/")[1];
  return total ? parseInt(total, 10) : 0;
}

async function sendPush(
  accessToken: string,
  projectId: string,
  fcmToken: string,
  storyCount: number,
): Promise<boolean> {
  const body = storyCount > 0
    ? `${storyCount} new ${storyCount === 1 ? "story" : "stories"} since yesterday.`
    : "Your brief is ready.";
  const res = await fetch(
    `https://fcm.googleapis.com/v1/projects/${projectId}/messages:send`,
    {
      method: "POST",
      headers: {
        "content-type": "application/json",
        authorization: `Bearer ${accessToken}`,
      },
      body: JSON.stringify({
        message: {
          token: fcmToken,
          notification: {
            title: "Good morning",
            body,
          },
        },
      }),
    },
  );
  if (!res.ok) {
    console.error(`FCM send failed for token ${fcmToken.slice(0, 12)}...: ${res.status} ${await res.text()}`);
  }
  return res.ok;
}

Deno.serve(async (_req) => {
  if (!SERVICE_ACCOUNT_JSON) {
    return new Response(JSON.stringify({ ok: false, error: "FCM_SERVICE_ACCOUNT_JSON not set" }), {
      status: 500,
      headers: { "content-type": "application/json" },
    });
  }

  const account: ServiceAccount = JSON.parse(SERVICE_ACCOUNT_JSON);
  const accessToken = await getGoogleAccessToken(account);
  const devices = await fetchDevices();
  const since = new Date(Date.now() - LOOKBACK_HOURS * 60 * 60 * 1000).toISOString();

  const countByCountry = new Map<string, number>();
  let sent = 0;
  let failed = 0;

  for (const device of devices) {
    const country = device.profiles?.default_country ?? "Kenya";
    if (!countByCountry.has(country)) {
      countByCountry.set(country, await storyCountFor(country, since));
    }
    const ok = await sendPush(accessToken, account.project_id, device.fcm_token, countByCountry.get(country)!);
    if (ok) sent++; else failed++;
  }

  return new Response(
    JSON.stringify({ ok: true, devices: devices.length, sent, failed }),
    { headers: { "content-type": "application/json" } },
  );
});
