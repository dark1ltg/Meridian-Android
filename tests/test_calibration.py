"""Calibration gate for Listen: bands, repeatability, neighbors, BPM honesty."""

from __future__ import annotations

from meridian.calibration import CALIBRATION_SET, run_calibration


def test_calibration_set_covers_listen_families() -> None:
    families = {item.family for item in CALIBRATION_SET}
    for needed in (
        "electronic",
        "metal",
        "classical",
        "ambient",
        "soundtrack",
        "hiphop",
        "acoustic",
        "live",
        "experimental",
    ):
        assert needed in families


def test_listen_calibration_metrics() -> None:
    import aubio  # noqa: F401 — BPM honesty is meaningless if the tempo pass cannot run

    report = run_calibration()
    assert report["n"] == len(CALIBRATION_SET)
    assert report["repeat_ok"] == report["n"]
    # Most synthetic archetypes should land in their human-ish bands.
    assert report["band_ok"] >= report["n"] - 2
    assert report["neighbor_ok"]
    # False BPM on drones/pads is worse than missing a click-track tempo.
    assert report["bpm_false"] <= 2
    assert report["bpm_miss"] == 0
    # A present BPM still fails honesty when it is a half or quarter of the pulse.
    assert report["bpm_off"] == 0
