# Water Operator Practice

An Android app for studying for the Water Distribution Class I exam, which Washington uses for its Water Distribution
Manager 1 certification, in-training included. It works offline and has no account.

The questions were written for this app from the public WPI exam outline. They are not real exam questions, and they
are not copied from other practice sites. They can contain mistakes: flag anything that looks wrong and check its source.

## How it teaches

- **Recall first.** You answer in your head before you see the choices.
  "Multiple choice only" on the home screen skips that step.
- **"I don't know"** counts as a miss, so nobody has to guess and be asked again too late.
- **Spaced repetition.** The open FSRS-5 formulas decide when each item comes back. Reviews that would come too late
  are moved to before the test, except for what you'd clearly still know by then.
- **Mixed topics.** Neighboring questions come from different topics.
- **Math** is practiced apart from the daily reviews, with the formula sheet at hand, as in the exam. It has new numbers
  each time, worked solutions, and names the slip when it recognizes one.
- **Mock exam** with 100 questions, split like the outline of the state where the test is taken (2025 or 2017 edition).
- **State setting**, asked for at the start and changeable later (`Place.kt`). A state's own rules are only asked there.

- **Daily reminder** at a time you pick. It stays quiet on days when you're already done.

## Changing the questions

They are plain text in `app/src/main/assets/questions`, with a blank line between questions:

```
? Topic | SOURCE
The question, which must make sense without the choices
= right answer ~ why it's right
- wrong answer ~ why it's wrong
- wrong answer ~ why it's wrong
- wrong answer ~ why it's wrong
```

`SOURCE` is one of the codes in `Source.kt`, with a page of the PDF if it has pages, such as `IN 62`, or `GENERAL` for
what no free source was found for. Progress is saved under the wording of the question, so
rewording one makes it new again. Math problems are in `MathProblems.kt`. The tests check the format and the formulas.

## Building

GitHub Actions builds the APK on every push: open the run and download `water-operator-practice-apk`. It is signed with
the shared key when the repo has the secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`,
and with a throwaway debug key otherwise.
