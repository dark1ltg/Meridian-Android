# How Meridian listens (audio analysis)

This guide explains, in plain language, how Meridian takes a **short listen** of each track on your disk.  
It does not need the internet. It does not stream music.

For how that listen turns into a star on the map, see [How stars get placed](placement-pipeline.md).

## The big idea

Meridian does **not** listen to the whole song every time.

On long enough tracks it takes **three 12-second tastes** — **intro**, **mid**, and **late** (about **36 seconds** total).  
Those tastes are blended with a **mid-heavy** mix (roughly 20% intro / 50% mid / 30% late), not a blind average.  
If the intro head is near-silent (game cues, long pads), windows **shift onto the first audible stretch** so Meridian isn’t tasting only hush.  
If the three tastes **already agree**, Listen stops there. If they disagree **and** a window looks quiet, like a sting, or like an internal transition, Meridian may slide that window a few seconds or take one short extra slice — not a 60–90 second full-song listen. A sting check uses the same loudness basis as the profile, so a lone spike on a full 12s window still counts as a sting. Stopping Listen during that extra seek does not save a partial merged listen.

Shorter tracks get **one or two** windows only — Meridian will not triple-sample the same few seconds of audio.

From that listen it guesses:

- **Shadow ↔ Glow** — darker / softer vs brighter / more open  
- **Still ↔ Kinetic** — calm vs moving / punchy  

That’s the “feel” it will use on the mood map.

## Step by step

### 1. Import (scan)

Meridian walks your music folders and reads the **labels** on the files (title, artist, genre, and so on). On Android a compact chip shows **Listening N / total** (or Scanning / Rescanning) while that walk runs; tap × to cancel.

- It does **not** do the deep listen yet.  
- It may park a rough guess on the map from the genre/folder name.  
- It marks the track as “still needs a real listen.”

### 2. A guess from the sticker (tags)

Before listening, it looks at:

- Genre tags  
- Folder names (sometimes more honest than the tag)  
- Year, loudness tags if present  
- Mood-ish words in titles  

That gives a starting “neighborhood” — like “this is probably metal-energy” or “probably chill.”

### 3. The short listen (`ffmpeg`)

Desktop asks the host `ffmpeg` for those section windows. Meridian does **not** ship `ffmpeg` inside the AppImage — it must be on the host `PATH`.

On Android, the same window plan is decoded on-device: **`libmeridian_pcm.so`** (seek → mono float32 @ 11025 Hz) first, then **MediaCodec**, then **Media3 FFmpeg** JNI (`libffmpegJNI.so` in the release APK). Play and skip stay available while Listen runs. The Python merge/honesty math is shared.

- Seeks stay inside the known duration (unknown length → about **28 seconds** from the start, not a tiny stub).  
- On long tracks, intro / mid / late are compared. A silent or cold-open intro does **not** veto a clear mid+late body. When mid and late **agree closely** *and* the intro is clearly offset (not a mild build-up), Meridian soft-biases that body so a flashy intro can’t yank the pin — normal intros keep more say. When sections disagree, it keeps the **steadier** song-like taste and may inject contrast from a more active window — not a fake middle.  
- If only the intro decoded and mid+late failed, analyze still **places** the track as weak/low-trust (`intro only`) so the map shows the full collection — after trying the same longer (~28s) salvage listen used on short/medium dual plans. Late-only / ends-only are also weak-placed (`end only` / `ends only`).  
- If there is no usable audio **and** no genre/path/keyword evidence, analyze **defers** (`pcm pending`) for a later retry. Tags alone conclude as `seed only` (low-trust).  
- If a later pass can’t hear audio but Meridian **already kept a good pin** (`pcm pending · kept prior`), that row is **concluded as analyzed** so the whole library isn’t re-queued every launch. **Rescan** still clears analyzed on purpose when you ask for a fresh listen.  
- If host `ffmpeg` is missing on **desktop**, Meridian still plays music, but analyze leaves stars on genre/folder seeds instead of inventing a waveform placement. Startup shows a warning dialog and a sticky status tip (same idea as the missing-libx264 tip). The Android release APK ships its own PCM/FFmpeg path, so this missing-CLI case does not apply there.  
- Stopping analyze aborts in-flight decodes (`request_decode_abort` on Android; desktop also kills host `ffmpeg` processes), including a decode that happens during the adaptive slide or extra slice. A cancelled re-taste does not write a successful merged profile.
- Desktop may run **two** analyze workers on flash storage (HDD stays at one). Android Listen always uses **two** workers.

