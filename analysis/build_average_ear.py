"""Builds the average-ear filter set used by the pilot page and the headset app.

For every CIPIC direction and ear: mean of the 45 people's magnitude (dB), then a minimum-phase filter.
Level differences between directions are kept on purpose: with one ear, that level is the main cue.
Writes web/public/average-ear-horizontal.json (ear-level ring) and assets/average-ear-full.bin (all 1250 directions).
"""
from __future__ import annotations

import hashlib
import json
import os
import struct
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(__file__))
import hrtf  # noqa: E402

TAPS = 256
CIPIC_NOTICE = 'Copyright (c) 2001 The Regents of the University of California. All Rights Reserved'
HERE = os.path.dirname(__file__)


def build(root: str = hrtf.DATA):
    files = hrtf.subject_files(root)
    acc = None
    pos0 = fs0 = None
    for p in files:
        ir, pos, fs = hrtf.load(p)
        if pos0 is None:
            pos0, fs0 = pos, fs
        if not np.allclose(pos[:, :2], pos0[:, :2], atol=0.5) or fs != fs0:
            raise ValueError(f'{p}: grid or sample rate differs')
        db = hrtf.magnitude_db(ir)
        acc = db if acc is None else acc + db
    mean_db = acc / len(files)  # (directions, 2, bins)
    filt = np.array([[hrtf.minimum_phase(mean_db[d, e], TAPS) for e in (0, 1)] for d in range(len(pos0))])
    peak = np.abs(np.fft.rfft(filt, hrtf.NFFT, axis=-1)).max()
    filt /= peak  # loudest band of the loudest direction at 0 dB
    return pos0, fs0, mean_db, filt, len(files)


def main():
    pos, fs, mean_db, filt, n = build()
    out_web = os.path.join(HERE, '..', 'web', 'public')
    out_bin = os.path.join(HERE, '..', 'assets')
    os.makedirs(out_web, exist_ok=True)
    os.makedirs(out_bin, exist_ok=True)
    az, idx = hrtf.horizontal_indices(pos)
    ring = {
        'source': f'CIPIC HRTF database, mean magnitude of {n} people, minimum phase',
        'copyright': CIPIC_NOTICE,
        'convention': 'azimuth 0 ahead, 90 left; ear 0 left, ear 1 right',
        'sampleRate': fs,
        'taps': filt.shape[-1],
        'directions': [{'azimuth': float(pos[i, 0]), 'elevation': float(pos[i, 1]),
                        'left': [round(float(x), 7) for x in filt[i, 0]],
                        'right': [round(float(x), 7) for x in filt[i, 1]]} for i in idx],
    }
    with open(os.path.join(out_web, 'average-ear-horizontal.json'), 'w') as f:
        json.dump(ring, f, separators=(',', ':'))
    path = os.path.join(out_bin, 'average-ear-full.bin')
    with open(path, 'wb') as f:
        # header: magic, version, directions, taps, sample rate, notice length and text; then per direction: az, el, left taps, right taps (float32 LE)
        f.write(b'AVEAR' + struct.pack('<IIIf', 1, len(pos), filt.shape[-1], fs))
        note = CIPIC_NOTICE.encode()
        f.write(struct.pack('<I', len(note)) + note)
        for d in range(len(pos)):
            f.write(struct.pack('<ff', pos[d, 0], pos[d, 1]))
            f.write(filt[d, 0].astype('<f4').tobytes())
            f.write(filt[d, 1].astype('<f4').tobytes())
    digest = hashlib.sha256(open(path, 'rb').read()).hexdigest()
    print(f'people {n}, directions {len(pos)}, ring {len(idx)}, taps {filt.shape[-1]}, fs {fs:.0f}, bin sha256 {digest[:16]}')


if __name__ == '__main__':
    main()
