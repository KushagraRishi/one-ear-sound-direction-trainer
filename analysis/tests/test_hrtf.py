import json, os, struct
import numpy as np
import pytest
import hrtf
import build_average_ear as bae

HERE = os.path.dirname(__file__)
FREQ = np.fft.rfftfreq(hrtf.NFFT, 1 / 44100)
BAND = (FREQ >= 300) & (FREQ <= 16000)


@pytest.fixture(scope='module')
def built():
    return bae.build()


def smooth_random_db(rng):
    x = np.cumsum(rng.normal(0, 0.4, FREQ.size))
    x = np.convolve(x, np.ones(31) / 31, mode='same')
    return x - x.max()


@pytest.mark.parametrize('seed', range(12))
def test_minimum_phase_keeps_magnitude(seed):
    rng = np.random.default_rng(seed)
    target = smooth_random_db(rng)
    h = hrtf.minimum_phase(target, 1024)
    got = 20 * np.log10(np.abs(np.fft.rfft(h, hrtf.NFFT)) + 1e-12)
    assert np.max(np.abs(got[BAND] - target[BAND])) < 1.0


@pytest.mark.parametrize('seed', range(6))
def test_minimum_phase_energy_is_front_loaded(seed):
    h = hrtf.minimum_phase(smooth_random_db(np.random.default_rng(100 + seed)), 1024)
    e = np.cumsum(h ** 2) / np.sum(h ** 2)
    assert e[63] > 0.9


def test_minimum_phase_of_flat_is_impulse():
    h = hrtf.minimum_phase(np.zeros(FREQ.size), 256)
    assert abs(h[0] - 1) < 1e-9 and np.max(np.abs(h[1:])) < 1e-9


def test_magnitude_floor():
    ir = np.zeros(200); ir[0] = 1; ir[5] = -1  # has spectral nulls
    db = hrtf.magnitude_db(ir)
    assert db.min() >= db.max() + hrtf.FLOOR_DB - 1e-9


def test_horizontal_ring(built):
    pos = built[0]
    az, idx = hrtf.horizontal_indices(pos)
    assert len(idx) == 58 and len(set(az.tolist())) == 58
    assert np.all(np.abs(pos[idx, 1]) <= 6)


def test_build_shapes_and_people(built):
    pos, fs, mean_db, filt, n = built
    assert n == 45 and fs == 44100
    assert pos.shape == (1250, 3) and filt.shape == (1250, 2, 256)
    assert np.abs(np.fft.rfft(filt, hrtf.NFFT, axis=-1)).max() == pytest.approx(1.0)


def test_filters_match_mean_magnitude(built):
    pos, fs, mean_db, filt, n = built
    rng = np.random.default_rng(7)
    for d in rng.choice(len(pos), 40, replace=False):
        for e in (0, 1):
            got = 20 * np.log10(np.abs(np.fft.rfft(filt[d, e], hrtf.NFFT)) + 1e-12)
            diff = got[BAND] - mean_db[d, e][BAND]
            # one constant offset (the normalisation), shape kept within 2 dB
            assert np.max(np.abs(diff - np.median(diff))) < 2.0


def band_level(filt_row, lo, hi):
    H = np.abs(np.fft.rfft(filt_row, hrtf.NFFT)) ** 2
    m = (FREQ >= lo) & (FREQ < hi)
    return 10 * np.log10(H[m].mean())


def nearest(pos, az, el=0.0):
    d = np.abs(((pos[:, 0] - az + 180) % 360) - 180) + np.abs(pos[:, 1] - el)
    return int(np.argmin(d))


def test_head_shadow_right_ear(built):
    pos, _, _, filt, _ = built
    near, far = nearest(pos, 270), nearest(pos, 90)  # right side vs left side
    assert band_level(filt[near, 1], 4000, 8000) - band_level(filt[far, 1], 4000, 8000) > 10


def test_head_shadow_left_ear(built):
    pos, _, _, filt, _ = built
    near, far = nearest(pos, 90), nearest(pos, 270)
    assert band_level(filt[near, 0], 4000, 8000) - band_level(filt[far, 0], 4000, 8000) > 10


@pytest.mark.parametrize('az', [0, 30, 60, 90, 120, 150, 180])
def test_average_head_is_nearly_symmetric(built, az):
    pos, _, mean_db, _, _ = built
    a, b = nearest(pos, az), nearest(pos, -az % 360)
    diff = mean_db[a, 0][BAND] - mean_db[b, 1][BAND]
    assert np.mean(np.abs(diff)) < 3.0


def test_web_asset_matches_build(built):
    pos, fs, _, filt, n = built
    data = json.load(open(os.path.join(HERE, '..', '..', 'web', 'public', 'average-ear-horizontal.json')))
    assert data['sampleRate'] == fs and data['taps'] == 256 and len(data['directions']) == 58
    assert 'Regents of the University of California' in data['copyright']
    az, idx = hrtf.horizontal_indices(pos)
    for k, i in enumerate(idx):
        d = data['directions'][k]
        assert d['azimuth'] == pytest.approx(pos[i, 0])
        assert np.allclose(d['left'], filt[i, 0], atol=1e-6)
        assert np.allclose(d['right'], filt[i, 1], atol=1e-6)


def test_binary_asset_matches_build(built):
    pos, fs, _, filt, _ = built
    raw = open(os.path.join(HERE, '..', '..', 'assets', 'average-ear-full.bin'), 'rb').read()
    assert raw[:5] == b'AVEAR'
    ver, ndir, taps, sr = struct.unpack('<IIIf', raw[5:21])
    nlen = struct.unpack('<I', raw[21:25])[0]
    assert (ver, ndir, taps, sr) == (1, 1250, 256, 44100.0)
    assert b'Regents' in raw[25:25 + nlen]
    off = 25 + nlen
    rec = 8 + 2 * 4 * taps
    assert len(raw) == off + ndir * rec
    for d in (0, 625, 1249):
        az, el = struct.unpack('<ff', raw[off + d * rec: off + d * rec + 8])
        assert az == pytest.approx(pos[d, 0], abs=1e-4)
        left = np.frombuffer(raw[off + d * rec + 8: off + d * rec + 8 + 4 * taps], '<f4')
        assert np.allclose(left, filt[d, 0], atol=1e-6)
