// Loads the browser build of the Kotlin engine in Node and plays through a full pilot day with made-up answers.
// Usage: node scripts/smoke_web.mjs [libDir]
import { readFileSync } from 'node:fs';
import { resolve } from 'node:path';
import { pathToFileURL } from 'node:url';

const lib = resolve(process.argv[2] || 'web/lib');
const { PilotSession } = await import(pathToFileURL(`${lib}/one-ear-sound-direction-trainer-core.mjs`).href);
const bytes = new Int8Array(readFileSync('web/public/average-ear-full.bin'));
const fail = (m) => { console.error('FAIL:', m); process.exit(1); };

for (const [pid, day, blocks, trials] of [[1, 1, 4, 168], [2, 2, 2, 96], [3, 3, 4, 168]]) {
  const s = new PilotSession(bytes, pid, day);
  if (s.blockCount !== blocks) fail(`P${pid} D${day}: ${s.blockCount} blocks`);
  if (s.sampleRate !== 44100) fail('sample rate');
  if (!s.notice.includes('Regents')) fail('notice');
  let n = 0;
  for (;;) {
    const nx = s.next();
    if (nx.length === 0) break;
    const [b, t] = nx;
    const [L, R] = s.renderTrial(b, t);
    const muted = s.blockMuted(b);
    const silent = muted === 'LEFT' ? L : R; const live = muted === 'LEFT' ? R : L;
    if (silent.some((v) => v !== 0)) fail('muted channel not silent');
    if (!live.some((v) => v !== 0)) fail('live channel silent');
    if (live.some((v) => !(Math.abs(v) < 1))) fail('clipping or NaN');
    const err = s.answer(b, t, s.trialTarget(b, t) + 20, 800);
    if (Math.abs(err - 20) > 1e-9) fail(`error ${err}`);
    n++;
  }
  if (n !== trials) fail(`P${pid} D${day}: ${n} trials`);
  const csv = s.csv().trim().split('\n');
  if (csv.length !== trials + 1 || !csv[0].startsWith('participant,day,block')) fail('csv shape');
  let threw = false;
  try { s.answer(0, 0, 10, 1); } catch { threw = true; }
  if (!threw) fail('answer after the day should be refused');
  console.log(`P${pid} day ${day}: ${n} trials rendered and scored, csv ok`);
}
console.log('web smoke test passed');
