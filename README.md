<p align="center">
  <img src="base/app/src/main/res/drawable/alen_music_logo.png" alt="Alen Music" width="96" height="96">
</p>

<h1 align="center">Alen Music</h1>

<p align="center">
  <strong>Custom Android music client based on Myspoti — featuring Liquid Glass Studio UI, Hungarian translation, YouTube mixed playlists, and automatic GitHub updates.</strong>
</p>

<p align="center">
  <a href="https://github.com/alen6265899/Alen-Music/releases/latest"><img src="https://img.shields.io/github/v/release/alen6265899/Alen-Music?label=Release&color=22c55e" alt="Latest Release"></a>
  <img src="https://img.shields.io/badge/Package-alen.music-0ea5e9" alt="Package alen.music">
  <img src="https://img.shields.io/badge/Platform-Android%2010%2B-3DDC84" alt="Android 10+">
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF" alt="Kotlin">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-blue" alt="GPL-3.0 License"></a>
</p>

<p align="center">
  <strong>English</strong> · <a href="README.hu.md">Magyar</a><br>
  <a href="#highlights">Highlights</a> ·
  <a href="#installation">Installation</a> ·
  <a href="#updates-and-login">Updates &amp; Login</a> ·
  <a href="#reference">Reference</a> ·
  <a href="#building-and-automated-releases">Build &amp; CI</a> ·
  <a href="#disclaimer">Disclaimer</a> ·
  <a href="#origin-and-license">License</a>
</p>

---