If **aubio** is installed, it also hears tempo / beat-ish clues. Without aubio, Meridian still works; it just has less rhythm info.

### 4. What it measures in that snippet

On each already-decoded buffer (adaptive extra seeks happen only when sections disagree and a window looks unrepresentative):

- Bright vs dark tone (loudness-normalized so hot masters don’t fake Kinetic)  
- Bass-heavy vs treble-heavy (including a light sub-bass Shadow vote)  
- Steady tone vs noisy / hissy (and optional tonal / noisy timbre hint)  
- How much the sound changes over time  
- How even or punchy the loudness is  
- How regular or jumpy the hits are  
- Spoken non-musical frames dropped when real music remains  

Then it squashes all of that into the two map directions: **Glow** and **Kinetic**.  
Multi-window listens may also store a simple **shape** note (steady / build / drop / bookend / variable), a **steer weight**, section-disagreement leftovers (intro→mid, mid→late, gradual vs abrupt, Glow vs Kinetic), and BPM confidence. Those leftovers are stored for later use — not new map axes. The queue currently steers with shape, timbre, and steer weight.

Simple rules of thumb Meridian tries to follow:

- Quiet hiss should **not** look bright and happy.  
- Brightness belongs on Glow, not “fake energy,” and Glow is **character**, not “happy.” Harmonic tone and bass/sub-bass weight Glow more than raw brightness when the window is noisy or tense. Clear harmonic tone may set Glow from pitch height; muffled listens stay nearer the sticker.  
- Weird / jumpy timing is a **texture**, not automatic “this is energetic.” Muddy pulse skips the BPM→Kinetic step. When onsets are steady, stored tempo follows the median onset gap, folded into 40–220 BPM, if the tempo tracker locked to half or quarter speed. Section BPMs must then agree (half/double folded) or Meridian stores no waveform BPM.  
- One explosive hop on a 4s or 12s window is a sting: Kinetic follows the body, and the window can be re-tasted if the three sections disagree.
- Uneven, punchy loudness feels more Kinetic than flat, even loudness. One explosive hop is texture, not the song’s Kinetic pin.  
- Blend leans toward windows that are both tonal and onset-solid (a flashy sting can’t become the whole song).  
- Vocal / instrumental is a **conservative hint**. Unsure stays blank.

### 5. Save the result

It stores the map position, a confidence note (“how sure are we” — multi-window listens say so), shape/timbre/steer leftovers when known, section-disagreement JSON and BPM confidence when the listen produced them, and a few other clues (brightness, flux, steady rhythm) for later tidy-ups — **without** listening again. A later successful waveform listen replaces shape, section arc, and BPM confidence even when the new listen has none of those.

**Rescan / mtime refresh:** when Meridian clears the “analyzed” flag so a track will be listened to again, it still **keeps the existing PCM mood coords** if leftover brightness/flux clues remain — so Rescan does not flash stars back to genre seeds until a new successful decode lands. Section blend weights are deterministic (no random jitter on merge).

### 6. Tidy the whole library (after many tracks)

When a batch of listens finishes, Meridian does light housekeeping with **no more audio decode**:

- Nudge unpinned songs a little toward their album/artist neighbors  
- Gently unstick songs that landed on top of each other  
- Stretch positions so your collection uses the map more evenly  

If you **pinned** a star, that pin stays. Analyze will not drag it.

## What this is *not*

- Not “pro studio analysis of the full album.”  
- Not surround / 3D spatial audio. “Spatial” here means **where it sits on the mood map**.  
- Not a promise that every song will feel perfectly placed — short listens can still miss weird structures, but three sections catch more than a single mid-track grab.

## Where the code lives (if you care)

| File | Job |
|---|---|
| `meridian/scanner.py` | Desktop import / analyze workers |
| `meridian/scan_core.py` | Shared scan + `analyze_pending` (Android uses this) |
| `meridian/android_session.py` | Android session, jobs, queue |
| `meridian/features.py` | Tags, section decode, adaptive re-taste, glue |
| `meridian/acoustic.py` | Measuring one snippet buffer |
| `meridian/calibration.py` | Synthetic listen set + repeatability / neighbor / BPM presence and pulse-honesty checks |
| `meridian/library.py` | Saving moods and tidy-ups |
