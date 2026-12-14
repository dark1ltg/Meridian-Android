"""Listen calibration helpers: repeatable archetypes, neighbor checks, metrics.

Synthetic clips stand in until a labeled human listen set exists. They are not
a claim that every real album will land in these bands — they gate regressions
on coordinate consistency, section agreement, repeatability, BPM honesty,
and whether similar-sounding material stays nearer than unrelated material.
"""

from __future__ import annotations

from dataclasses import dataclass

import numpy as np

from meridian.acoustic import SAMPLERATE, build_profile


@dataclass(frozen=True, slots=True)
class Archetype:
    name: str
    family: str
    # Human-ish Shadow↔Glow / Still↔Kinetic bands for this synthetic clip.
    glow_lo: float
    glow_hi: float
    kinetic_lo: float
    kinetic_hi: float
    expect_bpm: bool
    # Folded pulse the onset gaps actually play. None when no BPM should be stored.
    pulse_bpm: float | None = None


def _tone(hz: float, seconds: float, amp: float = 0.35) -> np.ndarray:
    t = np.arange(int(SAMPLERATE * seconds), dtype=np.float32) / SAMPLERATE
    return (amp * np.sin(2 * np.pi * hz * t)).astype(np.float32)


def _clicks(seconds: float, *, period_s: float, amp: float = 0.55) -> np.ndarray:
    n = int(SAMPLERATE * seconds)
    pcm = np.zeros(n, dtype=np.float32)
    step = max(8, int(SAMPLERATE * period_s))
    for i in range(0, n, step):
        pcm[i : i + 48] = amp
    return pcm


def _noise(seconds: float, amp: float, seed: int) -> np.ndarray:
    rng = np.random.default_rng(seed)
    return (rng.standard_normal(int(SAMPLERATE * seconds)) * amp).astype(np.float32)


def archetype_pcm(name: str) -> np.ndarray:
    """Deterministic 4s clip for one calibration archetype."""
    seconds = 4.0
    if name == "ambient_drone":
        return _tone(90.0, seconds, 0.22)
    if name == "dark_orchestral":
        t = np.arange(int(SAMPLERATE * seconds), dtype=np.float32) / SAMPLERATE
        low = 0.28 * np.sin(2 * np.pi * 110 * t)
        fifth = 0.12 * np.sin(2 * np.pi * 165 * t)
        return (low + fifth).astype(np.float32)
    if name == "bright_melody":
        return _tone(1760.0, seconds, 0.32)
    if name == "bright_noise_industrial":
        return (_noise(seconds, 0.22, 7) + _tone(2400.0, seconds, 0.08)).astype(np.float32)
    if name == "kinetic_pulse":
        return (_clicks(seconds, period_s=0.25) + _tone(220.0, seconds, 0.08)).astype(np.float32)
    if name == "still_pad":
        t = np.arange(int(SAMPLERATE * seconds), dtype=np.float32) / SAMPLERATE
        env = 0.18 + 0.04 * np.sin(2 * np.pi * 0.25 * t)
        return (env * np.sin(2 * np.pi * 196 * t)).astype(np.float32)
    if name == "hiphop_click":
        return (_clicks(seconds, period_s=0.50, amp=0.7) + _tone(70.0, seconds, 0.18)).astype(
            np.float32
        )
    if name == "acoustic_pluck":
        pcm = np.zeros(int(SAMPLERATE * seconds), dtype=np.float32)
        t = np.arange(pcm.size, dtype=np.float32) / SAMPLERATE
        for i, hz in enumerate((220.0, 277.0, 330.0, 392.0)):
            start = int(i * SAMPLERATE * 0.9)
            sl = slice(start, min(pcm.size, start + int(SAMPLERATE * 0.7)))
            local_t = t[sl] - t[start]
            env = np.exp(-local_t * 4.5)
            pcm[sl] += (0.4 * env * np.sin(2 * np.pi * hz * local_t)).astype(np.float32)
        return pcm
    if name == "live_room":
        return (_tone(330.0, seconds, 0.2) + _noise(seconds, 0.03, 3)).astype(np.float32)
    if name == "experimental_irregular":
        pcm = _noise(seconds, 0.05, 11)
        rng = np.random.default_rng(11)
        for _ in range(7):
            i = int(rng.integers(0, max(1, pcm.size - 80)))
            pcm[i : i + 40] = 0.8
        return pcm.astype(np.float32)
    if name == "soundtrack_swell":
        t = np.arange(int(SAMPLERATE * seconds), dtype=np.float32) / SAMPLERATE
        env = np.linspace(0.05, 0.45, t.size)
        return (env * np.sin(2 * np.pi * 262 * t)).astype(np.float32)
    if name == "metal_buzz":
        t = np.arange(int(SAMPLERATE * seconds), dtype=np.float32) / SAMPLERATE
        buzz = np.sign(np.sin(2 * np.pi * 82 * t)) * 0.22
        # 0.25 s clicks at this level are audible to aubio; the older 0.20 s
        # / 0.35 amp clicks produced one onset and no BPM, so a miss gate
        # could not tell a detector failure from an unhearable fixture.
        return (buzz + _clicks(seconds, period_s=0.25, amp=0.70)).astype(np.float32)
    raise KeyError(name)


