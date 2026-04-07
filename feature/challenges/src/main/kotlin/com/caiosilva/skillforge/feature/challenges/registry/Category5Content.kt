package com.caiosilva.skillforge.feature.challenges.registry

import com.caiosilva.skillforge.core.model.Category
import com.caiosilva.skillforge.core.model.Challenge
import com.caiosilva.skillforge.core.model.ChecklistItem
import com.caiosilva.skillforge.core.model.Difficulty
import com.caiosilva.skillforge.core.model.QuizQuestion
import com.caiosilva.skillforge.core.model.ValidationType

internal fun buildCategory5Full(): Category = Category(
    id = "cat5",
    title = "Compose UI Advanced",
    description = "Navigation, Material 3, and animations in Jetpack Compose.",
    iconName = "compose_advanced",
    challenges = listOf(
        Challenge(
            id = "cat5_nav_junior",
            categoryId = "cat5",
            title = "NavHost with Routes",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                Navigation Compose is the official navigation library for Jetpack Compose. It replaces the Fragment back stack with a graph of composable destinations managed by a NavController.

                The central component is NavHost, which ties a NavController to a navigation graph. Each destination is registered via the composable() builder function and identified by a string route.

                ```kotlin
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "home") {
                    composable("home") { HomeScreen(navController) }
                    composable("detail") { DetailScreen(navController) }
                }
                ```

                To navigate forward, call navController.navigate(route). To go back, call navController.popBackStack() or navController.navigateUp(). navigateUp() respects the up button semantics defined in the graph, while popBackStack() is a raw back-stack operation.

                ```kotlin
                Button(onClick = { navController.navigate("detail") }) {
                    Text("Go to Detail")
                }
                Button(onClick = { navController.popBackStack() }) {
                    Text("Back")
                }
                ```

                The NavController should be created at the top of the composable hierarchy and passed down (or injected via CompositionLocal) to avoid recreation on recomposition.
            """.trimIndent(),
            requirements = listOf(
                "Create a NavHost with at least two composable destinations using string routes",
                "Navigate from the first screen to the second using navController.navigate()",
                "Implement a back action using navController.popBackStack()",
                "Set the correct startDestination on the NavHost",
                "Obtain the NavController with rememberNavController() at the appropriate scope",
            ),
            validationType = ValidationType.UnitTest("Cat5NavJuniorTest"),
            hints = listOf(
                "Call rememberNavController() inside the composable that hosts NavHost",
                "Route strings must exactly match between composable() registration and navigate() calls",
                "popBackStack() returns false if the back stack is empty; check the return value if needed",
            ),
        ),
        Challenge(
            id = "cat5_nav_intermediate",
            categoryId = "cat5",
            title = "Type-Safe Navigation",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                Type-safe navigation (available from Navigation Compose 2.8+) replaces string routes with @Serializable data objects and data classes, eliminating stringly-typed destinations and manual argument parsing.

                Each destination is a Kotlin object or data class annotated with @Serializable from kotlinx.serialization. The navigation graph uses these types directly.

                ```kotlin
                @Serializable
                object HomeRoute

                @Serializable
                data class DetailRoute(val itemId: Int, val label: String)

                NavHost(navController, startDestination = HomeRoute) {
                    composable<HomeRoute> { HomeScreen(navController) }
                    composable<DetailRoute> { backStackEntry ->
                        val route = backStackEntry.toRoute<DetailRoute>()
                        DetailScreen(itemId = route.itemId, label = route.label)
                    }
                }
                ```

                Navigation is performed by passing an instance of the route class to navigate():

                ```kotlin
                navController.navigate(DetailRoute(itemId = 42, label = "Item A"))
                ```

                Arguments encoded in the route class are automatically serialized to the back-stack entry. Use toRoute<T>() on the NavBackStackEntry to deserialize them back. This is far safer than parsing bundle keys manually.

                Supported argument types include primitives, Strings, enums, and any @Serializable class. Nullable types are supported as optional arguments.
            """.trimIndent(),
            requirements = listOf(
                "Define at least two @Serializable route objects (one with no args, one with typed args)",
                "Register destinations in NavHost using composable<RouteType>",
                "Navigate by passing a route instance to navController.navigate()",
                "Retrieve arguments in the destination using backStackEntry.toRoute<T>()",
                "Include at least one non-String argument type (Int, Boolean, or a custom enum)",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.UnitTest("Cat5NavIntermediateTest"),
                    ValidationType.Quiz(
                        listOf(
                            QuizQuestion(
                                question = "What annotation is required on a route class to use type-safe Navigation Compose?",
                                options = listOf(
                                    "@Parcelize",
                                    "@Serializable",
                                    "@NavDestination",
                                    "@Route",
                                ),
                                correctIndex = 1,
                                explanation = "@Serializable from kotlinx.serialization is required. Navigation Compose uses the serialization library to encode/decode route arguments automatically.",
                            ),
                            QuizQuestion(
                                question = "How do you retrieve typed arguments from a NavBackStackEntry in type-safe navigation?",
                                options = listOf(
                                    "backStackEntry.arguments?.getInt(\"itemId\")",
                                    "backStackEntry.savedStateHandle[\"itemId\"]",
                                    "backStackEntry.toRoute<DetailRoute>()",
                                    "navController.currentDestination?.arguments",
                                ),
                                correctIndex = 2,
                                explanation = "toRoute<T>() is the extension function that deserializes the NavBackStackEntry's arguments back into the route data class instance.",
                            ),
                            QuizQuestion(
                                question = "Which of the following is a valid way to navigate to a type-safe destination with arguments?",
                                options = listOf(
                                    "navController.navigate(\"detail/42\")",
                                    "navController.navigate(DetailRoute(itemId = 42, label = \"A\"))",
                                    "navController.navigate(route = \"DetailRoute\", args = bundleOf(\"itemId\" to 42))",
                                    "navController.push(DetailRoute(itemId = 42, label = \"A\"))",
                                ),
                                correctIndex = 1,
                                explanation = "Type-safe navigation accepts a route instance directly. The library serializes it internally, so there is no need to construct a route string manually.",
                            ),
                        )
                    ),
                )
            ),
            hints = listOf(
                "Add the kotlinx-serialization-json dependency and apply the kotlin serialization plugin",
                "Use composable<RouteType> { backStackEntry -> ... } syntax for type-safe destinations",
                "Nullable properties in the route class become optional query parameters automatically",
            ),
        ),
        Challenge(
            id = "cat5_nav_advanced",
            categoryId = "cat5",
            title = "Nested Graphs and Transitions",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                Nested navigation graphs group related destinations under a shared sub-graph, allowing you to encapsulate feature navigation logic and navigate to an entire sub-flow with a single call.

                ```kotlin
                NavHost(navController, startDestination = AuthGraph) {
                    navigation<AuthGraph>(startDestination = LoginRoute) {
                        composable<LoginRoute> { LoginScreen(navController) }
                        composable<RegisterRoute> { RegisterScreen(navController) }
                    }
                    composable<HomeRoute> { HomeScreen(navController) }
                }
                ```

                Navigate to the nested graph's start destination by navigating to the graph route: navController.navigate(AuthGraph). The graph itself acts as a destination node.

                Animated transitions between destinations use enterTransition, exitTransition, popEnterTransition, and popExitTransition parameters on each composable() call. The AnimatedNavHost from the accompanist library was the historical approach; modern Navigation Compose includes animation support natively.

                ```kotlin
                composable<HomeRoute>(
                    enterTransition = { slideInHorizontally(initialOffsetX = { it }) },
                    exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) },
                    popEnterTransition = { slideInHorizontally(initialOffsetX = { -it }) },
                    popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) },
                ) { HomeScreen(navController) }
                ```

                Shared element transitions between destinations require Compose 1.7+ and use SharedTransitionLayout wrapping the NavHost, combined with sharedElement() modifiers on elements that should animate continuously between screens.

                ```kotlin
                SharedTransitionLayout {
                    NavHost(navController, startDestination = HomeRoute) {
                        composable<HomeRoute> {
                            HomeScreen(animatedVisibilityScope = this, sharedTransitionScope = this@SharedTransitionLayout)
                        }
                    }
                }
                ```
            """.trimIndent(),
            requirements = listOf(
                "Define a nested navigation graph using navigation<GraphRoute>() with its own startDestination",
                "Navigate to the nested graph by its route, and navigate within it by individual destination routes",
                "Apply enter and exit slide transitions to at least two destinations",
                "Apply pop transitions so back navigation uses reversed animations",
                "Demonstrate popping up to a specific destination using popUpTo with the inclusive parameter",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.UnitTest("Cat5NavAdvancedTest"),
                    ValidationType.VisualComparison("Cat5NavAdvancedExpected"),
                )
            ),
            hints = listOf(
                "The graph route type must also be @Serializable if you use type-safe navigation",
                "popUpTo(HomeRoute) { inclusive = true } removes HomeRoute itself from the stack — omit inclusive to keep it",
                "slideInHorizontally and fadeIn can be combined with the + operator for composite transitions",
            ),
        ),
        Challenge(
            id = "cat5_m3_junior",
            categoryId = "cat5",
            title = "Material 3 Scaffold",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                Scaffold is the foundational layout composable in Material 3. It reserves slots for standard Material Design chrome — top bar, bottom bar, floating action button, navigation drawer, and snackbar host — and provides a content lambda that receives the inner padding to offset your content from system bars and bars added by Scaffold.

                ```kotlin
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("My App") },
                            actions = {
                                IconButton(onClick = { /* settings */ }) {
                                    Icon(Icons.Default.Settings, contentDescription = "Settings")
                                }
                            }
                        )
                    },
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = true,
                                onClick = {},
                                icon = { Icon(Icons.Default.Home, contentDescription = null) },
                                label = { Text("Home") }
                            )
                        }
                    },
                    floatingActionButton = {
                        FloatingActionButton(onClick = { /* add */ }) {
                            Icon(Icons.Default.Add, contentDescription = "Add")
                        }
                    },
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        // screen content
                    }
                }
                ```

                Always apply the innerPadding provided by Scaffold's content lambda to your content composable. Ignoring it causes content to be obscured by the top bar or navigation bar on edge-to-edge displays.

                Snackbars are shown through SnackbarHostState. Pass a SnackbarHostState to Scaffold's snackbarHost slot and call snackbarHostState.showSnackbar() from a coroutine scope.

                ```kotlin
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()

                Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { _ ->
                    Button(onClick = {
                        scope.launch { snackbarHostState.showSnackbar("Done!") }
                    }) { Text("Show Snackbar") }
                }
                ```
            """.trimIndent(),
            requirements = listOf(
                "Implement a Scaffold with a TopAppBar displaying a title and at least one action icon",
                "Add a NavigationBar with at least two NavigationBarItems",
                "Include a FloatingActionButton in the Scaffold",
                "Display a Snackbar using SnackbarHostState and rememberCoroutineScope",
                "Apply innerPadding correctly so content is not obscured",
            ),
            validationType = ValidationType.VisualComparison("Cat5M3JuniorExpected"),
            hints = listOf(
                "Import material3 components, not the older material2 ones — TopAppBar lives in androidx.compose.material3",
                "SnackbarHostState.showSnackbar() is a suspend function; call it inside launch {}",
                "NavigationBarItem requires selected, onClick, and icon parameters at minimum",
            ),
        ),
        Challenge(
            id = "cat5_m3_intermediate",
            categoryId = "cat5",
            title = "Dynamic Color (Material You)",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                Dynamic Color, introduced with Material You on Android 12, generates a full Material 3 color scheme from the user's wallpaper. On supported devices, the app's colors adapt to each user's personal style automatically.

                The scheme is obtained via dynamicLightColorScheme() and dynamicDarkColorScheme(), both of which require a Context. They are only available on API 31 (Android 12) and above, so you must gate them behind a version check.

                ```kotlin
                @Composable
                fun AppTheme(
                    darkTheme: Boolean = isSystemInDarkTheme(),
                    content: @Composable () -> Unit,
                ) {
                    val dynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                    val colorScheme = when {
                        dynamicColor && darkTheme -> dynamicDarkColorScheme(LocalContext.current)
                        dynamicColor && !darkTheme -> dynamicLightColorScheme(LocalContext.current)
                        darkTheme -> darkColorScheme()
                        else -> lightColorScheme()
                    }

                    MaterialTheme(colorScheme = colorScheme, content = content)
                }
                ```

                Material 3 uses tonal palettes: for each key color (primary, secondary, tertiary, error, neutral), the library generates a range of 13 tones. Roles like onPrimary, primaryContainer, and onPrimaryContainer are derived from these tones automatically.

                Color harmonization lets you adjust custom colors (e.g., brand colors not in the dynamic palette) to blend harmoniously with the current scheme using MaterialTheme.colorScheme.harmonize(). This prevents jarring contrast between dynamic colors and fixed brand colors.

                ```kotlin
                val harmonizedBrand = MaterialTheme.colorScheme.primary.harmonize(BrandBlue)
                ```
            """.trimIndent(),
            requirements = listOf(
                "Implement an AppTheme composable that applies dynamic color on API 31+ and falls back to a static scheme on older versions",
                "Support both light and dark variants of the dynamic scheme",
                "Display at least four distinct color roles (e.g., primary, secondary, background, surface) visually in the UI",
                "Gate dynamic color usage behind Build.VERSION.SDK_INT >= Build.VERSION_CODES.S",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.VisualComparison("Cat5M3IntermediateExpected"),
                    ValidationType.Quiz(
                        listOf(
                            QuizQuestion(
                                question = "What is the minimum API level required to use dynamicLightColorScheme()?",
                                options = listOf(
                                    "API 26 (Android 8.0)",
                                    "API 29 (Android 10)",
                                    "API 31 (Android 12)",
                                    "API 33 (Android 13)",
                                ),
                                correctIndex = 2,
                                explanation = "Dynamic color (Material You) was introduced with Android 12 (API 31). dynamicLightColorScheme() and dynamicDarkColorScheme() are only available from that API level onwards.",
                            ),
                            QuizQuestion(
                                question = "Which of the following correctly falls back to a static color scheme on devices below API 31?",
                                options = listOf(
                                    "if (Build.VERSION.SDK_INT >= 31) dynamicLightColorScheme(ctx) else null",
                                    "dynamicLightColorScheme(ctx) ?: lightColorScheme()",
                                    "if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) dynamicLightColorScheme(ctx) else lightColorScheme()",
                                    "MaterialTheme.colorScheme.copy(primary = dynamicColor)",
                                ),
                                correctIndex = 2,
                                explanation = "You must check Build.VERSION.SDK_INT >= Build.VERSION_CODES.S before calling dynamicLightColorScheme(). Using the named constant S is preferred over a raw integer for clarity and correctness.",
                            ),
                            QuizQuestion(
                                question = "What does a tonal palette provide in Material 3?",
                                options = listOf(
                                    "A single hex color value per role",
                                    "A set of 13 tone steps from light to dark derived from a key color",
                                    "A gradient from the primary to secondary color",
                                    "A palette of 256 colors extracted from the wallpaper",
                                ),
                                correctIndex = 1,
                                explanation = "Material 3's tonal palettes generate 13 tone steps (0 to 100) for each key color. Color roles like primaryContainer and onPrimaryContainer are assigned specific tones from this range.",
                            ),
                        )
                    ),
                )
            ),
            hints = listOf(
                "Use LocalContext.current inside a composable to get the Context for dynamicLightColorScheme()",
                "isSystemInDarkTheme() from Compose detects the system dark mode setting",
                "dynamicDarkColorScheme() and dynamicLightColorScheme() are in the material3 artifact, not material",
            ),
        ),
        Challenge(
            id = "cat5_m3_advanced",
            categoryId = "cat5",
            title = "Advanced Theming",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                Material 3 theming is composed of three pillars: ColorScheme, Typography, and Shapes. All three are passed to MaterialTheme and are accessible throughout the composition via MaterialTheme.colorScheme, MaterialTheme.typography, and MaterialTheme.shapes.

                Custom typography is defined using the Typography class and individual TextStyle instances. You can load Google Fonts at runtime with the compose-google-fonts library:

                ```kotlin
                val Montserrat = GoogleFont("Montserrat")
                val provider = GoogleFont.Provider(
                    providerAuthority = "com.google.android.gms.fonts",
                    providerPackage = "com.google.android.gms",
                    certificates = R.array.com_google_android_gms_fonts_certs,
                )
                val MontserratFontFamily = FontFamily(
                    Font(googleFont = Montserrat, fontProvider = provider, weight = FontWeight.Normal),
                    Font(googleFont = Montserrat, fontProvider = provider, weight = FontWeight.Bold),
                )
                val AppTypography = Typography(
                    headlineLarge = TextStyle(fontFamily = MontserratFontFamily, fontSize = 32.sp),
                    bodyMedium = TextStyle(fontFamily = MontserratFontFamily, fontSize = 14.sp),
                )
                ```

                Custom shapes use the Shapes class, which maps to the five Material 3 shape roles (extraSmall through extraLarge):

                ```kotlin
                val AppShapes = Shapes(
                    small = RoundedCornerShape(4.dp),
                    medium = RoundedCornerShape(16.dp),
                    large = RoundedCornerShape(0.dp),
                )
                ```

                For theme extensions (custom design tokens not covered by Material 3), define a data class and provide it via CompositionLocal. This avoids passing extra parameters through the call tree:

                ```kotlin
                data class ExtendedColors(val warning: Color, val success: Color)

                val LocalExtendedColors = staticCompositionLocalOf {
                    ExtendedColors(warning = Color.Unspecified, success = Color.Unspecified)
                }

                // In your theme:
                CompositionLocalProvider(
                    LocalExtendedColors provides ExtendedColors(warning = Yellow, success = Green)
                ) {
                    MaterialTheme(...) { content() }
                }

                // Usage:
                val warningColor = LocalExtendedColors.current.warning
                ```
            """.trimIndent(),
            requirements = listOf(
                "Define a custom Typography with at least three text styles using a non-default font family",
                "Define custom Shapes with at least three shape roles customized",
                "Create a CompositionLocal for at least two custom color tokens not in Material 3's ColorScheme",
                "Provide the extended theme values inside the app's MaterialTheme wrapper",
                "Consume the extended theme tokens in a composable using LocalExtendedColors.current",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.VisualComparison("Cat5M3AdvancedExpected"),
                    ValidationType.Checklist(
                        listOf(
                            ChecklistItem(
                                description = "Custom Typography applied to MaterialTheme with at least 3 text styles",
                                hint = "Pass AppTypography to MaterialTheme(typography = AppTypography)",
                            ),
                            ChecklistItem(
                                description = "Custom Shapes applied to MaterialTheme with small, medium, and large overridden",
                                hint = "Pass AppShapes to MaterialTheme(shapes = AppShapes)",
                            ),
                            ChecklistItem(
                                description = "CompositionLocal defined with staticCompositionLocalOf for extended color tokens",
                                hint = "Use staticCompositionLocalOf {} when the value is never expected to change; use compositionLocalOf {} when it can",
                            ),
                            ChecklistItem(
                                description = "Extended theme tokens consumed correctly in at least one composable",
                                hint = "Access via LocalExtendedColors.current inside a composable scope",
                            ),
                        )
                    ),
                )
            ),
            hints = listOf(
                "staticCompositionLocalOf throws an error if no value is provided; always wrap content in CompositionLocalProvider",
                "MaterialTheme in material3 package has separate parameters for colorScheme, typography, and shapes — do not mix material2 and material3 imports",
                "TextStyle in Typography can specify lineHeight and letterSpacing in addition to font family and size",
            ),
        ),
        Challenge(
            id = "cat5_anim_junior",
            categoryId = "cat5",
            title = "animateAsState and AnimatedVisibility",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                Compose provides animate*AsState functions for animating individual value changes. These are the simplest animation APIs: you provide a target value and get back a State<T> that animates toward it whenever the target changes.

                ```kotlin
                var expanded by remember { mutableStateOf(false) }
                val size by animateDpAsState(
                    targetValue = if (expanded) 200.dp else 80.dp,
                    label = "card_size",
                )
                val alpha by animateFloatAsState(
                    targetValue = if (expanded) 1f else 0.5f,
                    label = "card_alpha",
                )
                val backgroundColor by animateColorAsState(
                    targetValue = if (expanded) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    label = "card_bg",
                )
                ```

                Each animate*AsState function accepts an optional animationSpec parameter (defaulting to spring()) and a label for tooling identification.

                AnimatedVisibility animates the appearance and disappearance of content. The default transitions are fade + expand/shrink, but you can customize via enter and exit parameters:

                ```kotlin
                AnimatedVisibility(
                    visible = expanded,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Text("This content animates in and out")
                }
                ```

                The visible parameter is a Boolean. AnimatedVisibility keeps the content in the composition during the exit animation before removing it, so you don't need to manage this timing manually.
            """.trimIndent(),
            requirements = listOf(
                "Use animateDpAsState to animate a size or padding value based on a Boolean state",
                "Use animateFloatAsState to animate an alpha or scale value",
                "Use animateColorAsState to animate a background or text color",
                "Use AnimatedVisibility to show and hide a composable with enter/exit transitions",
                "Provide a label string to each animate*AsState call",
            ),
            validationType = ValidationType.VisualComparison("Cat5AnimJuniorExpected"),
            hints = listOf(
                "All animate*AsState functions return a State<T> — use the by delegate to read the value directly",
                "Combine AnimatedVisibility enter transitions with the + operator: fadeIn() + expandVertically()",
                "The label parameter is required in newer versions of Compose to support Animation Preview in tooling",
            ),
        ),
        Challenge(
            id = "cat5_anim_intermediate",
            categoryId = "cat5",
            title = "Transition API",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                The Transition API coordinates multiple animation values that change simultaneously in response to a state change. Unlike animate*AsState (which handles one value independently), updateTransition ties several animations together with a shared state and timing.

                ```kotlin
                enum class BoxState { Collapsed, Expanded }

                var boxState by remember { mutableStateOf(BoxState.Collapsed) }
                val transition = updateTransition(targetState = boxState, label = "box_transition")

                val size by transition.animateDp(label = "size") { state ->
                    when (state) {
                        BoxState.Collapsed -> 64.dp
                        BoxState.Expanded -> 200.dp
                    }
                }
                val color by transition.animateColor(label = "color") { state ->
                    when (state) {
                        BoxState.Collapsed -> MaterialTheme.colorScheme.primary
                        BoxState.Expanded -> MaterialTheme.colorScheme.tertiary
                    }
                }
                ```

                All child animations of the same Transition run concurrently and finish together. The transition.currentState and transition.targetState properties let you know the current animation progress.

                MutableTransitionState allows you to control the initial state separately from the target state, which is useful when animating content that should start in a specific visual state on first composition:

                ```kotlin
                val state = remember { MutableTransitionState(BoxState.Collapsed) }
                state.targetState = BoxState.Expanded // trigger animation

                val transition = updateTransition(state, label = "box_transition")
                val isAnimating = transition.currentState != transition.targetState
                ```

                Each animateX() child function on the transition can have its own transitionSpec, allowing mixed timing (e.g., a spring for size and a tween for color) within the same coordinated transition.
            """.trimIndent(),
            requirements = listOf(
                "Define a sealed class or enum representing at least two visual states",
                "Use updateTransition to create a Transition tied to the state",
                "Animate at least two values (e.g., size and color) using transition.animateDp and transition.animateColor",
                "Use MutableTransitionState to set an initial state different from the target",
                "Apply different transitionSpec to at least two child animations within the same transition",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.VisualComparison("Cat5AnimIntermediateExpected"),
                    ValidationType.Quiz(
                        listOf(
                            QuizQuestion(
                                question = "What is the primary advantage of updateTransition over multiple independent animate*AsState calls?",
                                options = listOf(
                                    "It uses less memory because only one State object is created",
                                    "It coordinates multiple animations so they share the same state and can finish together",
                                    "It automatically applies Material Motion patterns",
                                    "It supports animating composable layout changes with no extra code",
                                ),
                                correctIndex = 1,
                                explanation = "updateTransition coordinates multiple child animations against a single target state. They start and can be observed to finish together, making complex multi-property transitions easier to manage.",
                            ),
                            QuizQuestion(
                                question = "What does MutableTransitionState allow you to do that a plain State<T> does not?",
                                options = listOf(
                                    "Update the transition from a background thread",
                                    "Set an initial state that differs from the first target state, controlling the enter animation",
                                    "Cancel an in-progress transition mid-animation",
                                    "Animate non-composable properties like View alpha",
                                ),
                                correctIndex = 1,
                                explanation = "MutableTransitionState has both initialState and targetState. Setting them differently triggers an animation from initial to target on the first composition, useful for entrance animations.",
                            ),
                            QuizQuestion(
                                question = "How do you give a child animation inside a Transition its own timing?",
                                options = listOf(
                                    "Pass an AnimationSpec to updateTransition()",
                                    "Use animationSpec parameter on transition.animateDp() via the transitionSpec lambda",
                                    "Wrap the child in a separate updateTransition call",
                                    "Use LaunchedEffect with delay() to stagger animations",
                                ),
                                correctIndex = 1,
                                explanation = "Each child animation function (animateDp, animateColor, etc.) accepts a transitionSpec lambda where you specify the AnimationSpec for that particular child, enabling mixed timing within one Transition.",
                            ),
                        )
                    ),
                )
            ),
            hints = listOf(
                "transition.isRunning is true while any child animation is still in progress",
                "Use tween(durationMillis = 300) inside transitionSpec { } for linear-interpolated timing",
                "The label parameter on updateTransition and each child is used in the Animation Inspector in Android Studio",
            ),
        ),
        Challenge(
            id = "cat5_anim_advanced",
            categoryId = "cat5",
            title = "Gesture + Animation",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                Animatable is the lower-level animation API in Compose. Unlike animate*AsState, it does not automatically react to state changes — you control it imperatively from coroutines, making it ideal for gesture-driven animations that need to interrupt, snap, or fling.

                ```kotlin
                val offsetX = remember { Animatable(0f) }

                Box(
                    modifier = Modifier.pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = {
                                coroutineScope.launch {
                                    if (abs(offsetX.value) > 150f) {
                                        offsetX.animateTo(
                                            targetValue = if (offsetX.value > 0) 1000f else -1000f,
                                            animationSpec = tween(200),
                                        )
                                    } else {
                                        offsetX.animateTo(0f, animationSpec = spring(stiffness = Spring.StiffnessMedium))
                                    }
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                coroutineScope.launch {
                                    offsetX.snapTo(offsetX.value + dragAmount.x)
                                }
                            },
                        )
                    }
                    .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                )
                ```

                snapTo() moves the Animatable to a value instantly without animation. animateTo() animates to a target. Both are suspend functions and can be cancelled: launching a new animateTo() in the same scope automatically cancels any ongoing animation.

                For realistic fling behavior, use VelocityTracker to track gesture velocity and feed it to animateDecay():

                ```kotlin
                val decay = rememberSplineBasedDecay<Float>()
                offsetX.animateDecay(velocity, decay)
                ```

                Spring physics parameters — dampingRatio and stiffness — control the feel. Spring.DampingRatioMediumBouncy combined with Spring.StiffnessLow gives a gentle bounce effect.
            """.trimIndent(),
            requirements = listOf(
                "Use Modifier.pointerInput with detectDragGestures to track horizontal drag",
                "Use Animatable.snapTo() during drag to follow the pointer in real time",
                "Use Animatable.animateTo() with a spring spec to snap back when the drag ends below a threshold",
                "Use VelocityTracker to capture gesture velocity and pass it to animateDecay() for fling",
                "Apply the animated offset to the composable using Modifier.offset { IntOffset(...) }",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.VisualComparison("Cat5AnimAdvancedExpected"),
                    ValidationType.UnitTest("Cat5AnimAdvancedTest"),
                )
            ),
            hints = listOf(
                "Animatable<Float, AnimationVector1D> — use Animatable(0f) for a Float-backed instance",
                "Launch snapTo() in a coroutineScope to avoid blocking the UI thread; use rememberCoroutineScope() in a composable context",
                "VelocityTracker.addPointerInputChange(uptime, change) then .calculateVelocity().x to get the horizontal velocity",
            ),
        ),
        Challenge(
            id = "cat5_anim_expert",
            categoryId = "cat5",
            title = "Custom Animatable",
            difficulty = Difficulty.EXPERT,
            theoryContent = """
                Compose's animation system is generic: Animatable<T, V> works with any type T that can be converted to and from an animation vector V. The conversion is done by a TwoWayConverter<T, V>.

                For built-in types (Float, Dp, Color, Offset, etc.), pre-built converters are available. For custom types, you provide the converter yourself:

                ```kotlin
                data class Rgb(val r: Float, val g: Float, val b: Float)

                val RgbConverter: TwoWayConverter<Rgb, AnimationVector3D> = TwoWayConverter(
                    convertToVector = { AnimationVector3D(it.r, it.g, it.b) },
                    convertFromVector = { Rgb(it.v1, it.v2, it.v3) },
                )

                val color = remember { Animatable(Rgb(1f, 0f, 0f), RgbConverter) }
                LaunchedEffect(Unit) {
                    color.animateTo(Rgb(0f, 0f, 1f), animationSpec = tween(1000))
                }
                ```

                AnimationSpec controls the interpolation curve and timing. Common implementations:

                - tween(durationMillis, delayMillis, easing): time-based linear or eased interpolation
                - spring(dampingRatio, stiffness, visibilityThreshold): physics-based, no fixed duration
                - keyframes { durationMillis = 400; 0.5f at 200 }: explicit value-at-time snapshots
                - repeatable(iterations, animation, repeatMode): loops a base spec

                ```kotlin
                val anim = remember { Animatable(0f) }
                LaunchedEffect(Unit) {
                    anim.animateTo(
                        targetValue = 1f,
                        animationSpec = keyframes {
                            durationMillis = 600
                            0f at 0 with LinearEasing
                            0.8f at 400 with FastOutSlowInEasing
                            1f at 600
                        }
                    )
                }
                ```

                The visibilityThreshold on spring defines when the animation is considered finished (defaults to 0.01f for Float). Setting it tighter on Dp animations (e.g., 0.1.dp) prevents imperceptibly small continued movement from consuming CPU.
            """.trimIndent(),
            requirements = listOf(
                "Define a custom data class with at least two Float fields representing an animatable value",
                "Implement a TwoWayConverter for the custom type using the appropriate AnimationVectorND",
                "Create an Animatable<CustomType, AnimationVectorND> using the custom converter",
                "Animate using at least two different AnimationSpec types (e.g., tween and keyframes)",
                "Use repeatable() with RepeatMode.Reverse to create a continuous back-and-forth animation",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.UnitTest("Cat5AnimExpertTest"),
                    ValidationType.VisualComparison("Cat5AnimExpertExpected"),
                )
            ),
            hints = listOf(
                "AnimationVector1D holds one Float, AnimationVector2D holds two, AnimationVector3D holds three, AnimationVector4D holds four",
                "keyframes DSL uses the at infix function: 0.5f at 200 with FastOutSlowInEasing",
                "Use infiniteRepeatable(tween(800), RepeatMode.Reverse) for a looping ping-pong animation with no fixed iteration count",
            ),
        ),
    ),
)
