-- Tables created via raw SQL (as opposed to the dashboard's table editor)
-- aren't auto-granted to the anon/authenticated roles — RLS policies only
-- take effect once the base GRANT is in place.

grant select on public.stories to anon, authenticated;
grant select on public.sources to anon, authenticated;

grant select, insert, update on public.profiles to authenticated;
grant select, insert, update, delete on public.user_categories to authenticated;
grant select, insert, update, delete on public.devices to authenticated;
grant select, insert, update, delete on public.saved_stories to authenticated;
