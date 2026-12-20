"""Shared helpers for the CIPIC measured ears (SOFA files).

Directions use the SOFA convention: azimuth 0 is straight ahead, 90 is the listener's left,
elevation 0 is ear level. Ear index 0 is the left ear, 1 is the right ear.
"""
from __future__ import annotations

import glob
import os

import h5py
import numpy as np

DATA = os.environ.get('CIPIC_DIR', os.path.join(os.path.dirname(__file__), '..', 'data', 'cipic'))
NFFT = 2048
FLOOR_DB = -80.0


def subject_files(root: str = DATA) -> list[str]:
    files = sorted(glob.glob(os.path.join(root, 'subject_*.sofa')))
    if not files:
        raise FileNotFoundError(f'No CIPIC SOFA files in {root}; run scripts/fetch_cipic.sh')
    return files


def load(path: str):
    with h5py.File(path, 'r') as f:
        return f['Data.IR'][:].astype(np.float64), f['SourcePosition'][:].astype(np.float64), float(f['Data.SamplingRate'][0])


def magnitude_db(ir: np.ndarray, nfft: int = NFFT) -> np.ndarray:
    """Magnitude in dB on the rfft grid, floored so log never sees zero."""
    mag = np.abs(np.fft.rfft(ir, nfft, axis=-1))
    db = 20 * np.log10(np.maximum(mag, 1e-12))
    return np.maximum(db, db.max(axis=-1, keepdims=True) + FLOOR_DB)


def minimum_phase(mag_db: np.ndarray, taps: int, nfft: int = NFFT) -> np.ndarray:
    """Minimum-phase impulse response with the given rfft magnitude (dB), via the folded real cepstrum."""
    full = np.concatenate([mag_db, mag_db[-2:0:-1]])  # even-symmetric full spectrum
    assert full.shape[-1] == nfft
    cep = np.fft.ifft(full * np.log(10) / 20).real
    w = np.zeros(nfft)
    w[0] = 1
    w[1:nfft // 2] = 2
    w[nfft // 2] = 1
    h = np.fft.ifft(np.exp(np.fft.fft(cep * w))).real[:taps]
    fade = max(8, taps // 16)
    h[-fade:] *= 0.5 * (1 + np.cos(np.linspace(0, np.pi, fade)))
    return h


def horizontal_indices(pos: np.ndarray, max_elev: float = 6.0):
    """One grid point per rounded azimuth within max_elev of ear level (the closest one to 0 elevation)."""
    sel: dict[int, int] = {}
    for i, (az, el, _r) in enumerate(pos):
        if abs(el) <= max_elev:
            k = int(round(az)) % 360
            if k not in sel or abs(el) < abs(pos[sel[k], 1]):
                sel[k] = i
    az = np.array(sorted(sel))
    return az, np.array([sel[a] for a in az])
