"""Adaptive sampling, disagreement leftovers, BPM agreement, conservative timbre."""

from __future__ import annotations

import json

import numpy as np

from pathlib import Path
from unittest.mock import patch

from meridian.acoustic import SAMPLERATE, AcousticProfile, build_profile, infer_timbre_source
from meridian.features import (
    _align_detected_to_tag,
    _decode_pcm_with_fallback,
    _sections_agree,
    _window_unrepresentative,
    agree_section_bpm,
    clear_decode_abort,
    request_decode_abort,
    section_disagreement,
    shape_note_from_roles,
)
from meridian.library import Library


def _prof(**kwargs) -> AcousticProfile:
    base = dict(
        valence=0.5,
        energy=0.5,
        bpm=None,
        unstable=False,
        brightness=0.5,
        flux=0.3,
        onset_consistency=0.8,
        variation=0.1,
        window_count=3,
        pcm_samples=1000,
    )
    base.update(kwargs)
    return AcousticProfile(**base)


def test_agreeing_sections_skip_adaptive_flag() -> None:
    roles = {
        "intro": _prof(valence=0.50, energy=0.48),
        "mid": _prof(valence=0.52, energy=0.50),
        "late": _prof(valence=0.51, energy=0.49),
    }
    assert _sections_agree(roles)


def test_disagreeing_sections_and_quiet_window() -> None:
    roles = {
        "intro": _prof(valence=0.20, energy=0.20),
        "mid": _prof(valence=0.70, energy=0.80),
        "late": _prof(valence=0.68, energy=0.75),
    }
    assert not _sections_agree(roles)
    quiet = np.zeros(SAMPLERATE * 2, dtype=np.float32)
    assert _window_unrepresentative(quiet, _prof(onset_rate=0.1))


def test_section_disagreement_axes_and_change() -> None:
    roles = {
        "intro": _prof(valence=0.30, energy=0.30),
        "mid": _prof(valence=0.32, energy=0.62),
        "late": _prof(valence=0.70, energy=0.64),
    }
    info = section_disagreement(roles)
    assert info is not None
    assert info["axes"] in ("glow", "kinetic", "both")
    assert info["change"] in ("gradual", "abrupt")
    assert float(info["max_dev"]) > 0.1
    dumped = json.dumps(info)
    assert "intro_mid" in dumped


def test_shape_variable_when_no_clean_arc() -> None:
    roles = {
        "intro": _prof(valence=0.20, energy=0.70),
        "mid": _prof(valence=0.80, energy=0.25),
        "late": _prof(valence=0.25, energy=0.72),
    }
    note = shape_note_from_roles(roles)
    assert note in ("variable", "bookend", "drop", "build")


def test_bpm_agreement_and_half_double() -> None:
    agree = agree_section_bpm(
        [
            _prof(bpm=120.0, onset_consistency=0.8),
            _prof(bpm=122.0, onset_consistency=0.82),
            _prof(bpm=118.0, onset_consistency=0.79),
        ]
    )
    assert agree[0] is not None
    disagree = agree_section_bpm(
        [
            _prof(bpm=90.0, onset_consistency=0.8),
            _prof(bpm=160.0, onset_consistency=0.8),
        ]
    )
    assert disagree[0] is None
    half = agree_section_bpm(
        [
            _prof(bpm=90.0, onset_consistency=0.8),
            _prof(bpm=180.0, onset_consistency=0.8),
        ]
    )
    assert half[0] == 90.0
    folded = agree_section_bpm(
        [
            _prof(bpm=80.0, onset_consistency=0.8),
            _prof(bpm=160.0, onset_consistency=0.82),
        ]
    )
    assert folded[0] == 80.0
    thin = agree_section_bpm(
        [
            _prof(bpm=None, onset_consistency=0.8),
            _prof(bpm=90.0, onset_consistency=0.7),
            _prof(bpm=None, onset_consistency=0.8),
        ]
    )
    assert thin[0] is None
    single = agree_section_bpm([_prof(bpm=90.0, onset_consistency=0.7)])
    assert single[0] == 90.0
    assert _align_detected_to_tag(90.0, 180.0) == 90.0
    assert _align_detected_to_tag(None, 118.0) == 118.0


def test_vocal_guess_is_conservative() -> None:
    unsure = infer_timbre_source(
        {"bass": 0.22, "low_mid": 0.22, "mid": 0.28, "high_mid": 0.16, "high": 0.12},
        flatness=0.40,
        zcr=0.12,
        tonal=0.56,
    )
    assert unsure is None
    noise = infer_timbre_source(
        {"bass": 0.2, "low_mid": 0.2, "mid": 0.2, "high_mid": 0.2, "high": 0.2},
        flatness=0.50,
        zcr=0.4,
        tonal=0.30,
    )
    assert noise is None


