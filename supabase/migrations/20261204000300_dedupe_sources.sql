-- The sources seed was applied twice (once by hand in the SQL Editor, once
-- via `supabase db push`), with no unique constraint to catch it. Keep the
-- oldest row per URL and delete the rest, then add the constraint so it
-- can't happen again.

delete from public.sources a
using public.sources b
where a.url = b.url
  and a.id > b.id;

alter table public.sources add constraint sources_url_key unique (url);
