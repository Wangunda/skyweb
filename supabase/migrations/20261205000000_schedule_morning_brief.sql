-- Sends the 8am (EAT) morning-brief push daily. Reuses the same
-- 'service_role_key' Vault secret already created for the collector cron
-- (see 20261204000100_schedule_collector.sql) — no new secret needed here.

select
  cron.schedule(
    'skyweb-send-morning-brief',
    '0 5 * * *', -- 05:00 UTC = 08:00 EAT
    $$
    select net.http_post(
      url := 'https://igsiqpvopxbrumddekth.supabase.co/functions/v1/send-morning-brief',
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