def test_single_sting_does_not_own_kinetic() -> None:
    sr = SAMPLERATE
    n = sr * 4
    t = np.arange(n, dtype=np.float32) / sr
    body = (0.12 * np.sin(2 * np.pi * 180 * t)).astype(np.float32)
    sting = body.copy()
    sting[n // 2 : n // 2 + sr // 20] = 0.95
    pb = build_profile(body)
    ps = build_profile(sting)
    from meridian.acoustic import energy_stats, lone_spike, normalize_analysis_loudness

    sting_n, _raw = normalize_analysis_loudness(sting)
    est = energy_stats(sting_n)
    # The 0.2 s hop dilutes a 50 ms hit; the short-hop spike gate must still fire.
    assert float(est.get("peak_gap", 0.0)) < 0.22
    assert lone_spike(est)
    # A lone spike may lift Kinetic a little, not turn a still body into a drop.
    assert ps.energy < 0.62
    assert ps.energy < pb.energy + 0.12

    # Listen windows are 12 s. The same spike must still trip the gate there.
    n12 = sr * 12
    t12 = np.arange(n12, dtype=np.float32) / sr
    body12 = (0.12 * np.sin(2 * np.pi * 180 * t12)).astype(np.float32)
    sting12 = body12.copy()
    sting12[n12 // 2 : n12 // 2 + sr // 20] = 0.95
    sting12_n, _raw12 = normalize_analysis_loudness(sting12)
    est12 = energy_stats(sting12_n)
    assert lone_spike(est12)
    assert _window_unrepresentative(sting12, build_profile(sting12))
    pb12 = build_profile(body12)
    ps12 = build_profile(sting12)
    assert ps12.energy < pb12.energy + 0.12


def test_adaptive_cancel_does_not_return_a_merged_listen() -> None:
    clear_decode_abort()
    calls: list[tuple[float, float]] = []

    def decode(path, start_s=0.0, duration_s=12.0):
        if __import__("meridian.features", fromlist=["decode_abort_requested"]).decode_abort_requested():
            calls.append((round(float(start_s), 2), float(duration_s)))
            return None
        calls.append((round(float(start_s), 2), float(duration_s)))
        dur = max(512, int(SAMPLERATE * float(duration_s)))
        t = np.arange(dur, dtype=np.float32) / SAMPLERATE
        if abs(float(start_s) - 3.0) < 0.01:
            request_decode_abort()
        if float(start_s) < 12.0:
            pcm = np.zeros(dur, dtype=np.float32)
            pcm[::180] = 0.008
            return pcm
        return (0.25 * np.sin(2 * np.pi * 330 * t)).astype(np.float32)

    with patch("meridian.features._decode_pcm", side_effect=decode), patch(
        "meridian.features._audible_span_offset", return_value=(0.0, "ok")
    ):
        pcm, partial, profile, edge = _decode_pcm_with_fallback("song.mp3", duration_ms=180000)
    assert any(abs(start - 3.0) < 0.01 for start, _dur in calls)
    assert pcm is None
    assert profile is None
    assert partial is False
    assert edge is None
    clear_decode_abort()


def test_later_pcm_listen_clears_section_arc(tmp_path: Path) -> None:
    lib = Library(tmp_path / "lib.sqlite")
    track_id = lib.upsert_track(
        {
            "path": str(tmp_path / "a.mp3"),
            "title": "a",
            "artist": "b",
            "album": "",
            "duration_ms": 180000,
        }
    )
    lib.set_analyzed_mood(
        track_id,
        0.4,
        0.5,
        90.0,
        confidence=0.7,
        low_trust=False,
        confidence_note="pcm",
        shape_note="build",
        section_arc='{"old":1}',
        bpm_confidence=0.8,
    )
    lib.set_analyzed_mood(
        track_id,
        0.41,
        0.51,
        None,
        confidence=0.6,
        low_trust=False,
        confidence_note="pcm2",
        shape_note=None,
        section_arc=None,
        bpm_confidence=None,
    )
    row = lib.conn.execute(
        "SELECT shape_note, section_arc, bpm_confidence FROM tracks WHERE id = ?",
        (track_id,),
    ).fetchone()
    assert row["shape_note"] is None
    assert row["section_arc"] is None
    assert row["bpm_confidence"] is None
    lib.close()
