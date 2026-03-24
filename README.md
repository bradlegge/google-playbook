# Google Playbook Android

This repository contains the Google Playbook Android app codebase.

## Table of content

* [Requirements](#requirements)
* [Libraries and tools](#libraries-and-tools)
* [Architecture](#architecture)
    * [How to implement a new screen following MVP](#how-to-implement-a-new-screen-following-mvp)
* [Code Quality](#code-quality)
    * [Tests](#tests)
    * [Code Analysis Tools](#code-analysis-tools)
    * [The check task](#the-check-task)
* [Flavours and build variants](#flavours-and-build-variants)
* [Screenshot generation](#screenshot-generation)
* [Distribution](#distribution)

## Requirements

- [Android SDK](http://developer.android.com/sdk/index.html).
- Android [8.0 (API 26) ](http://developer.android.com/tools/revisions/platforms.html#8.0).
- Latest Android SDK Tools and build tools.

## Libraries and tools

- Support libraries: AppCompat, RecyclerView, CardView, Design, Percent, Customtabs.
- Firebase: core, crash, messaging
- Play services auth
- [RxJava (1)](https://github.com/ReactiveX/RxJava) and [RxAndroid (1)](https://github.com/ReactiveX/RxAndroid)
- [Retrofit 2](http://square.github.io/retrofit/)
- [Dagger 2](http://google.github.io/dagger/)
- [Butterknife](https://github.com/JakeWharton/butterknife)
- [Timber](https://github.com/JakeWharton/timber)
- [Glide 3](https://github.com/bumptech/glide)
- [Android Gif Drawable](https://github.com/koral--/android-gif-drawable)
- [Espresso](https://google.github.io/android-testing-support-library/) for UI tests
- [Robolectric](http://robolectric.org/) for framework specific unit tests
- [Mockito 2](http://mockito.org/)
- [Checkstyle](http://checkstyle.sourceforge.net/), [PMD](https://pmd.github.io/) and [Findbugs](http://findbugs.sourceforge.net/) for code analysis


## Architecture

This project follows ribot's Android architecture guidelines that are based on [MVP (Model View Presenter)](https://en.wikipedia.org/wiki/Model%E2%80%93view%E2%80%93presenter). Read more about them [here](https://github.com/ribot/android-guidelines/blob/master/architecture_guidelines/android_architecture.md).

![](https://github.com/ribot/android-guidelines/raw/master/architecture_guidelines/architecture_diagram.png)

### How to implement a new screen following MVP

Imagine you have to implement a sign in screen.

1. Create a new package under `ui` called `signin`
2. Create an new Activity called `SignInActivity`. You could also use a Fragment.
3. Define the view interface that your Activity is going to implement. Create a new interface called `SignInMvpView` that extends `MvpView`. Add the methods that you think will be necessary, e.g. `showSignInSuccessful()`
4. Create a `SignInPresenter` class that extends `BasePresenter<SignInMvpView>`
5. Implement the methods in `SignInPresenter` that your Activity requires to perform the necessary actions, e.g. `signIn(String email)`. Once the sign in action finishes you should call `getMvpView().showSignInSuccessful()`.
6. Create a `SignInPresenterTest`and write unit tests for `signIn(email)`. Remember to mock the  `SignInMvpView` and also the `DataManager`.
7. Make your  `SignInActivity` implement `SignInMvpView` and implement the required methods like `showSignInSuccessful()`
8. In your activity, inject a new instance of `SignInPresenter` and call `presenter.attachView(this)` from `onCreate` and `presenter.detachView()` from `onDestroy()`. Also, set up a click listener in your button that calls `presenter.signIn(email)`.

## Code Quality

This project integrates a combination of unit tests, functional test and code analysis tools. 

### Tests

This project contains two types of tests: **Unit** and **UI** (instrumentation). The first ones are used
to test the Model and Presenter layers of the architecture while the second ones test the View layer.
Mocking (using Mockito) is used extensively to isolate the different layers during testing.

[Robolectric](http://robolectric.org/) is used to unit test classes that rely heavily on the Android
framework. For example the `DatabaseHelper` or `PreferencesHelper`. However, we tried to avoid
Robolectric if possible so most of the unit tests don't use this testing framework.

To run **unit** tests on your machine:

``` 
./gradlew test
``` 

To run **instrumentation** tests on connected devices:

``` 
./gradlew connectedAndroidTest
```
Note that if your device doesn't have animation disabled some of the UI tests may fail. You should
disable animations in the developer options of your device before running instrumentation tests.

### Code Analysis tools 

The following code analysis tools are set up on this project:

* [PMD](https://pmd.github.io/): It finds common programming flaws like unused variables, empty catch blocks, unnecessary object creation, and so forth. See [this project's PMD ruleset](config/quality/pmd/pmd-ruleset.xml).

``` 
./gradlew pmd
```

* [Findbugs](http://findbugs.sourceforge.net/): This tool uses static analysis to find bugs in Java code. Unlike PMD, it uses compiled Java bytecode instead of source code.

```
./gradlew findbugs
```

* [Checkstyle](http://checkstyle.sourceforge.net/): It ensures that the code style follows [our Android code guidelines](https://github.com/ribot/android-guidelines/blob/master/project_and_code_guidelines.md#2-code-guidelines). See our [checkstyle config file](config/quality/checkstyle/checkstyle-config.xml).

```
./gradlew checkstyle
```

### The check task

To ensure that your code is valid and stable use check: 

```
./gradlew check
```

This will run all the code analysis tools and unit tests in the following order:

![Check Diagram](images/check-task-diagram.png)

## Flavours and build variants

This project has two flavours: `staging` and `prod`. Staging builds will point to the staging server
while prod builds will use the production server. You can find the server URLs and other
configurable parameters in the [gradle.properties](gradle.properties) file. Other things that change
between flavours are the Play Services configuration file `google-services.json` and the deep linking
URLs.

There are two different build variants resulting from these two flavours: `stagingDebug` and `prodRelease`.
You should use the first one for development and the second one to create a production ready APK.
We have disabled the other two build variants `stagingRelease` and `prodDebug` because they were never used.

## Screenshot generation

Screenshots can be automatically generated for all languages by running:

```
gem install screen
./gradlew assembleDebug assembleAndroidTest
screengrab
```

You will then find the screenshots in `fastlane/metadata/android/`.

## Distribution

The Playbook app is distributed through Google Play. The process of publishing new APKs is not automated
due to security limitations related to working with Google. This repository doesn't contain any release key.
Google is the only holder of the release key and ribot doesn't have access to it. Therefore in order
to publish a new APK you will have to:

1. Create an **unsigned** release APK with `./gradlew assembleProdRelease`
2. Send the unsigned APK to Google so they can sign it.
3. Google will sign and upload the APK to the Play console.


