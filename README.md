# AndroidSkillForge

A hands-on training platform for Android developers, covering topics from basic framework
concepts to advanced Compose UI and build system optimization. The app contains 116 challenges
across 7 categories, each with theory content, practical exercises, and automatic validation.

Built as a multi-module project following modern Android architecture patterns, it also serves
as an architecture reference for Clean Architecture, MVVM, Hilt, Room, and Navigation Compose.


## Table of Contents

- [Overview](#overview)
- [Categories and Challenges](#categories-and-challenges)
- [How It Works](#how-it-works)
- [Architecture](#architecture)
- [Module Structure](#module-structure)
- [Tech Stack](#tech-stack)
- [Getting Started](#getting-started)
- [Working With Challenges](#working-with-challenges)
- [Validation Engine](#validation-engine)
- [Adding New Challenges](#adding-new-challenges)
- [Building](#building)


## Overview

AndroidSkillForge is designed for developers at all levels, from junior to expert. Each
challenge follows a consistent structure:

1. **Theory** -- read the educational content, with code examples and explanations.
2. **Challenge** -- implement the solution in the built-in code editor.
3. **Validate** -- tap the button to check your implementation against validation rules.
4. **Results** -- review detailed pass/fail criteria and your score.

Progress is persisted locally via Room, so you can pick up where you left off.


## Categories and Challenges

| # | Category | Challenges | Topics |
|---|----------|------------|--------|
| 0 | Android Framework Fundamentals | 16 | Intents, Serialization, Lifecycle, Process Management |
| 1 | UI -- Views & Components | 20 | ConstraintLayout, RecyclerView, Material Components, WebView, Accessibility, Fragments |
| 2 | Jetpack Libraries | 29 | Room, Navigation, LiveData, DataBinding, Paging, WorkManager |
| 3 | Business Logic & Networking | 16 | Coroutines, Flow, Retrofit, OkHttp, JSON Serialization, Services |
| 4 | Jetpack Compose Fundamentals | 16 | Compiler, Composition Phases, State Management, Recomposition |
| 5 | Compose UI Advanced | 10 | Navigation, Material 3 Theming, Animation, Custom Layouts |
| 6 | Build System & Release | 9 | Gradle Variants, R8/ProGuard, APK/AAB Analysis, CI/CD |

Each challenge has a difficulty level: **Junior**, **Intermediate**, **Advanced**, or **Expert**.


## How It Works

The app has three screens connected by Navigation Compose:

```
HomeScreen -> CategoryDetailScreen -> ChallengeScreen
   (categories)    (challenge list)       (tabs: Theory | Challenge | Quiz | Results)
```

On the **ChallengeScreen**, the user navigates between tabs:

- **Theory tab** -- educational content with formatted code blocks.
- **Challenge tab** -- requirements list, code editor (for UnitTest/VisualComparison challenges),
  verification checklist (for Checklist challenges), and the Validate button.
- **Quiz tab** -- multiple-choice questions (shown only for Quiz/Combined challenges).
- **Results tab** -- score, pass/fail status, and per-criterion feedback.

When the user taps **Validate**:
1. The button shows a loading spinner and disables to prevent double-taps.
2. The validation engine runs (see [Validation Engine](#validation-engine)).
3. Progress is saved to the local Room database.
4. The screen auto-navigates to the Results tab.
5. A Snackbar shows a score summary.


## Architecture

The project follows Clean Architecture with MVVM:

```
presentation (Compose UI + ViewModels)
     |
  domain (models, interfaces)
     |
  data (Room database, repositories)
```

Key patterns:
- **Unidirectional Data Flow (UDF)** -- ViewModels expose `StateFlow`, UI collects with
  `collectAsStateWithLifecycle()`.
- **Repository pattern** -- `ProgressRepository` abstracts Room persistence. `ChallengeDataSource`
  interface (defined in `feature:home`) is implemented by `ChallengeRegistry` (in `feature:challenges`),
  bound via Hilt.
- **Sealed interfaces** for UI state (`ChallengeUiState.Loading | Success | Error`) and
  validation types (`ValidationType.UnitTest | Quiz | Checklist | VisualComparison | Combined`).
- **Convention plugins** in `build-logic/` ensure consistent module configuration.


## Module Structure

```
AndroidSkillForge/
|-- app/                          Main application, navigation, DI entry point
|-- core/
|   |-- model/                    Domain models (Challenge, Category, ValidationType, etc.)
|   |-- data/                     Room database, DAOs, ProgressRepository, Hilt modules
|   |-- designsystem/             Material 3 theme, colors, typography
|   |-- ui/                       Reusable composables (CodeBlock, CodeEditor, DifficultyBadge)
|-- feature/
|   |-- home/                     HomeScreen, CategoryDetailScreen, ChallengeDataSource interface
|   |-- challenges/               ChallengeScreen, ViewModel, tabs, validation engine, registry
|       |-- registry/             Challenge content (ChallengeRegistry + Category*Content files)
|       |-- tabs/                 TheoryTab, ChallengeTab, QuizTab, ResultsTab
|       |-- validation/           CodeValidator engine
|-- build-logic/
|   |-- convention/               Gradle convention plugins (application, library, compose, hilt)
|-- gradle/
    |-- libs.versions.toml        Version catalog for all dependencies
```


## Tech Stack

| Component | Technology |
|-----------|-----------|
| Language | Kotlin 2.1.0 |
| UI | Jetpack Compose (BOM 2024.12.01) + Material 3 |
| Navigation | Navigation Compose with type-safe `@Serializable` routes |
| DI | Hilt 2.53.1 with KSP |
| Database | Room 2.6.1 |
| Async | Coroutines 1.9.0 + Flow |
| Serialization | kotlinx.serialization 1.7.3 |
| Build | Gradle 8.7.3 with convention plugins |
| Min SDK | 24 |
| Target SDK | 35 |
| JDK | 21 (Zulu recommended) |


## Getting Started

### Prerequisites

- Android Studio Ladybug (2024.2.1) or later
- JDK 21 (the project is configured to use Zulu 21 via `gradle.properties`)
- Android SDK with API 35

### Clone and Build

```bash
git clone https://github.com/clsilv89/AndroidSkillForge.git
cd AndroidSkillForge
./gradlew assembleDebug
```

If you have a different JDK 21 path, update `org.gradle.java.home` in `gradle.properties`.

### Run

Open the project in Android Studio, select a device or emulator (API 24+), and run the `app`
configuration.


## Working With Challenges

### As a Learner

1. Open the app and browse categories on the home screen.
2. Select a category to see its challenges, ordered by difficulty.
3. Tap a challenge to open it.
4. Read the **Theory** tab to understand the concept.
5. Go to the **Challenge** tab:
   - For code challenges (UnitTest/VisualComparison): edit the code template in the editor.
   - For checklist challenges: check off each item as you complete it externally.
   - For quiz challenges: answer questions on the **Quiz** tab.
6. Tap **Validate** to check your work.
7. Review the **Results** tab for detailed feedback on each criterion.

### As a Contributor

The challenge content lives in the `feature/challenges/registry/` directory. Each category
has its own Kotlin file (`Category1Content.kt`, `Category2Content.kt`, etc.) plus the main
`ChallengeRegistry.kt` for Category 0.

To add or modify challenges, see [Adding New Challenges](#adding-new-challenges).


## Validation Engine

The app supports 5 validation mechanisms:

### 1. UnitTest (Code Pattern Validation)

The user writes code in an in-app editor. On validation, `CodeValidator` checks the code
against a list of `CodeValidationRule` entries using regex pattern matching (with `MULTILINE`
and `DOT_MATCHES_ALL` flags).

Each rule has:
- `name` -- criterion display name
- `pattern` -- regex to search for in the user's code
- `required` -- `true` means the pattern must be found; `false` means it must be absent
- `weight` -- scoring weight (default 1)
- `hint` -- feedback message shown when the rule fails

Pass threshold: **70%** of weighted score.

### 2. VisualComparison (Code + Reference)

Same as UnitTest, but with an additional `referenceDescription` field that describes what the
expected UI output should look like. The user sees this description on the Challenge tab above
the code editor.

### 3. Quiz

Multiple-choice questions with a single correct answer per question. Answers are locked after
selection (no changing). Pass threshold: **70%** correct.

### 4. Checklist

Manual verification items the user checks off. Each item has a description and a hint. Pass
threshold: **100%** (all items must be checked).

### 5. Combined

Aggregates multiple validation types for a single challenge. For example, a challenge might
require both a code implementation (UnitTest) and knowledge questions (Quiz). All sub-validations
must pass for the combined result to pass.


## Adding New Challenges

### Step 1: Define the Challenge

Add a new `Challenge(...)` entry to the appropriate category file in
`feature/challenges/registry/`. Follow the existing pattern:

```kotlin
Challenge(
    id = "cat0_myfeature_junior",         // unique ID: cat{N}_{topic}_{difficulty}
    categoryId = "cat0",                   // parent category ID
    title = "My Feature Challenge",
    difficulty = Difficulty.JUNIOR,
    theoryContent = """
        Educational content here. Use triple backticks for code blocks:

        ```kotlin
        val example = "code"
        ```
    """.trimIndent(),
    requirements = listOf(
        "First requirement",
        "Second requirement",
    ),
    validationType = ValidationType.UnitTest(
        testClassName = "Cat0MyFeatureJuniorTest",
        codeStub = """
            // TODO: Implement the solution here
        """.trimIndent(),
        validationRules = listOf(
            CodeValidationRule(
                name = "Rule name",
                pattern = "regex_pattern",
                hint = "Feedback when this rule fails",
            ),
        ),
    ),
    hints = listOf("Optional hint for the learner"),
    relatedTopics = listOf("Topic1", "Topic2"),
)
```

### Step 2: Write Validation Rules

For UnitTest/VisualComparison, define regex rules that check for the key patterns in the
user's code. Guidelines:

- Use `\\s+` for required whitespace, `\\s*` for optional.
- Use `\\(` for literal parentheses.
- Target structural patterns (class declarations, function signatures, API calls), not
  exact formatting.
- Provide actionable hints that guide the learner toward the solution without giving it away.
- Use `required = false` for forbidden patterns (e.g., deprecated APIs the user should avoid).

### Step 3: Escape Dollar Signs

If your `codeStub` or `theoryContent` contains dollar signs (common in Kotlin string
templates), escape them as `${'$'}` inside triple-quoted strings to prevent Kotlin string
interpolation at compile time.

### Step 4: Build and Verify

```bash
./gradlew compileDebugKotlin
```

The project must compile with zero errors before submitting changes.


## Building

```bash
# Full debug build
./gradlew assembleDebug

# Compile check only (faster)
./gradlew compileDebugKotlin

# Run unit tests
./gradlew testDebugUnitTest

# Clean build
./gradlew clean assembleDebug
```

If the build fails with a JDK error, verify that `org.gradle.java.home` in `gradle.properties`
points to a valid JDK 21 installation.


## License

This project is for educational purposes. All challenge content is original.
