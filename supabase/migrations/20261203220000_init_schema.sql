-- Skyweb core schema.
-- Mirrors the data model from the project proposal. The `stories` table is
-- wired up to the Android app in this pass; profiles/user_categories/devices/
-- saved_stories exist now so auth + personalization can be added later
-- without another schema migration. `sources` is for the future collector
-- Edge Function and isn't read by the app yet.

create extension if not exists "pgcrypto";

-- ---------------------------------------------------------------------------
-- sources: news feeds the (future) collector pulls from.
-- ---------------------------------------------------------------------------
create table public.sources (
    id uuid primary key default gen_random_uuid(),
    name text not null,
    url text not null,
    category text not null check (category in ('politics', 'business', 'finance', 'sports', 'medicine')),
    region text not null,
    active boolean not null default true,
    created_at timestamptz not null default now()
);

-- ---------------------------------------------------------------------------
-- stories: the briefing items the app reads.
-- `country` is the filtering key (null = relevant to every country, i.e. an
-- Africa-wide or world story). `region` is the display label shown in the
-- app ("Kenya", "Africa", "World").
-- ---------------------------------------------------------------------------
create table public.stories (
    id uuid primary key default gen_random_uuid(),
    category text not null check (category in ('politics', 'business', 'finance', 'sports', 'medicine')),
    headline text not null,
    country text,
    region text not null,
    published_at timestamptz not null default now(),
    what_happened text not null,
    why_it_matters text not null,
    what_to_watch text not null,
    source_name text not null,
    source_url text not null,
    created_at timestamptz not null default now()
);

create index stories_country_idx on public.stories (country);
create index stories_published_at_idx on public.stories (published_at desc);

-- ---------------------------------------------------------------------------
-- profiles: one row per authenticated user, keyed to auth.users.
-- ---------------------------------------------------------------------------
create table public.profiles (
    id uuid primary key references auth.users (id) on delete cascade,
    display_name text,
    default_country text not null default 'Kenya',
    created_at timestamptz not null default now()
);

-- ---------------------------------------------------------------------------
-- user_categories: which categories a user wants in their brief.
-- ---------------------------------------------------------------------------
create table public.user_categories (
    id uuid primary key default gen_random_uuid(),
    profile_id uuid not null references public.profiles (id) on delete cascade,
    category text not null check (category in ('politics', 'business', 'finance', 'sports', 'medicine')),
    created_at timestamptz not null default now(),
    unique (profile_id, category)
);

-- ---------------------------------------------------------------------------
-- devices: FCM push tokens for the morning notification.
-- ---------------------------------------------------------------------------
create table public.devices (
    id uuid primary key default gen_random_uuid(),
    profile_id uuid not null references public.profiles (id) on delete cascade,
    fcm_token text not null unique,
    created_at timestamptz not null default now()
);

-- ---------------------------------------------------------------------------
-- saved_stories: a user's bookmarked stories.
-- ---------------------------------------------------------------------------
create table public.saved_stories (
    id uuid primary key default gen_random_uuid(),
    profile_id uuid not null references public.profiles (id) on delete cascade,
    story_id uuid not null references public.stories (id) on delete cascade,
    created_at timestamptz not null default now(),
    unique (profile_id, story_id)
);

-- ---------------------------------------------------------------------------
-- Row level security
-- ---------------------------------------------------------------------------
alter table public.sources enable row level security;
alter table public.stories enable row level security;
alter table public.profiles enable row level security;
alter table public.user_categories enable row level security;
alter table public.devices enable row level security;
alter table public.saved_stories enable row level security;

-- News data is public read-only from the client; only the service role
-- (used by the collector/summarizer Edge Function) can write.
create policy "stories are publicly readable"
    on public.stories for select
    using (true);

create policy "sources are publicly readable"
    on public.sources for select
    using (true);

-- Users can only see and manage their own rows.
create policy "users can view own profile"
    on public.profiles for select
    using (auth.uid() = id);

create policy "users can update own profile"
    on public.profiles for update
    using (auth.uid() = id);

create policy "users can insert own profile"
    on public.profiles for insert
    with check (auth.uid() = id);

create policy "users can manage own category prefs"
    on public.user_categories for all
    using (auth.uid() = profile_id)
    with check (auth.uid() = profile_id);

create policy "users can manage own devices"
    on public.devices for all
    using (auth.uid() = profile_id)
    with check (auth.uid() = profile_id);

create policy "users can manage own saved stories"
    on public.saved_stories for all
    using (auth.uid() = profile_id)
    with check (auth.uid() = profile_id);
