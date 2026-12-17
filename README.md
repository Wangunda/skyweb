<p align="center">
  <img src="brand/brand.png" alt="Skyweb logo and colour palette" width="720" />
</p>

<h1 align="center">Skyweb</h1>

<p align="center"><b>Your world, briefed every morning.</b><br/>
Everything that happened in the last 24 hours, in about two minutes.</p>

<p align="center">
  <img alt="Platform" src="https://img.shields.io/badge/platform-Android%20%7C%20iOS-3DDC84?logo=android&logoColor=white" />
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white" />
  <img alt="Backend" src="https://img.shields.io/badge/backend-Supabase-3ECF8E?logo=supabase&logoColor=white" />
  <img alt="Push" src="https://img.shields.io/badge/push-Firebase%20Cloud%20Messaging-FFCA28?logo=firebase&logoColor=black" />
  <img alt="Min SDK" src="https://img.shields.io/badge/minSdk-26-blue" />
  <a href="https://github.com/Wangunda/skyweb/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/Wangunda/skyweb?label=download&color=D62828" /></a>
</p>

<p align="center">
  <a href="https://github.com/Wangunda/skyweb/releases/latest"><b>⬇️ Download the latest APK</b></a>
</p>

---

## What is Skyweb?

Skyweb is a news app for Android and iPhone that saves you time. Most of us don't have an hour every morning to scroll through ten news sites, five WhatsApp groups and a timeline full of noise just to find out what matters.

Skyweb does that work for you. Every couple of hours it reads trusted news sources from Kenya, the rest of Africa and the world. AI turns each story into a **three-line briefing**:

| | |
|---|---|
| **What happened** | The facts, in one sentence. |
| **Why it matters** | Why this should be on your radar. |
| **What to watch** | What comes next. |

At **8:00 AM** your phone gets a "Good morning" notification telling you how many new stories are waiting. Open the app, read your brief over breakfast, and start the day informed. Every briefing links to the original article if you want the full story.

<p align="center">
  <img src="brand/screens.png" alt="Skyweb app screens: morning brief, country filter, story summary" width="900" />
</p>

---

## 📲 Download & install

