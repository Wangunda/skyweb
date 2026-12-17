# Skyweb for iPhone

A native SwiftUI version of the Skyweb app. It uses the same Supabase backend
and has the same screens as the Android app: sign in or guest mode, the morning
brief with category and country filters, three-line story summaries and saved
stories.

Requires **iOS 16 or newer**.

## Get the installer (.ipa)

iPhone apps must be built on a Mac with a recent Xcode. You don't need one
yourself: GitHub builds the app for you.

1. Open the repository on GitHub, go to **Actions → iOS build**.
2. Open the latest green run (or press **Run workflow** to start one).
3. Under **Artifacts**, download **Skyweb-iOS-unsigned-ipa** and unzip it.
   You get `Skyweb-unsigned.ipa`.

Builds made for a GitHub release also have the `.ipa` attached to the release.

To make the build use live news instead of sample stories, add two repository
secrets under **Settings → Secrets and variables → Actions**:
`SUPABASE_URL` and `SUPABASE_ANON_KEY` (the same values as in `local.properties`).

## Install it on your iPhone (free Apple ID)

Apple only lets an iPhone run apps signed for that device. With a free Apple ID
you can sign the `.ipa` yourself using **Sideloadly** (Windows or macOS):

1. Install [Sideloadly](https://sideloadly.io) on a computer, plus iTunes
   if you're on Windows (the version from apple.com, not the Microsoft Store).
2. Connect your iPhone with a cable and tap **Trust** on the phone.
3. Drag `Skyweb-unsigned.ipa` into Sideloadly, enter your Apple ID and press
   **Start**. Use a spare Apple ID if you prefer.
4. On the iPhone:
   - **Settings → Privacy & Security → Developer Mode**: turn on and restart
     (iOS 16 and newer).
   - **Settings → General → VPN & Device Management**: tap your Apple ID and
     choose **Trust**.
5. Open Skyweb.

Limits of a free Apple ID: the app stops opening after **7 days** (sign it
again with Sideloadly to renew it), and you can have at most 3 sideloaded apps.

For longer-lived test installs and sharing with testers, use a paid
Apple Developer account ($99/year) and TestFlight.

## Build it yourself on a Mac

Needs Xcode 15 or newer (macOS 13.5+).

```bash
brew install xcodegen
scripts/ios-secrets.sh        # optional: copies Supabase keys from local.properties
cd ios && xcodegen generate
open Skyweb.xcodeproj         # pick your team under Signing & Capabilities, then Run
```

## Not on iPhone yet

- **8 AM push notification.** iOS push goes through Apple's push service (APNs),
  which needs a paid Apple Developer account. The rest of the app works
  without it.
