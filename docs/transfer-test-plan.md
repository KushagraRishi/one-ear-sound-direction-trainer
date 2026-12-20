# Test plan: One Ear (spatial hearing trainer), written 2026-12-20 BEFORE running

The research folder is not a git repo, so this file is locked by its sha256, recorded in `research/test-plan.sha256` before the analysis script runs.

## Question
A headset can only play sounds through a standard "average head" filter (a generic HRTF). A person deaf in one ear hears the real world through their own ear's filter. If they practise in the headset, do the direction cues they learn there still work on their own ear in real life?
If not, a headset trainer teaches the wrong cues, and the idea dies.

## Data
CIPIC HRTF database (45 people, measured at UC Davis), SOFA files from sofacoustics.org, downloaded 2026-12-20 into `research/data/hrtf/cipic/`.
Horizontal plane only (elevation within 6 degrees of 0), front and back.
Each person gives two "ears": right ear only (left deaf) and left ear only (right deaf), mirrored so the hearing side is always called "right". 90 ears in all.

## Model (an ideal listener, not a human)
- The listener hears one ear's 1/3-octave band levels, 500 Hz to 16 kHz.
- The sound itself is unknown in shape: random band ripple (SD 3 dB) and random tilt (SD 3 dB per octave).
- Condition K (familiar sound, like a voice or a car): loudness known to within SD 2 dB.
- Condition R (unfamiliar sound): loudness unknown, SD 10 dB.
- The listener picks the direction whose learned template fits best (Gaussian likelihood with the noise above).
- 200 random sounds per direction per ear.

## Templates the listener has learned
- I (own ear): the person's own measured ear. Upper bound.
- G (headset): KEMAR (CIPIC subject 021, the standard dummy head). This is what a headset trainer would teach.
- P (average): mean of the other 44 people, leave one out.

## Baselines
- B1, the untrained default: every sound seems to come from the hearing side (the well-known one-ear bias). It guesses the hearing side at 90 degrees, so its side accuracy is 50%.
- B0: a uniform random guess.

## Metrics
- Side accuracy: did it get "deaf side or hearing side" right? This is the safety question (which side the car is on).
- Mean absolute azimuth error in degrees.
Each is reported as a mean over ears, with a 95% bootstrap range over people.

## Pass and kill lines (fixed now)
- **Pass:** in condition K, G side accuracy is at least 80%, AND G keeps at least 70% of I's gain over B1, where gain = (accuracy minus 50) / (I accuracy minus 50).
- **Kill:** in condition K, G side accuracy is under 65%. Practising on a generic head would then teach cues that do not carry over to the person's own ear.
- Anything in between is "weak". It goes in the pitch as a risk.

## Limits stated up front
This measures whether the information is there and carries over. It does not measure human learning. That evidence comes from published trials (Valzolgher et al. 2023 and 2024, Forum Acusticum 2023). Horizontal plane only. No room echoes.
