# Claims and where each one comes from

Every number or fact this project states, in the README, the app, the website or the video, is listed here with its source. If a claim is not on this list, do not use it.

## The problem

| Claim | Source | Checked |
|---|---|---|
| About 271,000 to 345,000 US adults (0.11% to 0.14%) are deaf in one ear | Kay-Rivest J. et al., "Prevalence of Single-Sided Deafness in the United States", The Laryngoscope, 2021, from NHANES data. https://bibliography.cumc.columbia.edu/node/49087 | Read 2026-12-20 |
| With one ear, sounds tend to seem to come from the good side | Venskytis E.J., Clayton C., Montagne C., Zhou Y., "Audiovisual Interactions in Stereo Sound Localization for Individuals With Unilateral Hearing Loss", Trends in Hearing, 2019, doi:10.1177/2331216519846232. Long-term severe one-sided loss showed "compressed auditory space that favored the intact ear". The same study found long-term moderate loss near normal, so never say "every sound" | Abstract read 2026-12-20 (Europe PMC) |
| CROS hearing aids send sound across to the hearing ear but cannot tell you where a sound came from | NHS Royal Berkshire patient leaflet on single-sided deafness (Apr 2024) https://royalberkshire.nhs.uk/media/podpcwpk/single-sided-deafness_pa-19_apr24.pdf ; RNID https://rnid.org.uk/information-and-support/hearing-loss/single-sided-deafness/ | Read 2026-12-20 |
| Two friends deaf on one side could not find a fire truck siren on a city street | Mayo Clinic Connect reply https://connect.mayoclinic.org/comment/275054/replies | Read 2026-12-20 |
| A woman deaf on one side had scary moments crossing roads when traffic came from her deaf side | Carly Sygrove, Limping Chicken, 2019-06-07 https://limpingchicken.com/2019/06/07/carly-sygrove-living-with-single-sided-deafness/ | Read 2026-12-20 |
| A worker with much less hearing in one ear turns to the wrong person when called at the office printer | Center for Hearing Loss Help https://hearinglosshelp.com/blog/wheres-that-sound-coming-from/ | Read 2026-12-20 |

"Maya" in the README is a made-up example person, built from the accounts above. She is not a real patient and must always be shown as an example.

Do not use the often repeated "60,000 new cases a year" figure: no primary source for it was found.

## Training can help

| Claim | Source | Checked |
|---|---|---|
| Reaching toward sounds in VR cut direction errors more than a control training, in a randomized crossover trial of 17 people with a cochlear implant in one ear | Valzolgher C. et al., Eur Arch Otorhinolaryngol, 2023 (NCT04183348) https://www.ncbi.nlm.nih.gov/pmc/articles/PMC10313844/ | Read 2026-12-20 |
| With one ear blocked on purpose, reaching gave a bigger error drop on the blocked side than pointing or naming | Valzolgher C. et al., Scientific Reports, 2024 https://pmc.ncbi.nlm.nih.gov/articles/PMC10827792 | Read 2026-12-20 |
| Audiovisual VR training helped people with one-sided hearing loss adapt by moving their heads | Randomized crossover study, PMC10058351 https://www.ncbi.nlm.nih.gov/pmc/articles/PMC10058351/ | Read 2026-12-20 |
| Fully simulated sound worked as well as a real loudspeaker, so training could be done at home without an operator | Valzolgher, Capra, Sum, Pavani, Forum Acusticum 2023 https://dael.euracoustics.org/confs/fa2023/data/articles/000341.pdf | Read 2026-12-20 |
| VR training of 16 people with single-sided deafness kept its benefit 3 weeks later | Clinical and Experimental Otorhinolaryngology, Aug 2023 https://doaj.org/article/eb01a01ca3f5451dab92129a6372a63b | Read 2026-12-20 |
| Training with a generic (not personal) ear model works within 12-minute sessions, and head tracking adds the most | Steadman M. et al., Scientific Reports, 2019 https://www.ncbi.nlm.nih.gov/pmc/articles/PMC6893038/ | Read 2026-12-20 |

None of these studies tested this app. Say "studies show the brain can relearn", never "this app is proven to work".

## Our own results

| Claim | Source |
|---|---|
| The ear filters are the average of 45 people's measured ears | CIPIC HRTF database, 45 subjects, SOFA files from https://sofacoustics.org/data/database/cipic/ ; built by `analysis/build_average_ear.py` |
| Side cues learned on a standard dummy head (KEMAR) pick the right side 82.5% [81.4, 83.6] of the time on real ears, against 50% untrained | `docs/transfer-result.txt`, condition K, from `analysis/transfer.py`; plan locked first in `docs/transfer-test-plan.md` (hash in `docs/transfer-test-plan.sha256`) |
| On the average of other people's ears: 87.4% [86.6, 88.2]; on your own ear: 92.8% | Same file |
| Exact angle does not carry over well: about 40 degrees off with KEMAR | Same file, mean azimuth error 39.9 degrees |
| When loudness is unknown (10 dB spread), the average ear still gets 75.1% | Same file, condition R |
| The sound is re-aimed every 5.8 ms | 256-sample blocks at 44,100 samples per second (`HeadTrackedVoice`, `AudioOut`) |
| 12 spots in a ring 1.6 m around you, none straight ahead or behind | `Ring` in `core/src/commonMain/kotlin/otherside/core/Headset.kt` |
| A session is 36 sounds | `HeadsetSession(trials = 36)` |
| The headset no longer re-processes our sound (`isSpatialized=false`) | PICO Emulator 6.3.1, `adb shell dumpsys audio` while a session plays, 2026-12-20 |
| Test counts (117 core JVM, 111 core JS, 13 app, 48 Python) | CI run on the latest commit, and `./gradlew` and `pytest` locally |

The transfer test models an ideal listener. It shows the cue is there, not that people learn it. The pilot (`docs/pilot-plan.md`) is how to test learning, and it has not been run with people yet.

## Not claimed
- That the app restores hearing, or that it is a medical device or treatment.
- That it helps with exact direction. It trains "which side".
- That it has been tried by people deaf in one ear.
- That it has been run on a real PICO headset. It has been run in the PICO emulator only.
