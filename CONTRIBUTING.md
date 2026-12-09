
# Contributing to Robot36

Thank you for helping improve Robot36! This is a community project and contributions are welcome: bug fixes, new features, translations, documentation and testing on different devices.

To keep reviews manageable for everyone, please follow these guidelines.

## Pull requests

* **One topic per pull request.** A bug fix, a feature or a refactoring, not all three. Unrelated changes go into separate pull requests.
* **Describe your change.** Explain what it does, why it is needed and how you tested it. Screenshots help for UI changes.
* **Test on a real device** when your change touches audio input, decoding or the UI, and mention the device and Android version.
* **Keep it reviewable.** If a feature is large, discuss it in an issue first and plan how to split it.

## Commits

* **Every commit must build and keep existing features working.** "Small" means one complete, working step, not a few lines. Do not add placeholder files or remove working code in one commit and replace it in a later one.
* **Write accurate commit messages.** Summarize the change in the first line and mention every behavior change, including side effects in other parts of the code, e.g. "Halve stereo sum in decoder and level meter", not just "Adjust display scaling".
* **Changes to the decoder or demodulator** need extra care: explain the effect on decoding and how you verified it, ideally with recordings of real SSTV signals.

## Code

* Follow the style of the surrounding code: tabs for indentation, same naming and formatting.
* New source files start with a short header like the existing ones:

  ```java
  /*
  Short description

  Copyright 2026 Your Name <your@email>
  */
  ```

* Contributions are accepted under the project's [license](LICENSE).
* Add or update unit tests where practical and run them before submitting:

  ```bash
  ./gradlew test
  ```

## Translations

* Put new user-visible text in `app/src/main/res/values/strings.xml`, never hard-coded in Java or layouts.
* Translations for any language are welcome. Missing strings fall back to English.

## Using AI tools

Using AI tools to help write code is fine. You are still the author: make sure you understand every change you submit, have tested it, and can answer questions about it during review.
