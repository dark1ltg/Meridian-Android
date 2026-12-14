# Meridian

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![Android 8+](https://img.shields.io/badge/Android-8.0%2B-green.svg)](https://github.com/dark1ltg/Meridian-Android/releases/tag/v1.3.6)
[![Latest](https://img.shields.io/badge/release-v1.3.6%20·%20vc176-informational.svg)](https://github.com/dark1ltg/Meridian-Android/releases/tag/v1.3.6)

**Your library is a night sky. Navigate by feel.**

Meridian is a **local, offline** music player for Android. Every track becomes a star on a mood map — **Shadow → Glow**, **Still → Kinetic**. Aim a lens where you want to be; a context queue builds from that neighborhood. No accounts. No streaming. Your files stay on the phone.

<p align="center">
  <img src="docs/screenshots/map.png" alt="Meridian mood map — lens aimed on the night sky" width="420" />
</p>

---

## Screens

| Context matrix | Queue |
|:---:|:---:|
| <img src="docs/screenshots/context.png" alt="NOW DEEP FILL SHELF context matrix" width="280" /> | <img src="docs/screenshots/queue.png" alt="Context queue from the lens" width="280" /> |
| **Why this track** | **Library** |
| <img src="docs/screenshots/why.png" alt="Honest why fit and mood reasons" width="280" /> | <img src="docs/screenshots/library.png" alt="Library settings — folders and Listen" width="280" /> |

---

## Highlights

### Mood map
Your library as a nebula. Axis words sit in mood space — Kinetic up, Still down, Shadow left, Glow right — and move with pan/zoom like the stars. Pan the empty sky, aim the lens by dragging the ring, pinch inside to tighten the neighborhood, pinch outside to dig in up to ~10× toward your fingers. Once you have dug in, pinch the ring to resize the neighborhood; pinch or drag elsewhere to zoom and pan. Zoomed-in titles appear and stagger when stars pack tight; hold a title about a second (the phone ticks when the hold takes), then drag to pin it — or lift after the tick to pin in place. If a title was dropped because stars packed tight, hold the star itself. Dragging a labeled star no longer steals pan or the lens. The ring tracks at display refresh so aiming stays smooth on Titan-class screens.

### Listen & place
Meridian takes a short listen of each song (intro / mid / late 12s windows, shared with [Linux 1.3.6](https://github.com/dark1ltg/Meridian)), then places it honestly on the map. Tags help; waveform decides. Glow is character (harmony, bass, brightness), not a happy/sad guess. Kinetic follows the body of the listen; a lone sting stays texture even on a full 12s taste. If those three tastes already agree, Listen stops; if they disagree and a window looks unrepresentative, it may slide a few seconds or take one short extra slice. When the pulse is steady, stored tempo follows that pulse rather than a half-speed lock. Library setup (Allow music access, Index all audio, Add folder, Scan, Listen) lives under More — the map stays clear. An empty map says “Open More to add music.” After you allow music access, Scan and Listen run for you. Play, skip, and the map keep working while Listen is running. Progress is a compact **Listening N / total** chip, not a banner across the sky.

### Context queue
Point the lens, then play what lives there. **Renew queue** rebuilds from the current listen matrix (not shuffle). **Play Context** syncs a stale queue to where you’re aiming without restarting the song that’s already playing. Modes — Focus, Wander, Charge, Dim — steer how adventurous the next picks feel. Tap a **row (title + artist)** to play; hold for Why. The Queue tab keeps a mini-player above the tabs so skip/pause stay in reach.

### Matrix on the sky
The Context tab shows NOW / DEEP / FILL / SHELF bands over the night sky. The lens still picks the neighborhood; the boxes then split **importance** (how much a track matters to you) from **urgency** (whether it fits this moment). NOW is both; DEEP is important but not now; FILL is this moment, lighter; SHELF is parked. Each band card keeps the 2×2 size and scrolls when that neighborhood is fuller than the box. Empty bands say so in words (“Nothing for this moment yet”, “Nothing parked yet”), not a dash. Tap a row (title + artist) to play; hold for Why.

### Playback that stays with you
~3s dual-deck crossfade between tracks. Play keeps going when you switch apps; it pauses for calls, alarms, and other media. Navigation voice prompts duck the volume instead of stopping. Play and skip during a call wait until the call ends; Pause during a call does not let music come back on the line. Play after another music app still works. Next during a crossfade counts the song you are still hearing. Map and Queue mini-players, Now Playing, lockscreen, and notification Previous / Pause / Next all move the queue. Long titles wrap to two lines on the mini-player. Skip, previous, and finish teach the map without leaving the phone. Play after a cold start loads the last current track.

### Your folders, your grants
Allow Music / MediaStore, or add folders with the system picker (SAF). Folder-only libraries still open after a cold start. Remove a folder and its tracks and grant leave with it. Unreadable files are skipped until a playable one opens. Shared-storage tracks keep artist, album, and duration. Import warns if a tree is larger than 50,000 files.

### Honest “why”
Why this track speaks in plain English: whether it is right for this moment and whether it matters to you, plus a fresh vs familiar listen and the time-of-day mode — not raw valence/energy floats. It only says a track matters to you when love, pin, or importance say so. Love, pins, play/skip history, and the clock band still feed those scores. Close it with the same down-chevron as Now Playing. Pin and love flash Pinned/Moved and Loved/Unloved.

### Private by design
Offline only. No telemetry, no account, no cloud sync. GPL-3.0.

---

## Get the app

**Current release:** [v1.3.6](https://github.com/dark1ltg/Meridian-Android/releases/tag/v1.3.6) · **versionCode 176** · arm64-v8a · Android 8.0+

| | |
|---|---|
| **APK** | [`Meridian-1.3.6-arm64.apk`](https://github.com/dark1ltg/Meridian-Android/releases/download/v1.3.6/Meridian-1.3.6-arm64.apk) (~36.2 MB) |
| **APK SHA-256** | `574250ae3b6b07c09bd9d96c811ec451c5f536743d5cc6037f92cecbb64e9455` ([`.sha256`](https://github.com/dark1ltg/Meridian-Android/releases/download/v1.3.6/Meridian-1.3.6-arm64.apk.sha256)) |
| **Source** | [`Meridian-1.3.6-src.tar.gz`](https://github.com/dark1ltg/Meridian-Android/releases/download/v1.3.6/Meridian-1.3.6-src.tar.gz) (~5.5 MB) |
| **Source SHA-256** | `d57b1f52c8e72d112dcbe6cc6b055257f12d8a50eb4c603506ebc443d7df0326` ([`.sha256`](https://github.com/dark1ltg/Meridian-Android/releases/download/v1.3.6/Meridian-1.3.6-src.tar.gz.sha256)) |

```bash
sha256sum -c Meridian-1.3.6-arm64.apk.sha256
adb install -r Meridian-1.3.6-arm64.apk
```

On the phone: open the APK and allow install from that source if asked. Tested on **Unihertz Titan 2** and **Samsung Galaxy Z Fold 6** (cover and inner displays — the UI follows the active screen with no special quirks); arm64 Android 8.0+ elsewhere.

What’s new in each build: **[CHANGELOG](CHANGELOG.md)** · release notes on the [Releases](https://github.com/dark1ltg/Meridian-Android/releases) page.

Linux AppImages stay on [dark1ltg/Meridian](https://github.com/dark1ltg/Meridian/releases).

---

## Build

Needs **JDK 17+**, Android SDK (platform **34**, build-tools, NDK), and network the first time (Chaquopy + pip wheels).

```bash
cp android/local.properties.example android/local.properties
# edit sdk.dir=

cd android
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Release / arm64 recipe and Listen/FFmpeg notes: **[docs/android.md](docs/android.md)**.

This tree is the Android app (Kotlin / Compose, Media3, Chaquopy) plus the shared `meridian/` Python engine used by desktop.

---

## Documentation

| | |
|---|---|
| [Android port](docs/android.md) | SDK, permissions, Listen pipeline, install |
| [How Meridian listens](docs/audio-analysis-pipeline.md) | Short listen of each track |
| [How stars get placed](docs/placement-pipeline.md) | Tags + listen → mood map |
| [Docs index](docs/README.md) | Requirements and guide list |
| [Changelog](CHANGELOG.md) | Release history |

---

## License

**GNU General Public License v3.0** — see [LICENSE](LICENSE) / [COPYING](COPYING).

Third-party notices: [THIRD_PARTY_NOTICES.txt](THIRD_PARTY_NOTICES.txt).  
Ubuntu Sans / Condensed ship under the Ubuntu Font Licence 1.0 in `resources/fonts/`.  
Source offer for the APK: [SOURCE_OFFER.txt](SOURCE_OFFER.txt).
