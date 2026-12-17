-- Real, free, no-API-key RSS feeds for the collector Edge Function
-- (supabase/functions/collect-and-summarize). Every URL here was checked
-- with curl before being added. `region` matches the values the Android
-- app already understands: 'Kenya' (country-specific), 'Africa', 'World'.

insert into public.sources (name, url, category, region, active) values
    -- Kenya
    ('Standard Media Politics', 'https://www.standardmedia.co.ke/rss/politics.php', 'politics', 'Kenya', true),
    ('Standard Media Business', 'https://www.standardmedia.co.ke/rss/business.php', 'business', 'Kenya', true),
    ('Standard Media Sports', 'https://www.standardmedia.co.ke/rss/sports.php', 'sports', 'Kenya', true),
    ('Capital FM Kenya', 'https://www.capitalfm.co.ke/news/feed/', 'politics', 'Kenya', true),
    ('AllAfrica Kenya', 'https://allafrica.com/tools/headlines/rdf/kenya/headlines.rdf', 'politics', 'Kenya', true),

    -- Africa-wide
    ('AllAfrica Business', 'https://allafrica.com/tools/headlines/rdf/business/headlines.rdf', 'business', 'Africa', true),
    ('AllAfrica Sport', 'https://allafrica.com/tools/headlines/rdf/sport/headlines.rdf', 'sports', 'Africa', true),
    ('BBC Africa', 'http://feeds.bbci.co.uk/news/world/africa/rss.xml', 'politics', 'Africa', true),
    ('BBC Sport Africa', 'http://feeds.bbci.co.uk/sport/africa/rss.xml', 'sports', 'Africa', true),

    -- World
    ('BBC World', 'http://feeds.bbci.co.uk/news/world/rss.xml', 'politics', 'World', true),
    ('BBC Business', 'http://feeds.bbci.co.uk/news/business/rss.xml', 'finance', 'World', true),
    ('BBC Health', 'http://feeds.bbci.co.uk/news/health/rss.xml', 'medicine', 'World', true),
    ('BBC Football', 'http://feeds.bbci.co.uk/sport/football/rss.xml', 'sports', 'World', true),
    ('Al Jazeera', 'https://www.aljazeera.com/xml/rss/all.xml', 'politics', 'World', true),
    ('WHO News', 'https://www.who.int/rss-feeds/news-english.xml', 'medicine', 'World', true);
