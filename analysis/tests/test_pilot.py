"""Checks the pilot scoring on made-up people with known answers."""
import csv
import os

import numpy as np
import pytest

import pilot

HEADER = ['participant', 'day', 'block', 'condition', 'muted_ear', 'trial', 'sound', 'gain_db', 'target_az',
          'rendered_az', 'rendered_el', 'answer_az', 'error_deg', 'side_correct', 'response_ms']
TARGETS = [15 + 30 * i for i in range(12)]


def block_rows(pid, day, block, cond, n_correct, err, muted='LEFT'):
    """36 test trials with exactly n_correct right sides and a fixed angle error."""
    rows = []
    for i in range(36):
        t = TARGETS[i % 12]
        ok = i < n_correct
        rows.append([pid, day, block, cond, muted, i, 'BELL', 0, t, t, 0, 0, err, 1 if ok else 0, 900])
    return rows


def train_rows(pid, day, cond):
    return [[pid, day, 'PRACTICE' if cond == 'PRACTICE_SIDE' else 'REPEAT', cond, 'LEFT', i, 'BELL', 0, 0, 0, 0, 0, 30, '', 800]
            for i in range(48)]


def person(pid, pre_p, pre_r, post_p, post_r, err=60.0, days=(1, 2, 3)):
    rows = []
    if 1 in days:
        rows += block_rows(pid, 1, 'PRE_TEST', 'PRACTICE_SIDE', pre_p, err)
        rows += block_rows(pid, 1, 'PRE_TEST', 'REPEAT_SIDE', pre_r, err)
    for d in days:
        rows += train_rows(pid, d, 'PRACTICE_SIDE') + train_rows(pid, d, 'REPEAT_SIDE')
    if 3 in days:
        rows += block_rows(pid, 3, 'POST_TEST', 'PRACTICE_SIDE', post_p, err - 10)
        rows += block_rows(pid, 3, 'POST_TEST', 'REPEAT_SIDE', post_r, err)
    return rows


def write(tmp_path, name, rows):
    p = tmp_path / name
    with open(p, 'w', newline='') as f:
        w = csv.writer(f)
        w.writerow(HEADER)
        w.writerows(rows)
    return str(p)


def test_pass(tmp_path):
    rows = person(1, 18, 18, 30, 20) + person(2, 18, 18, 28, 19) + person(3, 20, 20, 26, 21)
    out = pilot.report([write(tmp_path, 'a.csv', rows)])
    assert 'verdict by the locked lines: PASS' in out


def test_kill_when_no_difference(tmp_path):
    rows = person(1, 18, 18, 24, 24) + person(2, 18, 18, 22, 23)
    assert 'verdict by the locked lines: KILL' in pilot.report([write(tmp_path, 'a.csv', rows)])


def test_kill_when_practice_side_barely_moves(tmp_path):
    # effect positive (repeat side got worse) but the practice side itself gained under 5 points
    rows = person(1, 18, 20, 19, 12) + person(2, 18, 20, 19, 12)
    assert 'verdict by the locked lines: KILL' in pilot.report([write(tmp_path, 'a.csv', rows)])


def test_weak(tmp_path):
    rows = person(1, 18, 18, 22, 20) + person(2, 18, 18, 23, 20)
    assert 'verdict by the locked lines: WEAK' in pilot.report([write(tmp_path, 'a.csv', rows)])


def test_majority_rule(tmp_path):
    # big mean effect from one person, negative for two: not a pass
    rows = person(1, 10, 18, 34, 18) + person(2, 18, 18, 17, 19) + person(3, 18, 18, 17, 19)
    out = pilot.report([write(tmp_path, 'a.csv', rows)])
    assert 'PASS' not in out


def test_incomplete_people_are_left_out(tmp_path):
    rows = person(1, 18, 18, 30, 20) + person(2, 18, 18, 30, 20) + person(9, 18, 18, 0, 0, days=(1, 2))
    out = pilot.report([write(tmp_path, 'a.csv', rows)])
    assert 'P9' in out and 'incomplete, left out' in out
    assert '(n = 2)' in out


def test_leak_flag(tmp_path):
    rows = person(1, 18, 18, 30, 20, err=10.0) + person(2, 18, 18, 30, 20)
    out = pilot.report([write(tmp_path, 'a.csv', rows)])
    assert 'flagged' in out and 'Without flagged people (n = 1)' in out


def test_duplicate_files_counted_once(tmp_path):
    rows = person(1, 18, 18, 30, 20) + person(2, 18, 18, 28, 19)
    a = write(tmp_path, 'a.csv', rows)
    b = write(tmp_path, 'b.csv', rows)
    assert pilot.report([a]) == pilot.report([a, b])


def test_numbers(tmp_path):
    rows = person(1, 18, 18, 27, 21)
    ps = pilot.people(pilot.read_rows([write(tmp_path, 'a.csv', rows)]))
    p = ps[0]
    assert p.complete and not p.flagged
    assert p.gain('PRACTICE_SIDE') == pytest.approx(25.0)
    assert p.gain('REPEAT_SIDE') == pytest.approx(100 * 3 / 36)
    assert p.effect == pytest.approx(25.0 - 100 * 3 / 36)
    assert p.error_effect == pytest.approx(10.0)


def test_midline_rows_do_not_count_for_side(tmp_path):
    acc, err = pilot.summarise([{'side_correct': '', 'error_deg': '10'}, {'side_correct': '1', 'error_deg': '30'}])
    assert acc == 100.0 and err == 20.0


def test_bootstrap_range_contains_mean():
    lo, hi = pilot.bootstrap([5.0, 10.0, 15.0, 20.0])
    assert lo <= 12.5 <= hi
    assert np.isnan(pilot.bootstrap([])[0])


def test_lines_match_the_locked_plan():
    plan = open(os.path.join(os.path.dirname(__file__), '..', '..', 'docs', 'pilot-plan.md')).read()
    assert 'at least +10 points' in plan and pilot.PASS_EFFECT == 10.0
    assert 'under 5 points' in plan and pilot.KILL_OWN_GAIN == 5.0
    assert 'under 25 degrees' in plan and pilot.LEAK_ERROR == 25.0
