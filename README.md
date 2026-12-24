# Other Side: learn which side a sound is on, with one ear

Maya is deaf in her left ear since a virus. When a bike bell rings, it seems to come from her right, her good side, so she steps the wrong way. With one ear, sounds tend to seem to come from the good side. Hearing aids for one ear (CROS) send the sound across, but they cannot tell her where it came from.

Studies show the brain can relearn "which side" by reaching toward sounds in VR. In those studies the training happened in a lab. Other Side is a PICO headset app that does it in your own room: 12 glowing spots stand in a ring around you, a sound plays from one of them, and you tap where you think it is. The sound stays fixed in the room while you turn your head, so turning your good ear toward it (which makes it louder) becomes a cue you learn to use. A browser pilot tests the same idea without a headset.

**Status (2026-12-23):** core engine, ear filters, transfer test, browser pilot and the PICO headset app are built, tested, and run end to end in the PICO Emulator 6.3.1 (set up, start, a full 36-sound session, feedback, end screen, progress saved and charted). The pilot has not been run with people.

| Home | The ring in your room | After a miss |
|---|---|---|
| ![Home window](docs/screens/home.png) | ![Ring of sound spots](docs/screens/ring.png) | ![Feedback](docs/screens/feedback.png) |

| End of a session | Progress afterwards |
|---|---|
| ![Session done](docs/screens/done.png) | ![Progress](docs/screens/progress.png) |

The scores in these screens come from scripted test taps in the emulator, not from a person.

## What is here

| Part | What it does | Where |
|---|---|---|
| Ear filters | The average of 45 people's measured ears (CIPIC), per direction and ear, made minimum phase | `analysis/build_average_ear.py`, `assets/`, `web/public/` |
| Transfer test | Do side cues learned on a generic head carry over to a person's own ear? Locked plan first, then the run | `docs/transfer-test-plan.md`, `analysis/transfer.py`, `docs/transfer-result.txt` |
| Core engine (Kotlin, JVM and JavaScript) | One-ear renderer, streaming head-tracked renderer, head pose maths, sounds made by code, the pilot schedule, scoring, the adaptive trial picker | `core/src/commonMain` |
| Headset session logic (Kotlin, shared) | The ring of 12 spots, the training session, the head-tracked voice that re-aims the sound every 5.8 ms from the latest head pose, head-turn tracking, progress by session and by spot, saved results | `core/src/commonMain/kotlin/otherside/core/Headset.kt` |
| PICO headset app | Home window (set up, start, progress chart and spot map) and a Stage with the ring in your own room; our own audio engine streams to the headphones so one ear can be switched off | `app/` |
| Browser pilot | The same Kotlin engine in a web page; one headphone channel off | `web/` |
| Pilot analysis | Scores the pilot exactly as the locked plan says | `docs/pilot-plan.md`, `analysis/pilot.py` |

## Results so far
- Transfer test (CIPIC, 45 people, 90 single ears, ideal listener, plan locked before the run): with familiar sounds, side cues learned on the KEMAR dummy head are right 82.5% [81.4, 83.6] of the time on real ears; on the average of other people's ears, 87.4% [86.6, 88.2]; own ear 92.8%; untrained bias 50%. Verdict by the locked lines: PASS. Exact angle does not carry over well (40 degrees off with KEMAR), so the app promises "which side". Full output: `docs/transfer-result.txt`.
- Pilot: not run yet. Plan and kill line are locked in `docs/pilot-plan.md`.

## Build and test
Needs JDK 21 and Python 3 with numpy, h5py and pytest.

```
./scripts/fetch_cipic.sh data/cipic        # 93 MB of measured ears
python3 analysis/build_average_ear.py       # ear filters
./gradlew :core:jvmTest :core:jsNodeTest    # Kotlin core tests on both platforms
./gradlew :app:testDebugUnitTest :app:assembleRelease  # headset app tests and APK (needs the Android SDK)
python3 -m pytest -q                        # analysis tests (add -m "not slow" to skip the full rerun)
./scripts/build_web.sh                      # build the browser pilot into web/
python3 -m http.server 8765 --directory web # open http://localhost:8765
```

## Run the pilot
Live page: https://other-side-pilot.vercel.app

Each person needs headphones, a number from the organiser, and about 15 minutes on each of three days. At the end of each day they press "Save my results file" and send the CSV. Then:

```
python3 analysis/pilot.py results/*.csv
```

## Tests
117 Kotlin core tests on the JVM (111 of them also run as JavaScript), 16 headset app tests, 48 Python analysis tests (one reruns the full locked transfer test), and a smoke test that plays a full pilot day through the browser build. CI runs all of them and builds the APK.

## Limits
- Tested in the PICO emulator, not on a real headset. In the emulator, head tracking reports a live pose and taps on the 3D spots register. If tracking is not available the app falls back to a fixed forward-facing head.
- The app plays its own rendered stereo through Android's AudioTrack rather than the headset's spatial audio, because that is the only way to switch one ear off. The emulator first reported that the system was spatializing this stream again (`isSpatialized=true`), which would leak sound into the muted ear; the app now marks the stream as already spatialized and never to be spatialized, and the emulator reports `isSpatialized=false`. Real headset speakers have not been checked.
- The sound is re-aimed every 5.8 ms, but Android's audio path adds its own delay: the emulator reports about 167 ms. A real headset has not been measured.
- The transfer test models the cue, not people learning. The pilot is there to test learning.
- CIPIC was not measured directly beside the ears (its grid stops 80 degrees off the midline), so sounds meant for 90 and 270 degrees play about 10 degrees away. The log records the direction actually played.
- The pilot uses a mouse, not reaching, and no head movement, so it is a weaker version of the headset app.

## Sources
Every number and fact above, with its source: [`docs/CLAIMS.md`](docs/CLAIMS.md). To try the app in the PICO emulator: [`docs/JUDGES.md`](docs/JUDGES.md).

## Licence
Code: MIT. CIPIC-derived data: see `NOTICE`.
