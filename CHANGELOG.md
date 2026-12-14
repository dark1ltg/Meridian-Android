# Changelog

All notable Meridian releases are listed here.

- **Android APK:** [dark1ltg/Meridian-Android/releases](https://github.com/dark1ltg/Meridian-Android/releases)
- **Linux AppImage:** [dark1ltg/Meridian/releases](https://github.com/dark1ltg/Meridian/releases)

## [1.3.6](https://github.com/dark1ltg/Meridian-Android/releases/tag/v1.3.6) — Android APK + source, 2026-12-13

Published on this repo’s Releases page (**versionCode 176** / versionName 1.3.6). Feature overview: [README](README.md).

- **`Meridian-1.3.6-arm64.apk`** (~36.2 MB; SHA-256 `574250ae3b6b07c09bd9d96c811ec451c5f536743d5cc6037f92cecbb64e9455`) — Android 8.0+ / arm64 (aubio + Media3 FFmpeg JNI + meridian_pcm)
- **`Meridian-1.3.6-src.tar.gz`** (~5.5 MB; SHA-256 `d57b1f52c8e72d112dcbe6cc6b055257f12d8a50eb4c603506ebc443d7df0326`) — full tree at the release commit

Tested on Unihertz Titan 2 (1440×1440, Dimensity 7300) and Samsung Galaxy Z Fold 6 (cover and inner — UI follows the active screen, no fold quirks); arm64 Android 8.0+ elsewhere.

### versionCode 176
- **Listen sting**: a lone spike on a full 12s window is a sting, not the Kinetic body; re-taste uses the same loudness basis as the profile
- **Cancel**: stopping Listen during the extra slide or slice does not keep a partial merged listen
- **Leftovers**: a later successful PCM write replaces shape, section arc, and BPM confidence, including clearing them
- **BPM**: steady onsets replace a half- or quarter-tempo lock with the folded pulse; sections still agree only after that fold
- **Calibration**: a stored click-track BPM must sit near the heard pulse, not merely be present
- **Source**: the archived tree marks the source hash pending until the tarball is published, so it does not embed the previous release digest

### versionCode 175
- **Calibration**: synthetic listen set gates repeatability, neighbor clustering, Glow/Kinetic bands, and false BPM
- **Listen**: keep 12s intro/mid/late; extra slide/slice only when sections disagree and a window looks quiet, stingy, or transitional
- **Glow**: brightness still feeds Glow; harmony, bass, and noise/tension keep bright-but-harsh material from reading as open character
- **Kinetic / shape**: body/median loudness over a lone spike; shape may be `variable` when the arc is messy
- **Leftovers**: persist section disagreement (deltas, gradual/abrupt, Glow/Kinetic/both) and BPM confidence
- **BPM**: section agreement + half/double fold; no waveform BPM when evidence is thin
- **Timbre**: vocal/instrumental guess is stricter; unsure stays blank

### versionCode 174
- **Docs / source**: map screenshot and release notes match mood-space axis labels and More-only library setup; published source tree refreshed to match

### versionCode 173
- **Map**: empty-library copy points to More instead of removed on-map Add/Scan actions

### versionCode 172
- **Map**: Kinetic / Still / Shadow / Glow labels are anchored in mood space and move with pan/zoom like the stars

### versionCode 171
- **Map**: axis words sit on the sky edges that match placement — Kinetic top, Still bottom, Shadow left, Glow right

### versionCode 170
- **Map**: drop Allow / Index / Folder / Listen from the map (setup stays under More)

### versionCode 169
- **Map**: empty library briefly restored Allow / Index / Folder / Listen; axis words moved onto the sky

### versionCode 168
- **Map**: Kinetic/Still and Shadow/Glow axis placement on the sky (superseded empty-library chrome in 169)

### versionCode 167
- **Chrome**: tap a queue or matrix row to play, hold for Why; Why overlay uses the Now Playing close chevron; pin/love flash Pinned/Moved and Loved/Unloved
- **Map**: Kinetic/Still on the left of the sky, Shadow/Glow along the bottom; empty library briefly offered Allow, Add music, and Folder (Scan/Listen under More)

### versionCode 166
- **Map pin**: a title under the finger wins over the lens; pin follows the star, not the title box; packed stars whose titles were dropped still pin if you hold the star; lift after the tick pins in place (pinch still cancels)

### versionCode 165
- **Map pin**: dig in until titles appear, hold a title about a second (the phone ticks when the hold takes), then drag to pin. Dragging a labeled star no longer steals pan or the lens.

### versionCode 164
- **Why this track**: DEEP only says “matters to you” when love, pin, or importance say so (same rule as NOW)
- **Matrix**: NOW stays occupied whenever the neighborhood has tracks, including a single mismatch

### versionCode 163
- **Map dig-in**: pinch outside the lens zooms toward your fingers up to ~10× (was 5×). Once dug in, pinch the ring to resize; pinch or drag elsewhere to zoom and pan. Pan cannot slide the sky off-screen; the nebula wallpaper moves with the map
- **Matrix overlay**: pins stay in NOW; loved tracks can wait in DEEP but never become FILL; a full neighborhood keeps one NOW box so it does not look empty
- **Why this track**: NOW only says it “matters to you” when love, pin, or importance say so

### versionCode 162
- **Matrix urgency**: NOW / DEEP / FILL / SHELF still start from the lens neighborhood, then split importance (how much the track matters) from urgency (whether it fits this moment). Loved-but-not-now tracks leave NOW for DEEP; on-lens filler that matches the mode goes to FILL
- **Why this track**: copy names “this moment” vs “matters to you”; Android snapshots include the urgency score

### versionCode 161
- **Skip during fade**: Next while A→B is overlapping skips B (the incoming song), not a no-op on A; repeating the incoming id does not abort the ~3s fade
- **DualDeck**: `setMediaItem` alone starts the overlap (no follow-up `prepare`/`play`); `addMediaItem` / `replaceMediaItem` stay on DualDeck; session `isPlaying` stays true while either deck is still audible

### versionCode 160
- **Now Playing Next / Previous**: UI skip drives the context queue then DualDeck.play (MediaController `seekToNext` no-ops on the single-item timeline); lockscreen / notification skip unchanged
- **Crossfade**: song changes overlap ~3s whenever the outgoing deck is armed, not only when ExoPlayer reports `isPlaying` — skip and queue taps no longer hard-cut while the current file is buffering

### versionCode 159
- **Chrome**: mini-player Previous / Pause / Next on Map and Queue; two-line titles; compact Listen chip instead of the full-width job strip; Search labeled next to the icon
- **Copy**: Queue “From where you aimed · evening” + outlined **Renew queue**; empty matrix cells say “Nothing parked yet”; Why overlay speaks fit / history / mood in plain English with a play triangle
- **Context matrix**: NOW / DEEP / FILL / SHELF cards keep the 2×2 size and scroll inside when a band has more tracks than fit
- **Release docs**: each APK/source publish stamps versionCode and SHA-256 into README, changelog, and release notes, and points `v1.3.6` at that tree
- **About**: Settings shows versionName and versionCode from the APK (`BuildConfig`)

### versionCode 158
- **Playback holds (2)**: pause during a call no longer abandons yield (Play cannot start over the call); explicit Play after another music app works; denied audio focus never starts the decks; Next during a fade credits the outgoing song; same-track skip after near-end does not restart; pause then Recents-swipe keeps the session; seek/start position survive a call; app-switch no longer hedge-ducks; long notification ducks last until the ping ends (stuck OEM ducks time out after ~30s); FGS start denial retries

### versionCode 157
- **Playback holds**: in-app play/skip during a call no longer starts audio over the call; swiping Meridian away during a hold still resumes after; headphone unplug during a hold keeps the queued track; a track that ended on hold advances on resume; maps navigation ducks instead of pausing; alarms/ringtones duck during the 400ms focus recheck; stuck notification ducks time out; pause mid-fade does not credit the outgoing track

### versionCode 156
- **Background play**: music keeps going when you leave Meridian; pauses only for calls, alarms, and other media (not app-switch focus blips). Next track is stashed across a call instead of dropping the queue. Notification pings duck volume instead of pausing.

### versionCode 155
- **About copy** in Settings matches Listen decode order (native PCM → MediaCodec → FFmpeg) and notes live play during Listen plus Now Playing skip

### versionCode 154
- **Bugfix (10→1)**: cold-start Play loads current; pause near end re-arms advance; skip `from_id` vs finished_current; abort serial; epoch-guard skip/previous/error; Play Context does not restart; consecutive unreadable skip; lens mutex for Renew; SAF tags; 50k import cap + truncation warning

### versionCode 153
- **Bugfix (10→1)**: Listen unlocks transport mid-Analyze; SAF cold-start boot; late-grant import waits for snapshot; love/pin/skip invalidate playable cache; pause/unplug cancels near-end autoplay; finished_current `ended_id` prevents double-advance; abort awaits before new Scan; MediaStore artist/album on URI tracks; Queue refresh on natural rebuild; notification prompt after onboarding

### versionCode 152
- **Now Playing Previous / Next**: UI skip/previous call the Python queue then `player.play` (MediaController `seekToNext` no-oped on the single-item DualDeck timeline); session connect keeps next/prev commands for notifications

### versionCode 151
- GitHub Releases **publish date** refreshes when the APK is rebuilt (workflow recreates the release object instead of only overwriting assets)

### versionCode 150
- **Bugfix (10→2)**: Listen invalidates playable cache; import when audio already granted; engine.play before hardCut settle; dig-in lens hit capped; skip uses 8s rule; play single-flight + finished_current epoch; Renew/Play Context await latest lens; label boxes, hover clear, mid-zoom bloom trim, pinch lock, two-finger pan

### Earlier 1.3.6 builds
- **Dense clusters**: collision-aware labels stagger (or drop) overlapping titles; deep dig-in blooms only the selected track and eases glow so packed stars stay readable
- **Map dig-in**: pinch outside the lens zooms toward your fingers up to ~5×; deep-zoom LOD caps star size / bloom and thins the galaxy wash so dig-in stays smooth (~60 fps target)
- **Lens**: drag that starts on/near the ring aims the lens (nearby stars no longer steal the gesture for pin); pinch min radius lowered to ~0.05 for tighter clusters in dense neighborhoods
- **Now Playing**: media-item transitions sync title/artist/art and queue highlight from the cached shell (no full classify per advance); skip and natural next update the player page with the audio
- **Crossfade**: first play after scan is an immediate commit — post-scan queue “current” no longer arms a phantom crossfade; Previous-during-fade still restores the outgoing track without re-crediting play count
- **UI responsiveness**: cheap path listing + cached playable set; lite lens snapshots; optimistic play; deferred Chaquopy + shorter splash; playback clock StateFlow; throttled nearby HUD; lower galaxy LOD; async cover art; seek on release; busy-gate Play Context
- **Renew Queue** fixes: Play Context syncs a lens-stale queue; Renew keeps the playing track at the front; recent plays soft-skipped; pending lens flushed before Renew; success toast only after engine OK; Renew disabled while empty/busy; pin holds the queue; scan/Listen/mode status notes queue refresh; renew streak persists and ignores tiny lens jitter
- **Renew Queue** (desktop parity): Queue / Context **Renew** rebuilds the context queue from the current listen matrix via `RenewalContext` (not shuffle / not skips); lens moves update the matrix without wiping the live queue
- Listen speed: desktop-shaped native seek→mono @ 11025 (`libmeridian_pcm.so`), one decoder open per track, MediaStore durations for URI tracks, dual Listen workers — same mood windows as desktop
- First-run happy path: Allow → MediaStore/folder import → scan → Listen → map placement → aim lens → matrix/queue → Play (PlaybackService `ensure` no longer wipes the live library)
- MediaStore rows become playable tracks (readable path or `content:` URI); empty Music is not registered before grant; Settings / map **Allow music access** re-prompts after deny
- Settings Add folder uses SAF persistable grants (`DocumentFile` ingest); Remove clears the folder row, its tracks, and the URI grant; notification prompt at most once
- After file access is granted (and after Scan / Add folder / Index all), Meridian automatically runs waveform **Listen** — same chain as desktop scan→analyze
- Root Back backgrounds the task instead of finishing; overview resume skips splash; scan/Listen job strip shows the current filename plus **N of total**
- Mood-map lens aims at pointer rate on Titan 2 class phones (1440×1440 @ 120 Hz): starfield stays put while the ring moves, HUD mood words update locally, and `set_lens` / queue rebuild wait for finger-up or 150 ms idle
- Map HUD fades while aiming; empty library exposes Index / Folder / Scan / Listen on the map; mode chip in the top bar; pin/love flash confirmation; Listen is the primary library verb (Scan/Rescan under Advanced); Context is matrix-only on the night sky (no inset mini-map); job progress shows once per surface; search field is local-draft + debounced
- Lens drag no longer walks every star for hover, reallocates the shade path, or sends Python a classify on each move
- Listen analysis matches desktop **1.3.6**: three-section intro/mid/late windows, loudness-normalized Glow/Kinetic, placement honesty (dialogue drop, pitch Glow, slope, sub-bass, keyword undo), shape/timbre/steer leftovers, and kept-prior conclude so a later PCM miss does not re-queue the library
- Shared engine no longer needs Qt for paths, scan, or the listening session (`meridian.paths`, `meridian.scan_core`, `meridian.android_session`)
- Android 8.0+ (API 26) app under `android/`: Compose mood map / matrix / queue, Chaquopy Python engine, Media3 playback
- Android UI uses bundled Ubuntu Sans / Ubuntu Condensed (same TTFs as the desktop app)
- Listen on Android: `libmeridian_pcm.so` (seek → mono @ 11025) first, then MediaCodec session reuse, then Media3 FFmpeg JNI (`libffmpegJNI.so`); native aubio onsets (`libmeridian_aubio.so`)
- Android listen matrix, SAF folders, scan/Listen progress + cancel, skip/finish mood nudge, honest “why”, map pan/zoom labels, love / volume
- Foreground Media3 session: lockscreen controls, notification, and continued play after leaving the app
- Opening the app from lockscreen media controls requires the device credential (PIN / password / biometric / face); Meridian is not shown over a locked keyguard
- Mini player, queue, and why-this-track use generated art; Now Playing may show embedded cover art; lockscreen/notification metadata strips artwork
- Android playback uses the same always-on ~3s dual-deck crossfade as desktop (skip / pause / seek interrupt the fade; near-end auto-advance)
- Crossfade listen credit matches desktop: deferred play_count, 8s skip/finish on jumps, finish-nudge the outgoing track when a natural fade lands, Prev restores the outgoing song
- Index all device audio via MediaStore; SAF trees walk as real `/storage/…` paths when listable, otherwise index as `content:` URI tracks under a shared-folder row
- Mood map viewport-culls stars, caps labels, and fades glow/chrome with zoom; dragging near a star names it
- Settings Appearance / Privacy / About open real pages; More can index all audio on the phone
- GitHub Release APK is **arm64-v8a**, signed with the public sideload key in `android/keystore/` (cert SHA-256 `4af7989ae094e7a5baa426613cdfa67cff09a6082fa18f4997144647b50c28e9`)
- GitHub Release workflow packages the APK plus a `git archive` source tarball, and runs `android/scripts/build-media3-ffmpeg.sh` (arm64) before `assembleRelease` so the APK includes FFmpeg fallbacks for formats MediaCodec cannot open
- Linux desktop app is unchanged for users (PySide6 still talks to the same scan helpers)

## [1.3.5](https://github.com/dark1ltg/Meridian/releases/tag/v1.3.5) — 2026-09-06 (AppImage refreshed 2026-09-09)

Richer acoustic mood cues from the existing PCM decode budget, smarter local recommendations, more honest initial placement (soft-PCM and conflict handling), desktop integration, and reliability passes for scan, matrix/context queue, crossfade accounting, quit/analyze teardown, mood map, OpenGL/EGL startup, and BPM/signal trust.

### Acoustic profile
- Multi-band frequency energy and spectral flux from the current FFT/PCM path
- RMS dynamics (mean, variation, peak, range, trend, consistency) and onset density/burstiness/consistency
- Nonlinear brightness mapping; confidence reflects spectral/rhythm stability
- Local-window aggregation inside the decode; map remains Shadow↔Glow / Still↔Kinetic
- Longer tracks use two ~14s windows (early + mid) within the same ~28s mono @ 11025 Hz budget; short tracks keep a single window
- Disagree-aware dual-window merge: strong intro/drop mismatch keeps the stabler window instead of a false middle
- Richer 2D blend from band/mid balance, flux, and energy trend; tonal vs noisy weighting (flatness pulls Glow down)
- Energy uses RMS consistency and peak; burstiness textures Kinetic only when onset structure is trustworthy
- Evidence-gated soft-PCM: stable waveform that clearly disagrees with a genre+BPM seed may move farther (Glow freer than Kinetic)
- Container/catalog labels (OST, soundtrack, game, VGM, …) stay neighborhood priors but do not soft-lock PCM like acoustic genres
- Kinetic leans on motion/onset/flux over raw loudness; steady loops dampen loudness-as-energy; lighter ZCR weight
- Dual-window strong disagree keeps the stabler base and injects Kinetic contrast from the active window
- Tag vs path genre conflict reduces metadata authority; freed weight goes to PCM only in proportion to PCM trust (not maxed)
- Structure-aware soft/genre clamps: steady rhythm + genre disagreement trusts PCM more; unstable material hugs the seed
- When tag and detected BPM conflict, energy nudge trusts detected if rhythm is steady, otherwise the tag
- Persists onset consistency, spectral flux, and brightness for Focus ranking and album spread (no re-decode)
- After album smooth, within-album acoustic spread unsticks clones using those cues (pins untouched; default max shift ~0.07)
- Expanded local genre seeds (phonk, hyperpop, drill, vaporwave, amapiano, city pop, and related aliases)
- Pins, metadata, and total decode budget unchanged

### Recommendations (local)
- Skip pressure (recent skips) widens the lens neighborhood, softens NOW stickiness, and steals queue slots into FILL
- Context queue soft-caps artist/album repeats (2) while alternatives exist, then relaxes to fill gaps
- Gap-fill protects the matrix mix: NOW/DEEP/FILL first (diversity on, then off); SHELF only after, with a small cap
- Mode-aware matrix mix: Focus steadier NOW/DEEP; Charge more NOW; Dim more DEEP; Wander balanced
- Finish vs skip history weights importance more strongly; listen nudges on unpinned stars are slightly stronger
- Focus mode lightly prefers tracks with steady persisted onset consistency

### Acoustic reliability
- Spurious aubio BPM on silence / near-zero onsets is rejected (needs real onset evidence)
- Tag BPM `0` / NaN is ignored — no soft-PCM shortcut, false BPM conflict, or confidence “BPM” claim
- Prefer a real tag BPM; otherwise use detected BPM (never treat `0` as present)
- Non-finite PCM (Inf/NaN) fails the signal check; mood values are sanitized before write
- Pinned tracks keep BPM through analyze (same protection as valence/energy)
- Upsert that resets `analyzed=0` clears the in-process analyze denylist so Rescan can retry

### Placement fixes
- Soft genre+BPM: tagged BPM no longer undoes the soft PCM energy envelope
- Quiet near-floor hiss no longer maps as Glow; bass darkness counted once via band glow
- Brightness contributes to Shadow↔Glow only (not Still↔Kinetic)
- Relative spectral flux with log mapping — steady / evolving / noisy stay distinct

### Library scan safety
- Empty or missing folders no longer wipe the library (`delete_missing` only after a successful walk finds audio)
- Multi-root scans: an empty sibling root (unmounted drive, empty mount) no longer prunes that root’s DB tracks just because another root still has audio
- Sparse/wrong mounts: a root is not pruned when this walk finds less than half the tracks the DB already knows under it
- Partial / unreadable trees are not pruned — only fully walked roots are eligible for cleanup
- File symlinks that resolve outside a library root are ignored; symlink directories are not descended into
- Failed scans no longer look like success (UI does not start analyze on failure)

### Queue & playback reliability
- Playback errors (corrupt/unsupported media) auto-skip and advance like missing files instead of stalling
- Outgoing-deck errors during a crossfade no longer skip the incoming track
- Corrupt/unsupported files are denylisted for the session (cleared on rescan) so they do not re-enter the context queue
- Hard-cut play credit is undone if media errors before ~500ms of progress
- Crossfade auto-advance ignores provisional short durations and never arms in the first 10s (VBR false ends)
- Spurious EndOfMedia at the start of a longer incoming track no longer ejects it when the fade settles
- Quit/rescan disconnects worker UI slots, kills in-flight ffmpeg, and keeps timed-out threads alive until they exit (no UAF)
- Context queue gap-fill no longer raids SHELF while NOW/DEEP/FILL still have unused tracks (anti-repeat yields first)
- Worker finished/progress slots are queued to the UI thread; QThread.wait() is never called from the worker itself (fixes abort: “Thread tried to wait on itself”)
- AppImage/startup no longer forces desktop OpenGL by default (broken EGL/DRI hosts); `MERIDIAN_GL=desktop` restores the old preference; `LIBGL_ALWAYS_SOFTWARE=1` / `QT_OPENGL=software` prefer software + non-GL map viewport
- Lens drag and star pin refresh the map **without** rebuilding the context queue mid-listen
- Scan / rescan / analyze refresh the matrix and map without replacing the live context queue
- Map star play syncs `queue_index` (or inserts like a matrix pull) so Next/Prev stay aligned
- Search snaps the lens and refreshes the Eisenhower matrix before pulling the hit
- Plan refresh and replenish both skip missing files; rebuilds keep ephemeral “play once” rows still in order
- Listen-nudge plan refreshes deferred under the play lock are flushed after unlock
- Tiny libraries no longer hard-cut restart the track that just finished (hard-exclude on replenish)
- Short tracks that end during a crossfade still advance when the fade settles
- Empty replenish after nearly-finished no longer leaves playback permanently stuck
- When the playing track is absent from a rebuilt queue, Next lands on the first row (not the second)
- Play credit is deferred until a hard cut or a settled fade; aborting a fade commits the armed incoming play
- Next during a natural end-of-track fade finish-nudges the outgoing track (never skip-credits it), then leaves the incoming under the 8s rule
- Map / matrix / search jumps use the same 8s skip-vs-finish rule as Next (not always “finished”)
- Prev during crossfade restores the outgoing track without double `play_count` or spurious finish on the next song
- Pause / seek / stop mid end-of-track fade still finish-nudges the outgoing track and commits the incoming play
- Failed analyze is denylisted in-process (with DB retries) so a poison file cannot loop the worker

### Mood map interaction
- Lens sits under live stars so tracks inside the lens stay clickable and draggable
- Starfield rebakes only when the bake fingerprint changes (fewer hitches on large libraries)
- Sky press candidates survive mid-press refreshes; core-star pin no longer pans the viewport first
- Zoomed-in clicks materialize the nearest baked star; title double-click plays the track
- Deferred lens snap so double-click empty can reset without first snapping the lens
- In-progress pins stay visible during pinch/zoom; star grid updates while dragging

### Desktop / AppImage
- Freedesktop `.desktop`, hicolor icons (16–512 + SVG), AppStream metainfo
- `Meridian-*.AppImage --install` / `--uninstall` registers a normal menu entry under `~/.local/share`
- AppImage does not ship `libx264` (GPL-2.0-only); host `x264`/`libx264` is used for H.264 via Qt’s FFmpeg plugin
- Sticky startup / status tip when host `libx264` is missing under the FFmpeg media backend
- Safer quit: longer waits for scan/analyze; do not `deleteLater` live threads; do not close SQLite under workers that outlive the wait
- Licence compliance pack: full LGPL-3/GPL texts for Qt, `BUILD_LIBRARIES.txt` inventory, expanded `SOURCE_OFFER` for bundled GPL libs
- **Baseline support:** release AppImage targets **Ubuntu 24.04 LTS** (x86_64); requires **glibc 2.38+** (24.04 provides 2.39)
- Portable build helpers: `packaging/build-appimage-ubuntu2404.sh`, `Dockerfile.ubuntu2404`, `audit-appimage-glibc.py`

## [1.3.4](https://github.com/dark1ltg/Meridian/releases/tag/v1.3.4) — 2026-09-06

Bugfix — queue reliability and mood-map correctness.

### Queue & analyze
- Missing / deleted tracks no longer freeze the queue (depth-capped skip; replenish ignores gone files)
- Failed analyze marks poison files done so the worker cannot loop forever
- Analyze abort / restart races guarded with generation + closing flags
- Skip during crossfade credits the outgoing track, not the incoming one

### Mood map
- Pin drag survives mid-drag map refreshes (zoomed and sky hold)
- Lens ring matches mood-space selection (ellipse + mode radius scale)
- Trackpad lens scroll uses `pixelDelta` when `angleDelta` is 0
- Live hit targets sized to the drawn star
- Sticky pan after sky pin/pan cleaned up
- Double-click empty returns to the full sky; play only on a tight star core
- Backdrop chrome no longer leaks if redrawn

## [1.3.3](https://github.com/dark1ltg/Meridian/releases/tag/v1.3.3) — 2026-09-06

Bugfix — library safety, map interaction, scan/analyze reliability.

- Empty / missing folders no longer wipe the library on scan
- Sky pan vs pin: empty-space pans stay pans; drag-to-pin only from a tight press on the star
- Safer quit during analyze
- Pin confidence / notes survive rescan upserts
- Analyze restarts if new unanalyzed tracks appear mid-run
- Listen nudge credits finish after natural crossfade
- Remain time, `added_at`, search disambiguation, and worker `deleteLater` fixes

## [1.3.2](https://github.com/dark1ltg/Meridian/releases/tag/v1.3.2) — 2026-09-06

- Pytest suite and smoke scripts
- AppImage excludes pytest / numpy tests from the bundle

## [1.3.1](https://github.com/dark1ltg/Meridian/releases/tag/v1.3.1) — 2026-09-06

- Sky-mode star drag-to-pin fix

## [1.3.0](https://github.com/dark1ltg/Meridian/releases/tag/v1.3.0) — 2026-09-06

- Confidence polish and library/genre percentile rescale (pins stay put)