CALIBRATION_SET: tuple[Archetype, ...] = (
    Archetype("ambient_drone", "ambient", 0.05, 0.48, 0.05, 0.42, False),
    Archetype("dark_orchestral", "classical", 0.08, 0.52, 0.05, 0.45, False),
    Archetype("bright_melody", "electronic", 0.52, 0.97, 0.05, 0.55, False),
    Archetype("bright_noise_industrial", "metal", 0.08, 0.62, 0.20, 0.85, False),
    Archetype("kinetic_pulse", "electronic", 0.20, 0.80, 0.35, 0.97, True, 120.0),
    Archetype("still_pad", "acoustic", 0.20, 0.70, 0.05, 0.42, False),
    Archetype("hiphop_click", "hiphop", 0.10, 0.60, 0.30, 0.97, True, 120.0),
    Archetype("acoustic_pluck", "acoustic", 0.25, 0.85, 0.15, 0.70, False),
    Archetype("live_room", "live", 0.25, 0.80, 0.05, 0.55, False),
    Archetype("experimental_irregular", "experimental", 0.10, 0.70, 0.15, 0.80, False),
    Archetype("soundtrack_swell", "soundtrack", 0.20, 0.80, 0.10, 0.70, False),
    Archetype("metal_buzz", "metal", 0.05, 0.55, 0.30, 0.97, True, 120.0),
)


def _hypot_mood(a, b) -> float:
    return float(np.hypot(float(a.valence) - float(b.valence), float(a.energy) - float(b.energy)))


def run_calibration() -> dict[str, object]:
    """Score the synthetic set: bands, repeatability, neighbors, BPM honesty."""
    profiles = {}
    band_ok = 0
    bpm_false = 0
    bpm_miss = 0
    bpm_off = 0
    for item in CALIBRATION_SET:
        pcm = archetype_pcm(item.name)
        first = build_profile(pcm)
        second = build_profile(pcm)
        profiles[item.name] = first
        in_band = (
            item.glow_lo <= float(first.valence) <= item.glow_hi
            and item.kinetic_lo <= float(first.energy) <= item.kinetic_hi
        )
        if in_band:
            band_ok += 1
        if first.bpm is not None and not item.expect_bpm:
            bpm_false += 1
        if first.bpm is None and item.expect_bpm:
            bpm_miss += 1
        if item.pulse_bpm is not None and first.bpm is not None:
            if abs(float(first.bpm) - float(item.pulse_bpm)) > 10.0:
                bpm_off += 1
        # Repeatability is checked in the loop below against ``second``.
        profiles[item.name + ":repeat"] = second

    repeat_ok = 0
    for item in CALIBRATION_SET:
        a = profiles[item.name]
        b = profiles[item.name + ":repeat"]
        if _hypot_mood(a, b) < 1e-9 and a.bpm == b.bpm:
            repeat_ok += 1

    # Similar still/dark clips should sit nearer each other than a kinetic pulse.
    still_gap = _hypot_mood(profiles["ambient_drone"], profiles["dark_orchestral"])
    distant_gap = _hypot_mood(profiles["ambient_drone"], profiles["kinetic_pulse"])
    neighbor_ok = still_gap + 0.04 < distant_gap

    n = len(CALIBRATION_SET)
    return {
        "n": n,
        "band_ok": band_ok,
        "repeat_ok": repeat_ok,
        "bpm_false": bpm_false,
        "bpm_miss": bpm_miss,
        "bpm_off": bpm_off,
        "still_gap": still_gap,
        "distant_gap": distant_gap,
        "neighbor_ok": neighbor_ok,
        "profiles": {k: v for k, v in profiles.items() if not k.endswith(":repeat")},
    }
