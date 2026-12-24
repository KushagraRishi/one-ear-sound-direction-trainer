# Judge guide: try Other Side in 5 minutes

Other Side trains people who are deaf in one ear to tell which side a sound is on. You do not need to be deaf in one ear to try it: a switch turns one ear off for you.

**You need:** the PICO Emulator, and headphones (both ears; the app switches one off itself). Without headphones you can still see everything, but you will not hear the one-ear effect.

## 1. Get the app (1 minute)
Download `other-side-0.1.1.apk` from the latest release:
https://github.com/KushagraRishi/one-ear-sound-direction-trainer/releases/latest

## 2. Install it in the PICO Emulator (2 minutes)
With the emulator running, run:

```bash
adb install -r other-side-0.1.1.apk
adb shell monkey -p io.github.kushagrarishi.otherside -c android.intent.category.LAUNCHER 1   # opens the app
```

If `adb` is not found, use the copy in the Android SDK (`platform-tools/adb`), or the PICO CLI below.

With the PICO CLI (`npm install -g @picoxr/pico-cli`), these do the same:

```bash
pico-cli emulator start --yes      # downloads the emulator the first time
pico-cli app install other-side-0.1.1.apk --replace
pico-cli app launch io.github.kushagrarishi.otherside
```

## 3. Try it (2 minutes)
1. **Home window.** "Left ear" is picked, and the switch "Both my ears hear. Turn that ear off for me." is on. Press **Start**.
2. **The ring.** The home window closes and 12 spots appear in a ring around you in the room. You see the two in front of you; turn to see the rest. The pale spots are on your "deaf" side. A sound plays from one spot and repeats until you answer.
3. **Answer.** Point at the spot you think the sound came from and click. The right spot turns green; a miss turns red, and the panel says if you had the correct side and where the sound really was, for example "Wrong side: it was behind you on your left, your deaf side."
4. **Turn your head** (move the view in the emulator). The sound stays put in the room, and it gets louder as your hearing ear turns toward it. That is the cue the training teaches.
5. Press **Stop for now**. Back home, the progress card shows a bar for the session and a ring of the spots, darker where you did better.

## What to look for
- **Nothing is lost.** Every answer is saved at once, even if you close the app in the middle of a session.
- **One ear really is off.** With headphones, the left channel is silent. The app plays its own sound and tells the headset not to add its own 3D processing, which would leak sound into the muted ear.
- **Head tracking.** The sound is re-aimed from your head pose every 5.8 ms.
- **It aims at weak spots.** Spots you miss come up more often, and the next session starts from where the last one ended.
- **Your data stays on the headset.** Results are saved to a file in the app's own storage.

## The evidence behind it
- Studies show the brain can relearn "which side" by reaching toward sounds in VR. The studies, and every number we use, are in [`CLAIMS.md`](CLAIMS.md).
- Our own test: side cues from a generic head model pick the right side 82.5% of the time on 90 real measured ears, against 50% untrained ([`transfer-result.txt`](transfer-result.txt)).

## Honest limits
Tested in the PICO emulator, not on a real headset, and not yet with people who are deaf in one ear. It trains "which side", not exact direction. It is not a medical device. See Limits in the [README](../README.md).
