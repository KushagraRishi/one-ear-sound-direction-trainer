import { PilotSession } from './lib/one-ear-sound-direction-trainer-core.mjs';

const $ = (id) => document.getElementById(id);
const screens = ['s-start', 's-check', 's-block', 's-trial', 's-done'];
const show = (id) => screens.forEach((s) => $(s).classList.toggle('hidden', s !== id));
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

let filterBytes = null;
let session = null;
let ctx = null;
let current = null; // { b, t, readyAt }
let busy = false;

const KIND = {
  PRE_TEST: { title: 'Test', text: (n) => `You will hear ${n} sounds. Click where each one came from. A test shows no answers.` },
  POST_TEST: { title: 'Final test', text: (n) => `${n} sounds, no answers shown. Do your best.` },
  PRACTICE: { title: 'Practice', text: (n) => `${n} sounds. After each answer you will see where it really was. Listen for what gave it away.` },
  REPEAT: { title: 'Listening round', text: (n) => `${n} sounds. This round shows no answers.` },
};
const earWord = (e) => (e === 'LEFT' ? 'left' : 'right');
const storeKey = () => `otherside-P${session.participant}-D${session.day}`;

// ---------- loading ----------
fetch('public/average-ear-full.bin')
  .then((r) => { if (!r.ok) throw new Error(r.status); return r.arrayBuffer(); })
  .then((buf) => {
    filterBytes = new Int8Array(buf);
    $('btn-start').disabled = false;
    $('btn-start').textContent = 'Start';
    const last = localStorage.getItem('otherside-last');
    if (last) { const [p, d] = JSON.parse(last); $('pid').value = p; $('day').value = String(Math.min(3, d)); }
  })
  .catch(() => { $('start-msg').textContent = 'Could not load the sound filters. Reload the page.'; $('start-msg').className = 'msg bad'; });

// ---------- audio ----------
function play(channels) {
  return new Promise((resolve) => {
    const buf = ctx.createBuffer(2, channels[0].length, ctx.sampleRate);
    buf.copyToChannel(channels[0], 0);
    buf.copyToChannel(channels[1], 1);
    const src = ctx.createBufferSource();
    src.buffer = buf;
    src.connect(ctx.destination);
    src.onended = resolve;
    src.start();
  });
}

// ---------- start ----------
$('btn-start').addEventListener('click', async () => {
  const pid = parseInt($('pid').value, 10);
  const day = parseInt($('day').value, 10);
  if (!(pid >= 1 && pid <= 99)) { $('start-msg').textContent = 'Type your number first.'; $('start-msg').className = 'msg bad'; return; }
  session = new PilotSession(filterBytes, pid, day);
  ctx = new AudioContext({ sampleRate: session.sampleRate });
  await ctx.resume();
  localStorage.setItem('otherside-last', JSON.stringify([pid, day]));
  const saved = JSON.parse(localStorage.getItem(storeKey()) || '[]');
  for (const [b, t, az, ms] of saved) session.answer(b, t, az, ms);
  await headphoneCheck();
  continueDay();
});

// ---------- headphone check ----------
async function headphoneCheck() {
  show('s-check');
  const order = Math.random() < 0.5 ? ['LEFT', 'RIGHT'] : ['RIGHT', 'LEFT'];
  for (let i = 0; i < order.length; i++) {
    const ear = order[i];
    $('check-q').textContent = `Sound ${i + 1} of 2: which ear did you hear it in?`;
    for (;;) {
      $('check-msg').textContent = '';
      await play(session.channelCheck(ear));
      const picked = await new Promise((resolve) => {
        const onPick = (e) => { cleanup(); resolve(e.currentTarget.dataset.ear); };
        const onAgain = () => { cleanup(); resolve('AGAIN'); };
        const btns = document.querySelectorAll('#s-check .choice');
        const cleanup = () => { btns.forEach((b) => b.removeEventListener('click', onPick)); $('btn-check-play').removeEventListener('click', onAgain); };
        btns.forEach((b) => b.addEventListener('click', onPick));
        $('btn-check-play').addEventListener('click', onAgain);
      });
      if (picked === 'AGAIN') continue;
      if (picked === ear) break;
      $('check-msg').textContent = 'That came from the other ear. Check your headphones are on the right way round and not speakers, then try again.';
      $('check-msg').className = 'msg bad';
      await sleep(1800);
    }
  }
}

// ---------- day flow ----------
function continueDay() {
  const nx = session.next();
  if (nx.length === 0) return finishDay();
  const [b, t] = nx;
  if (t === 0) return blockIntro(b);
  runTrial(b, t);
}

function blockIntro(b) {
  const kind = session.blockKind(b);
  const ear = earWord(session.blockMuted(b));
  $('block-step').textContent = `Part ${b + 1} of ${session.blockCount}`;
  $('block-title').textContent = `${KIND[kind].title}: your ${ear} ear is off`;
  $('block-text').textContent = KIND[kind].text(session.blockLength(b));
  show('s-block');
  $('btn-block').onclick = () => { const [bb, tt] = session.next(); runTrial(bb, tt); };
}