**Alen Music** is a customized fork of the open-source [Myspoti](https://github.com/kota-zo/myspoti) (GPL-3.0) Android client. It runs standalone with no PC or external server required. Current version: **`2.4.2-alen.2`** (`versionCode: 1105`).

See [README_UPSTREAM.md](README_UPSTREAM.md) for Myspoti's original features.

<p align="center">
  <img src="docs/screenshots/banner.jpg" alt="Alen Music UI preview" width="100%">
</p>
<p align="center">
  <sub>Base UI preview — Alen Music includes custom branding, splash icon, selectable fonts, redesigned Prism / Liquid Glass Studio UI, and full Hungarian localization.</sub>
</p>

> [!WARNING]
> **Unofficial hobby project**: Maintenance and updates are not guaranteed. It retains Myspoti's ad-blocking and download-source extensions, which conflict with Spotify's Terms of Use—please read the [Disclaimer](#disclaimer) before using it.

## Highlights

- **Full Alen Music rebrand & Liquid Glass Studio**: Redesigned Prism/Immersive interface (upgraded mini player, home chips, tab bar, and settings), custom launcher icon, splash icon, creator credits, and **Alen Music** app label in all languages.
- **Selectable fonts**: Built-in font switcher in Settings — *Outfit*, *Plus Jakarta Sans*, *Space Grotesk*, *Lora*, *JetBrains Mono* (plus system default).
- **Full Hungarian translation**: Localized Hungarian UI (`values-hu`) alongside 12+ supported languages following the device language.
- **Standalone install & free accounts**: Installs as **`alen.music`** on Android 10+, separate from other Spotify clients. Works with free Spotify accounts.
- **In-app GitHub updates**: Checks [`alen6265899/Alen-Music`](https://github.com/alen6265899/Alen-Music/releases) directly and recognizes `Alen-Music-*-signed.apk` release assets.
- **YouTube mixed playlists**: Mix YouTube and YouTube Music links into Spotify playlists or local phone lists, with on-device reordering and JSON export/import.
- **Per-song lyric sync & pronunciation**: Adjust lyrics timing per song (±60 s in 0.25 s / 1 s steps), long-press titles to copy, plus optional Japanese→Hangul pronunciation readings and offline dictionary fallback.

## Installation

1. Download the latest signed APK (e.g. **`Alen-Music-2.4.2-alen.2-signed.apk`**) from [GitHub Releases](https://github.com/alen6265899/Alen-Music/releases/latest).
2. *(Optional)* Verify integrity against the accompanying **`.sha256`** file in the same release.
3. Open the APK and allow installation from unknown sources if Android prompts you.
4. Sign in with **Log in with Spotify**.

## Updates and Login

### Updates

- The app checks **`alen6265899/Alen-Music`** releases automatically (`2.4.2-alen.1` and newer).
- You can trigger a manual check anytime from Settings (**Check now**).
- Releases are signed with a consistent release keystore so future updates install directly over the existing app.

### Login

> [!TIP]
> If social login fails, sign in with **email + Spotify password**.

- Google login has failed in testing; Apple and Facebook are untested.
- Use your **Spotify account password**, not your Google or Apple password. You can set one on the [Spotify password reset page](https://www.spotify.com/password-reset/).
- If you used Apple's Hide My Email, sign in with the generated relay email address.

## Reference

<details>
<summary><strong>YouTube links &amp; mixed playlists</strong></summary>

- Add YouTube or YouTube Music URLs from a playlist's `+` or `⋮` menu, or from the Library `+` button.
- Custom mixed order is stored on-device only and never alters Spotify's server-side playlist order.
- YouTube plays audio only (no video). Next, Previous, shuffle, and repeat follow the on-screen order.
- Local lists can be exported/imported as JSON files.

</details>

<details>
<summary><strong>Known issues</strong></summary>

- Google login may fail (see [Login](#login)).
- YouTube links and custom mixed order stay on this device only.
- Sign-in-required or age-restricted YouTube videos may not play.
- After network disruptions, Spotify tracks may occasionally pause right after starting or require restarting the app.

</details>

## Building and Automated Releases

### Automated APK builds (GitHub Actions)

The repository includes [`.github/workflows/build-release.yml`](.github/workflows/build-release.yml):

- **Automatically runs** whenever a `v*` tag is pushed (e.g. `v2.4.2-alen.2`).
- **Manual trigger**: **Actions → Build & Release APK → Run workflow**.
- Reads version info from [`release.json`](release.json), builds `:app:assembleRelease`, generates a `.sha256` checksum, and uploads both assets to the GitHub Release.

Configure these **Repository Secrets** (*Settings → Secrets and variables → Actions*) for signed release builds:

- `MYSPOTI_KEYSTORE_BASE64` — base64-encoded `.jks` keystore file
- `MYSPOTI_KEYSTORE_PASSWORD` — keystore password
- `MYSPOTI_KEY_ALIAS` — key alias name
- `MYSPOTI_KEY_PASSWORD` — private key password

*(If not configured, the workflow falls back to debug signing automatically.)*

### Building locally

Requires **JDK 17+** (CI uses JDK 21) and **Android SDK 37** (`build-tools;36.0.0`).

```bash
cd base
./gradlew :app:assembleRelease
```

### Key Paths

| Path | Role |
|---|---|
| `release.json` | Version (`2.4.2-alen.2`), `versionCode`, `applicationId` (`alen.music`), `updateRepository` |
| `.github/workflows/build-release.yml` | Automated APK build, signing, and GitHub Release publishing |
| `base/app/build.gradle.kts` | Android build config, package id, version, signing, `UPDATE_REPO` |
| `base/app/src/main/java/com/music/spotui/data/api/UpdateChecker.kt` | GitHub Releases update checker |
| `base/app/src/main/res/values-hu/` | Hungarian UI strings |
| `scripts/test_maintenance.py` | Package and repository identity tests |

## Disclaimer

- This is an unofficial hobby project, provided as is without warranty. Changes in Spotify may break features at any time.
- Not affiliated with, endorsed by, or sponsored by Spotify AB. Spotify is a trademark of Spotify AB.
- Ad-blocking and download-source extensions may violate the [Spotify Terms of Use](https://www.spotify.com/us/legal/end-user-agreement/). Use at your own risk.
- Lyrics and external content belong to their respective rights holders and are only fetched/cached on your device.
- YouTube playback is subject to the YouTube Terms of Service.
- Content will be removed upon rights-holder request via [Issues](https://github.com/alen6265899/Alen-Music/issues).

## Origin and License

Licensed under [**GPL-3.0**](LICENSE), matching upstream [Myspoti](https://github.com/kota-zo/myspoti). Third-party notices (Kuromoji, jsoup, Beat This!, ONNX Runtime, Spotui, BitChord, etc.) are listed in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) and [README_UPSTREAM.md](README_UPSTREAM.md).
