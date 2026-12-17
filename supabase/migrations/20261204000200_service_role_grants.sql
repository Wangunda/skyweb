-- service_role bypasses RLS policies but still needs the base table GRANTs —
-- same gotcha as the anon grants in 20261203220200_grants.sql. The collector
-- Edge Function runs as service_role and needs full read/write on the tables
-- it manages.

grant usage on schema public to service_role;
grant select, insert, update, delete on public.stories to service_role;
grant select, insert, update, delete on public.sources to service_role;
grant select, insert, update, delete on public.profiles to service_role;
grant select, insert, update, delete on public.user_categories to service_role;
grant select, insert, update, delete on public.devices to service_role;
grant select, insert, update, delete on public.saved_stories to service_role;
