"""Scores the pilot exactly as docs/pilot-plan.md (locked 2026-12-20) says.

Usage: python3 analysis/pilot.py results/*.csv
Each CSV is what the pilot page saves (one file per person per day; files may be combined).
"""
from __future__ import annotations

import csv
import glob
import sys
from collections import defaultdict
from dataclasses import dataclass

import numpy as np

PASS_EFFECT = 10.0     # points
KILL_OWN_GAIN = 5.0    # points
LEAK_ERROR = 25.0      # degrees: pre-test error below this on both sides flags a leaking channel
SEED = 20261220


@dataclass
class Person:
    participant: int
    days: set
    pre: dict    # condition -> (side accuracy %, mean error)
    post: dict
    flagged: bool

    @property
    def complete(self) -> bool:
        return self.days == {1, 2, 3} and set(self.pre) == set(self.post) == {'PRACTICE_SIDE', 'REPEAT_SIDE'}

    def gain(self, cond: str) -> float:
        return self.post[cond][0] - self.pre[cond][0]

    def error_gain(self, cond: str) -> float:
        return self.pre[cond][1] - self.post[cond][1]  # positive = errors fell

    @property
    def effect(self) -> float:
        return self.gain('PRACTICE_SIDE') - self.gain('REPEAT_SIDE')

    @property
    def error_effect(self) -> float:
        return self.error_gain('PRACTICE_SIDE') - self.error_gain('REPEAT_SIDE')


def read_rows(paths):
    rows, seen = [], set()
    for p in paths:
        with open(p, newline='') as f:
            for r in csv.DictReader(f):
                key = (r['participant'], r['day'], r['block'], r['condition'], r['trial'])
                if key in seen:
                    continue  # the same file sent twice
                seen.add(key)
                rows.append(r)
    return rows


def summarise(rows):
    sided = [int(r['side_correct']) for r in rows if r['side_correct'] != '']
    acc = 100.0 * sum(sided) / len(sided) if sided else float('nan')
    err = float(np.mean([float(r['error_deg']) for r in rows])) if rows else float('nan')
    return acc, err


def people(rows):
    by = defaultdict(list)
    for r in rows:
        by[int(r['participant'])].append(r)
    out = []
    for pid, rs in sorted(by.items()):
        pre, post = {}, {}
        for cond in ('PRACTICE_SIDE', 'REPEAT_SIDE'):
            a = [r for r in rs if r['block'] == 'PRE_TEST' and r['condition'] == cond]
            b = [r for r in rs if r['block'] == 'POST_TEST' and r['condition'] == cond]
            if a:
                pre[cond] = summarise(a)
            if b:
                post[cond] = summarise(b)
        flagged = len(pre) == 2 and all(pre[c][1] < LEAK_ERROR for c in pre)
        out.append(Person(pid, {int(r['day']) for r in rs}, pre, post, flagged))
    return out


def bootstrap(values, n=5000):
    v = np.asarray(values, float)
    if len(v) == 0:
        return float('nan'), float('nan')
    rng = np.random.default_rng(SEED)
    means = rng.choice(v, (n, len(v))).mean(axis=1)
    return float(np.percentile(means, 2.5)), float(np.percentile(means, 97.5))


def verdict(group):
    if not group:
        return 'NO DATA'
    effects = [p.effect for p in group]
    own = float(np.mean([p.gain('PRACTICE_SIDE') for p in group]))
    mean = float(np.mean(effects))
    if mean <= 0 or own < KILL_OWN_GAIN:
        return 'KILL'
    if mean >= PASS_EFFECT and sum(e > 0 for e in effects) > len(effects) / 2:
        return 'PASS'
    return 'WEAK'


def report(paths) -> str:
    ps = people(read_rows(paths))
    lines = ['Other Side pilot (plan: docs/pilot-plan.md, locked 2026-12-20)', '']
    lines.append('person  days   pre side% (practice/repeat)  post side% (practice/repeat)  effect pts  error effect deg  notes')
    for p in ps:
        note = []
        if not p.complete:
            note.append('incomplete, left out')
        if p.flagged:
            note.append('flagged: pre-test error under 25 deg on both sides')
        if p.complete:
            lines.append(f"P{p.participant:<5d} {','.join(map(str, sorted(p.days))):6s} "
                         f"{p.pre['PRACTICE_SIDE'][0]:5.1f} / {p.pre['REPEAT_SIDE'][0]:5.1f}              "
                         f"{p.post['PRACTICE_SIDE'][0]:5.1f} / {p.post['REPEAT_SIDE'][0]:5.1f}               "
                         f"{p.effect:+6.1f}      {p.error_effect:+6.1f}            {'; '.join(note)}")
        else:
            lines.append(f"P{p.participant:<5d} {','.join(map(str, sorted(p.days))):6s} {'; '.join(note)}")
    complete = [p for p in ps if p.complete]
    for label, group in (('All complete people', complete), ('Without flagged people', [p for p in complete if not p.flagged])):
        lines.append('')
        if not group:
            lines.append(f'{label}: none')
            continue
        eff = [p.effect for p in group]
        lo, hi = bootstrap(eff)
        own = np.mean([p.gain('PRACTICE_SIDE') for p in group])
        rep = np.mean([p.gain('REPEAT_SIDE') for p in group])
        err = [p.error_effect for p in group]
        elo, ehi = bootstrap(err)
        lines.append(f'{label} (n = {len(group)}):')
        lines.append(f'  practice-side gain {own:+.1f} pts, repeat-side gain {rep:+.1f} pts')
        lines.append(f'  effect {np.mean(eff):+.1f} pts [{lo:+.1f}, {hi:+.1f}], positive for {sum(e > 0 for e in eff)} of {len(eff)}')
        lines.append(f'  angle error effect {np.mean(err):+.1f} deg [{elo:+.1f}, {ehi:+.1f}] (positive = practice cut errors more)')
        lines.append(f'  verdict by the locked lines: {verdict(group)}')
    lines.append('')
    lines.append('Early signal only: with this few people, only a large effect means much.')
    return '\n'.join(lines)


if __name__ == '__main__':
    files = [f for a in sys.argv[1:] for f in glob.glob(a)]
    if not files:
        sys.exit('give the pilot CSV files')
    print(report(files))
