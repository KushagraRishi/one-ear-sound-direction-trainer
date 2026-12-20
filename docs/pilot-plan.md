# Pilot plan: do people get better at "which side" with one ear? (locked 2026-12-20, before any data)

This file is committed to git before the pilot page exists and before anyone plays. Any later change to it gets a new dated section, never an edit above.

## Why
The idea only works if people improve with practice. Published trials say they do (Valzolgher et al. 2023 and 2024, Steadman et al. 2019), but with lab gear. This pilot asks it with our own sounds, our own average-ear filters and plain headphones.

## Who
3 to 6 adults with normal hearing (Kushagra and friends). Each uses their own computer and headphones (not speakers). No names: each person gets a code like P1. No other personal data.

## One-ear simulation
The page plays sound into **one channel only**. The other headphone channel is silent. This is a complete one-sided loss, cleaner than the earplug used in Valzolgher et al. 2024.

## Sounds and directions
- Three made-by-code sounds: a bell, a knock and a noise burst, 300 ms each. Loudness is fixed per sound with a small random change (SD 2 dB), because our CIPIC test showed side cues carry over for sounds of known loudness.
- Directions: 24 targets around the head in the horizontal plane, every 15 degrees, each played with the nearest CIPIC direction.
- Filters: the average of the 45 CIPIC people's measured ears (log magnitude), made minimum phase. Not KEMAR (our test: average 87.4% vs KEMAR 82.5% side accuracy for an ideal listener).

## Design: each person is their own control
Each person does both conditions, one per muted ear:
- **Practice side:** the muted ear is A. Practice trials show the true spot after each answer.
- **Repeat side:** the muted ear is B. The same number of trials, with no feedback (this measures learning from repetition and getting used to the task).
Which ear is the practice side alternates by person code (odd codes: left ear muted for practice; even codes: right ear muted for practice).

## Schedule (about 15 minutes a day)
- Day 1: pre-test both sides (36 trials each, no feedback), then practice block (48 trials) and repeat block (48 trials).
- Day 2: practice block and repeat block.
- Day 3: practice block and repeat block, then post-test both sides (36 trials each, no feedback).
Order of blocks within a day alternates by day. Days need not be consecutive, but all three must happen within 7 days.

## Answer
Click where the sound came from on a top-down ring around a head. The page logs the true direction, the answer, the sound, the muted ear and the time.

## Outcomes
- **Primary:** side accuracy (deaf side vs hearing side; targets at 0 and 180 degrees are left out). Gain = post minus pre, for each side. Effect = practice-side gain minus repeat-side gain, per person, in percentage points.
- **Secondary:** mean absolute angle error, gain in degrees, same comparison.
- Also reported: each person's pre-test side accuracy, so a reader sees where people start.

## Pass and kill lines (fixed now)
- **Pass:** mean effect at least +10 points AND the effect is positive for a majority of people.
- **Kill:** mean effect at or below 0, OR the practice side's own mean gain is under 5 points. The project stops and we say so.
- Anything between is "weak". It is reported as weak and the decision goes to Kushagra.
- With 3 to 6 people this is an early signal, not proof. We report every person's numbers, a mean, and a bootstrap range over people.

## Exclusions (fixed now)
- A person who does not finish all three days is reported but left out of the effect.
- A person whose pre-test angle error on both sides is under 25 degrees is flagged: that would suggest the muted channel leaks (for example, speakers instead of headphones). Flagged people are reported both ways.

## Known limits
Pointing with a mouse, not reaching, and no head movement. The trials found reaching and head movement help most, so this pilot tests a weaker version than the headset app. A pass is encouraging; a kill on this weaker version is still a kill for this pilot, and we would say so plainly.
