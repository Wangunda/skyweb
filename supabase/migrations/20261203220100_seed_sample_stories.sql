-- Seed data so the app has something real to read immediately after this
-- migration runs. Mirrors SampleStoryRepository.kt. Safe to delete this
-- migration once the real collector pipeline is populating `stories`.

insert into public.stories
    (category, headline, country, region, published_at, what_happened, why_it_matters, what_to_watch, source_name, source_url)
values
    ('politics', 'Parliament committee reviews county funding proposals', 'Kenya', 'Kenya', now() - interval '2 hours',
        'A parliamentary committee reviewed proposals on how funds are shared with counties.',
        'Counties depend on these funds to run health care and local services.',
        'More public hearings are expected before any final recommendation.',
        'The Standard', 'https://standardmedia.co.ke'),

    ('finance', 'Markets open mixed as shilling holds steady', 'Kenya', 'Kenya', now() - interval '5 hours',
        'The Nairobi Securities Exchange opened mixed while the shilling traded within a narrow band against the dollar.',
        'A stable shilling keeps import costs for fuel and food more predictable for households.',
        'Traders are watching the central bank''s next liquidity operations.',
        'Business Daily', 'https://businessdailyafrica.com'),

    ('medicine', 'Health ministry shares update on disease surveillance', 'Kenya', 'Africa', now() - interval '9 hours',
        'The Ministry of Health briefed on ongoing disease surveillance efforts across counties.',
        'Early surveillance data helps direct limited health resources to where they are needed most.',
        'A fuller report is expected at the next public health briefing.',
        'Ministry of Health', 'https://health.go.ke'),

    ('business', 'Mobile money transaction volumes rise in latest quarterly report', 'Kenya', 'Kenya', now() - interval '6 hours',
        'Telecom operators reported continued growth in mobile money transaction volumes for the quarter.',
        'Mobile money remains the main way most households and small businesses move money.',
        'Regulators are reviewing transaction fee structures later this quarter.',
        'Communications Authority', 'https://ca.go.ke'),

    ('sports', 'Harambee Stars name squad ahead of upcoming qualifier', 'Kenya', 'Kenya', now() - interval '8 hours',
        'The national football federation named its squad for the upcoming qualifying fixture.',
        'A strong result keeps Kenya''s qualification hopes alive for the next tournament.',
        'The squad begins training camp ahead of the match.',
        'Football Kenya Federation', 'https://fkf.co.ke'),

    ('business', 'African Continental Free Trade Area reports rise in intra-regional trade volumes', null, 'Africa', now() - interval '7 hours',
        'New data shows intra-African trade under the AfCFTA framework grew compared with the same period last year.',
        'Higher regional trade reduces dependence on volatile overseas markets for manufacturers and farmers alike.',
        'Trade ministers meet next month to review tariff phase-down schedules.',
        'AfCFTA Secretariat', 'https://afcftasecretariat.org'),

    ('sports', 'Qualifiers draw tightens ahead of next Africa Cup of Nations group stage', null, 'Africa', now() - interval '10 hours',
        'Several qualifying groups remain undecided heading into the final matchday window.',
        'A strong qualifying run shapes seeding and travel logistics for national federations and fans.',
        'Final group matches are scheduled over the coming weeks.',
        'CAF', 'https://cafonline.com'),

    ('finance', 'Global markets steady as central banks signal pause on rate moves', null, 'World', now() - interval '4 hours',
        'Major central banks held benchmark rates steady this week, signalling a wait-and-see approach into the new year.',
        'Stable rates ease pressure on emerging-market currencies and make imported goods and fuel more predictable to price.',
        'Watch for the next policy meeting for any shift in tone on inflation.',
        'Reuters', 'https://reuters.com'),

    ('medicine', 'WHO flags new respiratory illness surveillance guidance ahead of peak season', null, 'World', now() - interval '11 hours',
        'The World Health Organization issued updated surveillance guidance for respiratory illnesses as case counts begin to rise seasonally.',
        'Earlier detection helps health ministries allocate hospital capacity before outbreaks peak.',
        'National health ministries are expected to publish local guidance within weeks.',
        'WHO', 'https://who.int');
