-- Runs collect-and-summarize every 2 hours via pg_cron + pg_net, authenticated
-- with the service_role key stored in Supabase Vault. The key itself is never
-- committed here — see the one-off `select vault.create_secret(...)` command
-- you run by hand in the SQL Editor before this migration (vault.create_secret
-- must be run first so the secret named 'service_role_key' already exists).

create extension if not exists pg_cron with schema pg_catalog;
create extension if not exists pg_net with schema extensions;

select
  cron.schedule(
    'skyweb-collect-and-summarize',
    '0 */2 * * *',
    $$
    select net.http_post(
      url := 'https://igsiqpvopxbrumddekth.supabase.co/functions/v1/collect-and-summarize',
      headers := jsonb_build_object(
        'Content-Type', 'application/json',
        'Authorization', 'Bearer ' || (
          select decrypted_secret from vault.decrypted_secrets where name = 'service_role_key'
        )
      ),
      body := '{}'::jsonb
    );
    $$
  );
