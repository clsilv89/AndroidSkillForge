package com.caiosilva.skillforge.feature.challenges.registry

import com.caiosilva.skillforge.core.model.Category
import com.caiosilva.skillforge.core.model.Challenge
import com.caiosilva.skillforge.core.model.ChecklistItem
import com.caiosilva.skillforge.core.model.Difficulty
import com.caiosilva.skillforge.core.model.QuizQuestion
import com.caiosilva.skillforge.core.model.CodeValidationRule
import com.caiosilva.skillforge.core.model.ValidationType

internal fun buildCategory4Full(): Category = Category(
    id = "cat4",
    title = "Jetpack Compose Fundamentals",
    description = "Compose internals, phases, state management, and recomposition optimization.",
    iconName = "compose_fundamentals",
    challenges = listOf(
        Challenge(
            id = "cat4_compiler_junior",
            categoryId = "cat4",
            title = "Compose Compiler Internals",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                The Compose compiler is a Kotlin compiler plugin that transforms functions annotated with @Composable into a form the Compose runtime can track and update efficiently. During compilation, every @Composable function receives additional parameters: a Composer object (the runtime interface) and a changed bitmask (an integer encoding which parameters have changed since the last call).

                The runtime uses a data structure called the slot table to persist UI state between recompositions. Internally the slot table is implemented as a gap buffer — a flat array split into two segments by a gap, allowing efficient insertion and deletion at the current cursor position. Groups, values, and nodes are written sequentially as the composition tree is traversed.

                Every @Composable call site generates a group in the slot table, keyed by source position. When recomposition occurs the runtime compares the incoming parameters against the stored values in the group. If all inputs are equal (using structural equality for @Stable types or referential equality otherwise), the group — and therefore the entire subtree — can be skipped without re-executing.

                Understanding the slot table is useful when diagnosing unexpected recompositions. The Layout Inspector in Android Studio can surface which composables were recomposed and how many times, giving visibility into what the compiler and runtime decided to skip or re-execute.
            """.trimIndent(),
            requirements = listOf(
                "Explain what additional parameters the Compose compiler injects into @Composable functions.",
                "Describe the slot table and its gap buffer implementation.",
                "Identify what a group represents in the slot table.",
                "Explain when the runtime skips recomposing a subtree."
            ),
            hints = listOf(
                "The Composer object is the bridge between the @Composable function and the runtime.",
                "A gap buffer allows O(1) sequential writes, which suits the top-down tree traversal pattern.",
                "Groups are identified by a key derived from the call-site position in source code."
            ),
            validationType = ValidationType.Quiz(
                questions = listOf(
                    QuizQuestion(
                        question = "What extra parameter does the Compose compiler inject into every @Composable function?",
                        options = listOf(
                            "A CoroutineScope for async work",
                            "A Composer object and a changed bitmask",
                            "A LifecycleOwner reference",
                            "A MutableState<Boolean> for visibility"
                        ),
                        correctIndex = 1,
                        explanation = "The compiler injects a Composer (runtime interface) and an integer changed bitmask encoding which parameters differ from the previous call."
                    ),
                    QuizQuestion(
                        question = "What data structure does the Compose runtime use to persist state between recompositions?",
                        options = listOf(
                            "A linked list of nodes",
                            "A hash map keyed by composable name",
                            "A slot table backed by a gap buffer",
                            "A stack of saved instance states"
                        ),
                        correctIndex = 2,
                        explanation = "The slot table is a flat array split into two segments by a gap, enabling efficient sequential reads and writes as the composition tree is traversed."
                    ),
                    QuizQuestion(
                        question = "What does the Compose runtime use to uniquely identify each call site in the slot table?",
                        options = listOf(
                            "The composable function name as a string",
                            "A hash of the composable's parameters",
                            "A source-position-derived key",
                            "A UUID generated at runtime"
                        ),
                        correctIndex = 2,
                        explanation = "The compiler encodes the source file and line position into a compile-time constant that becomes the group key, ensuring stable identity across recompositions."
                    ),
                    QuizQuestion(
                        question = "Under what condition does the Compose runtime skip recomposing a subtree?",
                        options = listOf(
                            "When the composable has no @Preview annotation",
                            "When all inputs to the composable are equal to their previously stored values",
                            "When the composable is inside a LazyColumn",
                            "When the composable does not call remember"
                        ),
                        correctIndex = 1,
                        explanation = "If all parameters are considered equal (structurally for @Stable types, referentially otherwise), the runtime skips the group entirely, avoiding re-execution of the entire subtree."
                    )
                )
            )
        ),
        Challenge(
            id = "cat4_compiler_intermediate",
            categoryId = "cat4",
            title = "Composable Functions",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                The `remember` API stores a value in the slot table so it survives recomposition. The lambda passed to `remember` is only invoked during the initial composition; on subsequent recompositions the stored value is returned directly. When `remember` receives keys, the stored value is invalidated and recalculated if any key changes:

                ```kotlin
                val filtered = remember(query) {
                    items.filter { it.contains(query) }
                }
                ```

                The `key` composable assigns an explicit identity to a subtree, overriding the default source-position key. This is critical in loops where items move, because without a stable key the runtime may reuse the wrong slot:

                ```kotlin
                items.forEach { item ->
                    key(item.id) {
                        ItemRow(item)
                    }
                }
                ```

                Composition is the initial pass that builds the slot table. Recomposition is a subsequent pass triggered by state changes that re-executes the affected composables and updates the table. It is important to distinguish between these two phases: side effects like `LaunchedEffect` are tied to composition lifetime, not recomposition.

                A composable function has no return value and no result visible outside the composition. It expresses UI structure as a side effect of the composition pass rather than as a value, which is why they cannot be called from non-composable contexts without a composition scope.
            """.trimIndent(),
            requirements = listOf(
                "Implement a composable that uses `remember` with keys to cache a filtered list.",
                "Use the `key` composable to give stable identity to items in a loop.",
                "Distinguish composition from recomposition in comments within the test.",
                "Verify that changing a key triggers recalculation of the remembered value."
            ),
            hints = listOf(
                "Pass the filter query as a key to `remember` so the cache invalidates automatically.",
                "Without `key`, items that shift position in a list may pick up the wrong remembered state.",
                "Recomposition re-executes the composable lambda but skips `remember` recalculation when keys are unchanged."
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.Quiz(
                        questions = listOf(
                            QuizQuestion(
                                question = "What happens when a key passed to `remember` changes?",
                                options = listOf(
                                    "The composable is removed from the tree permanently",
                                    "The stored value is discarded and the calculation lambda runs again",
                                    "The entire activity is recreated",
                                    "Nothing; keys only affect LazyColumn items"
                                ),
                                correctIndex = 1,
                                explanation = "When any key changes, remember invalidates its stored slot and re-executes the calculation lambda to produce a fresh value."
                            ),
                            QuizQuestion(
                                question = "What is the primary purpose of the `key` composable?",
                                options = listOf(
                                    "To mark a composable as a performance-critical section",
                                    "To assign an explicit, stable identity to a subtree overriding the source-position key",
                                    "To force a composable to always recompose",
                                    "To provide a key for saving instance state"
                                ),
                                correctIndex = 1,
                                explanation = "The `key` composable wraps a subtree with a caller-supplied key, so the runtime can correctly track items that change position in a list."
                            ),
                            QuizQuestion(
                                question = "Why can @Composable functions not be called from regular (non-composable) functions?",
                                options = listOf(
                                    "They are annotated with @RestrictTo",
                                    "They require a Composer parameter that is only available within a composition scope",
                                    "They are compiled to a different JVM class format",
                                    "They always run on a background thread"
                                ),
                                correctIndex = 1,
                                explanation = "The compiler injects a Composer parameter that must be passed through the call chain from an active composition. Calling a composable outside that chain means no Composer is available."
                            )
                        )
                    ),
                    ValidationType.UnitTest(
                        testClassName = "Cat4CompilerIntermediateTest",
                        codeStub = """
                            @Composable
                            fun FilteredList(items: List<String>, query: String) {
                                val filtered = remember(query) {
                                    // TODO: filter items by query
                                    emptyList<String>()
                                }
                                LazyColumn {
                                    items(
                                        items = filtered,
                                        key = { it },
                                    ) { item ->
                                        // TODO: render each item
                                    }
                                }
                            }
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "remember with key",
                                pattern = "remember\\s*\\(",
                                hint = "Use remember(key) { ... } to cache the filtered list and invalidate it when the key changes.",
                            ),
                            CodeValidationRule(
                                name = "key composable or items key param",
                                pattern = "key\\s*[={\\(]",
                                hint = "Supply a stable key so items retain their slot-table identity across list changes.",
                            ),
                            CodeValidationRule(
                                name = "filter call",
                                pattern = "\\.filter\\s*\\{",
                                hint = "Filter the list inside the remember lambda.",
                            ),
                            CodeValidationRule(
                                name = "LazyColumn",
                                pattern = "LazyColumn\\s*\\{",
                                hint = "Render the filtered list with LazyColumn.",
                            ),
                        ),
                    )
                )
            )
        ),
        Challenge(
            id = "cat4_compiler_advanced",
            categoryId = "cat4",
            title = "Custom CompositionLocal",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                `CompositionLocal` provides a way to pass data implicitly through the composition tree without threading it explicitly through every composable's parameter list. This is appropriate for cross-cutting concerns like theming, locale, or a scoped dependency that many composables need.

                There are two factory functions: `compositionLocalOf` and `staticCompositionLocalOf`. The difference is performance-critical. When a `compositionLocalOf` value changes, only composables that read that local are invalidated. When a `staticCompositionLocalOf` value changes, the entire content lambda of the `CompositionLocalProvider` is recomposed, regardless of which composables actually read the value:

                ```kotlin
                val LocalTheme = staticCompositionLocalOf<AppTheme> {
                    error("No AppTheme provided")
                }

                val LocalUser = compositionLocalOf<User?> { null }
                ```

                Use `staticCompositionLocalOf` for values that rarely or never change (like a theme object or a fixed configuration). Use `compositionLocalOf` for values that change during the lifetime of the composition (like the currently logged-in user or a scroll state).

                Providing a value is done with `CompositionLocalProvider`:

                ```kotlin
                CompositionLocalProvider(LocalUser provides currentUser) {
                    ProfileScreen()
                }
                ```

                Reading the value inside a composable uses the `current` property. Reading a `CompositionLocal` registers the composable as a consumer, which is how the runtime knows to invalidate it when the value changes.
            """.trimIndent(),
            requirements = listOf(
                "Create a custom `CompositionLocal` using both `compositionLocalOf` and `staticCompositionLocalOf`.",
                "Demonstrate the invalidation difference between the two in a test or sample.",
                "Provide a value using `CompositionLocalProvider` and read it with `.current`.",
                "Document in comments which factory to choose based on value change frequency.",
                "Handle the missing-provider case with a meaningful error in the default factory."
            ),
            hints = listOf(
                "If a value is only set once at the app root and never changes, prefer `staticCompositionLocalOf` to avoid tracking overhead.",
                "Passing `error(...)` as the default lambda gives a clear message if the local is read outside a provider.",
                "Reading `.current` inside a composable is what registers the consumer relationship."
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat4CompilerAdvancedTest",
                codeStub = """
                    // TODO: Define a CompositionLocal using compositionLocalOf
                    val LocalUser = compositionLocalOf<User?> { null }

                    // TODO: Define a CompositionLocal using staticCompositionLocalOf
                    val LocalAppTheme = staticCompositionLocalOf<AppTheme> {
                        error("No AppTheme provided — wrap with CompositionLocalProvider")
                    }

                    @Composable
                    fun AppContent(user: User?, theme: AppTheme) {
                        CompositionLocalProvider(
                            LocalUser provides user,
                            LocalAppTheme provides theme,
                        ) {
                            // TODO: Read values with .current and render UI
                        }
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "compositionLocalOf usage",
                        pattern = "compositionLocalOf\\s*[<{]",
                        hint = "Use compositionLocalOf for values that can change during the composition lifetime.",
                    ),
                    CodeValidationRule(
                        name = "staticCompositionLocalOf usage",
                        pattern = "staticCompositionLocalOf\\s*[<{]",
                        hint = "Use staticCompositionLocalOf for values that rarely or never change.",
                    ),
                    CodeValidationRule(
                        name = "CompositionLocalProvider",
                        pattern = "CompositionLocalProvider\\s*\\(",
                        hint = "Provide values with CompositionLocalProvider before composables that read them.",
                    ),
                    CodeValidationRule(
                        name = ".current read",
                        pattern = "\\.current",
                        hint = "Read the local value using the .current property inside a composable.",
                    ),
                    CodeValidationRule(
                        name = "error default for static local",
                        pattern = "error\\s*\\(",
                        hint = "Provide a meaningful error in the default factory of staticCompositionLocalOf so missing providers are caught early.",
                    ),
                ),
            )
        ),
        Challenge(
            id = "cat4_compiler_expert",
            categoryId = "cat4",
            title = "Compose Performance Analysis",
            difficulty = Difficulty.EXPERT,
            theoryContent = """
                The Compose compiler can emit metrics and reports when you pass specific arguments to the Kotlin compiler plugin. These reports reveal which functions are restartable, which are skippable, and which classes are considered stable or unstable. Enabling them in your build:

                ```kotlin
                composeOptions {
                    kotlinCompilerExtensionVersion = "..."
                }

                tasks.withType<KotlinCompile>().configureEach {
                    compilerOptions {
                        freeCompilerArgs.addAll(
                            "-P", "plugin:androidx.compose.compiler.plugins.kotlin:reportsDestination=${'$'}{buildDir}/compose_reports",
                            "-P", "plugin:androidx.compose.compiler.plugins.kotlin:metricsDestination=${'$'}{buildDir}/compose_metrics"
                        )
                    }
                }
                ```

                A function is skippable if and only if all of its parameters are stable. A class is stable if all its public properties are stable and it is a `val` property or an `@Stable`/`@Immutable` annotated type. The generated `*-composables.txt` report lists each composable with its restartable/skippable status and the stability of each parameter.

                Baseline profiles accelerate startup by pre-compiling critical code paths into machine code before the user interacts with the app. For Compose-heavy screens, including the composable call graph in the baseline profile dramatically reduces jank during first render.

                The Layout Inspector in Android Studio provides a live view of recomposition counts per composable. A composable recomposing more than expected almost always means either an unstable parameter type or a lambda capturing a non-stable value. Fixing these issues requires annotating value classes with `@Stable` or `@Immutable`, or wrapping lambdas in `remember`.
            """.trimIndent(),
            requirements = listOf(
                "Configure the Compose compiler to emit metrics and reports to a build directory.",
                "Interpret a compiler report to identify which composables are not skippable and why.",
                "Annotate at least one data class with `@Stable` and verify it appears as stable in the report.",
                "Explain the relationship between baseline profiles and Compose startup performance.",
                "Use Layout Inspector recomposition counts to identify and fix an over-recomposing composable."
            ),
            hints = listOf(
                "The `*-classes.txt` report shows stability inference results for your project's classes.",
                "A lambda that captures a var or an unstable type will prevent the parent composable from being skippable.",
                "Baseline profiles can be generated with the Macrobenchmark library and committed to the repository as `baseline-prof.txt`."
            ),
            validationType = ValidationType.Checklist(
                items = listOf(
                    ChecklistItem(description = "Enable compiler metrics and reports in the Gradle build script.", hint = ""),
                    ChecklistItem(description = "Read the generated report and list composables marked as non-skippable.", hint = ""),
                    ChecklistItem(description = "Annotate a data class with @Stable and confirm the report changes.", hint = ""),
                    ChecklistItem(description = "Generate or reference a baseline profile that includes Compose screen paths.", hint = ""),
                    ChecklistItem(description = "Use Layout Inspector to find and fix a composable with an unexpectedly high recomposition count.", hint = "")
                )
            )
        ),
        Challenge(
            id = "cat4_phases_junior",
            categoryId = "cat4",
            title = "Three Phases of Compose",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                Every frame rendered by Jetpack Compose goes through three sequential phases: Composition, Layout, and Drawing.

                In the Composition phase, the runtime executes @Composable functions to determine what UI elements should exist. The slot table is updated to reflect the current state of the tree. This phase produces a tree of LayoutNode objects but does not yet know their sizes or positions.

                In the Layout phase, each LayoutNode measures itself given constraints from its parent, then determines the positions of its children. Compose uses a single-pass measurement model: each node is measured exactly once. A parent passes a `Constraints` object (min/max width and height) to each child, which returns a `Placeable` with a concrete size. The parent then places each Placeable at a specific offset.

                In the Drawing phase, each LayoutNode records draw calls onto a canvas. Compose uses a display list model: draw operations are recorded rather than executed immediately, allowing the system to replay them efficiently when only portions of the screen need updating.

                Understanding these phases matters for performance. State reads in different phases have different scopes of invalidation. A state read during Composition invalidates the composable; a state read during Layout only triggers a layout pass; a state read during Drawing only triggers a draw pass. Reading state in the narrowest phase possible minimizes the work done on each frame.
            """.trimIndent(),
            requirements = listOf(
                "Name and describe the three phases of a Compose frame.",
                "Explain the single-pass measurement model used in the Layout phase.",
                "Identify which phase is invalidated by a state read in each phase.",
                "Explain why reading state in Drawing is cheaper than reading it in Composition."
            ),
            hints = listOf(
                "Think of the three phases as: what exists, how big and where, and what it looks like.",
                "Single-pass measurement means no child is measured more than once per frame.",
                "A state read in Drawing only redraws the affected region without re-executing @Composable functions."
            ),
            validationType = ValidationType.Quiz(
                questions = listOf(
                    QuizQuestion(
                        question = "In which phase does the Compose runtime execute @Composable functions and update the slot table?",
                        options = listOf(
                            "Layout",
                            "Drawing",
                            "Composition",
                            "Measurement"
                        ),
                        correctIndex = 2,
                        explanation = "Composition is the phase where @Composable functions run and the slot table is built or updated to reflect the current UI structure."
                    ),
                    QuizQuestion(
                        question = "What does the single-pass measurement model guarantee in the Layout phase?",
                        options = listOf(
                            "Each node is drawn exactly once per second",
                            "Each node is measured exactly once per frame",
                            "Layout always happens before Composition",
                            "Child nodes always have fixed sizes"
                        ),
                        correctIndex = 1,
                        explanation = "Compose forbids remeasuring a child node, which guarantees O(n) layout complexity relative to the tree size."
                    ),
                    QuizQuestion(
                        question = "A state variable is read inside a `Modifier.drawBehind` lambda. Which phase is invalidated when that state changes?",
                        options = listOf(
                            "Composition and Layout and Drawing",
                            "Layout and Drawing only",
                            "Drawing only",
                            "Composition only"
                        ),
                        correctIndex = 2,
                        explanation = "State reads are scoped to the phase in which they occur. Reading state in a draw lambda only invalidates the drawing phase, avoiding unnecessary composition and layout work."
                    ),
                    QuizQuestion(
                        question = "What does the Drawing phase record onto a canvas?",
                        options = listOf(
                            "Composable function return values",
                            "A list of LayoutNode measurements",
                            "A display list of draw operations",
                            "The full slot table contents"
                        ),
                        correctIndex = 2,
                        explanation = "Draw operations are recorded into a display list so the system can replay them efficiently without re-executing @Composable functions."
                    )
                )
            )
        ),
        Challenge(
            id = "cat4_phases_intermediate",
            categoryId = "cat4",
            title = "Custom Layout with MeasurePolicy",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                Compose provides a `Layout` composable that lets you implement custom measurement and placement logic by supplying a `MeasurePolicy`. This is the escape hatch for cases where the built-in layout composables (`Row`, `Column`, `Box`) do not satisfy your requirements.

                A `MeasurePolicy` has a single method, `measure`, which receives a list of `Measurable` objects (one per child) and a `Constraints` object from the parent:

                ```kotlin
                Layout(content = { /* children */ }) { measurables, constraints ->
                    val placeables = measurables.map { it.measure(constraints) }
                    val width = placeables.maxOf { it.width }
                    val height = placeables.sumOf { it.height }
                    layout(width, height) {
                        var y = 0
                        placeables.forEach { placeable ->
                            placeable.placeRelative(x = 0, y = y)
                            y += placeable.height
                        }
                    }
                }
                ```

                The `layout(width, height)` call declares the size of the current layout node and provides a `Placeable.PlacementScope` in which you call `placeRelative` or `place` on each Placeable. `placeRelative` respects layout direction (RTL/LTR), while `place` uses absolute coordinates.

                Custom layouts are also the mechanism behind intrinsic measurements. If you need a parent to query a child's preferred size before committing to a measurement, you implement `minIntrinsicWidth`, `maxIntrinsicWidth`, `minIntrinsicHeight`, and `maxIntrinsicHeight` in the policy. These methods must never trigger actual measurement, only estimate it.
            """.trimIndent(),
            requirements = listOf(
                "Implement a custom `Layout` composable that stacks children vertically with equal spacing between them.",
                "Use `MeasurePolicy` explicitly rather than the trailing lambda shorthand.",
                "Handle the case where the available width is constrained by the parent.",
                "Verify placement coordinates in the provided unit test."
            ),
            hints = listOf(
                "Measure all children first, then calculate total height before calling `layout`.",
                "`placeRelative` is preferred over `place` because it automatically mirrors placement in RTL locales.",
                "The spacing between items should be applied between items only, not before the first or after the last."
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.UnitTest(
                        testClassName = "Cat4PhasesIntermediateTest",
                        codeStub = """
                            @Composable
                            fun EvenlySpacedColumn(
                                modifier: Modifier = Modifier,
                                spacing: Dp = 8.dp,
                                content: @Composable () -> Unit,
                            ) {
                                Layout(
                                    content = content,
                                    modifier = modifier,
                                ) { measurables, constraints ->
                                    // TODO: Measure children and place them vertically
                                    // with equal spacing between items (not before first or after last)
                                    layout(0, 0) {}
                                }
                            }
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "Layout composable",
                                pattern = "Layout\\s*\\(",
                                hint = "Use the Layout composable to implement custom measurement and placement.",
                            ),
                            CodeValidationRule(
                                name = "measurables.map measure",
                                pattern = "measurables\\.map\\s*\\{.*\\.measure\\s*\\(",
                                hint = "Measure all children by calling measurable.measure(constraints) for each.",
                            ),
                            CodeValidationRule(
                                name = "layout call",
                                pattern = "layout\\s*\\(\\s*\\w",
                                hint = "Declare the layout node size with layout(width, height) { ... }.",
                            ),
                            CodeValidationRule(
                                name = "placeRelative call",
                                pattern = "placeRelative\\s*\\(",
                                hint = "Use placeRelative to respect RTL layout direction when placing children.",
                            ),
                            CodeValidationRule(
                                name = "spacing applied between items",
                                pattern = "spacing|\\+\\s*\\w+\\.height",
                                hint = "Accumulate the y offset by adding each child's height plus the spacing value.",
                            ),
                        ),
                    ),
                    ValidationType.VisualComparison(
                        expectedComposableName = "Cat4PhasesIntermediateExpected",
                        codeStub = """
                            @Composable
                            fun EvenlySpacedColumnPreview() {
                                // TODO: Render an EvenlySpacedColumn with several Text items
                                // to verify equal spacing between each child
                            }
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "EvenlySpacedColumn used",
                                pattern = "EvenlySpacedColumn\\s*\\(",
                                hint = "Use the EvenlySpacedColumn composable in the preview.",
                            ),
                            CodeValidationRule(
                                name = "multiple children",
                                pattern = "Text\\s*\\(",
                                hint = "Add at least two Text composables as children to demonstrate spacing.",
                            ),
                        ),
                        referenceDescription = "A vertical column where each child is evenly spaced from the next. Spacing appears only between items, not before the first or after the last.",
                    )
                )
            )
        ),
        Challenge(
            id = "cat4_phases_advanced",
            categoryId = "cat4",
            title = "Custom Drawing with Canvas",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                The `Canvas` composable and `Modifier.drawBehind` / `Modifier.drawWithContent` provide access to a `DrawScope` where you can issue 2D drawing commands. Unlike the View system's `onDraw`, these APIs are declarative: you describe what to draw and the framework decides when to replay the display list.

                `DrawScope` exposes the current drawing area via `size` and provides methods like `drawCircle`, `drawRect`, `drawLine`, `drawPath`, and `drawText` (via a `TextMeasurer`). Colors, strokes, and paints are expressed as Compose `Color`, `Stroke`, and `Paint` objects:

                ```kotlin
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension / 2f
                    drawCircle(
                        color = Color.Blue,
                        radius = radius,
                        center = center
                    )
                    drawLine(
                        color = Color.Red,
                        start = Offset(0f, center.y),
                        end = Offset(size.width, center.y),
                        strokeWidth = 4.dp.toPx()
                    )
                }
                ```

                `Modifier.drawBehind` runs your drawing code behind the composable's content, while `Modifier.drawWithContent` lets you interleave your drawing with the composable's own draw pass using `drawContent()`. The latter is useful for effects like overlaying a gradient or a debug bounding box on top of existing content.

                For complex paths, `Path` allows constructing shapes with `moveTo`, `lineTo`, `cubicTo`, and `arcTo`. Animated drawings combine `Canvas` with `Animatable` or `animateFloatAsState`, updating a state value that is read inside the DrawScope.
            """.trimIndent(),
            requirements = listOf(
                "Create a composable that draws a custom shape using `Path` inside a `Canvas`.",
                "Apply a `Modifier.drawBehind` to add a shadow-like effect behind a `Text` composable.",
                "Animate a property (e.g., an arc sweep angle) using `animateFloatAsState` and read it inside the DrawScope.",
                "Use `size` and `center` from `DrawScope` to make the drawing scale correctly with the composable's size."
            ),
            hints = listOf(
                "Converting dp to pixels inside DrawScope uses the `Dp.toPx()` extension, which is available via `DrawScope`'s `Density` context.",
                "`Modifier.drawBehind` is more efficient than wrapping in a `Canvas` when you only need to draw behind existing content.",
                "Reading an `Animatable` value inside the DrawScope lambda re-registers the draw-phase state read, so only the drawing phase replays on each animation tick."
            ),
            validationType = ValidationType.VisualComparison(
                expectedComposableName = "Cat4PhasesAdvancedExpected",
                codeStub = """
                    @Composable
                    fun AnimatedArcCanvas(modifier: Modifier = Modifier) {
                        val sweepAngle by animateFloatAsState(
                            targetValue = 270f,
                            animationSpec = tween(durationMillis = 1000),
                            label = "sweep_angle",
                        )
                        Canvas(modifier = modifier) {
                            // TODO: Draw a custom shape using Path
                            // TODO: Draw a shadow-like effect with drawBehind or drawCircle
                            // TODO: Draw an animated arc using sweepAngle and DrawScope.drawArc
                        }
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "Canvas composable",
                        pattern = "Canvas\\s*\\(",
                        hint = "Use the Canvas composable or Modifier.drawBehind to access a DrawScope.",
                    ),
                    CodeValidationRule(
                        name = "Path usage",
                        pattern = "Path\\s*\\(\\s*\\)|val\\s+\\w+\\s*=\\s*Path\\s*\\(",
                        hint = "Construct a Path and use moveTo/lineTo/cubicTo to define a custom shape.",
                    ),
                    CodeValidationRule(
                        name = "animateFloatAsState",
                        pattern = "animateFloatAsState\\s*\\(",
                        hint = "Animate the arc sweep angle using animateFloatAsState.",
                    ),
                    CodeValidationRule(
                        name = "drawArc or drawPath",
                        pattern = "drawArc\\s*\\(|drawPath\\s*\\(",
                        hint = "Issue drawArc or drawPath inside the DrawScope to render the animated shape.",
                    ),
                    CodeValidationRule(
                        name = "size or center usage",
                        pattern = "size\\.|center\\.",
                        hint = "Use size.minDimension or center from DrawScope so the drawing scales with the composable.",
                    ),
                ),
                referenceDescription = "A canvas that draws a custom Path shape and an animated arc whose sweep angle increases from 0 to 270 degrees. The drawing scales proportionally with the composable size.",
            )
        ),
        Challenge(
            id = "cat4_phases_expert",
            categoryId = "cat4",
            title = "Phase Skipping Optimization",
            difficulty = Difficulty.EXPERT,
            theoryContent = """
                `graphicsLayer` is a `Modifier` that hoists rendering into a separate hardware layer. Mutations to the layer's properties (translation, scale, rotation, alpha) are applied directly on the render thread without triggering recomposition or re-layout. This is the key mechanism behind Compose animation performance:

                ```kotlin
                val alpha by animateFloatAsState(if (visible) 1f else 0f)
                Box(
                    modifier = Modifier.graphicsLayer { this.alpha = alpha }
                )
                ```

                Because `graphicsLayer` reads `alpha` in the drawing phase, the state read is scoped there. The composable function is not re-executed and layout is not recalculated; only the layer's transform matrix is updated. This is significantly cheaper than an `if` block that removes the composable from the tree.

                `Modifier.drawBehind` has the same phase-scoping benefit for custom drawing. State read inside the lambda is a drawing-phase read, so changes to that state only trigger a redraw, not a recomposition.

                For layout-phase optimization, `Modifier.layout` allows modifying a composable's measurement and placement without triggering recomposition:

                ```kotlin
                Modifier.layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    layout(placeable.width, placeable.height) {
                        placeable.placeRelative(offsetX.roundToInt(), 0)
                    }
                }
                ```

                If `offsetX` is a state variable read inside `Modifier.layout`, only the layout phase reruns when it changes. The goal in performance-critical animations is to push state reads as late in the frame pipeline as possible.
            """.trimIndent(),
            requirements = listOf(
                "Demonstrate a fade animation using `graphicsLayer` that does not trigger recomposition.",
                "Use `Modifier.drawBehind` with a state variable to draw a dynamic indicator that updates without recomposing.",
                "Use `Modifier.layout` to animate a horizontal offset without recomposing the wrapped composable.",
                "Verify using Layout Inspector that recomposition counts do not increase during the animations."
            ),
            hints = listOf(
                "Capture the animated value outside `graphicsLayer` but read it inside the lambda so the read is phase-scoped to drawing.",
                "The distinction between a state read at composable scope versus inside a modifier lambda is exactly the phase distinction.",
                "`Modifier.layout` is also useful for implementing parallax effects where the offset depends on a scroll position."
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.Quiz(
                        questions = listOf(
                            QuizQuestion(
                                question = "Why does mutating a `graphicsLayer` property not trigger recomposition?",
                                options = listOf(
                                    "Because graphicsLayer uses a separate ViewModel",
                                    "Because the property mutation happens on the render thread without re-executing @Composable functions",
                                    "Because graphicsLayer is outside the composition tree",
                                    "Because mutations are batched and applied after the next commit"
                                ),
                                correctIndex = 1,
                                explanation = "graphicsLayer properties are applied directly on the render thread by mutating the layer's transform matrix, bypassing the composition and layout phases entirely."
                            ),
                            QuizQuestion(
                                question = "A state variable is read inside a `Modifier.layout` lambda. Which phases are invalidated when the state changes?",
                                options = listOf(
                                    "Composition, Layout, and Drawing",
                                    "Layout and Drawing only",
                                    "Drawing only",
                                    "Composition only"
                                ),
                                correctIndex = 1,
                                explanation = "State reads in `Modifier.layout` are scoped to the layout phase and below, so only layout and drawing are invalidated. Composition is not re-executed."
                            ),
                            QuizQuestion(
                                question = "What is the main advantage of using `graphicsLayer { alpha = ... }` over an `if (visible)` block for fade animations?",
                                options = listOf(
                                    "graphicsLayer supports more animation curves",
                                    "graphicsLayer avoids adding the composable to the slot table",
                                    "graphicsLayer applies the alpha on the render thread without recomposition or re-layout",
                                    "graphicsLayer automatically batches multiple property changes"
                                ),
                                correctIndex = 2,
                                explanation = "An `if` block removes and re-adds the composable from the tree (triggering composition and layout), while graphicsLayer only updates the layer transform on the render thread."
                            )
                        )
                    ),
                    ValidationType.Checklist(
                        items = listOf(
                            ChecklistItem(description = "Implement a fade animation using graphicsLayer and confirm recomposition count stays at zero during the animation.", hint = ""),
                            ChecklistItem(description = "Implement a Modifier.drawBehind indicator driven by a state variable and confirm only the draw phase runs on state changes.", hint = ""),
                            ChecklistItem(description = "Implement a Modifier.layout horizontal offset animation and confirm layout-only invalidation.", hint = ""),
                            ChecklistItem(description = "Document in a comment above each modifier which phase(s) are invalidated by its state reads.", hint = "")
                        )
                    )
                )
            )
        ),
        Challenge(
            id = "cat4_state_junior",
            categoryId = "cat4",
            title = "remember and mutableStateOf",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                State in Compose is represented by `State<T>` objects. When the runtime reads a `State<T>` value inside a @Composable function, it registers the composable as an observer. Any write to that state triggers recomposition of every composable that read it.

                `mutableStateOf` creates a `MutableState<T>`:

                ```kotlin
                var count by mutableStateOf(0)
                ```

                Without `remember`, the state object is recreated on every recomposition, losing its value. `remember` stores the object in the slot table so it survives:

                ```kotlin
                var count by remember { mutableStateOf(0) }
                ```

                State hoisting is the pattern of moving state ownership up the composable hierarchy so that a stateless child receives current values and callbacks as parameters:

                ```kotlin
                @Composable
                fun Counter(count: Int, onIncrement: () -> Unit) {
                    Button(onClick = onIncrement) {
                        Text("Count: ${'$'}{count}")
                    }
                }

                @Composable
                fun CounterScreen() {
                    var count by remember { mutableStateOf(0) }
                    Counter(count = count, onIncrement = { count++ })
                }
                ```

                Stateless composables are easier to test, preview, and reuse because their behavior is fully determined by their parameters.
            """.trimIndent(),
            requirements = listOf(
                "Create a stateless `Counter` composable that accepts `count` and `onIncrement` parameters.",
                "Create a `CounterScreen` composable that owns the state with `remember { mutableStateOf(0) }`.",
                "Write a Compose test that verifies the counter increments correctly.",
                "Add a `@Preview` showing both initial state and an incremented state."
            ),
            hints = listOf(
                "Use `by` delegation with `mutableStateOf` to avoid writing `.value` everywhere.",
                "Stateless composables accept values and lambdas; they never own state internally.",
                "In a Compose test, use `performClick()` and `assertTextContains()` to verify behavior."
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.UnitTest(
                        testClassName = "Cat4StateJuniorTest",
                        codeStub = """
                            @Composable
                            fun Counter(
                                count: Int,
                                onIncrement: () -> Unit,
                                modifier: Modifier = Modifier,
                            ) {
                                // TODO: Display the current count and a button that calls onIncrement
                            }

                            @Composable
                            fun CounterScreen(modifier: Modifier = Modifier) {
                                var count by remember { mutableStateOf(0) }
                                // TODO: Hoist state — pass count and onIncrement to Counter
                            }
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "stateless Counter composable",
                                pattern = "fun\\s+Counter\\s*\\(",
                                hint = "Define a Counter composable that accepts count: Int and onIncrement: () -> Unit.",
                            ),
                            CodeValidationRule(
                                name = "mutableStateOf in CounterScreen",
                                pattern = "mutableStateOf\\s*\\(\\s*0\\s*\\)",
                                hint = "Own the state in CounterScreen using remember { mutableStateOf(0) }.",
                            ),
                            CodeValidationRule(
                                name = "remember usage",
                                pattern = "remember\\s*\\{",
                                hint = "Wrap mutableStateOf in remember so the state survives recomposition.",
                            ),
                            CodeValidationRule(
                                name = "Button with onClick",
                                pattern = "Button\\s*\\(\\s*onClick",
                                hint = "Place a Button in Counter that invokes onIncrement when clicked.",
                            ),
                        ),
                    ),
                    ValidationType.VisualComparison(
                        expectedComposableName = "Cat4StateJuniorExpected",
                        codeStub = """
                            @Composable
                            fun CounterPreview() {
                                // TODO: Render CounterScreen inside your app theme for a visual preview
                            }
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "CounterScreen rendered",
                                pattern = "CounterScreen\\s*\\(",
                                hint = "Call CounterScreen in the preview composable.",
                            ),
                            CodeValidationRule(
                                name = "count displayed as text",
                                pattern = "Text\\s*\\(",
                                hint = "Display the count value with a Text composable.",
                            ),
                        ),
                        referenceDescription = "A counter screen with a centered count label and an increment button below it. The count increases by one on each tap.",
                    )
                )
            )
        ),
        Challenge(
            id = "cat4_state_intermediate",
            categoryId = "cat4",
            title = "UDF with ViewModel + StateFlow",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                The Unidirectional Data Flow (UDF) pattern in Compose means: state flows down, events flow up. A ViewModel holds the authoritative state as a `StateFlow<UiState>`, exposes it to composables, and receives user intent as function calls that return `Unit`.

                ```kotlin
                data class LoginUiState(
                    val email: String = "",
                    val password: String = "",
                    val isLoading: Boolean = false,
                    val error: String? = null
                )

                @HiltViewModel
                class LoginViewModel @Inject constructor(
                    private val authRepository: AuthRepository
                ) : ViewModel() {

                    private val _uiState = MutableStateFlow(LoginUiState())
                    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

                    fun onEmailChange(email: String) {
                        _uiState.update { it.copy(email = email) }
                    }

                    fun onLoginClick() {
                        viewModelScope.launch {
                            _uiState.update { it.copy(isLoading = true) }
                        }
                    }
                }
                ```

                In the composable, collect the StateFlow with `collectAsStateWithLifecycle()` (from `lifecycle-runtime-compose`). This extension respects the lifecycle state, pausing collection when the UI is in the background:

                ```kotlin
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                ```

                Never use `collectAsState()` in production Compose code because it does not stop collection when the app goes to the background, wasting resources and potentially causing issues with side effects.
            """.trimIndent(),
            requirements = listOf(
                "Implement a `LoginViewModel` with a `StateFlow<LoginUiState>` following UDF.",
                "Collect the state in a composable using `collectAsStateWithLifecycle()`.",
                "Handle loading, success, and error states in the UiState sealed hierarchy.",
                "Write a ViewModel unit test using Turbine to verify state transitions."
            ),
            hints = listOf(
                "Use `_uiState.update { it.copy(...) }` for thread-safe atomic updates to the StateFlow.",
                "`collectAsStateWithLifecycle` requires the `androidx.lifecycle:lifecycle-runtime-compose` dependency.",
                "In ViewModel tests, use `TestDispatcher` and `runTest` to control coroutine execution."
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat4StateIntermediateTest",
                codeStub = """
                    data class LoginUiState(
                        val email: String = "",
                        val password: String = "",
                        val isLoading: Boolean = false,
                        val error: String? = null,
                    )

                    @HiltViewModel
                    class LoginViewModel @Inject constructor(
                        private val authRepository: AuthRepository,
                    ) : ViewModel() {

                        private val _uiState = MutableStateFlow(LoginUiState())
                        val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

                        fun onEmailChange(email: String) {
                            // TODO: Update state with the new email
                        }

                        fun onPasswordChange(password: String) {
                            // TODO: Update state with the new password
                        }

                        fun onLoginClick() {
                            // TODO: Set isLoading true, call authRepository, handle success/error
                        }
                    }

                    @Composable
                    fun LoginScreen(
                        viewModel: LoginViewModel = hiltViewModel(),
                    ) {
                        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                        // TODO: Render login fields and wire events to ViewModel
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "StateFlow uiState",
                        pattern = "StateFlow<\\w+UiState>",
                        hint = "Expose uiState as StateFlow<LoginUiState> via asStateFlow().",
                    ),
                    CodeValidationRule(
                        name = "MutableStateFlow",
                        pattern = "MutableStateFlow\\s*\\(",
                        hint = "Back the public StateFlow with a private MutableStateFlow.",
                    ),
                    CodeValidationRule(
                        name = "collectAsStateWithLifecycle",
                        pattern = "collectAsStateWithLifecycle\\s*\\(",
                        hint = "Collect the StateFlow in the composable with collectAsStateWithLifecycle(), not collectAsState().",
                    ),
                    CodeValidationRule(
                        name = "_uiState.update usage",
                        pattern = "_uiState\\.update\\s*\\{",
                        hint = "Use _uiState.update { it.copy(...) } for atomic, thread-safe state updates.",
                    ),
                    CodeValidationRule(
                        name = "isLoading state handled",
                        pattern = "isLoading",
                        hint = "Set isLoading = true at the start of the login operation and false when it completes.",
                    ),
                ),
            )
        ),
        Challenge(
            id = "cat4_state_advanced",
            categoryId = "cat4",
            title = "derivedStateOf and snapshotFlow",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                `derivedStateOf` creates a `State<T>` whose value is computed from other state objects. It is used to avoid unnecessary recompositions when the derived value does not change even though its inputs do:

                ```kotlin
                val lazyListState = rememberLazyListState()
                val showScrollToTop by remember {
                    derivedStateOf { lazyListState.firstVisibleItemIndex > 0 }
                }
                ```

                Without `derivedStateOf`, reading `lazyListState.firstVisibleItemIndex` directly in a composable would recompose that composable on every scroll pixel. With `derivedStateOf`, the composable only recomposes when `showScrollToTop` transitions between `true` and `false`.

                `snapshotFlow` converts Compose state into a Kotlin `Flow`. It runs a block in a snapshot and emits a new value whenever the snapshot state read inside the block changes. This creates a bridge from the Compose snapshot system to the Flow/coroutine world:

                ```kotlin
                LaunchedEffect(lazyListState) {
                    snapshotFlow { lazyListState.firstVisibleItemIndex }
                        .distinctUntilChanged()
                        .collect { index ->
                            analyticsTracker.trackScrollPosition(index)
                        }
                }
                ```

                `snapshotFlow` is the preferred way to observe Compose state from outside the composition (e.g., in a ViewModel or a `LaunchedEffect`). It respects the snapshot isolation model, ensuring consistent reads within each emission.
            """.trimIndent(),
            requirements = listOf(
                "Use `derivedStateOf` to compute a boolean that shows a scroll-to-top button only after scrolling past 3 items.",
                "Use `snapshotFlow` inside a `LaunchedEffect` to log scroll position changes to a provided `AnalyticsTracker`.",
                "Write a test that verifies `derivedStateOf` does not cause recomposition when the derived value is unchanged.",
                "Explain in comments why `distinctUntilChanged` is redundant when using `snapshotFlow` for boolean flags but useful for integer indices."
            ),
            hints = listOf(
                "Wrap the `derivedStateOf` in `remember` so it survives recomposition.",
                "`snapshotFlow` automatically emits a new value when any state read inside its block changes.",
                "For boolean flags, `snapshotFlow` already deduplicates because it only emits when the observed state changes — but explicitly adding `distinctUntilChanged` makes the intent clear for reviewers."
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.UnitTest(
                        testClassName = "Cat4StateAdvancedTest",
                        codeStub = """
                            @Composable
                            fun ScrollToTopButton(modifier: Modifier = Modifier) {
                                val lazyListState = rememberLazyListState()
                                val showScrollToTop by remember {
                                    // TODO: Use derivedStateOf to show the button only after 3 items scrolled past
                                    derivedStateOf { false }
                                }

                                LaunchedEffect(lazyListState) {
                                    snapshotFlow { lazyListState.firstVisibleItemIndex }
                                        .distinctUntilChanged()
                                        .collect { index ->
                                            // TODO: Log scroll position to analyticsTracker
                                        }
                                }

                                LazyColumn(state = lazyListState, modifier = modifier) {
                                    // TODO: Render list items
                                }

                                AnimatedVisibility(visible = showScrollToTop) {
                                    // TODO: Show scroll-to-top button
                                }
                            }
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "derivedStateOf",
                                pattern = "derivedStateOf\\s*\\{",
                                hint = "Use derivedStateOf to derive a Boolean from firstVisibleItemIndex without recomposing on every scroll pixel.",
                            ),
                            CodeValidationRule(
                                name = "derivedStateOf wrapped in remember",
                                pattern = "remember\\s*\\{[\\s\\S]*?derivedStateOf",
                                hint = "Wrap derivedStateOf in remember so the derived state object is not recreated on each recomposition.",
                            ),
                            CodeValidationRule(
                                name = "snapshotFlow",
                                pattern = "snapshotFlow\\s*\\{",
                                hint = "Use snapshotFlow inside a LaunchedEffect to observe scroll position as a Flow.",
                            ),
                            CodeValidationRule(
                                name = "distinctUntilChanged",
                                pattern = "\\.distinctUntilChanged\\s*\\(\\s*\\)",
                                hint = "Apply distinctUntilChanged to suppress duplicate emissions of the same scroll index.",
                            ),
                            CodeValidationRule(
                                name = "threshold of 3 items",
                                pattern = ">\\s*[03]|>\\s*=\\s*[13]",
                                hint = "Show the scroll-to-top button only when firstVisibleItemIndex is greater than 3.",
                            ),
                        ),
                    ),
                    ValidationType.Quiz(
                        questions = listOf(
                            QuizQuestion(
                                question = "Why should `derivedStateOf` always be wrapped in `remember`?",
                                options = listOf(
                                    "Because derivedStateOf is an expensive computation that must be cached",
                                    "Because without remember, a new derivedStateOf object is created on each recomposition, defeating its purpose",
                                    "Because remember provides thread safety for the derived value",
                                    "Because derivedStateOf requires a CoroutineScope available only inside remember"
                                ),
                                correctIndex = 1,
                                explanation = "Without remember, each recomposition creates a new derivedStateOf instance with no history, so the optimization of tracking changes and skipping recomposition is lost."
                            ),
                            QuizQuestion(
                                question = "What is the primary purpose of `snapshotFlow`?",
                                options = listOf(
                                    "To convert a Kotlin Flow into Compose State",
                                    "To take a snapshot of the entire composition tree",
                                    "To convert Compose snapshot state into a Kotlin Flow",
                                    "To observe ViewModel StateFlow from a composable"
                                ),
                                correctIndex = 2,
                                explanation = "snapshotFlow bridges the Compose snapshot system to Kotlin Flows, allowing Compose state to be observed using Flow operators from a coroutine scope."
                            ),
                            QuizQuestion(
                                question = "When does `snapshotFlow` emit a new value?",
                                options = listOf(
                                    "On every recomposition of the composable that created it",
                                    "Whenever any state in the entire composition changes",
                                    "Whenever the snapshot state read inside its block changes",
                                    "On every frame tick at 60fps"
                                ),
                                correctIndex = 2,
                                explanation = "snapshotFlow tracks exactly which snapshot state objects are read inside its block and emits only when one of those specific objects changes."
                            )
                        )
                    )
                )
            )
        ),
        Challenge(
            id = "cat4_state_expert",
            categoryId = "cat4",
            title = "Side Effects Management",
            difficulty = Difficulty.EXPERT,
            theoryContent = """
                Side effects in Compose are operations that affect state outside the composition scope: launching coroutines, registering callbacks, firing analytics events. Compose provides structured APIs to tie these effects to the composition lifecycle.

                `LaunchedEffect` launches a coroutine in the composition scope. The coroutine is cancelled and relaunched whenever any of its key parameters change. When the composable leaves the composition, the coroutine is cancelled:

                ```kotlin
                LaunchedEffect(userId) {
                    userRepository.loadUser(userId).collect { user ->
                        // update local state
                    }
                }
                ```

                `DisposableEffect` is for effects that require cleanup (registering/unregistering listeners, acquiring/releasing resources). The `onDispose` lambda runs when the keys change or when the composable leaves the composition:

                ```kotlin
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) onResume()
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }
                ```

                `SideEffect` runs after every successful recomposition and is used to synchronize Compose state with non-Compose code that cannot be observed reactively. Unlike `LaunchedEffect`, it is synchronous and has no keys:

                ```kotlin
                SideEffect {
                    analytics.setUserProperty("screen", screenName)
                }
                ```

                `rememberCoroutineScope` provides a `CoroutineScope` tied to the composition that can be used to launch coroutines in response to user events (e.g., inside `onClick` lambdas), where `LaunchedEffect` cannot be called.
            """.trimIndent(),
            requirements = listOf(
                "Use `LaunchedEffect` to load data when a composable enters the composition, with the resource ID as key.",
                "Use `DisposableEffect` to register and unregister a `SensorEventListener` tied to the composable's lifetime.",
                "Use `SideEffect` to forward a screen name to a non-Compose analytics SDK after each recomposition.",
                "Use `rememberCoroutineScope` to launch a save operation from a button's `onClick` lambda.",
                "Write tests verifying that `DisposableEffect` cleanup runs when the composable is removed."
            ),
            hints = listOf(
                "Use `Unit` as the key for `LaunchedEffect` only when the effect should run exactly once for the entire lifetime of the composable.",
                "`DisposableEffect` must always have an `onDispose` block; failing to unregister listeners is a resource leak.",
                "`rememberCoroutineScope` is the correct tool for user-triggered coroutines; `LaunchedEffect` is for lifecycle-driven effects."
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.UnitTest(
                        testClassName = "Cat4StateExpertTest",
                        codeStub = """
                            @Composable
                            fun DataScreen(
                                resourceId: String,
                                analyticsTracker: AnalyticsTracker,
                                modifier: Modifier = Modifier,
                            ) {
                                // TODO: Use LaunchedEffect(resourceId) to load data when the composable enters composition

                                // TODO: Use DisposableEffect to register/unregister a SensorEventListener

                                // TODO: Use SideEffect to forward the screen name to analyticsTracker

                                val scope = rememberCoroutineScope()
                                Button(
                                    onClick = {
                                        // TODO: Use scope.launch to perform a save operation
                                    },
                                ) {
                                    Text("Save")
                                }
                            }
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "LaunchedEffect with key",
                                pattern = "LaunchedEffect\\s*\\(\\s*\\w",
                                hint = "Use LaunchedEffect(resourceId) so the effect reruns whenever the resource changes.",
                            ),
                            CodeValidationRule(
                                name = "DisposableEffect with onDispose",
                                pattern = "DisposableEffect\\s*\\([\\s\\S]*?onDispose\\s*\\{",
                                hint = "Always include an onDispose block in DisposableEffect to unregister the listener.",
                            ),
                            CodeValidationRule(
                                name = "SideEffect",
                                pattern = "SideEffect\\s*\\{",
                                hint = "Use SideEffect to synchronously forward state to non-Compose code after each successful recomposition.",
                            ),
                            CodeValidationRule(
                                name = "rememberCoroutineScope",
                                pattern = "rememberCoroutineScope\\s*\\(",
                                hint = "Use rememberCoroutineScope to obtain a scope for user-triggered coroutine launches.",
                            ),
                            CodeValidationRule(
                                name = "scope.launch in onClick",
                                pattern = "scope\\.launch\\s*\\{",
                                hint = "Launch the save operation with scope.launch inside the onClick lambda.",
                            ),
                        ),
                    ),
                    ValidationType.Quiz(
                        questions = listOf(
                            QuizQuestion(
                                question = "What happens to a `LaunchedEffect` coroutine when its key parameter changes?",
                                options = listOf(
                                    "The coroutine continues running and the new key is ignored",
                                    "The coroutine is suspended until the key stabilizes",
                                    "The current coroutine is cancelled and a new one is launched with the new key",
                                    "The composable is removed from the tree and re-added"
                                ),
                                correctIndex = 2,
                                explanation = "LaunchedEffect cancels the running coroutine and launches a fresh one whenever any of its keys change, ensuring the effect always operates on the latest key values."
                            ),
                            QuizQuestion(
                                question = "When does the `onDispose` lambda of a `DisposableEffect` run?",
                                options = listOf(
                                    "Only when the app process is killed",
                                    "Only when the Activity is destroyed",
                                    "When the composable leaves the composition or when any key changes",
                                    "Only when the user navigates away from the screen"
                                ),
                                correctIndex = 2,
                                explanation = "DisposableEffect runs onDispose both when the composable is removed from the tree and when any of its keys change (before relaunching the effect with the new keys)."
                            ),
                            QuizQuestion(
                                question = "Why is `rememberCoroutineScope` preferred over `LaunchedEffect` for user-triggered operations?",
                                options = listOf(
                                    "rememberCoroutineScope is faster because it does not use keys",
                                    "LaunchedEffect cannot be called inside event handler lambdas (onClick, etc.); rememberCoroutineScope provides a scope that can",
                                    "rememberCoroutineScope automatically retries failed coroutines",
                                    "LaunchedEffect does not support structured concurrency"
                                ),
                                correctIndex = 1,
                                explanation = "LaunchedEffect is a composable and must be called at the composable level, not inside lambdas. rememberCoroutineScope returns a scope that can be used freely inside callbacks."
                            ),
                            QuizQuestion(
                                question = "What distinguishes `SideEffect` from `LaunchedEffect`?",
                                options = listOf(
                                    "SideEffect runs before composition; LaunchedEffect runs after",
                                    "SideEffect is synchronous with no keys and runs after every successful recomposition; LaunchedEffect is asynchronous and key-driven",
                                    "SideEffect runs on the main thread; LaunchedEffect runs on a background thread",
                                    "SideEffect can be cancelled; LaunchedEffect cannot"
                                ),
                                correctIndex = 1,
                                explanation = "SideEffect is a synchronous hook that runs after every successful recomposition with no lifecycle of its own. LaunchedEffect launches a coroutine tied to specific keys."
                            )
                        )
                    )
                )
            )
        ),
        Challenge(
            id = "cat4_recomp_junior",
            categoryId = "cat4",
            title = "When Does Recomposition Happen",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                Recomposition is triggered when a `State<T>` object that was read during a composable's execution changes. The runtime invalidates only the composable functions that read the changed state, not the entire tree. This is called smart recomposition.

                The scope of a recomposition is the smallest enclosing composable function that read the state. If state is read inside a lambda (e.g., a `content` parameter), only that lambda's scope is recomposed, not the enclosing composable:

                ```kotlin
                @Composable
                fun Parent() {
                    var counter by remember { mutableStateOf(0) }
                    Column {
                        Text("Count: ${'$'}{counter}")
                        Button(onClick = { counter++ }) { Text("Increment") }
                    }
                }
                ```

                Compose uses structural equality (`.equals()`) for primitive types and types annotated with `@Stable` or `@Immutable`. For all other types, it uses referential equality (`===`). This means that passing a new instance of a plain data class on every recomposition will not be considered equal even if all fields are identical, preventing the skip optimization.

                Recomposition is not guaranteed to be complete. The runtime can restart recomposition if state changes during the process. Composables must be idempotent (same inputs produce same outputs) and free of side effects, so that partial recompositions do not leave the UI in an inconsistent state.
            """.trimIndent(),
            requirements = listOf(
                "Explain the three triggers that cause a composable to recompose.",
                "Describe how the recomposition scope is narrowed to lambdas.",
                "Explain the difference between structural equality and referential equality in Compose.",
                "Define what it means for a composable to be idempotent."
            ),
            hints = listOf(
                "Only composables that read a changed `State<T>` are recomposed, not their siblings.",
                "A lambda that captures state and is passed as a parameter (like `content: @Composable () -> Unit`) creates its own recomposition scope.",
                "Passing `data class Foo(val x: Int)` as a parameter is referentially compared unless the class is annotated @Stable."
            ),
            validationType = ValidationType.Quiz(
                questions = listOf(
                    QuizQuestion(
                        question = "What is the primary trigger for recomposition?",
                        options = listOf(
                            "A configuration change such as screen rotation",
                            "A write to a `State<T>` object that was read during a previous composition",
                            "A call to `invalidate()` on the composable",
                            "A new frame tick from the Choreographer"
                        ),
                        correctIndex = 1,
                        explanation = "Recomposition is triggered when the runtime detects that a State object previously read by a composable has been written to, signaling that the output may have changed."
                    ),
                    QuizQuestion(
                        question = "If a `State<T>` is read only inside a lambda passed to a composable, which scope is recomposed when the state changes?",
                        options = listOf(
                            "The entire composition tree from the root",
                            "The composable function that contains the lambda",
                            "Only the lambda's own recomposition scope",
                            "All composables in the same file"
                        ),
                        correctIndex = 2,
                        explanation = "Lambdas create their own recomposition scopes. A state read inside a lambda only invalidates that lambda's scope, not the enclosing composable."
                    ),
                    QuizQuestion(
                        question = "Which equality type does Compose use for a plain (non-annotated) data class parameter?",
                        options = listOf(
                            "Structural equality using .equals()",
                            "Hash-based equality using hashCode()",
                            "Referential equality using ===",
                            "Field-by-field deep equality"
                        ),
                        correctIndex = 2,
                        explanation = "Without @Stable or @Immutable, Compose uses referential equality. A new instance of a data class is always considered different, even if all fields are unchanged."
                    ),
                    QuizQuestion(
                        question = "Why must composable functions be idempotent?",
                        options = listOf(
                            "Because the compiler optimizes identical calls into a single execution",
                            "Because recomposition may be interrupted and restarted, so a composable must produce consistent output regardless of how many times it runs",
                            "Because idempotent functions can be run in parallel by the runtime",
                            "Because the slot table only stores results of idempotent calls"
                        ),
                        correctIndex = 1,
                        explanation = "The runtime can cancel and restart recomposition at any time. If a composable has side effects that depend on execution count, interrupted recomposition would leave the UI inconsistent."
                    )
                )
            )
        ),
        Challenge(
            id = "cat4_recomp_intermediate",
            categoryId = "cat4",
            title = "Optimized LazyColumn",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                `LazyColumn` and `LazyRow` are the Compose equivalents of `RecyclerView`. They only compose and measure items that are visible (or about to become visible), making them efficient for long lists. However, naive implementations can still cause excessive recomposition.

                The `key` parameter in `items` assigns a stable identity to each item. Without a key, items are identified by their index in the list. When items are inserted, removed, or reordered, index-based identity causes the wrong items to retain remembered state and triggers unnecessary recomposition of items that did not change:

                ```kotlin
                LazyColumn {
                    items(
                        items = messageList,
                        key = { message -> message.id }
                    ) { message ->
                        MessageRow(message)
                    }
                }
                ```

                The `contentType` parameter tells the runtime that certain items share the same composable structure. Items of the same content type can reuse each other's composition, similar to how `RecyclerView` uses view types to reuse `ViewHolder` instances:

                ```kotlin
                LazyColumn {
                    items(
                        items = feedItems,
                        key = { it.id },
                        contentType = { it.type }
                    ) { item ->
                        when (item.type) {
                            FeedItemType.Post -> PostCard(item)
                            FeedItemType.Ad -> AdBanner(item)
                        }
                    }
                }
                ```

                Each `LazyColumn` item should be a stateless composable receiving only the data it needs. Avoid capturing large objects or mutable state in item lambdas, as this prevents the runtime from reusing compositions across items of the same type.
            """.trimIndent(),
            requirements = listOf(
                "Implement a `LazyColumn` with a `key` based on item ID.",
                "Add a `contentType` for a list with two distinct item types.",
                "Demonstrate that adding an item at the top of the list does not recompose existing items.",
                "Use a stateless item composable and verify it with the provided visual comparison."
            ),
            hints = listOf(
                "Use a stable, unique property of each item as the key, never the list index.",
                "contentType must use a finite, small set of distinct values — typically an enum.",
                "Measure recomposition counts before and after adding keys with Layout Inspector to see the difference."
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.Quiz(
                        questions = listOf(
                            QuizQuestion(
                                question = "What problem does the `key` parameter in `LazyColumn.items` solve?",
                                options = listOf(
                                    "It speeds up network image loading for each item",
                                    "It prevents items from being collected by the garbage collector",
                                    "It gives stable identity to items so that insertions and removals do not misassign remembered state",
                                    "It enables items to animate into the list automatically"
                                ),
                                correctIndex = 2,
                                explanation = "Without a key, items are identified by index. When the list changes, the wrong items get the wrong remembered state and unnecessary recompositions occur."
                            ),
                            QuizQuestion(
                                question = "What does the `contentType` parameter tell the Compose runtime?",
                                options = listOf(
                                    "The MIME type of data displayed in each item",
                                    "Which items share the same composable structure and can share reused compositions",
                                    "The priority order in which items should be composed",
                                    "The accessibility content description for each item type"
                                ),
                                correctIndex = 1,
                                explanation = "contentType allows the runtime to reuse the composition of items with the same type, similar to ViewHolder recycling in RecyclerView."
                            ),
                            QuizQuestion(
                                question = "Why should `LazyColumn` item composables be stateless?",
                                options = listOf(
                                    "Stateful composables cannot be used inside LazyColumn",
                                    "Stateless composables can be reused across items of the same content type without state conflicts",
                                    "Stateless composables skip the layout phase entirely",
                                    "LazyColumn items are always composed on a background thread"
                                ),
                                correctIndex = 1,
                                explanation = "When the runtime reuses a composition for a different item of the same content type, any internal state would be incorrect for the new item. Stateless items avoid this problem."
                            )
                        )
                    ),
                    ValidationType.VisualComparison(
                        expectedComposableName = "Cat4RecompIntermediateExpected",
                        codeStub = """
                            @Composable
                            fun MessageFeed(
                                messages: List<Message>,
                                modifier: Modifier = Modifier,
                            ) {
                                LazyColumn(modifier = modifier) {
                                    items(
                                        items = messages,
                                        key = { message ->
                                            // TODO: Return a stable unique key for each message
                                        },
                                        contentType = { message ->
                                            // TODO: Return a content type so same-type items can share compositions
                                        },
                                    ) { message ->
                                        // TODO: Render a stateless MessageRow composable
                                    }
                                }
                            }

                            @Composable
                            fun MessageRow(
                                message: Message,
                                modifier: Modifier = Modifier,
                            ) {
                                // TODO: Display the message content
                            }
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "LazyColumn with key",
                                pattern = "key\\s*=\\s*\\{",
                                hint = "Provide a key lambda to items() using a stable, unique property (e.g. message.id).",
                            ),
                            CodeValidationRule(
                                name = "contentType parameter",
                                pattern = "contentType\\s*=\\s*\\{",
                                hint = "Provide a contentType lambda so items with the same structure can reuse compositions.",
                            ),
                            CodeValidationRule(
                                name = "stateless item composable",
                                pattern = "fun\\s+MessageRow\\s*\\(",
                                hint = "Extract each item into a stateless composable receiving only its data as parameters.",
                            ),
                        ),
                        referenceDescription = "A scrollable list of message cards. Each card shows the message body and a sender label. The list handles insertions and removals without recomposing unchanged items.",
                    )
                )
            )
        ),
        Challenge(
            id = "cat4_recomp_advanced",
            categoryId = "cat4",
            title = "Stability Annotations",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                A composable function can be skipped during recomposition only if all of its parameters are stable. Stable means the runtime can determine whether a value has changed using its `equals` implementation, and the type promises that `equals` will return consistent results.

                Kotlin primitive types (`Int`, `Boolean`, `String`, etc.) and types annotated with `@Stable` or `@Immutable` are stable. Plain classes, interfaces, and mutable collections are not stable by default.

                `@Immutable` is a stronger contract: it asserts that all public properties are immutable and `equals` reflects the full value. Kotlin `data class` instances with only `val` properties can be annotated `@Immutable`:

                ```kotlin
                @Immutable
                data class User(val id: String, val name: String)
                ```

                `@Stable` is a weaker contract: it asserts that changes to public properties will notify Compose (via `MutableState` or similar). This is appropriate for observable classes:

                ```kotlin
                @Stable
                class UserViewModel : ViewModel() {
                    var name by mutableStateOf("")
                        private set
                }
                ```

                Strong Skipping Mode (enabled by default in recent Compose versions) attempts to infer stability for classes with all-stable properties, reducing the need for manual annotations. However, classes in external modules (not processed by the Compose compiler) are never inferred as stable and always require explicit annotation or a stability configuration file.

                The Compose compiler stability configuration file (`stability_config.txt`) allows you to declare external classes as stable without modifying their source:

                ```
                // stability_config.txt
                com.example.external.ImmutableData
                ```
            """.trimIndent(),
            requirements = listOf(
                "Annotate a data class with `@Immutable` and verify the compiler report marks it as stable.",
                "Demonstrate a case where a non-annotated class causes a composable to be non-skippable.",
                "Fix the non-skippable composable using `@Immutable` or a stability configuration file.",
                "Write a unit test that verifies the composable is not recomposed when an `@Immutable` parameter with the same value is passed."
            ),
            hints = listOf(
                "Use the compiler metrics report (`*-classes.txt`) to verify stability inference results.",
                "A `List<T>` is never considered stable by the Compose compiler; use `kotlinx.collections.immutable.ImmutableList` instead.",
                "The stability configuration file path is passed via `stabilityConfigurationPath` in the `composeOptions` block."
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat4RecompAdvancedTest",
                codeStub = """
                    // TODO: Annotate this class so the Compose compiler considers it stable
                    data class User(
                        val id: String,
                        val name: String,
                        val avatarUrl: String,
                    )

                    @Composable
                    fun UserCard(
                        user: User,
                        modifier: Modifier = Modifier,
                    ) {
                        // TODO: Display user.name and user.avatarUrl
                        // The composable should be skippable when the same User instance is passed
                    }

                    @Composable
                    fun UserList(
                        users: List<User>,
                        modifier: Modifier = Modifier,
                    ) {
                        LazyColumn(modifier = modifier) {
                            items(users, key = { it.id }) { user ->
                                UserCard(user = user)
                            }
                        }
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "@Immutable or @Stable annotation",
                        pattern = "@Immutable|@Stable",
                        hint = "Annotate the User data class with @Immutable so the Compose compiler treats it as stable.",
                    ),
                    CodeValidationRule(
                        name = "UserCard composable",
                        pattern = "fun\\s+UserCard\\s*\\(",
                        hint = "Define a UserCard composable that accepts a User parameter.",
                    ),
                    CodeValidationRule(
                        name = "User data class",
                        pattern = "data\\s+class\\s+User\\s*\\(",
                        hint = "Define User as a data class with only val properties.",
                    ),
                    CodeValidationRule(
                        name = "LazyColumn with stable key",
                        pattern = "key\\s*=\\s*\\{.*\\.id",
                        hint = "Use a stable, unique key (user.id) in the LazyColumn items lambda.",
                    ),
                ),
            )
        ),
        Challenge(
            id = "cat4_recomp_expert",
            categoryId = "cat4",
            title = "Debugging Recomposition",
            difficulty = Difficulty.EXPERT,
            theoryContent = """
                Identifying and fixing unexpected recompositions requires combining tooling with an understanding of the stability rules. The primary tool is the Layout Inspector in Android Studio, which shows a live count of recompositions and skips for each composable in the tree.

                To read recomposition counts, open Layout Inspector, connect to your app process, and enable the "Show recomposition counts" option. Each composable displays two numbers: recompositions (blue highlight) and skips (green highlight). A composable that recomposes frequently but should not is a candidate for investigation.

                Common causes of unexpected recomposition:

                1. An unstable parameter type. Fix: annotate with `@Stable`/`@Immutable` or switch to an immutable collection type.
                2. A lambda that captures an unstable value. Fix: wrap the lambda in `remember` or ensure captured values are stable:
                   ```kotlin
                   val onClickRemembered = remember(item.id) { { onItemClick(item.id) } }
                   ```
                3. A state read at a scope that is wider than necessary. Fix: move the state read into a narrower lambda or use `derivedStateOf`.
                4. Reading from a `Flow` without `collectAsStateWithLifecycle`. Fix: replace `collectAsState()` with `collectAsStateWithLifecycle()`.

                The compiler metrics report (`*-composables.txt`) provides static analysis: it lists which composables are restartable and skippable without requiring a running device. Use both the static report and the dynamic Layout Inspector counts together — the report explains why a composable is non-skippable, and the Inspector shows how often it actually recomposes.

                When adding new composables to a performance-sensitive screen, always verify the recomposition count after integration, not just during isolated development.
            """.trimIndent(),
            requirements = listOf(
                "Use Layout Inspector to find a composable on the sample screen that recomposes more than expected.",
                "Use the compiler report to identify the unstable parameter causing the unnecessary recomposition.",
                "Fix the issue using the appropriate technique (stability annotation, remembered lambda, or derivedStateOf).",
                "Verify with Layout Inspector that the recomposition count drops after the fix."
            ),
            hints = listOf(
                "Start from the composable with the highest recomposition count in Layout Inspector and work upward through its parameter chain.",
                "A lambda that closes over a function reference from a non-stable class creates an unstable lambda, causing the composable receiving it to be non-skippable.",
                "The `*-composables.txt` report lists 'fun SomeComposable (unstable param: SomeType)' for each problematic parameter."
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.Checklist(
                        items = listOf(
                            ChecklistItem(description = "Open Layout Inspector and identify the composable with the highest unexpected recomposition count on the sample screen.", hint = ""),
                            ChecklistItem(description = "Read the compiler report to find the unstable parameter type causing the issue.", hint = ""),
                            ChecklistItem(description = "Apply the correct fix (stability annotation, remembered lambda, or derivedStateOf) and rebuild.", hint = ""),
                            ChecklistItem(description = "Confirm in Layout Inspector that the recomposition count is reduced or eliminated after the fix.", hint = "")
                        )
                    ),
                    ValidationType.Quiz(
                        questions = listOf(
                            QuizQuestion(
                                question = "In Layout Inspector's recomposition view, what does the 'skip' count represent?",
                                options = listOf(
                                    "The number of times the composable was removed from the tree",
                                    "The number of times the composable was considered for recomposition but was successfully skipped because its inputs were equal",
                                    "The number of frames where the composable was not visible",
                                    "The number of times the composable's animation was paused"
                                ),
                                correctIndex = 1,
                                explanation = "The skip count shows how many times the runtime evaluated the composable for recomposition and determined that all parameters were equal, allowing it to skip re-execution."
                            ),
                            QuizQuestion(
                                question = "A composable receives a lambda `onClick: () -> Unit` that is created inline at the call site on every recomposition. What is the effect on skippability?",
                                options = listOf(
                                    "No effect; lambdas are always considered stable",
                                    "The composable becomes non-skippable because the lambda is a new instance on every recomposition and is not equal to the previous instance",
                                    "The composable recomposes but at lower priority",
                                    "The lambda is automatically memoized by the compiler"
                                ),
                                correctIndex = 1,
                                explanation = "An inline lambda creates a new function object on each recomposition. Since it is referentially different from the previous instance, the runtime cannot skip the composable."
                            ),
                            QuizQuestion(
                                question = "Which approach correctly prevents unnecessary recomposition caused by an inline lambda?",
                                options = listOf(
                                    "Annotate the composable with @SkipRecomposition",
                                    "Wrap the lambda in `remember { ... }` at the call site",
                                    "Pass the lambda as a vararg parameter",
                                    "Use a suspend function instead of a regular lambda"
                                ),
                                correctIndex = 1,
                                explanation = "Wrapping the lambda in `remember` stores it in the slot table so the same instance is returned on subsequent recompositions, allowing the runtime to skip the composable when the lambda is unchanged."
                            )
                        )
                    )
                )
            )
        )
    )
)
