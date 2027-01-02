# Water Operator Practice

An Android app for studying for a drinking water operator exam. It works offline and has no account. You choose the exam
at the start, and can change it later:

| Exam | Washington's name | Mock exam |
| --- | --- | --- |
| Water Distribution Class I to IV | WDM 1 to 4 | 100 questions, split like WPI's outline |
| Water Treatment Class I to IV | WTPO 1 to 4 | 100 questions, split like WPI's outline |
| Very Small Water System | WDS | 50 questions, split like WPI's outline |
| Cross-Connection Specialist (Washington's own exam) | CCS | 60 questions, and the split is a guess |
| Backflow Assembly Tester, the written part | BAT | 60 questions, and the split is a guess |

The questions were written for this app from the public exam outlines and free manuals. They are not real exam questions,
and they are not copied from other practice sites. No certified operator has reviewed them. They can contain mistakes: flag anything that looks wrong and check its source.

## How it teaches

- **Recall first.** You answer in your head before you see the choices.
  "Multiple choice only" on the home screen skips that step.
- **"I don't know"** counts as a miss, so nobody has to guess and be asked again too late.
- **Spaced repetition.** The open FSRS-5 formulas decide when each item comes back. Reviews that would come too late
  are moved to before the test, except for what you'd clearly still know by then.
- **Mixed topics.** Neighboring questions come from different topics.
- **Math** is practiced apart from the daily reviews, with the formula sheet at hand, as in the exam. It has new numbers
  each time, worked solutions, and names the slip when it recognizes one.
- **Mock exam** split like the real one where that is published (`Cert.kt`). Class I of distribution follows the edition
  that the state uses (2025 or 2017).
- **Higher levels** also ask what the lower ones do, and start with what's new at that level.
- **State or province**, asked for at the start and changeable later (`Place.kt`). It has every US state and the five Canadian
  provinces whose own pages say they use WPI's exams. A state's own rules are only asked there.
- **Daily reminder** at a time you pick. It stays quiet on days when you're already done.

## Changing the questions

They are plain text in `app/src/main/assets/questions`, with a blank line between questions:

```
? Topic | SOURCE | EXAMS
The question, which must make sense without the choices
= right answer ~ why it's right
- wrong answer ~ why it's wrong
- wrong answer ~ why it's wrong
- wrong answer ~ why it's wrong
```

`SOURCE` is one of the codes in `Source.kt`, with a page of the PDF if it has pages, such as `IN 62`, or `GENERAL` for
what no free source was found for.

`EXAMS` says who is asked: `D1` to `D4` for distribution and `T1` to `T4` for treatment, each with the lowest class that
asks it, `S` for very small systems only, `C` for the specialist and `B` for the tester. Several are separated by spaces.
Without this part it's `D1`. Very small systems are also asked every `D1`. `WA` keeps a question to Washington.

Progress is saved under the wording of the question, so
rewording one makes it new again. Math problems are in `MathProblems.kt`. The tests check the format and the formulas.

## Building

GitHub Actions builds the APK on every push: open the run and download `water-operator-practice-apk`. It is signed with
the shared key when the repo has the secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`,
and with a throwaway debug key otherwise.