async function runTrial(b, t) {
  show('s-trial');
  const muted = session.blockMuted(b);
  $('ear-left').classList.toggle('off', muted === 'LEFT');
  $('ear-right').classList.toggle('off', muted === 'RIGHT');
  $('trial-step').textContent = `${KIND[session.blockKind(b)].title} · ${t + 1} of ${session.blockLength(b)}`;
  $('trial-ear').textContent = `${earWord(muted)} ear off`;
  $('marks').innerHTML = '';
  $('trial-msg').textContent = 'Listen…';
  $('trial-msg').className = 'msg center';
  $('ring').classList.add('wait');
  busy = true;
  await sleep(500);
  await play(session.renderTrial(b, t));
  current = { b, t, readyAt: performance.now() };
  busy = false;
  $('ring').classList.remove('wait');
  $('trial-msg').textContent = 'Click where it came from.';
}

// SOFA convention: azimuth 0 ahead (up on screen), 90 to the left.
const point = (az, r = 160) => [-Math.sin((az * Math.PI) / 180) * r, -Math.cos((az * Math.PI) / 180) * r];

function azimuthFromEvent(ev) {
  const svg = $('ring');
  const p = svg.createSVGPoint();
  p.x = ev.clientX; p.y = ev.clientY;
  const q = p.matrixTransform(svg.getScreenCTM().inverse());
  if (Math.hypot(q.x, q.y) < 50) return null; // inside the head: not an answer
  return ((Math.atan2(-q.x, -q.y) * 180) / Math.PI + 360) % 360;
}

function dot(az, cls) {
  const [x, y] = point(az);
  return `<circle class="${cls}" cx="${x.toFixed(1)}" cy="${y.toFixed(1)}" r="11"/>`;
}

function arc(a, b) {
  const d = ((b - a + 540) % 360) - 180; // signed shortest way
  const [x1, y1] = point(a); const [x2, y2] = point(b);
  const sweep = d > 0 ? 0 : 1;
  return `<path class="mark-arc" d="M ${x1.toFixed(1)} ${y1.toFixed(1)} A 160 160 0 0 ${sweep} ${x2.toFixed(1)} ${y2.toFixed(1)}"/>`;
}

const sideOf = (az, muted) => {
  const a = ((az % 360) + 360) % 360;
  if (a < 1e-6 || Math.abs(a - 180) < 1e-6) return 'midline';
  return (a < 180) === (muted === 'LEFT') ? 'deaf' : 'hearing';
};

$('ring').addEventListener('click', async (ev) => {
  if (busy || !current) return;
  const az = azimuthFromEvent(ev);
  if (az === null) return;
  busy = true;
  const { b, t, readyAt } = current;
  current = null;
  const ms = Math.round(performance.now() - readyAt);
  const err = session.answer(b, t, az, ms);
  const saved = JSON.parse(localStorage.getItem(storeKey()) || '[]');
  saved.push([b, t, az, ms]);
  localStorage.setItem(storeKey(), JSON.stringify(saved));
  if (session.blockFeedback(b)) {
    const target = session.trialTarget(b, t);
    const muted = session.blockMuted(b);
    $('marks').innerHTML = arc(az, target) + dot(target, 'mark-true') + dot(az, 'mark-answer');
    const ts = sideOf(target, muted); const as = sideOf(az, muted);
    const sideText = ts === 'midline' ? '' : (ts === as ? ' Right side.' : ` Wrong side: it was on your ${ts} side.`);
    $('trial-msg').textContent = `Off by ${Math.round(err)}°.${sideText}`;
    $('trial-msg').className = `msg center ${ts === 'midline' || ts === as ? 'ok' : 'bad'}`;
    await sleep(1700);
  } else {
    $('marks').innerHTML = dot(az, 'mark-answer');
    await sleep(350);
  }
  busy = false;
  continueDay();
});

// ---------- end of day ----------
function finishDay() {
  show('s-done');
  const last = session.day === 3;
  $('done-title').textContent = last ? 'All three days done. Thank you!' : `Day ${session.day} of 3 done`;
  $('done-text').textContent = last
    ? 'Save your results file and send it to Kushagra.'
    : `Save your results file, then come back for day ${session.day + 1} (within 7 days of day 1).`;
  if (!last) localStorage.setItem('otherside-last', JSON.stringify([session.participant, session.day + 1]));
}

$('btn-save').addEventListener('click', () => {
  const blob = new Blob([session.csv()], { type: 'text/csv' });
  const a = document.createElement('a');
  a.href = URL.createObjectURL(blob);
  a.download = `other-side-P${session.participant}-day${session.day}.csv`;
  document.body.appendChild(a); a.click(); a.remove();
});

// ring tick marks every 15 degrees
$('ticks').innerHTML = Array.from({ length: 24 }, (_, i) => {
  const [x1, y1] = point(i * 15, 152); const [x2, y2] = point(i * 15, 168);
  return `<line class="tick" x1="${x1.toFixed(1)}" y1="${y1.toFixed(1)}" x2="${x2.toFixed(1)}" y2="${y2.toFixed(1)}"/>`;
}).join('');
