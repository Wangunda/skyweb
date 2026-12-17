// Skyweb collector + summarizer.
//
// Runs on a schedule (see supabase/migrations/20261204000100_schedule_collector.sql):
// for every active row in `sources`, pulls its RSS feed, keeps items published
// in the last 24 hours that we haven't already stored, asks Groq for a
// 3-line summary, and inserts the result into `stories`.
//
// Env vars: SUPABASE_URL and SUPABASE_SERVICE_ROLE_KEY are injected
// automatically by Supabase. GROQ_API_KEY must be set manually — get a free
// key at https://console.groq.com/keys, then run (never paste the key in
// chat, just in your own terminal):
//   supabase secrets set GROQ_API_KEY=gsk_...

const SUPABASE_URL = Deno.env.get("SUPABASE_URL")!;
const SERVICE_ROLE_KEY = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!;
const GROQ_API_KEY = Deno.env.get("GROQ_API_KEY") ?? "";
const GROQ_MODEL = "openai/gpt-oss-20b"; // confirmed via /openai/v1/models — supports json_mode, fast, small

const MAX_NEW_ITEMS_PER_SOURCE = 3;
const LOOKBACK_HOURS = 24;

interface SourceRow {
  id: string;
  name: string;
  url: string;
  category: string;
  region: string;
}

interface FeedItem {
  headline: string;
  link: string;
  publishedAt: Date;
}

interface Summary {
  whatHappened: string;
  whyItMatters: string;
  whatToWatch: string;
}