1. On your Android phone, open the **[latest release](https://github.com/Wangunda/skyweb/releases/latest)**.
2. Under **Assets**, tap **`Skyweb-vX.X.apk`** to download it.
3. Open the downloaded file. If Android asks, allow **Install unknown apps** for your browser or file manager.
4. Tap **Install**, open Skyweb, and sign up or **continue as a guest**.

> Requires **Android 8.0 (Oreo) or newer**. Play Protect may warn you because the app isn't from the Play Store yet. Tap **More details → Install anyway**.

### iPhone (test build)

The iPhone app isn't on the App Store yet. GitHub builds a test installer (`Skyweb-unsigned.ipa`) on every change: go to **Actions → iOS build**, open the latest run and download it under **Artifacts**. You then sign and install it with your own Apple ID using [Sideloadly](https://sideloadly.io). See **[ios/README.md](ios/README.md)** for the step-by-step guide. Requires **iOS 16 or newer**.

---

## Who is it for?

### 💼 Business people and entrepreneurs
Markets, the shilling, company news, new regulations and trade deals all affect your business. Skyweb puts **Business** and **Finance** headlines in one place, with a "why it matters" line, so you can make decisions with current information, even on days with back-to-back meetings.

### 🏛️ Politicians, public servants and policy makers
You need to know what happened in Parliament, in the counties, across the continent and around the world before your first meeting. Skyweb's **Politics** briefings cover Kenya, Africa and the world, and "what to watch" helps you see what's coming before it lands on your desk.

### 🎓 Young people and students
Staying informed shouldn't feel like homework. Skyweb is short, clear and free of clickbait. It helps you understand the world, talk confidently about current affairs, prepare for interviews and debates, and follow the sports and health stories you care about. You can do it all in the time it takes to wait for a matatu.

### 🩺 Health workers, sports fans and everyone else
There are dedicated **Medicine** and **Sports** categories, with sources such as the WHO and BBC Sport. Filter down to the topics you care about.

---

## Features

- **Morning brief.** A single feed of everything from the last 24 hours, newest first. Old stories are removed automatically so the brief stays fresh.
- **Three-line AI summaries.** Each story becomes "What happened / Why it matters / What to watch."
- **Category filters.** All, Politics, Business, Finance, Sports, Medicine.
- **Country filter.** Kenya, Nigeria, South Africa, United States and United Kingdom. Africa-wide and world stories are always included.
- **8 AM push notification.** "Good morning, 12 new stories since yesterday."
- **Save stories.** Bookmark briefings to come back to later in the day.
- **Accounts or guest mode.** Sign up with email, or start reading right away as a guest.
- **Read the source.** Every briefing links to the original article from a trusted outlet.
- **Private by design.** Your session is stored encrypted on the device, and database row-level security means only you can see your saved stories and settings.

---

## Trusted sources

Skyweb only reads from established public news feeds, including:

| Region | Sources |
|---|---|
| 🇰🇪 Kenya | The Standard (Politics, Business, Sports), Capital FM, AllAfrica Kenya |
| 🌍 Africa | BBC Africa, BBC Sport Africa, AllAfrica Business, AllAfrica Sport |
| 🌐 World | BBC World, BBC Business, BBC Health, BBC Football, Al Jazeera, WHO News |

Sources live in the `sources` database table, so adding a new feed doesn't need an app update.

---

## How it works

```mermaid
flowchart LR
    A[📰 News RSS feeds] --> B[Supabase Edge Function<br/>collect-and-summarize]
    C[⏰ pg_cron<br/>every 2 hours] --> B
    B --> D[🤖 AI summary<br/>Groq LLM]
    D --> B
    B --> E[(Supabase Postgres<br/>stories)]
    E --> F[📱 Skyweb Android & iOS apps]
    G[⏰ pg_cron<br/>08:00 EAT] --> H[Edge Function<br/>send-morning-brief]
    H --> I[Firebase Cloud Messaging]
    I --> F
```

1. **Collect.** Every 2 hours, a scheduled Supabase Edge Function pulls each active RSS feed and keeps new items from the last 24 hours.
2. **Summarize.** Each new headline goes to an LLM (via Groq), which returns a neutral three-sentence briefing as JSON.
3. **Store.** Briefings are saved to Postgres. A cron job removes anything older than 24 hours every hour.
4. **Notify.** At 08:00 East Africa Time, a second Edge Function sends each registered device a push notification with its story count.
5. **Read.** The Android and iOS apps load the brief, filtered by the reader's country and categories.

---

## Tech stack

| Layer | Technology |
|---|---|
| Android app | Kotlin, Jetpack Compose, Material 3, Navigation Compose |
| iOS app | Swift, SwiftUI (iOS 16+), URLSession, Keychain; project generated with XcodeGen, built by GitHub Actions |
| Networking | OkHttp + kotlinx.serialization (talks to Supabase REST and Auth directly) |
| Secure storage | AndroidX Security (EncryptedSharedPreferences) |
| Push notifications | Firebase Cloud Messaging |
| Backend | Supabase: Postgres, Auth, Edge Functions (Deno/TypeScript), pg_cron, pg_net, Vault |
| AI summaries | Groq API (`openai/gpt-oss-20b`) |

---

## Project structure

```
skyweb/
├── app/                              # Android app
│   └── src/main/java/com/beicode/skyweb/
│       ├── data/                     # Models, session, repositories
│       │   └── remote/               # Supabase REST + Auth clients
│       ├── notifications/            # FCM messaging service
│       └── ui/
│           ├── screens/              # Sign in, Morning brief, Story, Saved, Country
│           ├── components/           # StoryCard, CategoryChip, buttons
│           ├── navigation/           # NavHost
│           └── theme/                # Colours, typography
├── ios/                              # iPhone app (SwiftUI), see ios/README.md
│   ├── project.yml                   # XcodeGen spec
│   └── Skyweb/                       # Data layer, app state, screens
├── .github/workflows/ios.yml         # Builds the unsigned .ipa on GitHub
├── supabase/
│   ├── functions/
│   │   ├── collect-and-summarize/    # RSS collector + AI summarizer
│   │   └── send-morning-brief/       # 8 AM push notification sender
│   └── migrations/                   # Schema, RLS, seed sources, cron jobs
└── brand/                            # Logo, palette and screenshots
```

---

## Getting started

### Prerequisites
- Android Studio (latest stable) and JDK 17
- An Android device or emulator running Android 8.0 (API 26) or newer
- *(Optional, for live data)* A [Supabase](https://supabase.com) project, the [Supabase CLI](https://supabase.com/docs/guides/cli), a [Firebase](https://console.firebase.google.com) project and a free [Groq](https://console.groq.com/keys) API key

### 1. Run the app with sample data
Clone the repo, open it in Android Studio and press **Run**. Without Supabase credentials the app shows built-in sample stories, so you can try the whole UI straight away.

```bash
git clone https://github.com/<your-username>/skyweb.git
```

### 2. Connect to Supabase (live data)
Add your project keys to `local.properties` in the project root. This file is git-ignored, so never commit it.

```properties
SUPABASE_URL=https://<your-project-ref>.supabase.co
SUPABASE_ANON_KEY=<your-anon-key>
```

### 3. Set up the backend
```bash
supabase link --project-ref <your-project-ref>
supabase db push                                   # schema, RLS, sources, cron jobs
supabase functions deploy collect-and-summarize
supabase functions deploy send-morning-brief

# Secrets: run these in your own terminal and never share them
supabase secrets set GROQ_API_KEY=gsk_...
supabase secrets set FCM_SERVICE_ACCOUNT_JSON="$(cat service-account.json)"
```

The cron migrations read the `service_role_key` from Supabase Vault, so create it once in the SQL Editor **before** running `db push`:

```sql
select vault.create_secret('<your-service-role-key>', 'service_role_key');
```

Update the project URL in `supabase/migrations/20261204000100_schedule_collector.sql` and `20261205000000_schedule_morning_brief.sql` so they point at your own project.

### 4. Firebase (push notifications)
Create an Android app in Firebase with package name `com.beicode.skyweb`, download `google-services.json` and put it in `app/`.

---

## Roadmap

- [ ] More countries and local-language briefings (Swahili first)
- [ ] Choose your own notification time
- [ ] Personalised category preferences synced to your account
- [ ] Offline reading
- [ ] Audio briefings: listen to your brief on the commute
- [ ] Home screen widget

---

## Contributing

Contributions, ideas and bug reports are welcome!

1. Fork the repository
2. Create a branch: `git checkout -b feature/my-idea`
3. Commit your changes: `git commit -m "Add my idea"`
4. Push and open a Pull Request

If you know a reliable, free RSS feed for your country or field, open an issue. Adding a source is a one-line SQL change.

---

## Author

Built by **BeiCode Enterprises Ltd** 🇰🇪

> *Stay informed. Save time. Start every morning ahead.*
