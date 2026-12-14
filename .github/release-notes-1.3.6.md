Meridian Android **1.3.6** — APK + source on this repo’s [Releases](https://github.com/dark1ltg/Meridian-Android/releases/tag/v1.3.6) page (refreshed **2026-12-13**, **versionCode 176**).

## Downloads

| Asset | |
|---|---|
| **APK** | [`Meridian-1.3.6-arm64.apk`](https://github.com/dark1ltg/Meridian-Android/releases/download/v1.3.6/Meridian-1.3.6-arm64.apk) — ~36.2 MB, arm64-v8a, Android 8.0+ |
| **APK SHA-256** | `76934521585ddaa9a118f287f789a7577ba32b59fd294e9a2906097fb2122c87` ([`.sha256`](https://github.com/dark1ltg/Meridian-Android/releases/download/v1.3.6/Meridian-1.3.6-arm64.apk.sha256)) |
| **Source** | [`Meridian-1.3.6-src.tar.gz`](https://github.com/dark1ltg/Meridian-Android/releases/download/v1.3.6/Meridian-1.3.6-src.tar.gz) — ~5.5 MB, full tree at this release commit |
| **Source SHA-256** | `0f59509c8d37090484006905d030a11abd2d7e4217400fc74d25507c2f851aea` ([`.sha256`](https://github.com/dark1ltg/Meridian-Android/releases/download/v1.3.6/Meridian-1.3.6-src.tar.gz.sha256)) |

```bash
sha256sum -c Meridian-1.3.6-arm64.apk.sha256
adb install -r Meridian-1.3.6-arm64.apk
```

## What’s new in versionCode 176

- A lone sting on a full 12s Listen window no longer owns Kinetic
- Cancel during the extra slide or slice does not save a partial merged listen
- A later successful listen replaces shape, section arc, and BPM confidence
- Steady onsets store the folded pulse when tempo locked to half or quarter speed
- Calibration fails a click-track BPM that is off the heard pulse
- The source tarball does not embed the previous release’s source hash

## What’s new in versionCode 175

- Listen keeps the three 12s intro / mid / late tastes; extra slide or short slice only when sections disagree and a window looks unrepresentative
- Glow is musical character (harmony, bass, brightness), not a happy/sad guess
- Kinetic follows the body of the listen; a lone spike is texture
- Section disagreement leftovers, agreed BPM (half/double folded), conservative vocal/instrumental hint
- Synthetic calibration set gates Listen repeatability, neighbor clustering, and false BPM

## What’s new in versionCode 174

- Docs and source release refreshed so the map screenshot, axis wording, and More-only library setup match the current APK

## What’s new in versionCode 173

- Empty-library map copy points to More (no leftover Add Music / Scan wording)

## What’s new in versionCode 172

- Axis words (Kinetic / Still / Shadow / Glow) are fixed in mood space and pan/zoom with the map

## What’s new in versionCode 171

- Axis words on the sky edges: Kinetic top, Still bottom, Shadow left, Glow right

## What’s new in versionCode 170

- Map no longer shows Allow / Index / Folder / Listen (setup stays under More)

## What’s new in versionCode 169

- Empty map briefly restored Allow / Index / Folder / Listen
- Axis words moved onto the sky

## What’s new in versionCode 168

- Sky axis label placement (empty-library chrome restored in 169)

## What’s new in versionCode 167

- Tap a queue or matrix row to play; hold for Why
- Why this track uses the same close chevron as Now Playing
- Pin/love flash Pinned/Moved and Loved/Unloved
- Empty map briefly offered Allow, Add music, and Folder; Scan and Listen stay under More
- Kinetic/Still sit on the left of the sky; Shadow/Glow along the bottom

## What’s new in versionCode 166

- Title under the finger wins over the lens; pin follows the star, not the title box
- Packed stars whose titles were dropped still pin if you hold the star; lift after the tick pins in place

## What’s new in versionCode 165

- Dig in until titles appear, hold a title about a second (phone ticks when you can drag), then pin — dragging a labeled star no longer steals pan or the lens

## What’s new in versionCode 164

- Why this track only says a DEEP pick “matters to you” when love, pin, or importance say so (same rule as NOW)
- NOW stays occupied whenever the neighborhood has tracks, including a single mismatch

## What’s new in versionCode 163

- Mood map dig-in goes to ~10×; once dug in, pinch the ring to resize, pinch or drag elsewhere to zoom and pan
- Pins stay in NOW; loved tracks never become FILL; a full neighborhood keeps one NOW box
- Why this track only says a NOW pick “matters to you” when it actually does

## What’s new in versionCode 162

- NOW / DEEP / FILL / SHELF use importance vs whether the track fits this moment (not only distance from the lens)
- Loved tracks that are wrong for Charge/Dim, or that just played, sit in DEEP; on-lens filler that matches the mode sits in FILL
- Why this track talks about “this moment” vs “matters to you”

## What’s new in versionCode 161

- Next during a crossfade skips the incoming song instead of doing nothing
- Repeating the current track does not cut the ~3s overlap; Pause stays shown while either deck is still playing

## What’s new in versionCode 160

- Now Playing Next (and the mini-player Next) plays the next track in the context queue
- Song changes use the ~3s dual-deck crossfade even if the outgoing file is still buffering

## What’s new in versionCode 159

- Mini-player on Map and Queue has Previous / Pause / Next; long titles wrap to two lines
- Listen progress is a compact chip instead of a full-width banner; Search is labeled next to the icon
- Queue says “From where you aimed · evening” with an outlined **Renew queue** control
- Empty matrix cells say “Nothing parked yet”; Why this track is plain English (no raw valence/confidence floats)
- NOW / DEEP / FILL / SHELF cards keep the 2×2 size and scroll inside when a band has more tracks than fit

## What’s new in versionCode 158

- Pause during a call no longer lets Play put music **on the call**; Play after another music app works again
- Next uses the song you are still hearing during a crossfade (position and skip credit)
- Pause then swipe Meridian from Recents keeps the player so you can resume
- Seek/start position survive a call; long notification ducks stay quiet; app-switch no longer dips volume

## Product (stable across 1.3.6)

Mood map with Kinetic/Still/Shadow/Glow labels in mood space (move with pan/zoom) · dig-in zoom up to ~10× · hold a zoomed-in title ~1s (tick) then drag or lift to pin · tap a row to play, hold for Why · on-device Listen (intro/mid/late, adaptive when sections disagree; a lone sting stays texture; steady onsets keep the folded pulse; play stays live) · library setup under More · Renew / Play Context · NOW/DEEP/FILL/SHELF matrix · ~3s crossfade · play continues in other apps · Now Playing / lockscreen skip · SAF + MediaStore import (artist/album, 50k cap) · Focus/Wander/Charge/Dim · honest “why”

Full feature overview: [README](https://github.com/dark1ltg/Meridian-Android#highlights) · history: [CHANGELOG](https://github.com/dark1ltg/Meridian-Android/blob/main/CHANGELOG.md)

## Notes

- Minimum **Android 8.0 (API 26)**; **versionCode 176** / versionName 1.3.6
- arm64-v8a only (tested on Titan 2 and Galaxy Z Fold 6 cover + inner; other modern arm64 phones)
- Fold 6: cover and inner displays — app follows the active screen space; no fold-specific quirks
- Signed with the public sideload key in `android/keystore/` (cert SHA-256 `4af7989ae094e7a5baa426613cdfa67cff09a6082fa18f4997144647b50c28e9`)
- Listen prefers **native PCM** (`libmeridian_pcm.so`), then **MediaCodec**, then **Media3 FFmpeg** when the platform codec cannot open the file
- GPL-3.0-only; source tarball matches the tagged tree (see also `SOURCE_OFFER.txt`)

Linux AppImage stays on [dark1ltg/Meridian releases](https://github.com/dark1ltg/Meridian/releases).
