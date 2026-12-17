#!/usr/bin/env bash
# Writes ios/Secrets.xcconfig (gitignored) with the Supabase URL and anon key.
# Values come from the SUPABASE_URL / SUPABASE_ANON_KEY environment variables
# (used in CI) or, failing that, from local.properties (same file the Android
# build reads). If neither has them, the iOS app builds with sample data.
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
out="$root/ios/Secrets.xcconfig"

prop() { [ -f "$root/local.properties" ] && sed -n "s/^$1=//p" "$root/local.properties" | tail -n1 || true; }

url="${SUPABASE_URL:-$(prop SUPABASE_URL)}"
key="${SUPABASE_ANON_KEY:-$(prop SUPABASE_ANON_KEY)}"

if [ -z "$url" ] || [ -z "$key" ]; then
  echo "No Supabase credentials found: the iOS app will show sample stories."
  : > "$out"
  exit 0
fi

# "//" starts a comment in .xcconfig files, so split it with $().
url="${url/:\/\//:/\$()/}"
umask 077
printf 'SUPABASE_URL = %s\nSUPABASE_ANON_KEY = %s\n' "$url" "$key" > "$out"
echo "Wrote ios/Secrets.xcconfig"