function decodeEntities(s: string): string {
  return s
    .replace(/&#x([0-9a-fA-F]+);/g, (_, hex) => String.fromCodePoint(parseInt(hex, 16)))
    .replace(/&#(\d+);/g, (_, dec) => String.fromCodePoint(parseInt(dec, 10)))
    .replace(/&quot;/g, '"')
    .replace(/&apos;/g, "'")
    .replace(/&lt;/g, "<")
    .replace(/&gt;/g, ">")
    .replace(/&amp;/g, "&"); // must run last — numeric entities can decode to literal "&"
}

function cleanText(raw: string): string {
  return decodeEntities(
    raw
      .replace(/<!\[CDATA\[([\s\S]*?)\]\]>/g, "$1")
      .replace(/<[^>]+>/g, ""),
  ).trim();
}

/** Minimal RSS 2.0 / RDF <item> parser — regex based, no XML dependency.
 *  Good enough for the handful of well-formed public feeds we read. */
export function parseRss(xml: string): FeedItem[] {
  const items: FeedItem[] = [];
  const itemBlocks = xml.match(/<item\b[\s\S]*?<\/item>/g) ?? [];
  for (const block of itemBlocks) {
    const title = block.match(/<title>([\s\S]*?)<\/title>/)?.[1];
    const link = block.match(/<link>([\s\S]*?)<\/link>/)?.[1];
    const dateStr =
      block.match(/<pubDate>([\s\S]*?)<\/pubDate>/)?.[1] ??
      block.match(/<dc:date>([\s\S]*?)<\/dc:date>/)?.[1];
    if (!title || !link) continue;
    const publishedAt = dateStr ? new Date(dateStr) : new Date();
    if (isNaN(publishedAt.getTime())) continue;
    items.push({
      headline: cleanText(title),
      link: cleanText(link),
      publishedAt,
    });
  }
  return items;
}

async function fetchFeed(source: SourceRow): Promise<FeedItem[]> {
  try {
    const res = await fetch(source.url, {
      headers: { "User-Agent": "Mozilla/5.0 (compatible; SkywebCollector/1.0)" },
      signal: AbortSignal.timeout(10_000),
    });
    if (!res.ok) {
      console.error(`[${source.name}] HTTP ${res.status}`);
      return [];
    }
    return parseRss(await res.text());
  } catch (err) {
    console.error(`[${source.name}] fetch failed:`, err);
    return [];
  }
}

/** Seconds to wait before retrying, from Groq's `Retry-After` header — only
 *  worth honoring when it's a short per-minute throttle, not a much longer
 *  quota reset. */
function retryAfterSeconds(res: Response): number | null {
  const header = res.headers.get("retry-after");
  if (!header) return null;
  const n = parseFloat(header);
  return isNaN(n) ? null : n;
}

async function callGroq(prompt: string): Promise<
  { ok: true; text: string } | { ok: false; status: number; body: string; retryAfter: number | null }
> {
  const res = await fetch("https://api.groq.com/openai/v1/chat/completions", {
    method: "POST",
    headers: {
      "content-type": "application/json",
      authorization: `Bearer ${GROQ_API_KEY}`,
    },
    body: JSON.stringify({
      model: GROQ_MODEL,
      messages: [{ role: "user", content: prompt }],
      // gpt-oss-20b is a reasoning model — it spends tokens thinking before
      // the final JSON answer, so 300 wasn't nearly enough headroom.
      max_tokens: 1024,
      reasoning_effort: "low",
      response_format: { type: "json_object" },
    }),
    signal: AbortSignal.timeout(20_000),
  });
  if (!res.ok) return { ok: false, status: res.status, body: await res.text(), retryAfter: retryAfterSeconds(res) };
  const data = await res.json();
  return { ok: true, text: data.choices?.[0]?.message?.content ?? "" };
}

async function summarize(headline: string, category: string): Promise<Summary | null> {
  if (!GROQ_API_KEY) {
    console.error("GROQ_API_KEY not set — skipping summarization");
    return null;
  }
  const prompt =
    `Headline: "${headline}"\nCategory: ${category}\n\n` +
    `Write a short, neutral briefing about this news headline for a mobile app read in under two minutes. ` +
    `Reply with ONLY a JSON object (no markdown fences, no extra text) with exactly these three keys, ` +
    `each a single plain sentence:\n` +
    `{"what_happened": "...", "why_it_matters": "...", "what_to_watch": "..."}`;

  try {
    let result = await callGroq(prompt);

    // Transient (per-minute throttle, or momentary overload) — worth one
    // short retry.
    if (!result.ok && (result.status === 429 || result.status === 503)) {
      const delay = result.retryAfter;
      if (delay !== null && delay <= 15) {
        await new Promise((r) => setTimeout(r, (delay + 1) * 1000));
        result = await callGroq(prompt);
      }
    }

    if (!result.ok) {
      console.error("Groq API error", result.status, result.body);
      return null;
    }
    const jsonMatch = result.text.match(/\{[\s\S]*\}/);
    if (!jsonMatch) return null;
    const parsed = JSON.parse(jsonMatch[0]);
    if (!parsed.what_happened || !parsed.why_it_matters || !parsed.what_to_watch) return null;
    return {
      whatHappened: parsed.what_happened,
      whyItMatters: parsed.why_it_matters,
      whatToWatch: parsed.what_to_watch,
    };
  } catch (err) {
    console.error("Groq call failed:", err);
    return null;
  }
}

async function fetchActiveSources(): Promise<SourceRow[]> {
  const res = await fetch(`${SUPABASE_URL}/rest/v1/sources?select=id,name,url,category,region&active=eq.true`, {
    headers: {
      apikey: SERVICE_ROLE_KEY,
      Authorization: `Bearer ${SERVICE_ROLE_KEY}`,
    },
  });
  if (!res.ok) throw new Error(`Failed to load sources: ${res.status} ${await res.text()}`);
  return await res.json();
}

async function fetchKnownSourceUrls(sinceHours: number): Promise<Set<string>> {
  const since = new Date(Date.now() - sinceHours * 60 * 60 * 1000).toISOString();
  const res = await fetch(
    `${SUPABASE_URL}/rest/v1/stories?select=source_url&published_at=gte.${encodeURIComponent(since)}`,
    {
      headers: {
        apikey: SERVICE_ROLE_KEY,
        Authorization: `Bearer ${SERVICE_ROLE_KEY}`,
      },
    },
  );
  if (!res.ok) throw new Error(`Failed to load existing stories: ${res.status} ${await res.text()}`);
  const rows: { source_url: string }[] = await res.json();
  return new Set(rows.map((r) => r.source_url));
}

async function insertStory(row: Record<string, unknown>): Promise<void> {
  const res = await fetch(`${SUPABASE_URL}/rest/v1/stories`, {
    method: "POST",
    headers: {
      apikey: SERVICE_ROLE_KEY,
      Authorization: `Bearer ${SERVICE_ROLE_KEY}`,
      "content-type": "application/json",
      Prefer: "return=minimal",
    },
    body: JSON.stringify(row),
  });
  if (!res.ok) throw new Error(`Insert failed: ${res.status} ${await res.text()}`);
}

/** Runs `fn` over `items` with at most `limit` in flight at once — Edge
 *  Functions have a wall-clock execution budget, so summarizing 15+ sources'
 *  worth of items fully sequentially (one Groq call at a time) blows past
 *  it. A small concurrency limit also keeps us under free-tier Groq
 *  rate limits. */
async function mapLimit<T, R>(items: T[], limit: number, fn: (item: T) => Promise<R>): Promise<R[]> {
  const results: R[] = new Array(items.length);
  let next = 0;
  async function worker() {
    while (next < items.length) {
      const i = next++;
      results[i] = await fn(items[i]);
    }
  }
  await Promise.all(Array.from({ length: Math.min(limit, items.length) }, worker));
  return results;
}

// Free-tier LLM APIs cap requests per minute fairly low — keep concurrency
// and per-run volume modest so a single run doesn't immediately 429 itself.
// Tune these up once you've confirmed your actual quota comfortably covers it.
const SUMMARIZE_CONCURRENCY = 2;
const MAX_TOTAL_ITEMS_PER_RUN = 10;

interface Candidate {
  source: SourceRow;
  item: FeedItem;
}

Deno.serve(async (_req) => {
  const startedAt = Date.now();
  const sources = await fetchActiveSources();
  const knownUrls = await fetchKnownSourceUrls(LOOKBACK_HOURS * 3); // wider window so we don't re-summarize recent reruns
  const cutoff = new Date(Date.now() - LOOKBACK_HOURS * 60 * 60 * 1000);

  const feedResults = await mapLimit(sources, 8, async (source) => ({
    source,
    items: await fetchFeed(source),
  }));

  let skipped = 0;
  const candidates: Candidate[] = [];
  for (const { source, items: rawItems } of feedResults) {
    const items = rawItems
      .filter((item) => item.publishedAt >= cutoff && !knownUrls.has(item.link))
      .sort((a, b) => b.publishedAt.getTime() - a.publishedAt.getTime())
      .slice(0, MAX_NEW_ITEMS_PER_SOURCE);
    skipped += rawItems.length - items.length;
    for (const item of items) candidates.push({ source, item });
  }

  // Newest-first overall, capped so one run never has to summarize more than
  // we can fit in the execution time budget. Leftovers get picked up by the
  // next scheduled run once they're no longer the newest.
  candidates.sort((a, b) => b.item.publishedAt.getTime() - a.item.publishedAt.getTime());
  const toProcess = candidates.slice(0, MAX_TOTAL_ITEMS_PER_RUN);
  skipped += candidates.length - toProcess.length;

  let inserted = 0;
  let summarizeFailures = 0;

  await mapLimit(toProcess, SUMMARIZE_CONCURRENCY, async ({ source, item }) => {
    const summary = await summarize(item.headline, source.category);
    if (!summary) {
      summarizeFailures++;
      return;
    }
    await insertStory({
      category: source.category,
      headline: item.headline,
      country: source.region === "Kenya" ? "Kenya" : null,
      region: source.region,
      published_at: item.publishedAt.toISOString(),
      what_happened: summary.whatHappened,
      why_it_matters: summary.whyItMatters,
      what_to_watch: summary.whatToWatch,
      source_name: source.name,
      source_url: item.link,
    });
    inserted++;
  });

  return new Response(
    JSON.stringify({
      ok: true,
      sources: sources.length,
      candidates: candidates.length,
      inserted,
      summarizeFailures,
      skipped,
      tookMs: Date.now() - startedAt,
    }),
    { headers: { "content-type": "application/json" } },
  );
});
