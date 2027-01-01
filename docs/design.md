# Design

**Goal:** pass a drinking water operator exam. It started with Water Distribution Class I (Washington WDM 1, in training)
and now has every exam that Washington gives.

**Approach picked:** an original question bank with spaced repetition, offline. Copying the banks of WaterNuggets and
OpenExamPrep was ruled out, as they are those sites' own work; the app links to them and takes the user's own cards.

**Parts**
- `study/`: plain Kotlin without Android. Question format, FSRS-5 schedule with test-date limits, daily plan, session, math, mock exam.
- `study/Cert.kt`: the exams, their areas and how many questions each area gets. A question's tags decide which exams ask it.
- `data/Store.kt`: one JSON file, with the previous version as a spare.
- `StudyModel.kt`: holds the state and saves after each answer.
- `ui/`: Material 3 screens.

**Not included:** wastewater, accounts, sync.
