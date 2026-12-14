"""Adaptive sampling, disagreement leftovers, BPM agreement, conservative timbre."""

from __future__ import annotations

import json

import numpy as np

from meridian.acoustic import SAMPLERATE, AcousticProfile, build_profile, infer_timbre_source
from meridian.features import (
    _align_detected_to_tag,
    _sections_agree,
    _window_unrepresentative,
    agree_section_bpm,
    section_disagreement,
    shape_note_from_roles,
)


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
    # A lone spike may lift Kinetic a little, not turn a still body into a drop.
    assert ps.energy < 0.62
    assert ps.energy < pb.energy + 0.28
