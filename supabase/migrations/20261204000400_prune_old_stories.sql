-- The app's whole premise is "your last 24 hours" — collected stories older
-- than that are pure dead weight, so prune them hourly via pg_cron. Deleting
-- a story cascades to any saved_stories bookmarking it (see schema), so a
-- save only survives as long as its underlying story is still fresh.

select
  cron.schedule(
    'skyweb-prune-old-stories',
    '5 * * * *', -- every hour, a few minutes offset from the collector
    $$
    delete from public.stories where published_at < now() - interval '24 hours';
    $$
  );
