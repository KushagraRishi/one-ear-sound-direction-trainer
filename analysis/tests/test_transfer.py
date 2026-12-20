"""Reruns the locked transfer test and checks the result file in docs/ is what the code gives."""
import os, subprocess, sys
import pytest

HERE = os.path.dirname(__file__)


@pytest.mark.slow
def test_transfer_result_reproduces():
    out = subprocess.run([sys.executable, os.path.join(HERE, '..', 'transfer.py')], capture_output=True, text=True, check=True).stdout
    saved = open(os.path.join(HERE, '..', '..', 'docs', 'transfer-result.txt')).read()
    assert out.strip() == saved.strip()
    assert 'Verdict by the locked lines (condition K): PASS' in out


def test_plan_hash_is_locked():
    import hashlib
    docs = os.path.join(HERE, '..', '..', 'docs')
    digest = hashlib.sha256(open(os.path.join(docs, 'transfer-test-plan.md'), 'rb').read()).hexdigest()
    assert open(os.path.join(docs, 'transfer-test-plan.sha256')).read().split()[0] == digest
