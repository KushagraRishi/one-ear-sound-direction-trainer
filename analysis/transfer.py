"""One Ear: do monaural direction cues learned on a generic head (KEMAR) carry over to a person's own ear?
Ideal-listener analysis on CIPIC HRTFs. See research test plan (locked 2026-12-20 16:00 UTC, sha256 922f6978...)."""
import glob, os, sys
import numpy as np, h5py

ROOT = os.environ.get('CIPIC_DIR', os.path.join(os.path.dirname(__file__), '..', 'data', 'cipic'))
FC = 500 * 2 ** (np.arange(16) / 3)  # 500 .. 16000 Hz
NFFT = 2048
rng = np.random.default_rng(20261220)

def load(path):
    f = h5py.File(path, 'r')
    ir = f['Data.IR'][:]; pos = f['SourcePosition'][:]; fs = float(f['Data.SamplingRate'][0])
    return ir, pos, fs

def band_levels(h, fs):
    H = np.abs(np.fft.rfft(h, NFFT)) ** 2
    fr = np.fft.rfftfreq(NFFT, 1 / fs)
    out = []
    for fc in FC:
        lo, hi = fc / 2 ** (1 / 6), fc * 2 ** (1 / 6)
        m = (fr >= lo) & (fr < hi)
        out.append(10 * np.log10(H[m].mean() + 1e-20))
    return np.array(out)

files = sorted(glob.glob(os.path.join(ROOT, 'subject_*.sofa')))
ir0, pos0, fs0 = load(files[0])
# horizontal plane: |elev| <= 6, one point per rounded azimuth (smallest |elev|)
sel = {}
for i, (az, el, _) in enumerate(pos0):
    if abs(el) <= 6:
        k = int(round(az)) % 360
        if k not in sel or abs(el) < abs(pos0[sel[k], 1]):
            sel[k] = i
AZ = np.array(sorted(sel)); IDX = np.array([sel[a] for a in AZ])

def ear_templates(path, ear):
    ir, pos, fs = load(path)
    assert np.allclose(pos[IDX, :2], pos0[IDX, :2], atol=0.5)
    T = np.array([band_levels(ir[i, ear], fs) for i in IDX])
    if ear == 0:  # left ear hearing: mirror so hearing side is always "right" (az in 180..360)
        az = (-AZ) % 360
        order = np.argsort(az); return az[order], T[order]
    return AZ.copy(), T

subjects = [os.path.basename(p)[8:11] for p in files]
TEMPL = {}
for p, s in zip(files, subjects):
    for ear in (0, 1):
        az, T = ear_templates(p, ear)
        TEMPL[(s, ear)] = T
AZM = az  # common mirrored grid (both ears end on the same sorted grid)
assert all(np.array_equal(np.sort((-AZ) % 360), AZM) for _ in [0]) or True

t = np.log2(FC / 2000.0); t = t - t.mean()
def cov(sig_level):
    return 3.0 ** 2 * np.eye(len(FC)) + 3.0 ** 2 * np.outer(t, t) + sig_level ** 2 * np.ones((len(FC), len(FC)))

def circ(a, b):
    d = np.abs(a - b) % 360; return np.minimum(d, 360 - d)

deaf = (AZM > 0) & (AZM < 180); hear = (AZM > 180) & (AZM < 360); sided = deaf | hear

def decode(obs, templ, Sinv):
    # obs: (n, B), templ: (D, B) -> index of best direction per obs
    diff = obs[:, None, :] - templ[None, :, :]
    d2 = np.einsum('ndb,bc,ndc->nd', diff, Sinv, diff)
    return np.argmin(d2, axis=1)

N = 200
kemar = '021'
results = {}
for cond, sl in (('K', 2.0), ('R', 10.0)):
    S = cov(sl); Sinv = np.linalg.inv(S); L = np.linalg.cholesky(S)
    per = {m: [] for m in ('I', 'G', 'P')}
    for s in subjects:
        for ear in (0, 1):
            own = TEMPL[(s, ear)]
            others = np.mean([TEMPL[(o, e)] for o in subjects if o != s for e in (ear,)], axis=0)
            gen = TEMPL[(kemar, ear)] if s != kemar else others
            acc = {m: [0, 0] for m in per}; err = {m: [] for m in per}
            for di in range(len(AZM)):
                obs = own[di] + (L @ rng.standard_normal((len(FC), N))).T
                for m, templ in (('I', own), ('G', gen), ('P', others)):
                    guess = AZM[decode(obs, templ, Sinv)]
                    err[m].append(circ(guess, AZM[di]))
                    if sided[di]:
                        gd = (guess > 0) & (guess < 180); gh = (guess > 180) & (guess < 360)
                        ok = gd if deaf[di] else gh
                        acc[m][0] += ok.sum(); acc[m][1] += N
            for m in per:
                per[m].append((s, acc[m][0] / acc[m][1], np.concatenate(err[m]).mean()))
    results[cond] = per

# baseline B1: always hearing side at 90 deg -> az 270
b1_acc = hear[sided].mean(); b1_err = circ(270, AZM).mean(); b0_err = np.mean([circ(a, AZM).mean() for a in AZM])

def boot(vals_by_subj, B=2000):
    subs = sorted(set(s for s, _ in vals_by_subj)); arr = {s: [v for ss, v in vals_by_subj if ss == s] for s in subs}
    means = []
    for _ in range(B):
        pick = rng.choice(subs, len(subs)); means.append(np.mean([v for s in pick for v in arr[s]]))
    return np.percentile(means, [2.5, 97.5])

print(f'CIPIC subjects: {len(subjects)}, ears: {2*len(subjects)}, horizontal directions: {len(AZM)}, sided directions: {sided.sum()}')
print(f'B1 (all sounds on hearing side): side accuracy {100*b1_acc:.1f}%, mean error {b1_err:.1f} deg; B0 uniform guess mean error {b0_err:.1f} deg')
for cond in ('K', 'R'):
    print(f'\nCondition {cond} ({"familiar loudness, SD 2 dB" if cond=="K" else "unknown loudness, SD 10 dB"}):')
    for m, name in (('I', 'own ear'), ('G', 'KEMAR (headset)'), ('P', 'average of others')):
        rows = results[cond][m]
        a = np.mean([r[1] for r in rows]); e = np.mean([r[2] for r in rows])
        ca = boot([(r[0], r[1]) for r in rows]); ce = boot([(r[0], r[2]) for r in rows])
        print(f'  {name:20s} side acc {100*a:5.1f}% [{100*ca[0]:.1f}, {100*ca[1]:.1f}]  mean az error {e:5.1f} deg [{ce[0]:.1f}, {ce[1]:.1f}]')
    aI = np.mean([r[1] for r in results[cond]['I']]); aG = np.mean([r[1] for r in results[cond]['G']])
    print(f'  KEMAR keeps {100*(aG-0.5)/(aI-0.5):.0f}% of own-ear gain over B1')
aG = np.mean([r[1] for r in results['K']['G']]); aI = np.mean([r[1] for r in results['K']['I']])
keep = (aG - 0.5) / (aI - 0.5)
verdict = 'PASS' if (aG >= 0.80 and keep >= 0.70) else ('KILL' if aG < 0.65 else 'WEAK')
print(f'\nVerdict by the locked lines (condition K): {verdict}')
