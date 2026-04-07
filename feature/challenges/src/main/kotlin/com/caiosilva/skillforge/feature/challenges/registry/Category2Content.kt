package com.caiosilva.skillforge.feature.challenges.registry

import com.caiosilva.skillforge.core.model.Category
import com.caiosilva.skillforge.core.model.Challenge
import com.caiosilva.skillforge.core.model.ChecklistItem
import com.caiosilva.skillforge.core.model.CodeValidationRule
import com.caiosilva.skillforge.core.model.Difficulty
import com.caiosilva.skillforge.core.model.QuizQuestion
import com.caiosilva.skillforge.core.model.ValidationType

internal fun buildCategory2Full(): Category = Category(
    id = "cat2",
    title = "Jetpack Libraries",
    description = "AndroidX Jetpack components: ViewModel, Navigation, Room, Paging, WorkManager, and more.",
    iconName = "jetpack",
    challenges = listOf(
        // region 2.1 AppCompat
        Challenge(
            id = "cat2_compat_junior",
            categoryId = "cat2",
            title = "AppCompat Fundamentals",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                AppCompat is the AndroidX library that back-ports modern UI features and behavior to older API levels. The central class is AppCompatActivity, which should be the base class for every Activity in a modern Android application instead of the framework's plain Activity.

                AppCompatActivity provides automatic support for the action bar via ActionBar or Toolbar, material theming, day/night mode switching, and consistent rendering of widgets across API levels. It also integrates with ActivityResultContracts and lifecycle-aware components.

                ```kotlin
                class MainActivity : AppCompatActivity() {
                    override fun onCreate(savedInstanceState: Bundle?) {
                        super.onCreate(savedInstanceState)
                        setContentView(R.layout.activity_main)
                        setSupportActionBar(findViewById(R.id.toolbar))
                        supportActionBar?.title = "Home"
                    }
                }
                ```

                Theming in AppCompat relies on extending Theme.AppCompat or, more commonly today, Theme.MaterialComponents. Your app theme must descend from one of these AppCompat-based themes, otherwise AppCompat widgets will throw an exception at inflation time.

                ```xml
                <style name="AppTheme" parent="Theme.MaterialComponents.DayNight.NoActionBar">
                    <item name="colorPrimary">@color/purple_500</item>
                    <item name="colorOnPrimary">@color/white</item>
                </style>
                ```
            """.trimIndent(),
            requirements = listOf(
                "Extend AppCompatActivity instead of Activity in every Activity class",
                "Configure a Toolbar as the support action bar",
                "Apply an AppCompat-derived theme in the manifest",
                "Use AppCompatTextView or equivalent AppCompat widgets in layouts",
            ),
            validationType = ValidationType.Quiz(
                listOf(
                    QuizQuestion(
                        question = "Why should you extend AppCompatActivity instead of Activity?",
                        options = listOf(
                            "AppCompatActivity uses less memory at runtime",
                            "It provides backward-compatible Material theming, action bar support, and lifecycle integration",
                            "It is required for apps targeting API 21 or lower",
                            "Activity is deprecated and removed from the SDK",
                        ),
                        correctIndex = 1,
                        explanation = "AppCompatActivity back-ports modern behavior (Material theming, action bar, day/night, etc.) to older API levels through the AndroidX compatibility layer.",
                    ),
                    QuizQuestion(
                        question = "What exception is thrown when you use an AppCompat widget inside an Activity that does not use an AppCompat theme?",
                        options = listOf(
                            "ClassNotFoundException",
                            "SecurityException",
                            "IllegalStateException — 'You need to use a Theme.AppCompat theme'",
                            "RuntimeException — 'Theme not found'",
                        ),
                        correctIndex = 2,
                        explanation = "AppCompat checks the theme at inflation time. If the Activity's theme does not descend from Theme.AppCompat (or Theme.MaterialComponents), it throws an IllegalStateException with the descriptive message.",
                    ),
                    QuizQuestion(
                        question = "Which method sets a Toolbar as the app's action bar in AppCompatActivity?",
                        options = listOf(
                            "setActionBar(toolbar)",
                            "supportActionBar = toolbar",
                            "setSupportActionBar(toolbar)",
                            "actionBar.setView(toolbar)",
                        ),
                        correctIndex = 2,
                        explanation = "setSupportActionBar(toolbar) registers the Toolbar with the AppCompatActivity's action bar delegate, enabling supportActionBar to control it.",
                    ),
                    QuizQuestion(
                        question = "Which AppCompat class should you use when implementing a custom AlertDialog to ensure consistent styling across API levels?",
                        options = listOf(
                            "android.app.AlertDialog",
                            "androidx.appcompat.app.AlertDialog",
                            "android.support.v4.app.AlertDialog",
                            "com.google.android.material.dialog.MaterialAlertDialogBuilder",
                        ),
                        correctIndex = 1,
                        explanation = "androidx.appcompat.app.AlertDialog applies AppCompat theming back-compat. MaterialAlertDialogBuilder is preferred when Material Components is in use, but the basic AppCompat dialog is the correct non-Material choice.",
                    ),
                )
            ),
            hints = listOf(
                "Check your AndroidManifest for the android:theme attribute on the Application or Activity element",
                "Use setSupportActionBar() after calling setContentView()",
                "The AppCompat Toolbar must have its own background and elevation set in XML",
            ),
        ),
        Challenge(
            id = "cat2_compat_intermediate",
            categoryId = "cat2",
            title = "Version Compatibility Checks",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                Android's fragmented device landscape means your code often targets a range of API levels. The Build.VERSION.SDK_INT constant holds the running device's API level, and Build.VERSION_CODES provides named constants for each release.

                The correct pattern for gating code by API level uses a direct integer comparison, but the idiomatic approach preferred by Android Lint is to use the annotated helper method or compare against the named constant:

                ```kotlin
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    // Code that requires Android 12 (API 31)
                    val blurEffect = RenderEffect.createBlurEffect(10f, 10f, Shader.TileMode.CLAMP)
                    view.setRenderEffect(blurEffect)
                }
                ```

                Lint enforces these guards through @RequiresApi and @ChecksSdkIntAtLeast annotations. When you annotate a function with @RequiresApi, call sites outside a guarded block will produce a lint error.

                ```kotlin
                @RequiresApi(Build.VERSION_CODES.S)
                fun applyBlur(view: View) {
                    val effect = RenderEffect.createBlurEffect(10f, 10f, Shader.TileMode.CLAMP)
                    view.setRenderEffect(effect)
                }

                fun applyBlurCompat(view: View) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        applyBlur(view)
                    }
                }
                ```

                For checks that live inside a function, use BuildCompat helper methods where available. When a feature requires a very new API and the backport is partial, you may also need to provide a no-op fallback path for older devices.

                ```kotlin
                fun getClipboard(context: Context): ClipData? {
                    val cm = context.getSystemService(ClipboardManager::class.java)
                    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        cm?.primaryClip
                    } else {
                        null
                    }
                }
                ```
            """.trimIndent(),
            requirements = listOf(
                "Write a function that conditionally uses an API introduced in Android 12 (API 31)",
                "Annotate the function with @RequiresApi and provide a compat wrapper",
                "Avoid calling the new API on older devices — Lint must produce zero warnings",
                "Provide a meaningful fallback for devices below the required API level",
                "Use Build.VERSION_CODES named constants, never raw integer literals",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat2CompatIntermediateTest",
                codeStub = """
                    import android.os.Build
                    import androidx.annotation.RequiresApi

                    // TODO: Annotate this function with @RequiresApi for Android 12 (API 31)
                    fun applyNewApiFeature(view: android.view.View) {
                        // TODO: Use an API introduced in Android 12 here
                    }

                    // TODO: Implement a compat wrapper that guards the call with SDK_INT check
                    fun applyNewApiFeatureCompat(view: android.view.View) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            // TODO: Call the @RequiresApi function here
                        } else {
                            // TODO: Provide a meaningful fallback for older devices
                        }
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "Uses @RequiresApi annotation",
                        pattern = "@RequiresApi\\s*\\(\\s*Build\\.VERSION_CODES\\.",
                        hint = "Annotate the API-31-specific function with @RequiresApi(Build.VERSION_CODES.S)",
                    ),
                    CodeValidationRule(
                        name = "Uses Build.VERSION_CODES named constant",
                        pattern = "Build\\.VERSION_CODES\\.[A-Z_]+",
                        hint = "Always use named constants like Build.VERSION_CODES.S instead of raw integers",
                    ),
                    CodeValidationRule(
                        name = "Guards new API with SDK_INT check",
                        pattern = "Build\\.VERSION\\.SDK_INT\\s*>=\\s*Build\\.VERSION_CODES\\.",
                        hint = "Wrap the new API call in if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)",
                    ),
                    CodeValidationRule(
                        name = "Provides fallback for older devices",
                        pattern = "else\\s*\\{",
                        hint = "Add an else branch with meaningful fallback behavior for older API levels",
                    ),
                    CodeValidationRule(
                        name = "Compat wrapper function exists",
                        pattern = "fun\\s+\\w+Compat\\s*\\(",
                        hint = "Create a compat wrapper function that calls the @RequiresApi function inside a guarded block",
                    ),
                ),
            ),
            hints = listOf(
                "Robolectric's @Config(sdk = [X]) controls the SDK_INT value seen in unit tests",
                "Use @ChecksSdkIntAtLeast to annotate utility functions so Lint can trust them",
                "Never use SDK_INT < X for fallback without also handling the SDK_INT >= X branch",
            ),
        ),
        Challenge(
            id = "cat2_compat_advanced",
            categoryId = "cat2",
            title = "Migrating Deprecated APIs",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                Android deprecates APIs continuously as newer, more secure, or more capable replacements become available. Migrating away from deprecated APIs is a routine maintenance task with three key phases: identification, replacement, and verification.

                Identification: Android Studio's Lint, the Kotlin compiler, and the @Deprecated annotation all surface usage of deprecated symbols. Running ./gradlew lint and reviewing the LintReport HTML gives a comprehensive list. Common deprecated migrations include onBackPressed() to OnBackPressedCallback, startActivityForResult() to ActivityResultLauncher, and AsyncTask to Kotlin coroutines.

                ```kotlin
                // Deprecated
                override fun onBackPressed() {
                    super.onBackPressed()
                }

                // Modern replacement
                onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
                    override fun handleOnBackPressed() {
                        // handle back press
                    }
                })
                ```

                Replacement: Each deprecated API's Javadoc specifies the recommended alternative. The migration may be mechanical (one-to-one substitution) or architectural (e.g., replacing AsyncTask requires designing a coroutine scope and moving error handling into a try/catch or Result type).

                ```kotlin
                // Deprecated
                startActivityForResult(intent, REQUEST_CODE)
                override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) { }

                // Modern replacement
                val launcher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                    if (result.resultCode == RESULT_OK) { /* handle */ }
                }
                launcher.launch(intent)
                ```

                Verification: After migration, run compileDebugKotlin to ensure zero compile errors, then run lint again to confirm the deprecated usages are resolved. Regression tests guard against behavioral differences between old and new APIs.
            """.trimIndent(),
            requirements = listOf(
                "Replace onBackPressed() with OnBackPressedCallback",
                "Replace startActivityForResult() with ActivityResultLauncher",
                "Ensure the Lint task reports zero new deprecation warnings after migration",
                "Document the before/after in a comment block for each migration site",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.Checklist(
                        listOf(
                            ChecklistItem(
                                description = "Replaced onBackPressed() with OnBackPressedDispatcher.addCallback()",
                                hint = "Add the callback in onCreate() and enable/disable it based on navigation state",
                            ),
                            ChecklistItem(
                                description = "Replaced startActivityForResult() with registerForActivityResult()",
                                hint = "Register the launcher as a field before onCreate completes",
                            ),
                            ChecklistItem(
                                description = "Zero new Lint deprecation warnings after migration",
                                hint = "Run ./gradlew lint and inspect the HTML report",
                            ),
                            ChecklistItem(
                                description = "All existing unit and UI tests still pass",
                                hint = "Run ./gradlew testDebugUnitTest and check for regressions",
                            ),
                        )
                    ),
                    ValidationType.Quiz(
                        listOf(
                            QuizQuestion(
                                question = "When migrating from onBackPressed() to OnBackPressedCallback, what is the significance of the 'enabled' parameter passed to the callback constructor?",
                                options = listOf(
                                    "It determines whether the callback is permanently active",
                                    "It controls whether this callback intercepts the back press; the dispatcher skips disabled callbacks",
                                    "It sets the initial visibility of the back button in the Toolbar",
                                    "It is ignored — the callback always fires regardless",
                                ),
                                correctIndex = 1,
                                explanation = "The enabled flag lets you toggle interception dynamically. When false, the dispatcher delegates to the next registered callback or the default behavior.",
                            ),
                            QuizQuestion(
                                question = "Why must you register ActivityResultLauncher before Activity.onCreate() completes?",
                                options = listOf(
                                    "It is a framework restriction to reduce memory leaks",
                                    "The launcher must be attached to the lifecycle before it starts, and registering post-onCreate throws IllegalStateException",
                                    "It allows the system to pre-allocate memory for the result callback",
                                    "onActivityResult() will be silently dropped if not registered early",
                                ),
                                correctIndex = 1,
                                explanation = "ActivityResultRegistry enforces that launchers are registered before the STARTED lifecycle state. Attempting to register after that point throws an IllegalStateException.",
                            ),
                            QuizQuestion(
                                question = "Which ActivityResultContract should you use to request a single runtime permission?",
                                options = listOf(
                                    "ActivityResultContracts.StartActivityForResult()",
                                    "ActivityResultContracts.RequestPermission()",
                                    "ActivityResultContracts.GetContent()",
                                    "ActivityResultContracts.TakePicture()",
                                ),
                                correctIndex = 1,
                                explanation = "ActivityResultContracts.RequestPermission() encapsulates the permission request flow and returns a Boolean indicating whether the permission was granted.",
                            ),
                        )
                    ),
                )
            ),
            hints = listOf(
                "Use isEnabled = false on the callback when the stack is at the root destination to allow the system back behavior",
                "Store the ActivityResultLauncher as a class-level val, not inside a lifecycle method",
                "Run ./gradlew lintDebug --continue to see all deprecation warnings in one pass",
            ),
        ),
        // endregion

        // region 2.2 ViewBinding & DataBinding
        Challenge(
            id = "cat2_binding_junior",
            categoryId = "cat2",
            title = "ViewBinding Setup",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                ViewBinding generates a binding class for each XML layout file in your module. The binding class holds direct references to all views that have an android:id attribute, eliminating the need for findViewById() and making null-safety guarantees at compile time.

                To enable ViewBinding, add the following to your module's build.gradle:

                ```kotlin
                android {
                    buildFeatures {
                        viewBinding = true
                    }
                }
                ```

                In an Activity, inflate the binding in onCreate():

                ```kotlin
                class MainActivity : AppCompatActivity() {
                    private lateinit var binding: ActivityMainBinding

                    override fun onCreate(savedInstanceState: Bundle?) {
                        super.onCreate(savedInstanceState)
                        binding = ActivityMainBinding.inflate(layoutInflater)
                        setContentView(binding.root)
                        binding.textViewTitle.text = "Hello, ViewBinding"
                    }
                }
                ```

                In a Fragment, inflate in onCreateView() and clear the reference in onDestroyView() to prevent memory leaks:

                ```kotlin
                private var _binding: FragmentHomeBinding? = null
                private val binding get() = _binding!!

                override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
                    _binding = FragmentHomeBinding.inflate(inflater, container, false)
                    return binding.root
                }

                override fun onDestroyView() {
                    super.onDestroyView()
                    _binding = null
                }
                ```
            """.trimIndent(),
            requirements = listOf(
                "Enable viewBinding in the module's build.gradle buildFeatures block",
                "Inflate ActivityMainBinding in an Activity and set it as the content view",
                "In a Fragment, clear the binding reference in onDestroyView()",
                "Access at least one view through the binding object instead of findViewById()",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.Checklist(
                        listOf(
                            ChecklistItem(
                                description = "viewBinding = true declared in buildFeatures",
                                hint = "Add it inside the android { buildFeatures { } } block",
                            ),
                            ChecklistItem(
                                description = "No findViewById() calls in Activities or Fragments that use ViewBinding",
                                hint = "Replace every R.id.xxx lookup with binding.xxx",
                            ),
                            ChecklistItem(
                                description = "Fragment nullifies _binding in onDestroyView()",
                                hint = "Forgetting this causes a memory leak because the binding holds a reference to the View hierarchy",
                            ),
                        )
                    ),
                    ValidationType.Quiz(
                        listOf(
                            QuizQuestion(
                                question = "What naming convention does ViewBinding use to generate the binding class from a layout filename?",
                                options = listOf(
                                    "The filename as-is with a 'Binding' suffix",
                                    "Snake_case converted to PascalCase with a 'Binding' suffix",
                                    "Lowercase filename with 'Binding' appended",
                                    "The layout name prefixed with 'View'",
                                ),
                                correctIndex = 1,
                                explanation = "activity_main.xml becomes ActivityMainBinding. Underscores are removed and each segment is capitalized (snake_case to PascalCase), then 'Binding' is appended.",
                            ),
                            QuizQuestion(
                                question = "Why must you set _binding = null in Fragment.onDestroyView()?",
                                options = listOf(
                                    "The binding class is not parcelable and must be explicitly destroyed",
                                    "The Fragment outlives its View; holding a binding reference prevents the View hierarchy from being garbage-collected",
                                    "The system automatically recreates the binding after onDestroyView()",
                                    "ViewBinding requires explicit cleanup due to a known framework bug",
                                ),
                                correctIndex = 1,
                                explanation = "A Fragment's lifecycle extends beyond its View. If the binding (which references Views) is not cleared, those Views cannot be garbage-collected, causing a memory leak.",
                            ),
                            QuizQuestion(
                                question = "How do you exclude a specific layout from ViewBinding generation?",
                                options = listOf(
                                    "Add tools:ignore='ViewBinding' to the root view",
                                    "Add tools:viewBindingIgnore='true' to the root element of the layout",
                                    "Prefix the layout filename with 'ignore_'",
                                    "Set viewBinding = false on that individual file in build.gradle",
                                ),
                                correctIndex = 1,
                                explanation = "Adding tools:viewBindingIgnore='true' to the root element of a layout XML file instructs the ViewBinding compiler to skip generating a binding class for it.",
                            ),
                        )
                    ),
                )
            ),
            hints = listOf(
                "The generated binding class name derives directly from the XML filename",
                "Use the two-argument inflate() overload in Fragments: inflate(inflater, container, false)",
                "Both the nullable _binding field and the non-null binding property are idiomatic — do not merge them into one",
            ),
        ),
        Challenge(
            id = "cat2_binding_intermediate",
            categoryId = "cat2",
            title = "DataBinding Two-Way",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                DataBinding extends the static view reference generation of ViewBinding with expression language in XML layouts, observable data binding, and two-way binding. Two-way binding keeps a UI widget and a data source synchronized in both directions without manual listeners.

                To enable DataBinding, wrap your layout in a <layout> tag and enable the feature:

                ```kotlin
                android {
                    buildFeatures {
                        dataBinding = true
                    }
                }
                ```

                ```xml
                <layout xmlns:android="http://schemas.android.com/apk/res/android">
                    <data>
                        <variable name="viewModel" type="com.example.UserViewModel" />
                    </data>
                    <LinearLayout ...>
                        <EditText
                            android:text="@={viewModel.userName}" />
                    </LinearLayout>
                </layout>
                ```

                The @={} syntax enables two-way binding. Changes in the EditText update viewModel.userName, and changes to viewModel.userName update the EditText. The ViewModel property must be either a MutableLiveData or an ObservableField:

                ```kotlin
                class UserViewModel : ViewModel() {
                    val userName: MutableLiveData<String> = MutableLiveData("")
                }
                ```

                In the Activity, bind the ViewModel and set the lifecycle owner so LiveData observations work:

                ```kotlin
                val binding = ActivityUserBinding.inflate(layoutInflater)
                binding.viewModel = viewModel
                binding.lifecycleOwner = this
                setContentView(binding.root)
                ```

                Two-way binding uses InverseBindingAdapters under the hood. For standard widgets (EditText, CheckBox, RatingBar) these are provided by the library. For custom widgets you must supply both a @BindingAdapter and a @InverseBindingAdapter.
            """.trimIndent(),
            requirements = listOf(
                "Enable dataBinding in build.gradle and wrap the layout in <layout>",
                "Bind a MutableLiveData<String> property using @={} two-way syntax to an EditText",
                "Set binding.lifecycleOwner so LiveData updates propagate to the UI",
                "Verify that programmatic changes to the LiveData update the EditText text",
                "Verify that user input in the EditText updates the LiveData value",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat2BindingIntermediateTest",
                codeStub = """
                    import androidx.databinding.ObservableField
                    import androidx.lifecycle.MutableLiveData
                    import androidx.lifecycle.ViewModel

                    // TODO: Define a ViewModel with a MutableLiveData<String> property for two-way binding
                    class UserViewModel : ViewModel() {
                        // TODO: Declare userName as MutableLiveData<String> with an empty initial value
                        val userName: MutableLiveData<String> = MutableLiveData("")
                    }

                    // In your layout XML, wrap with <layout> and use two-way binding:
                    // <EditText android:text="@={viewModel.userName}" />

                    // In your Activity:
                    // val binding = ActivityUserBinding.inflate(layoutInflater)
                    // binding.viewModel = viewModel
                    // TODO: Set binding.lifecycleOwner so LiveData updates propagate to the UI
                    // binding.lifecycleOwner = this
                    // setContentView(binding.root)
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "ViewModel uses MutableLiveData",
                        pattern = "MutableLiveData\\s*<\\s*String\\s*>",
                        hint = "Declare the property as MutableLiveData<String> for two-way binding support",
                    ),
                    CodeValidationRule(
                        name = "Two-way binding syntax in layout",
                        pattern = "@=\\{",
                        hint = "Use @={} syntax (not @{}) in the XML layout for two-way binding",
                    ),
                    CodeValidationRule(
                        name = "Sets lifecycleOwner on binding",
                        pattern = "binding\\.lifecycleOwner\\s*=",
                        hint = "Set binding.lifecycleOwner = this (or viewLifecycleOwner in Fragment) so LiveData updates are observed",
                    ),
                    CodeValidationRule(
                        name = "dataBinding enabled in build.gradle",
                        pattern = "dataBinding\\s*=\\s*true",
                        hint = "Enable dataBinding in the android { buildFeatures { } } block of build.gradle",
                    ),
                    CodeValidationRule(
                        name = "Layout wrapped in <layout> tag",
                        pattern = "<layout",
                        hint = "Wrap the XML layout root element with <layout> to enable DataBinding",
                    ),
                ),
            ),
            hints = listOf(
                "lifecycleOwner must be set before the layout is first laid out, otherwise LiveData changes will not trigger UI updates",
                "Use InstantTaskExecutorRule in unit tests to make LiveData deliver values synchronously",
                "Two-way binding generates an InverseBindingListener under the hood; inspect the generated binding class to understand the mechanism",
            ),
        ),
        Challenge(
            id = "cat2_binding_advanced",
            categoryId = "cat2",
            title = "Custom BindingAdapters",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                BindingAdapters are static extension points that allow DataBinding to set properties on views that have no built-in binding support, or to override the default behavior of standard attributes. They are annotated with @BindingAdapter.

                ```kotlin
                @BindingAdapter("imageUrl")
                fun ImageView.loadImage(url: String?) {
                    if (url != null) {
                        Glide.with(this).load(url).into(this)
                    } else {
                        setImageDrawable(null)
                    }
                }
                ```

                In XML, use the custom attribute name:

                ```xml
                <ImageView
                    app:imageUrl="@{viewModel.avatarUrl}" />
                ```

                BindingAdapters can take multiple parameters, which DataBinding will pass only when all bound values are non-null. This is useful for compound bindings:

                ```kotlin
                @BindingAdapter("visibleIf")
                fun View.setVisibleIf(condition: Boolean) {
                    visibility = if (condition) View.VISIBLE else View.GONE
                }
                ```

                For old-value / new-value adapters, use a two-parameter overload where the first parameter receives the previous value and the second receives the new value. This allows animated transitions:

                ```kotlin
                @BindingAdapter("animatedVisibility")
                fun View.setAnimatedVisibility(oldValue: Boolean, newValue: Boolean) {
                    if (oldValue != newValue) {
                        if (newValue) animate().alpha(1f).setDuration(200)
                        else animate().alpha(0f).setDuration(200)
                    }
                }
                ```

                BindingAdapters must be either top-level functions or static Java methods. They are discovered at compile time via annotation processing. Conflicts between adapter methods with the same attribute name cause a compilation error.
            """.trimIndent(),
            requirements = listOf(
                "Write a @BindingAdapter for 'imageUrl' that loads an image using Coil",
                "Write a @BindingAdapter for 'visibleIf' that toggles View visibility",
                "Write an adapter for a custom attribute with two bound parameters",
                "Use the adapters in a DataBinding layout and verify they compile",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.UnitTest(
                        testClassName = "Cat2BindingAdvancedTest",
                        codeStub = """
                            import androidx.databinding.BindingAdapter
                            import android.view.View
                            import android.widget.ImageView
                            import coil.load

                            // TODO: Write a @BindingAdapter for the 'imageUrl' attribute that loads an image using Coil
                            @BindingAdapter("imageUrl")
                            fun ImageView.loadImage(url: String?) {
                                // TODO: Use Coil's load() extension to load url, handle null by clearing the image
                            }

                            // TODO: Write a @BindingAdapter for 'visibleIf' that sets View.VISIBLE or View.GONE
                            @BindingAdapter("visibleIf")
                            fun View.setVisibleIf(condition: Boolean) {
                                // TODO: Set visibility based on condition
                            }

                            // TODO: Write a @BindingAdapter with two bound parameters (e.g., 'textColor' + 'textStyle')
                            @BindingAdapter("textColor", "textStyle", requireAll = false)
                            fun android.widget.TextView.applyTextFormatting(color: Int?, bold: Boolean?) {
                                // TODO: Apply color and bold style when provided
                            }
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "imageUrl BindingAdapter defined",
                                pattern = "@BindingAdapter\\s*\\(\\s*[\"']imageUrl[\"']\\s*\\)",
                                hint = "Annotate the imageUrl function with @BindingAdapter(\"imageUrl\")",
                            ),
                            CodeValidationRule(
                                name = "visibleIf BindingAdapter defined",
                                pattern = "@BindingAdapter\\s*\\(\\s*[\"']visibleIf[\"']\\s*\\)",
                                hint = "Annotate the visibleIf function with @BindingAdapter(\"visibleIf\")",
                            ),
                            CodeValidationRule(
                                name = "BindingAdapter uses Coil for image loading",
                                pattern = "\\.load\\s*\\(",
                                hint = "Use Coil's load() extension function on ImageView to load the URL",
                            ),
                            CodeValidationRule(
                                name = "visibleIf sets VISIBLE or GONE",
                                pattern = "View\\.VISIBLE|View\\.GONE",
                                hint = "Set visibility = View.VISIBLE when condition is true, View.GONE otherwise",
                            ),
                            CodeValidationRule(
                                name = "Multi-parameter BindingAdapter uses requireAll",
                                pattern = "@BindingAdapter\\s*\\([^)]+requireAll\\s*=",
                                hint = "Use requireAll = false when not all attributes are required to be set together",
                            ),
                            CodeValidationRule(
                                name = "BindingAdapters are top-level or in object",
                                pattern = "^@BindingAdapter",
                                hint = "BindingAdapters must be top-level functions or static Java methods — not inside a class",
                            ),
                        ),
                    ),
                    ValidationType.Quiz(
                        listOf(
                            QuizQuestion(
                                question = "What happens when two @BindingAdapter methods declare the same attribute name in the same module?",
                                options = listOf(
                                    "The second declaration silently overrides the first",
                                    "A runtime ClassCastException occurs",
                                    "A compilation error is reported by the DataBinding annotation processor",
                                    "The system picks the one declared in the file listed first alphabetically",
                                ),
                                correctIndex = 2,
                                explanation = "DataBinding's annotation processor detects duplicate adapter declarations for the same attribute and fails the build with a compilation error.",
                            ),
                            QuizQuestion(
                                question = "Which signature allows a @BindingAdapter to receive the previous value along with the new value?",
                                options = listOf(
                                    "fun View.adapter(new: T) — DataBinding always provides the old value implicitly",
                                    "fun View.adapter(old: T, new: T) — annotate with @BindingAdapter(\"attr\", requireAll = false)",
                                    "fun View.adapter(old: T, new: T) — DataBinding injects old value when the parameter count is 2",
                                    "You must use @InverseBindingAdapter to receive the previous value",
                                ),
                                correctIndex = 2,
                                explanation = "When a @BindingAdapter method takes two parameters of the same type, DataBinding treats the first as the old (previous) value and the second as the new value, enabling diff-based logic.",
                            ),
                            QuizQuestion(
                                question = "When requireAll = false is set on @BindingAdapter with multiple attributes, when is the method called?",
                                options = listOf(
                                    "Only when all listed attributes are bound in the layout",
                                    "When any one of the listed attributes changes, with null for unbound attributes",
                                    "The method is never called — requireAll = false is only for documentation",
                                    "When the View is first inflated, regardless of binding state",
                                ),
                                correctIndex = 1,
                                explanation = "With requireAll = false, the adapter fires when any of its attributes change. Attributes not bound in the layout are passed as null (or default primitive values).",
                            ),
                        )
                    ),
                )
            ),
            hints = listOf(
                "BindingAdapters as extension functions must be top-level, not inside a class or object",
                "Use requireAll = false when not all attributes will always be set together in the layout",
                "Test BindingAdapters by calling them directly in unit tests — they are plain functions",
            ),
        ),
        // endregion

        // region 2.3 LiveData & ViewModel
        Challenge(
            id = "cat2_livedata_junior",
            categoryId = "cat2",
            title = "ViewModel with LiveData",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                ViewModel is a lifecycle-aware component that survives configuration changes (e.g., screen rotation). It stores and manages UI-related data. LiveData is an observable data holder that is also lifecycle-aware — it only delivers updates to active (STARTED or RESUMED) observers, preventing crashes from updating destroyed UI.

                ```kotlin
                class CounterViewModel : ViewModel() {
                    private val _count = MutableLiveData(0)
                    val count: LiveData<Int> = _count

                    fun increment() {
                        _count.value = (_count.value ?: 0) + 1
                    }
                }
                ```

                The ViewModel exposes only immutable LiveData publicly, while holding a private MutableLiveData. This encapsulation prevents external code from posting values directly.

                ```kotlin
                class CounterFragment : Fragment() {
                    private val viewModel: CounterViewModel by viewModels()

                    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
                        viewModel.count.observe(viewLifecycleOwner) { count ->
                            binding.textViewCount.text = count.toString()
                        }
                        binding.buttonIncrement.setOnClickListener { viewModel.increment() }
                    }
                }
                ```

                Always pass viewLifecycleOwner (not this) as the LifecycleOwner when observing in a Fragment. This ensures the observer is removed when the Fragment's View is destroyed, not when the Fragment itself is destroyed.

                In unit tests, InstantTaskExecutorRule swaps the background executor used by LiveData with one that executes tasks synchronously, making the test deterministic.
            """.trimIndent(),
            requirements = listOf(
                "Create a ViewModel with a private MutableLiveData and a public LiveData property",
                "Observe the LiveData in a Fragment using viewLifecycleOwner",
                "Update the LiveData value from a UI action (button click)",
                "Unit test the ViewModel with InstantTaskExecutorRule",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat2LivedataJuniorTest",
                codeStub = """
                    import androidx.lifecycle.LiveData
                    import androidx.lifecycle.MutableLiveData
                    import androidx.lifecycle.ViewModel

                    // TODO: Create a CounterViewModel with encapsulated MutableLiveData
                    class CounterViewModel : ViewModel() {
                        // TODO: Declare a private MutableLiveData backing field
                        private val _count = MutableLiveData(0)
                        // TODO: Expose it as immutable LiveData
                        val count: LiveData<Int> = _count

                        // TODO: Implement an increment function that updates the LiveData value
                        fun increment() {
                            // TODO: Safely increment, handling the nullable Int value
                        }
                    }

                    // In a Fragment, observe with viewLifecycleOwner:
                    // viewModel.count.observe(viewLifecycleOwner) { count ->
                    //     binding.textViewCount.text = count.toString()
                    // }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "Private MutableLiveData backing field",
                        pattern = "private\\s+val\\s+_\\w+\\s*=\\s*MutableLiveData",
                        hint = "Declare the MutableLiveData as private with an underscore prefix (e.g., _count)",
                    ),
                    CodeValidationRule(
                        name = "Public LiveData exposed as immutable",
                        pattern = "val\\s+\\w+\\s*:\\s*LiveData<",
                        hint = "Expose only LiveData<T> publicly, backed by the private MutableLiveData",
                    ),
                    CodeValidationRule(
                        name = "ViewModel extends ViewModel class",
                        pattern = "class\\s+\\w+\\s*:\\s*ViewModel\\s*\\(\\s*\\)",
                        hint = "Extend ViewModel() from the lifecycle-viewmodel-ktx artifact",
                    ),
                    CodeValidationRule(
                        name = "LiveData observed with viewLifecycleOwner",
                        pattern = "observe\\s*\\(\\s*viewLifecycleOwner",
                        hint = "Pass viewLifecycleOwner (not 'this') as the LifecycleOwner to prevent memory leaks in Fragments",
                    ),
                    CodeValidationRule(
                        name = "InstantTaskExecutorRule used in tests",
                        pattern = "InstantTaskExecutorRule",
                        hint = "Add @get:Rule val rule = InstantTaskExecutorRule() to synchronize LiveData in unit tests",
                    ),
                ),
            ),
            hints = listOf(
                "Use by viewModels() delegate from fragment-ktx for concise ViewModel retrieval",
                "In tests, apply @get:Rule val rule = InstantTaskExecutorRule() to synchronize LiveData",
                "Call liveData.observeForever() in tests and remember to removeObserver() in tearDown()",
            ),
        ),
        Challenge(
            id = "cat2_livedata_intermediate",
            categoryId = "cat2",
            title = "LiveData Transformations",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                LiveData transformations let you derive new LiveData instances from existing ones using functional operators, keeping all observation lifecycle-aware.

                Transformations.map() applies a function to each value emitted by the source LiveData:

                ```kotlin
                val userName: LiveData<String> = Transformations.map(userLiveData) { user ->
                    "${'$'}{user.firstName} ${'$'}{user.lastName}"
                }
                ```

                Transformations.switchMap() is used when the new LiveData depends on a key that itself is observed. It switches the active source whenever the key changes:

                ```kotlin
                val selectedUserId = MutableLiveData<String>()
                val userDetails: LiveData<User> = Transformations.switchMap(selectedUserId) { id ->
                    repository.getUserById(id)
                }
                ```

                MediatorLiveData combines multiple LiveData sources into one. Each source can have its own transformation or merge strategy:

                ```kotlin
                val merged = MediatorLiveData<String>().apply {
                    addSource(liveDataA) { value = "A: ${'$'}it" }
                    addSource(liveDataB) { value = "B: ${'$'}it" }
                }
                ```

                These operators compose well. You can chain map() and switchMap() to build complex reactive pipelines while retaining full lifecycle awareness. When migrating to StateFlow, the equivalent operators are map and flatMapLatest from the Kotlin Flow API.
            """.trimIndent(),
            requirements = listOf(
                "Use Transformations.map() to derive a display string from a data LiveData",
                "Use Transformations.switchMap() to load data based on a selected ID",
                "Combine two LiveData sources using MediatorLiveData",
                "Unit test each transformation with InstantTaskExecutorRule",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat2LivedataIntermediateTest",
                codeStub = """
                    import androidx.lifecycle.LiveData
                    import androidx.lifecycle.MediatorLiveData
                    import androidx.lifecycle.MutableLiveData
                    import androidx.lifecycle.Transformations
                    import androidx.lifecycle.ViewModel

                    data class User(val firstName: String, val lastName: String)

                    class TransformationsViewModel(
                        private val repository: UserRepository,
                    ) : ViewModel() {

                        private val userLiveData = MutableLiveData<User>()

                        // TODO: Use Transformations.map() to derive a full name display string from userLiveData
                        val displayName: LiveData<String> = Transformations.map(userLiveData) { user ->
                            // TODO: Return "${'$'}{user.firstName} ${'$'}{user.lastName}"
                            ""
                        }

                        // TODO: Use Transformations.switchMap() to load user details based on a selected ID
                        val selectedUserId = MutableLiveData<String>()
                        val userDetails: LiveData<User> = Transformations.switchMap(selectedUserId) { id ->
                            // TODO: Call repository.getUserById(id) and return the resulting LiveData
                            MutableLiveData()
                        }

                        // TODO: Combine two LiveData sources using MediatorLiveData
                        val merged = MediatorLiveData<String>().apply {
                            // TODO: addSource for liveDataA and liveDataB
                        }
                    }

                    interface UserRepository {
                        fun getUserById(id: String): LiveData<User>
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "Uses Transformations.map()",
                        pattern = "Transformations\\.map\\s*\\(",
                        hint = "Use Transformations.map() to derive a new LiveData value from an existing one",
                    ),
                    CodeValidationRule(
                        name = "Uses Transformations.switchMap()",
                        pattern = "Transformations\\.switchMap\\s*\\(",
                        hint = "Use Transformations.switchMap() when the derived LiveData depends on a key that itself is observed",
                    ),
                    CodeValidationRule(
                        name = "MediatorLiveData used to combine sources",
                        pattern = "MediatorLiveData\\s*<",
                        hint = "Create a MediatorLiveData and call addSource() for each LiveData you want to combine",
                    ),
                    CodeValidationRule(
                        name = "MediatorLiveData.addSource() called",
                        pattern = "addSource\\s*\\(",
                        hint = "Call addSource() on the MediatorLiveData to register each upstream LiveData source",
                    ),
                    CodeValidationRule(
                        name = "InstantTaskExecutorRule used in tests",
                        pattern = "InstantTaskExecutorRule",
                        hint = "Transformations are lazy and need a test rule to deliver values synchronously",
                    ),
                ),
            ),
            hints = listOf(
                "Transformations.map() and switchMap() are lazy — they only activate when observed",
                "MediatorLiveData's addSource() registers a new source; call removeSource() to stop observing",
                "In tests, set values on source LiveData then assert on the derived LiveData's value",
            ),
        ),
        Challenge(
            id = "cat2_livedata_advanced",
            categoryId = "cat2",
            title = "Migration to StateFlow",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                StateFlow is the Kotlin Coroutines equivalent of LiveData. It is a hot Flow that holds the current state and emits it to new collectors. Unlike LiveData, StateFlow does not depend on the Android lifecycle library — it is pure Kotlin and works in shared code (KMP).

                The key differences from LiveData: StateFlow always has a value (initial state is required), it uses structural equality to determine whether to emit (LiveData always emits). StateFlow is a regular Flow, so it composes with all Flow operators.

                ```kotlin
                class UserViewModel : ViewModel() {
                    private val _uiState = MutableStateFlow<UserUiState>(UserUiState.Loading)
                    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()

                    fun loadUser(id: String) {
                        viewModelScope.launch {
                            _uiState.value = UserUiState.Loading
                            try {
                                val user = repository.getUser(id)
                                _uiState.value = UserUiState.Success(user)
                            } catch (e: IOException) {
                                _uiState.value = UserUiState.Error(e.message ?: "Unknown error")
                            }
                        }
                    }
                }
                ```

                In a Fragment, collect StateFlow using collectAsStateWithLifecycle() in Compose or with repeatOnLifecycle() in Views:

                ```kotlin
                viewLifecycleOwner.lifecycleScope.launch {
                    viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                        viewModel.uiState.collect { state ->
                            render(state)
                        }
                    }
                }
                ```

                Never collect a Flow inside lifecycleScope.launch alone without repeatOnLifecycle. Doing so does not stop collection when the app goes to background, which wastes resources and can cause crashes.
            """.trimIndent(),
            requirements = listOf(
                "Replace MutableLiveData with MutableStateFlow in a ViewModel",
                "Expose the state as StateFlow using asStateFlow()",
                "Collect the StateFlow in a Fragment using repeatOnLifecycle(STARTED)",
                "Unit test the ViewModel with Turbine and a TestCoroutineDispatcher",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.UnitTest(
                        testClassName = "Cat2LivedataAdvancedTest",
                        codeStub = """
                            import androidx.lifecycle.ViewModel
                            import androidx.lifecycle.viewModelScope
                            import kotlinx.coroutines.flow.MutableStateFlow
                            import kotlinx.coroutines.flow.StateFlow
                            import kotlinx.coroutines.flow.asStateFlow
                            import kotlinx.coroutines.launch
                            import java.io.IOException

                            sealed interface UserUiState {
                                data object Loading : UserUiState
                                data class Success(val user: User) : UserUiState
                                data class Error(val message: String) : UserUiState
                            }

                            // TODO: Implement a ViewModel using MutableStateFlow instead of MutableLiveData
                            class UserViewModel(
                                private val repository: UserRepository,
                            ) : ViewModel() {

                                // TODO: Declare private MutableStateFlow with initial Loading state
                                private val _uiState = MutableStateFlow<UserUiState>(UserUiState.Loading)
                                // TODO: Expose as read-only StateFlow using asStateFlow()
                                val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()

                                fun loadUser(id: String) {
                                    viewModelScope.launch {
                                        _uiState.value = UserUiState.Loading
                                        // TODO: Call repository, update _uiState to Success or Error
                                        // Catch IOException specifically — never catch bare Exception
                                    }
                                }
                            }

                            // Collect in Fragment using repeatOnLifecycle:
                            // viewLifecycleOwner.lifecycleScope.launch {
                            //     viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                            //         viewModel.uiState.collect { state -> render(state) }
                            //     }
                            // }
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "MutableStateFlow with initial state",
                                pattern = "MutableStateFlow\\s*<",
                                hint = "Declare the state as MutableStateFlow with a required initial value",
                            ),
                            CodeValidationRule(
                                name = "StateFlow exposed via asStateFlow()",
                                pattern = "\\.asStateFlow\\s*\\(\\s*\\)",
                                hint = "Call asStateFlow() on the MutableStateFlow to expose a read-only StateFlow",
                            ),
                            CodeValidationRule(
                                name = "Sealed interface for UiState",
                                pattern = "sealed\\s+(?:interface|class)\\s+\\w*UiState",
                                hint = "Define a sealed interface with Loading, Success, and Error states",
                            ),
                            CodeValidationRule(
                                name = "Collected with repeatOnLifecycle",
                                pattern = "repeatOnLifecycle\\s*\\(",
                                hint = "Collect StateFlow inside repeatOnLifecycle(Lifecycle.State.STARTED) to respect the lifecycle",
                            ),
                            CodeValidationRule(
                                name = "Turbine used in tests",
                                pattern = "\\.test\\s*\\{",
                                hint = "Use Turbine's flow.test { } in unit tests to assert on emitted states",
                            ),
                        ),
                    ),
                    ValidationType.Quiz(
                        listOf(
                            QuizQuestion(
                                question = "What is the main behavioral difference between StateFlow and LiveData regarding equal values?",
                                options = listOf(
                                    "LiveData skips identical values; StateFlow always emits",
                                    "StateFlow skips emission when the new value equals the current value; LiveData always delivers",
                                    "Both skip equal values, but StateFlow uses identity equality and LiveData uses structural equality",
                                    "There is no behavioral difference — both always emit every assigned value",
                                ),
                                correctIndex = 1,
                                explanation = "StateFlow uses structural equality (equals()). If you set the same value, no new emission occurs. LiveData, on the contrary, notifies observers every time setValue() or postValue() is called.",
                            ),
                            QuizQuestion(
                                question = "Why is launching a Flow collection inside lifecycleScope.launch {} alone considered incorrect?",
                                options = listOf(
                                    "lifecycleScope.launch cancels when the Activity is paused, causing missed emissions",
                                    "The coroutine keeps collecting while the app is in the background, wasting resources and risking crashes on UI updates",
                                    "StateFlow requires Dispatchers.Main.immediate and lifecycleScope uses Dispatchers.Default",
                                    "Flow collection must be inside a suspend function, not a coroutine builder",
                                ),
                                correctIndex = 1,
                                explanation = "lifecycleScope.launch does not stop on STOP. The flow keeps collecting while the UI is invisible. repeatOnLifecycle(STARTED) cancels and restarts collection based on the lifecycle state.",
                            ),
                            QuizQuestion(
                                question = "What does asStateFlow() do when called on a MutableStateFlow?",
                                options = listOf(
                                    "Creates a cold copy that only emits to new collectors",
                                    "Returns a read-only StateFlow view that prevents external mutation",
                                    "Converts the MutableStateFlow into a SharedFlow",
                                    "Caches the last 10 values for new collectors",
                                ),
                                correctIndex = 1,
                                explanation = "asStateFlow() returns a StateFlow that delegates to the MutableStateFlow but does not expose the value setter. It is the StateFlow equivalent of LiveData's val backing property pattern.",
                            ),
                        )
                    ),
                )
            ),
            hints = listOf(
                "Use Turbine's flow.test { } in unit tests to assert on emitted states sequentially",
                "Use UnconfinedTestDispatcher or StandardTestDispatcher in viewModelScope for coroutine tests",
                "When refactoring, update the observer site to use repeatOnLifecycle at the same time as you change the ViewModel",
            ),
        ),
        Challenge(
            id = "cat2_livedata_expert",
            categoryId = "cat2",
            title = "Multi-Module SharedViewModel",
            difficulty = Difficulty.EXPERT,
            theoryContent = """
                In multi-module architectures, feature modules cannot depend on each other. Yet, two features may need to share state — for example, a cart badge count shared between a product list feature and a checkout feature.

                The recommended pattern is to scope the shared ViewModel to the Activity or a parent NavGraph entry, and access it from each feature module's Fragment using activityViewModels() or by providing a custom ViewModelStoreOwner.

                ```kotlin
                // In :feature:cart module — scoped to Activity
                class CartViewModel : ViewModel() {
                    private val _itemCount = MutableStateFlow(0)
                    val itemCount: StateFlow<Int> = _itemCount.asStateFlow()

                    fun addItem() { _itemCount.update { it + 1 } }
                }
                ```

                ```kotlin
                // In :feature:product Fragment
                private val cartViewModel: CartViewModel by activityViewModels()
                ```

                ```kotlin
                // In :feature:checkout Fragment
                private val cartViewModel: CartViewModel by activityViewModels()
                ```

                The ViewModel class must live in a module that both feature modules can depend on (e.g., :core:cart or :domain:cart) to avoid a circular dependency. Feature modules import the shared ViewModel from the core module.

                An alternative is to use a NavGraph-scoped ViewModel. If both features are within the same navigation graph, scope the ViewModel to the graph entry:

                ```kotlin
                val navBackStackEntry = findNavController().getBackStackEntry(R.id.nav_graph_main)
                val sharedViewModel: SharedViewModel by navGraphViewModels(R.id.nav_graph_main)
                ```

                NavGraph-scoped ViewModels are destroyed when the user navigates out of the graph, making them more appropriate for transient shared state than Activity-scoped ones.
            """.trimIndent(),
            requirements = listOf(
                "Define a shared ViewModel in a :core module accessible by both feature modules",
                "Access the shared ViewModel from two different feature Fragments using activityViewModels()",
                "Verify that state changes in one Fragment are visible in the other without direct coupling",
                "Write a unit test that verifies the shared state updates correctly",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.UnitTest(
                        testClassName = "Cat2LivedataExpertTest",
                        codeStub = """
                            import androidx.lifecycle.ViewModel
                            import kotlinx.coroutines.flow.MutableStateFlow
                            import kotlinx.coroutines.flow.StateFlow
                            import kotlinx.coroutines.flow.asStateFlow
                            import kotlinx.coroutines.flow.update

                            // TODO: Define this shared ViewModel in a :core module, not in a feature module
                            // Both :feature:product and :feature:checkout must be able to access it
                            class CartViewModel : ViewModel() {

                                // TODO: Declare item count as a private MutableStateFlow
                                private val _itemCount = MutableStateFlow(0)
                                // TODO: Expose as read-only StateFlow
                                val itemCount: StateFlow<Int> = _itemCount.asStateFlow()

                                // TODO: Implement addItem() using StateFlow.update for safe concurrent increments
                                fun addItem() {
                                    // TODO: Use _itemCount.update { it + 1 }
                                }

                                // TODO: Implement removeItem() ensuring count does not go below zero
                                fun removeItem() {
                                    // TODO: Use _itemCount.update { maxOf(0, it - 1) }
                                }
                            }

                            // In each feature Fragment, access the shared ViewModel:
                            // private val cartViewModel: CartViewModel by activityViewModels()
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "StateFlow.update() used for atomic state change",
                                pattern = "_\\w+\\.update\\s*\\{",
                                hint = "Use the update { } extension on MutableStateFlow for safe, atomic state modifications",
                            ),
                            CodeValidationRule(
                                name = "Shared ViewModel accessed via activityViewModels()",
                                pattern = "by\\s+activityViewModels\\s*\\(\\s*\\)",
                                hint = "Use by activityViewModels() in each feature Fragment to share the same ViewModel instance",
                            ),
                            CodeValidationRule(
                                name = "StateFlow exposed with asStateFlow()",
                                pattern = "\\.asStateFlow\\s*\\(\\s*\\)",
                                hint = "Expose the StateFlow using asStateFlow() to prevent external mutation",
                            ),
                            CodeValidationRule(
                                name = "ViewModel extends ViewModel",
                                pattern = "class\\s+\\w+\\s*:\\s*ViewModel\\s*\\(\\s*\\)",
                                hint = "The shared ViewModel must extend ViewModel()",
                            ),
                            CodeValidationRule(
                                name = "Unit test verifies shared state propagation",
                                pattern = "fun\\s+\\w+_given\\w+_\\w+\\s*\\(\\s*\\)",
                                hint = "Write a unit test that calls addItem() and asserts the updated itemCount value",
                            ),
                        ),
                    ),
                    ValidationType.Quiz(
                        listOf(
                            QuizQuestion(
                                question = "Where should the shared ViewModel class live in a multi-module project to avoid circular dependencies?",
                                options = listOf(
                                    "In the :app module so all feature modules can access it",
                                    "In one of the feature modules — the other feature depends on that module",
                                    "In a :core or :domain module that both feature modules depend on",
                                    "Each feature module has its own copy of the ViewModel class",
                                ),
                                correctIndex = 2,
                                explanation = "Placing the shared ViewModel in a :core or :domain module keeps the dependency graph acyclic. Both feature modules depend on :core but not on each other.",
                            ),
                            QuizQuestion(
                                question = "What is the lifecycle of a NavGraph-scoped ViewModel compared to an Activity-scoped ViewModel?",
                                options = listOf(
                                    "NavGraph-scoped ViewModels outlive the Activity; Activity-scoped are shorter",
                                    "NavGraph-scoped ViewModels are cleared when the user pops out of the graph; Activity-scoped survive until the Activity finishes",
                                    "Both have exactly the same lifecycle — they are both bound to the back stack",
                                    "NavGraph-scoped ViewModels survive configuration changes but Activity-scoped do not",
                                ),
                                correctIndex = 1,
                                explanation = "A NavGraph-scoped ViewModel is destroyed when the Navigation back stack entry for that graph is popped. An Activity-scoped ViewModel lives until the Activity is finished (or the process dies).",
                            ),
                            QuizQuestion(
                                question = "Which delegate should a Fragment use to retrieve a ViewModel scoped to the parent NavGraph?",
                                options = listOf(
                                    "by viewModels()",
                                    "by activityViewModels()",
                                    "by navGraphViewModels(R.id.nav_graph_id)",
                                    "by parentFragmentManager.viewModels()",
                                ),
                                correctIndex = 2,
                                explanation = "by navGraphViewModels(graphId) retrieves or creates a ViewModel scoped to the specified back stack entry. activityViewModels() scopes to the Activity, which is broader.",
                            ),
                        )
                    ),
                )
            ),
            hints = listOf(
                "Use by activityViewModels() only when both features truly need Activity-level lifetime for the state",
                "Module-level Hilt scoping (@ActivityRetainedScoped) is an alternative to sharing via ViewModel delegate",
                "The ViewModel class must be on the classpath of both feature modules — put it in a shared :core module",
            ),
        ),
        // endregion

        // region 2.4 Navigation Component
        Challenge(
            id = "cat2_nav_junior",
            categoryId = "cat2",
            title = "Navigation Graph with Safe Args",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                The Navigation Component manages Fragment transactions, deep links, and back stack in a declarative navigation graph XML. NavController is the central component that orchestrates navigation actions.

                Define destinations and actions in the navigation graph:

                ```xml
                <navigation xmlns:android="..."
                    xmlns:app="..."
                    app:startDestination="@id/homeFragment">

                    <fragment android:id="@+id/homeFragment" android:name="...HomeFragment">
                        <action android:id="@+id/action_home_to_detail"
                            app:destination="@id/detailFragment" />
                    </fragment>

                    <fragment android:id="@+id/detailFragment" android:name="...DetailFragment">
                        <argument android:name="itemId" app:argType="string" />
                    </fragment>
                </navigation>
                ```

                Safe Args generates type-safe directions and arguments classes at compile time, replacing Bundle-based argument passing:

                ```kotlin
                // Navigate from HomeFragment
                val action = HomeFragmentDirections.actionHomeToDetail(itemId = "item_42")
                findNavController().navigate(action)

                // Receive in DetailFragment
                val args: DetailFragmentArgs by navArgs()
                val itemId = args.itemId
                ```

                Safe Args eliminates stringly-typed argument keys and provides compile-time safety for navigation parameter types. Add the Safe Args Gradle plugin to your project to enable generation.

                ```kotlin
                // build.gradle (project level)
                classpath("androidx.navigation:navigation-safe-args-gradle-plugin:${'$'}navVersion")

                // build.gradle (module level)
                apply plugin: "androidx.navigation.safeargs.kotlin"
                ```
            """.trimIndent(),
            requirements = listOf(
                "Define a navigation graph with at least two destinations",
                "Pass a String argument from HomeFragment to DetailFragment using Safe Args",
                "Retrieve the argument in DetailFragment using navArgs() delegate",
                "Navigate using the generated Directions class, not raw bundle keys",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat2NavJuniorTest",
                codeStub = """
                    import androidx.navigation.fragment.findNavController
                    import androidx.navigation.fragment.navArgs

                    // Navigation graph (res/navigation/nav_graph.xml):
                    // <navigation app:startDestination="@id/homeFragment">
                    //   <fragment android:id="@+id/homeFragment" ...>
                    //     <action android:id="@+id/action_home_to_detail"
                    //         app:destination="@id/detailFragment" />
                    //   </fragment>
                    //   <fragment android:id="@+id/detailFragment" ...>
                    //     <argument android:name="itemId" app:argType="string" />
                    //   </fragment>
                    // </navigation>

                    // TODO: Implement HomeFragment — navigate to detail using generated Directions class
                    class HomeFragment : androidx.fragment.app.Fragment() {
                        override fun onViewCreated(view: android.view.View, savedInstanceState: android.os.Bundle?) {
                            super.onViewCreated(view, savedInstanceState)
                            // TODO: Navigate using HomeFragmentDirections.actionHomeToDetail(itemId = "item_42")
                        }
                    }

                    // TODO: Implement DetailFragment — retrieve argument using navArgs() delegate
                    class DetailFragment : androidx.fragment.app.Fragment() {
                        // TODO: Declare val args: DetailFragmentArgs by navArgs()
                        override fun onViewCreated(view: android.view.View, savedInstanceState: android.os.Bundle?) {
                            super.onViewCreated(view, savedInstanceState)
                            // TODO: Read args.itemId and display it
                        }
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "Directions class used for navigation",
                        pattern = "\\w+Directions\\.\\w+",
                        hint = "Use the Safe Args generated Directions class (e.g., HomeFragmentDirections.actionHomeToDetail())",
                    ),
                    CodeValidationRule(
                        name = "navArgs() delegate used to retrieve arguments",
                        pattern = "by\\s+navArgs\\s*\\(\\s*\\)",
                        hint = "Use the by navArgs() delegate in the destination Fragment to receive Safe Args",
                    ),
                    CodeValidationRule(
                        name = "findNavController() used for navigation",
                        pattern = "findNavController\\s*\\(\\s*\\)\\.navigate",
                        hint = "Call findNavController().navigate() with the Directions object to trigger navigation",
                    ),
                    CodeValidationRule(
                        name = "Safe Args argument declared in nav graph",
                        pattern = "<argument\\s+android:name=",
                        hint = "Declare the argument in the navigation graph XML with <argument android:name=... app:argType=.../>",
                    ),
                    CodeValidationRule(
                        name = "Safe Args plugin applied in build.gradle",
                        pattern = "androidx\\.navigation\\.safeargs",
                        hint = "Apply the androidx.navigation.safeargs.kotlin plugin in your module's build.gradle",
                    ),
                ),
            ),
            hints = listOf(
                "The Safe Args plugin must be applied in the module's build.gradle, not just the project-level file",
                "Use by navArgs() in the receiving Fragment — it handles the Bundle extraction automatically",
                "If the argument type is not a primitive or String, mark it as app:argType=\"custom\" with a Parcelable type",
            ),
        ),
        Challenge(
            id = "cat2_nav_intermediate",
            categoryId = "cat2",
            title = "Nested Graphs and Deep Links",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                Nested navigation graphs group related destinations into a sub-graph with its own start destination. They improve organization and enable the sub-graph to function as a self-contained navigation unit that can be shared across multiple parent graphs.

                ```xml
                <navigation app:startDestination="@id/mainGraph">
                    <navigation android:id="@+id/authGraph"
                        app:startDestination="@id/loginFragment">
                        <fragment android:id="@+id/loginFragment" ... />
                        <fragment android:id="@+id/registerFragment" ... />
                    </navigation>
                    <fragment android:id="@+id/homeFragment" ... />
                </navigation>
                ```

                To navigate into a nested graph, reference its ID as the destination:

                ```kotlin
                findNavController().navigate(R.id.authGraph)
                ```

                Deep links associate a URI pattern with a destination. Explicit deep links use PendingIntent; implicit deep links are declared in the navigation graph and handled via the manifest:

                ```xml
                <fragment android:id="@+id/productFragment">
                    <deepLink app:uri="https://example.com/product/{productId}" />
                </fragment>
                ```

                ```xml
                <!-- AndroidManifest.xml -->
                <activity android:name=".MainActivity">
                    <nav-graph android:value="@navigation/main_graph" />
                </activity>
                ```

                The <nav-graph> manifest tag registers all implicit deep links from the graph automatically. NavController handles the incoming intent and navigates directly to the matching destination, providing the extracted URI segment as a Safe Args argument.
            """.trimIndent(),
            requirements = listOf(
                "Define a nested navigation graph for an authentication flow",
                "Navigate into the nested graph from the main graph",
                "Define an implicit deep link URI pattern for a detail destination",
                "Add the <nav-graph> tag to AndroidManifest to register deep links",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.UnitTest(
                        testClassName = "Cat2NavIntermediateTest",
                        codeStub = """
                            import androidx.navigation.fragment.findNavController

                            // Navigation graph structure (nav_graph.xml):
                            // <navigation app:startDestination="@id/homeFragment">
                            //   <navigation android:id="@+id/authGraph"
                            //       app:startDestination="@id/loginFragment">
                            //     <fragment android:id="@+id/loginFragment" ... />
                            //     <fragment android:id="@+id/registerFragment" ... />
                            //   </navigation>
                            //   <fragment android:id="@+id/homeFragment" ...>
                            //     <deepLink app:uri="https://example.com/product/{productId}" />
                            //   </fragment>
                            // </navigation>

                            // AndroidManifest.xml inside <activity>:
                            // <nav-graph android:value="@navigation/nav_graph" />

                            // TODO: Navigate into the nested auth graph from HomeFragment
                            class HomeFragment : androidx.fragment.app.Fragment() {
                                fun navigateToAuth() {
                                    // TODO: Navigate to R.id.authGraph (enters at its startDestination)
                                    findNavController().navigate(R.id.authGraph)
                                }
                            }
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "Nested navigation graph defined",
                                pattern = "<navigation\\s+android:id=",
                                hint = "Define a nested <navigation> element inside the main graph with its own startDestination",
                            ),
                            CodeValidationRule(
                                name = "Navigate to nested graph by ID",
                                pattern = "navigate\\s*\\(\\s*R\\.id\\.",
                                hint = "Navigate to the nested graph using its resource ID as the destination",
                            ),
                            CodeValidationRule(
                                name = "Deep link URI pattern declared in nav graph",
                                pattern = "<deepLink\\s+app:uri=",
                                hint = "Declare a <deepLink app:uri=\"https://example.com/path/{arg}\"/> inside the fragment destination",
                            ),
                            CodeValidationRule(
                                name = "nav-graph tag in AndroidManifest",
                                pattern = "<nav-graph\\s+android:value=",
                                hint = "Add <nav-graph android:value=\"@navigation/nav_graph\"/> inside the <activity> tag in AndroidManifest.xml",
                            ),
                        ),
                    ),
                    ValidationType.VisualComparison(
                        expectedComposableName = "Cat2NavIntermediateExpected",
                        codeStub = """
                            import androidx.compose.foundation.layout.Column
                            import androidx.compose.foundation.layout.Spacer
                            import androidx.compose.foundation.layout.fillMaxSize
                            import androidx.compose.foundation.layout.height
                            import androidx.compose.foundation.layout.padding
                            import androidx.compose.material3.Button
                            import androidx.compose.material3.Text
                            import androidx.compose.runtime.Composable
                            import androidx.compose.ui.Alignment
                            import androidx.compose.ui.Modifier
                            import androidx.compose.ui.unit.dp
                            import androidx.navigation.NavController

                            // TODO: Implement the nested navigation UI showing the auth graph entry point
                            // The screen should display:
                            //  - A title "Welcome" at the top
                            //  - A "Sign In" button that navigates into the auth nested graph
                            //  - A "Register" button that navigates to the register destination

                            @Composable
                            fun NestedNavScreen(
                                modifier: Modifier = Modifier,
                                onSignInClick: () -> Unit,
                                onRegisterClick: () -> Unit,
                            ) {
                                Column(
                                    modifier = modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    // TODO: Add a Text composable with "Welcome"
                                    Spacer(modifier = Modifier.height(32.dp))
                                    // TODO: Add a Button with "Sign In" text that calls onSignInClick
                                    Spacer(modifier = Modifier.height(16.dp))
                                    // TODO: Add a Button with "Register" text that calls onRegisterClick
                                }
                            }
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "Column layout with fillMaxSize",
                                pattern = "Column\\s*\\(",
                                hint = "Use a Column composable as the root layout for the screen",
                            ),
                            CodeValidationRule(
                                name = "Welcome title text present",
                                pattern = "Text\\s*\\(\\s*[\"']Welcome[\"']",
                                hint = "Add a Text(\"Welcome\") composable as the screen title",
                            ),
                            CodeValidationRule(
                                name = "Sign In button present",
                                pattern = "Button\\s*\\(",
                                hint = "Add a Button composable for the Sign In action",
                            ),
                            CodeValidationRule(
                                name = "Callbacks passed as lambdas",
                                pattern = "on\\w+Click\\s*:\\s*\\(\\s*\\)\\s*->\\s*Unit",
                                hint = "Accept navigation callbacks as lambda parameters instead of a NavController reference",
                            ),
                        ),
                        referenceDescription = "A vertically centered screen with a 'Welcome' title, a 'Sign In' button, and a 'Register' button. Buttons are stacked vertically with equal spacing and navigate into the nested auth graph.",
                    ),
                )
            ),
            hints = listOf(
                "Use navigate(R.id.nestedGraph) to enter the nested graph at its startDestination",
                "URI path segments in {braces} become Safe Args arguments automatically",
                "Test deep links with: adb shell am start -W -a android.intent.action.VIEW -d \"your-uri\"",
            ),
        ),
        Challenge(
            id = "cat2_nav_advanced",
            categoryId = "cat2",
            title = "Conditional Navigation Flow",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                Conditional navigation controls which destination the user sees based on runtime state, such as whether they are authenticated. The Navigation Component does not enforce a specific pattern, but a robust approach uses the ViewModel to emit navigation events and the Fragment to act on them.

                The recommended pattern for one-time navigation events is a SharedFlow or a Channel:

                ```kotlin
                class AuthViewModel : ViewModel() {
                    private val _navigationEvent = MutableSharedFlow<AuthNavEvent>(extraBufferCapacity = 1)
                    val navigationEvent: SharedFlow<AuthNavEvent> = _navigationEvent.asSharedFlow()

                    fun onLoginSuccess() {
                        _navigationEvent.tryEmit(AuthNavEvent.NavigateToHome)
                    }
                }

                sealed interface AuthNavEvent {
                    data object NavigateToHome : AuthNavEvent
                    data object NavigateToOnboarding : AuthNavEvent
                }
                ```

                In the Fragment, collect navigation events inside repeatOnLifecycle(STARTED):

                ```kotlin
                viewLifecycleOwner.lifecycleScope.launch {
                    viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                        viewModel.navigationEvent.collect { event ->
                            when (event) {
                                AuthNavEvent.NavigateToHome -> findNavController().navigate(R.id.homeFragment)
                                AuthNavEvent.NavigateToOnboarding -> findNavController().navigate(R.id.onboardingGraph)
                            }
                        }
                    }
                }
                ```

                For guarding the entire back stack (e.g., login walls), use popUpTo with inclusive = true to clear the auth stack before navigating to the home destination, ensuring the user cannot navigate back to login with the back button.

                ```kotlin
                findNavController().navigate(
                    R.id.homeFragment,
                    null,
                    NavOptions.Builder()
                        .setPopUpTo(R.id.authGraph, inclusive = true)
                        .build()
                )
                ```
            """.trimIndent(),
            requirements = listOf(
                "Implement an auth guard that redirects unauthenticated users to the login graph",
                "Use popUpTo with inclusive = true to clear the auth back stack after successful login",
                "Emit navigation events from the ViewModel using SharedFlow",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.UnitTest(
                        testClassName = "Cat2NavAdvancedTest",
                        codeStub = """
                            import androidx.lifecycle.ViewModel
                            import androidx.lifecycle.viewModelScope
                            import kotlinx.coroutines.flow.MutableSharedFlow
                            import kotlinx.coroutines.flow.SharedFlow
                            import kotlinx.coroutines.flow.asSharedFlow
                            import kotlinx.coroutines.launch

                            sealed interface AuthNavEvent {
                                data object NavigateToHome : AuthNavEvent
                                data object NavigateToOnboarding : AuthNavEvent
                            }

                            // TODO: Implement an AuthViewModel that emits navigation events via SharedFlow
                            class AuthViewModel(
                                private val authRepository: AuthRepository,
                            ) : ViewModel() {

                                // TODO: Declare a MutableSharedFlow with extraBufferCapacity = 1
                                private val _navigationEvent = MutableSharedFlow<AuthNavEvent>(extraBufferCapacity = 1)
                                // TODO: Expose as read-only SharedFlow
                                val navigationEvent: SharedFlow<AuthNavEvent> = _navigationEvent.asSharedFlow()

                                // TODO: Check auth state in init and emit the appropriate navigation event
                                init {
                                    viewModelScope.launch {
                                        // TODO: Emit NavigateToHome if authenticated, NavigateToOnboarding otherwise
                                    }
                                }

                                fun onLoginSuccess() {
                                    // TODO: Emit NavigateToHome after successful login
                                    _navigationEvent.tryEmit(AuthNavEvent.NavigateToHome)
                                }
                            }

                            interface AuthRepository {
                                suspend fun isAuthenticated(): Boolean
                            }

                            // In the Fragment, collect events with repeatOnLifecycle and use popUpTo:
                            // findNavController().navigate(R.id.homeFragment, null,
                            //     NavOptions.Builder().setPopUpTo(R.id.authGraph, inclusive = true).build())
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "MutableSharedFlow with extraBufferCapacity",
                                pattern = "MutableSharedFlow\\s*<.*>\\s*\\(\\s*extraBufferCapacity\\s*=\\s*1",
                                hint = "Use MutableSharedFlow(extraBufferCapacity = 1) so events are not dropped before the Fragment collects them",
                            ),
                            CodeValidationRule(
                                name = "SharedFlow exposed with asSharedFlow()",
                                pattern = "\\.asSharedFlow\\s*\\(\\s*\\)",
                                hint = "Expose the navigation event flow using asSharedFlow() for a read-only view",
                            ),
                            CodeValidationRule(
                                name = "popUpTo with inclusive = true",
                                pattern = "setPopUpTo\\s*\\([^)]+inclusive\\s*=\\s*true",
                                hint = "Use NavOptions.Builder().setPopUpTo(R.id.authGraph, inclusive = true) to clear the auth back stack",
                            ),
                            CodeValidationRule(
                                name = "Navigation events collected with repeatOnLifecycle",
                                pattern = "repeatOnLifecycle\\s*\\(",
                                hint = "Collect navigation events inside repeatOnLifecycle(Lifecycle.State.STARTED) in the Fragment",
                            ),
                            CodeValidationRule(
                                name = "tryEmit used to emit navigation event",
                                pattern = "_\\w+\\.tryEmit\\s*\\(",
                                hint = "Use tryEmit() on the MutableSharedFlow to emit events without blocking",
                            ),
                        ),
                    ),
                    ValidationType.Checklist(
                        listOf(
                            ChecklistItem(
                                description = "Auth check occurs before the protected destination becomes visible",
                                hint = "Perform the check in the ViewModel's init block or as part of the start destination logic",
                            ),
                            ChecklistItem(
                                description = "After successful login, the back button does not navigate back to the login screen",
                                hint = "Use NavOptions with setPopUpTo(R.id.loginFragment, inclusive = true)",
                            ),
                            ChecklistItem(
                                description = "Navigation events are delivered exactly once using SharedFlow",
                                hint = "MutableSharedFlow(extraBufferCapacity = 1) with replay = 0 ensures events are not re-delivered after configuration changes",
                            ),
                        )
                    ),
                )
            ),
            hints = listOf(
                "Never navigate directly from a ViewModel — emit an event and let the Fragment navigate",
                "Use extraBufferCapacity = 1 on SharedFlow so events are not dropped before the Fragment collects them",
                "NavOptions.Builder().setPopUpTo() accepts both destination IDs and nav graph IDs",
            ),
        ),
        Challenge(
            id = "cat2_nav_expert",
            categoryId = "cat2",
            title = "Custom Navigator",
            difficulty = Difficulty.EXPERT,
            theoryContent = """
                The Navigation Component supports extension through custom Navigator classes. A custom Navigator handles navigation to a destination type that the framework does not natively support — for example, a bottom sheet, a dialog with custom animations, or a WebView container.

                To create a custom Navigator, extend Navigator<D> where D extends NavDestination:

                ```kotlin
                @Navigator.Name("bottom_sheet")
                class BottomSheetNavigator(
                    private val fragmentManager: FragmentManager,
                    private val containerId: Int,
                ) : Navigator<BottomSheetNavigator.Destination>() {

                    override fun createDestination(): Destination = Destination(this)

                    override fun navigate(
                        destination: Destination,
                        args: Bundle?,
                        navOptions: NavOptions?,
                        navigatorExtras: Extras?,
                    ): NavDestination? {
                        val fragment = destination.createFragment(args)
                        fragmentManager.beginTransaction()
                            .replace(containerId, fragment)
                            .addToBackStack(null)
                            .commit()
                        return destination
                    }

                    override fun popBackStack(): Boolean {
                        return if (fragmentManager.backStackEntryCount > 0) {
                            fragmentManager.popBackStack()
                            true
                        } else false
                    }

                    @NavDestination.ClassType(Fragment::class)
                    class Destination(navigator: Navigator<out NavDestination>) : NavDestination(navigator) {
                        private var fragmentClass: Class<out Fragment>? = null

                        fun setFragmentClass(clazz: Class<out Fragment>) { fragmentClass = clazz }

                        fun createFragment(args: Bundle?): Fragment =
                            fragmentClass!!.getDeclaredConstructor().newInstance().apply {
                                arguments = args
                            }
                    }
                }
                ```

                Register the custom navigator before setting the navigation graph:

                ```kotlin
                val navController = findNavController(R.id.nav_host_fragment)
                navController.navigatorProvider.addNavigator(customNavigator)
                navController.setGraph(R.navigation.main_graph)
                ```

                The @Navigator.Name annotation value must match the XML element name used in the navigation graph:

                ```xml
                <bottom_sheet android:id="@+id/infoSheet"
                    android:name="com.example.InfoSheetFragment" />
                ```
            """.trimIndent(),
            requirements = listOf(
                "Implement a Navigator subclass for a custom destination type",
                "Register the custom Navigator on the NavController before setting the graph",
                "Define a custom destination type in the Navigator",
                "Write a navigation graph XML that uses the custom destination element",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.UnitTest(
                        testClassName = "Cat2NavExpertTest",
                        codeStub = """
                            import android.os.Bundle
                            import androidx.fragment.app.Fragment
                            import androidx.fragment.app.FragmentManager
                            import androidx.navigation.NavDestination
                            import androidx.navigation.NavOptions
                            import androidx.navigation.Navigator

                            // TODO: Implement a custom Navigator for a bottom sheet destination type
                            // The @Navigator.Name value must match the XML element name in the nav graph
                            @Navigator.Name("bottom_sheet")
                            class BottomSheetNavigator(
                                private val fragmentManager: FragmentManager,
                                private val containerId: Int,
                            ) : Navigator<BottomSheetNavigator.Destination>() {

                                // TODO: Implement createDestination() returning a new Destination instance
                                override fun createDestination(): Destination = Destination(this)

                                // TODO: Implement navigate() — begin a Fragment transaction and return the destination
                                override fun navigate(
                                    destination: Destination,
                                    args: Bundle?,
                                    navOptions: NavOptions?,
                                    navigatorExtras: Extras?,
                                ): NavDestination? {
                                    // TODO: Replace the container with the destination fragment
                                    // TODO: Add to back stack and commit
                                    // TODO: Return destination to signal success
                                    return destination
                                }

                                // TODO: Implement popBackStack() to pop the Fragment back stack
                                override fun popBackStack(): Boolean {
                                    return if (fragmentManager.backStackEntryCount > 0) {
                                        fragmentManager.popBackStack()
                                        true
                                    } else false
                                }

                                // TODO: Define a Destination inner class extending NavDestination
                                @NavDestination.ClassType(Fragment::class)
                                class Destination(navigator: Navigator<out NavDestination>) : NavDestination(navigator) {
                                    // TODO: Store the fragment class reference
                                    // TODO: Implement createFragment(args) to instantiate the fragment
                                }
                            }

                            // Register before setGraph():
                            // navController.navigatorProvider.addNavigator(customNavigator)
                            // navController.setGraph(R.navigation.main_graph)
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "@Navigator.Name annotation present",
                                pattern = "@Navigator\\.Name\\s*\\(",
                                hint = "Annotate your Navigator subclass with @Navigator.Name(\"your_element_name\")",
                            ),
                            CodeValidationRule(
                                name = "Navigator subclass extends Navigator<D>",
                                pattern = ":\\s*Navigator\\s*<",
                                hint = "Extend Navigator<D> where D is your custom NavDestination subclass",
                            ),
                            CodeValidationRule(
                                name = "createDestination() overridden",
                                pattern = "override\\s+fun\\s+createDestination\\s*\\(",
                                hint = "Override createDestination() to return a new instance of your Destination class",
                            ),
                            CodeValidationRule(
                                name = "navigate() returns the destination",
                                pattern = "override\\s+fun\\s+navigate\\s*\\(",
                                hint = "Override navigate() and return the NavDestination to signal successful navigation",
                            ),
                            CodeValidationRule(
                                name = "Custom Navigator registered before setGraph()",
                                pattern = "navigatorProvider\\.addNavigator\\s*\\(",
                                hint = "Call navController.navigatorProvider.addNavigator(yourNavigator) before navController.setGraph()",
                            ),
                        ),
                    ),
                    ValidationType.Quiz(
                        listOf(
                            QuizQuestion(
                                question = "When must a custom Navigator be registered with the NavController?",
                                options = listOf(
                                    "Any time before the first navigate() call",
                                    "Before setGraph() is called, because the graph is parsed and destinations are resolved at that point",
                                    "After setGraph(), in a post-layout runnable",
                                    "Only once per application lifecycle, in Application.onCreate()",
                                ),
                                correctIndex = 1,
                                explanation = "NavController parses the navigation graph when setGraph() is called. Custom Navigator types must already be registered in the NavigatorProvider at that point, otherwise unknown destination types cause an IllegalStateException.",
                            ),
                            QuizQuestion(
                                question = "What does the @Navigator.Name annotation value correspond to in the navigation XML?",
                                options = listOf(
                                    "The class name of the destination Fragment",
                                    "The android:id attribute of the destination",
                                    "The XML element tag name used to declare destinations for that Navigator",
                                    "The navigatorProvider key used for lookup",
                                ),
                                correctIndex = 2,
                                explanation = "The @Navigator.Name value is the XML element name. A Navigator named 'bottom_sheet' handles <bottom_sheet> elements in the navigation graph. The NavInflater matches elements to navigators by this name.",
                            ),
                            QuizQuestion(
                                question = "What should navigate() return when it successfully pushes a new destination onto the back stack?",
                                options = listOf(
                                    "null — the framework infers success from the lack of exception",
                                    "The NavDestination that was navigated to",
                                    "A Boolean true value",
                                    "The previous NavDestination that was replaced",
                                ),
                                correctIndex = 1,
                                explanation = "Returning the NavDestination from navigate() tells the NavController that navigation succeeded and that this destination should be added to the back stack. Returning null signals that the Navigator handled navigation without modifying the back stack.",
                            ),
                        )
                    ),
                )
            ),
            hints = listOf(
                "Override onSaveState() and onRestoreState() if your Navigator has state that must survive configuration changes",
                "Test your custom Navigator by asserting on the FragmentManager back stack count after navigation calls",
                "Use NavController.currentDestination to verify the active destination after navigation in tests",
            ),
        ),
        // endregion

        // region 2.5 Room Database
        Challenge(
            id = "cat2_room_junior",
            categoryId = "cat2",
            title = "Room CRUD Operations",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                Room is the AndroidX persistence library that provides an abstraction layer over SQLite. It consists of three main components: Entity (data class annotated with @Entity that maps to a table), DAO (interface with @Dao annotated methods), and Database (abstract class annotated with @Database that ties them together).

                ```kotlin
                @Entity(tableName = "users")
                data class UserEntity(
                    @PrimaryKey val id: String,
                    val name: String,
                    val email: String,
                )

                @Dao
                interface UserDao {
                    @Insert(onConflict = OnConflictStrategy.REPLACE)
                    suspend fun insert(user: UserEntity)

                    @Query("SELECT * FROM users WHERE id = :id")
                    suspend fun getUserById(id: String): UserEntity?

                    @Query("SELECT * FROM users")
                    fun getAllUsers(): Flow<List<UserEntity>>

                    @Delete
                    suspend fun delete(user: UserEntity)

                    @Update
                    suspend fun update(user: UserEntity)
                }
                ```

                The Database class must be abstract and list all entities and DAOs:

                ```kotlin
                @Database(entities = [UserEntity::class], version = 1, exportSchema = false)
                abstract class AppDatabase : RoomDatabase() {
                    abstract fun userDao(): UserDao
                }
                ```

                For testing, use an in-memory database that is destroyed after each test:

                ```kotlin
                val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                    .allowMainThreadQueries()
                    .build()
                ```

                In-memory databases are fast and isolated — ideal for unit and integration tests. Never use allowMainThreadQueries() in production code.
            """.trimIndent(),
            requirements = listOf(
                "Define a UserEntity with @Entity and a @PrimaryKey",
                "Implement a UserDao with insert, query by ID, list all (as Flow), update, and delete",
                "Create the AppDatabase class with @Database annotation",
                "Write tests using an in-memory Room database",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat2RoomJuniorTest",
                codeStub = """
                    import androidx.room.Dao
                    import androidx.room.Database
                    import androidx.room.Delete
                    import androidx.room.Entity
                    import androidx.room.Insert
                    import androidx.room.OnConflictStrategy
                    import androidx.room.PrimaryKey
                    import androidx.room.Query
                    import androidx.room.RoomDatabase
                    import androidx.room.Update
                    import kotlinx.coroutines.flow.Flow

                    // TODO: Define a UserEntity data class mapped to the "users" table
                    @Entity(tableName = "users")
                    data class UserEntity(
                        @PrimaryKey val id: String,
                        // TODO: Add name and email fields
                        val name: String,
                        val email: String,
                    )

                    // TODO: Define a UserDao interface with CRUD operations
                    @Dao
                    interface UserDao {
                        // TODO: insert with REPLACE conflict strategy (suspend function)
                        @Insert(onConflict = OnConflictStrategy.REPLACE)
                        suspend fun insert(user: UserEntity)

                        // TODO: query user by ID (suspend, returns nullable UserEntity)
                        @Query("SELECT * FROM users WHERE id = :id")
                        suspend fun getUserById(id: String): UserEntity?

                        // TODO: query all users as a Flow<List<UserEntity>> for live updates
                        @Query("SELECT * FROM users")
                        fun getAllUsers(): Flow<List<UserEntity>>

                        // TODO: update a user record (suspend)
                        @Update
                        suspend fun update(user: UserEntity)

                        // TODO: delete a user record (suspend)
                        @Delete
                        suspend fun delete(user: UserEntity)
                    }

                    // TODO: Define the AppDatabase abstract class
                    @Database(entities = [UserEntity::class], version = 1, exportSchema = false)
                    abstract class AppDatabase : RoomDatabase() {
                        abstract fun userDao(): UserDao
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "@Entity annotation with tableName",
                        pattern = "@Entity\\s*\\(\\s*tableName\\s*=",
                        hint = "Annotate the data class with @Entity(tableName = \"users\")",
                    ),
                    CodeValidationRule(
                        name = "@PrimaryKey defined on entity",
                        pattern = "@PrimaryKey",
                        hint = "Mark the primary key field with @PrimaryKey in the entity class",
                    ),
                    CodeValidationRule(
                        name = "@Dao interface with CRUD methods",
                        pattern = "@Dao",
                        hint = "Create an interface annotated with @Dao containing the database operation methods",
                    ),
                    CodeValidationRule(
                        name = "Flow used for getAllUsers observable query",
                        pattern = "Flow\\s*<\\s*List\\s*<",
                        hint = "Return Flow<List<UserEntity>> from getAllUsers() for lifecycle-aware observation",
                    ),
                    CodeValidationRule(
                        name = "@Database annotation with entities and version",
                        pattern = "@Database\\s*\\(",
                        hint = "Annotate the abstract RoomDatabase subclass with @Database(entities = [...], version = N)",
                    ),
                    CodeValidationRule(
                        name = "In-memory database used in tests",
                        pattern = "inMemoryDatabaseBuilder",
                        hint = "Use Room.inMemoryDatabaseBuilder() in tests for fast, isolated test databases",
                    ),
                ),
            ),
            hints = listOf(
                "Use suspend functions for one-shot operations and Flow for observable queries",
                "Set exportSchema = false during development to avoid schema export warnings",
                "In tests, call db.close() in @After to release the in-memory database",
            ),
        ),
        Challenge(
            id = "cat2_room_intermediate",
            categoryId = "cat2",
            title = "Room Relations",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                Room supports one-to-one, one-to-many, and many-to-many relationships using @Relation and data holder classes. Relationships are not queried lazily — Room requires a single query or a join, and the @Relation annotation generates the necessary sub-queries automatically.

                One-to-many: A User has many Posts.

                ```kotlin
                data class UserWithPosts(
                    @Embedded val user: UserEntity,
                    @Relation(
                        parentColumn = "id",
                        entityColumn = "author_id"
                    )
                    val posts: List<PostEntity>
                )

                @Transaction
                @Query("SELECT * FROM users WHERE id = :userId")
                suspend fun getUserWithPosts(userId: String): UserWithPosts?
                ```

                The @Transaction annotation is required on queries that use @Relation to ensure all sub-queries run in the same database transaction, preventing inconsistent reads.

                Many-to-many requires a junction (cross-reference) table:

                ```kotlin
                @Entity(primaryKeys = ["student_id", "course_id"])
                data class StudentCourseCrossRef(
                    val student_id: String,
                    val course_id: String,
                )

                data class StudentWithCourses(
                    @Embedded val student: StudentEntity,
                    @Relation(
                        parentColumn = "id",
                        entityColumn = "id",
                        associateBy = Junction(StudentCourseCrossRef::class)
                    )
                    val courses: List<CourseEntity>
                )
                ```

                @Junction points to the cross-reference entity. Room performs the two-step query (load junction rows, then load referenced entities) automatically when you query for StudentWithCourses.
            """.trimIndent(),
            requirements = listOf(
                "Implement a one-to-many relation between User and Post using @Relation",
                "Annotate the multi-table DAO query with @Transaction",
                "Implement a many-to-many relation using a @Junction entity",
                "Test each relation query with an in-memory database seeded with test data",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat2RoomIntermediateTest",
                codeStub = """
                    import androidx.room.Dao
                    import androidx.room.Embedded
                    import androidx.room.Entity
                    import androidx.room.Junction
                    import androidx.room.PrimaryKey
                    import androidx.room.Query
                    import androidx.room.Relation
                    import androidx.room.Transaction

                    // TODO: Define UserEntity and PostEntity with the correct foreign key setup
                    @Entity(tableName = "users")
                    data class UserEntity(@PrimaryKey val id: String, val name: String)

                    @Entity(tableName = "posts")
                    data class PostEntity(
                        @PrimaryKey val id: String,
                        val author_id: String, // foreign key referencing users.id
                        val title: String,
                    )

                    // TODO: Define UserWithPosts using @Embedded and @Relation
                    data class UserWithPosts(
                        @Embedded val user: UserEntity,
                        @Relation(
                            parentColumn = "id",
                            entityColumn = "author_id",
                        )
                        val posts: List<PostEntity>,
                    )

                    // TODO: Define entities for many-to-many (Student, Course, cross-reference)
                    @Entity(tableName = "students")
                    data class StudentEntity(@PrimaryKey val id: String, val name: String)

                    @Entity(tableName = "courses")
                    data class CourseEntity(@PrimaryKey val id: String, val title: String)

                    @Entity(primaryKeys = ["student_id", "course_id"])
                    data class StudentCourseCrossRef(val student_id: String, val course_id: String)

                    // TODO: Define StudentWithCourses using @Junction
                    data class StudentWithCourses(
                        @Embedded val student: StudentEntity,
                        @Relation(
                            parentColumn = "id",
                            entityColumn = "id",
                            associateBy = Junction(StudentCourseCrossRef::class),
                        )
                        val courses: List<CourseEntity>,
                    )

                    @Dao
                    interface RelationsDao {
                        // TODO: Annotate with @Transaction for @Relation queries
                        @Transaction
                        @Query("SELECT * FROM users WHERE id = :userId")
                        suspend fun getUserWithPosts(userId: String): UserWithPosts?

                        @Transaction
                        @Query("SELECT * FROM students WHERE id = :studentId")
                        suspend fun getStudentWithCourses(studentId: String): StudentWithCourses?
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "@Relation annotation used for one-to-many",
                        pattern = "@Relation\\s*\\(",
                        hint = "Use @Relation(parentColumn = \"...\", entityColumn = \"...\") to define the relationship",
                    ),
                    CodeValidationRule(
                        name = "@Embedded annotation used in holder class",
                        pattern = "@Embedded",
                        hint = "Mark the parent entity field in the holder class with @Embedded",
                    ),
                    CodeValidationRule(
                        name = "@Transaction required on @Relation queries",
                        pattern = "@Transaction",
                        hint = "Always annotate @Relation query methods with @Transaction to prevent inconsistent reads",
                    ),
                    CodeValidationRule(
                        name = "@Junction used for many-to-many",
                        pattern = "associateBy\\s*=\\s*Junction\\s*\\(",
                        hint = "Use associateBy = Junction(CrossRef::class) in @Relation for many-to-many relationships",
                    ),
                    CodeValidationRule(
                        name = "Cross-reference entity with composite primary key",
                        pattern = "@Entity\\s*\\(\\s*primaryKeys\\s*=",
                        hint = "Define the junction entity with @Entity(primaryKeys = [\"col1\", \"col2\"])",
                    ),
                ),
            ),
            hints = listOf(
                "@Transaction is mandatory for @Relation queries — omitting it produces a Lint warning and can cause inconsistent reads",
                "The parentColumn in @Relation refers to the column in the @Embedded entity; entityColumn refers to the foreign key in the related entity",
                "When inserting many-to-many data, insert the cross-reference rows separately in the junction table",
            ),
        ),
        Challenge(
            id = "cat2_room_advanced",
            categoryId = "cat2",
            title = "Migrations and FTS",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                When the database schema changes (adding a column, renaming a table, etc.), Room requires a Migration object that describes the SQL changes from one version to the next. Without a migration, Room throws IllegalStateException at runtime.

                ```kotlin
                val MIGRATION_1_2 = object : Migration(1, 2) {
                    override fun migrate(database: SupportSQLiteDatabase) {
                        database.execSQL("ALTER TABLE users ADD COLUMN phone_number TEXT")
                    }
                }

                val MIGRATION_2_3 = object : Migration(2, 3) {
                    override fun migrate(database: SupportSQLiteDatabase) {
                        database.execSQL(
                            "CREATE TABLE IF NOT EXISTS notes (" +
                            "id TEXT NOT NULL, " +
                            "content TEXT NOT NULL, " +
                            "PRIMARY KEY(id))"
                        )
                    }
                }
                ```

                Register migrations when building the database:

                ```kotlin
                Room.databaseBuilder(context, AppDatabase::class.java, "app.db")
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                ```

                Full-Text Search (FTS) allows efficient searching of text content using SQLite's FTS4 or FTS5 module. Mark an entity with @Fts4 or @Fts5:

                ```kotlin
                @Fts4
                @Entity(tableName = "notes_fts")
                data class NotesFts(
                    @PrimaryKey @ColumnInfo(name = "rowid") val rowId: Int = 0,
                    val content: String,
                )
                ```

                Query FTS tables using the MATCH operator:

                ```kotlin
                @Query("SELECT * FROM notes_fts WHERE notes_fts MATCH :query")
                suspend fun search(query: String): List<NotesFts>
                ```

                Test migrations using MigrationTestHelper from the Room Testing artifact:

                ```kotlin
                @get:Rule val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AppDatabase::class.java)
                ```
            """.trimIndent(),
            requirements = listOf(
                "Write a Migration from version 1 to 2 that adds a new column",
                "Write a Migration from version 2 to 3 that adds a new table",
                "Define an FTS4 entity and a DAO method using MATCH for text search",
                "Test both migrations with MigrationTestHelper",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.UnitTest(
                        testClassName = "Cat2RoomAdvancedTest",
                        codeStub = """
                            import androidx.room.Dao
                            import androidx.room.Database
                            import androidx.room.Entity
                            import androidx.room.Fts4
                            import androidx.room.PrimaryKey
                            import androidx.room.ColumnInfo
                            import androidx.room.Query
                            import androidx.room.RoomDatabase
                            import androidx.sqlite.db.SupportSQLiteDatabase
                            import androidx.room.migration.Migration

                            // TODO: Define MIGRATION_1_2 that adds a phone_number column to the users table
                            val MIGRATION_1_2 = object : Migration(1, 2) {
                                override fun migrate(database: SupportSQLiteDatabase) {
                                    // TODO: Execute ALTER TABLE SQL to add the column
                                    database.execSQL("ALTER TABLE users ADD COLUMN phone_number TEXT")
                                }
                            }

                            // TODO: Define MIGRATION_2_3 that creates a new notes table
                            val MIGRATION_2_3 = object : Migration(2, 3) {
                                override fun migrate(database: SupportSQLiteDatabase) {
                                    // TODO: Execute CREATE TABLE SQL for the notes table
                                }
                            }

                            // TODO: Define an FTS4 entity for full-text search on notes
                            @Fts4
                            @Entity(tableName = "notes_fts")
                            data class NotesFts(
                                @PrimaryKey @ColumnInfo(name = "rowid") val rowId: Int = 0,
                                val content: String,
                            )

                            @Dao
                            interface NotesDao {
                                // TODO: Write a MATCH query for FTS full-text search
                                @Query("SELECT * FROM notes_fts WHERE notes_fts MATCH :query")
                                suspend fun search(query: String): List<NotesFts>
                            }

                            // Register migrations:
                            // Room.databaseBuilder(context, AppDatabase::class.java, "app.db")
                            //     .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                            //     .build()
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "Migration object with correct version pair",
                                pattern = "object\\s*:\\s*Migration\\s*\\(\\s*\\d+\\s*,\\s*\\d+\\s*\\)",
                                hint = "Create a Migration(fromVersion, toVersion) object with the migrate() function",
                            ),
                            CodeValidationRule(
                                name = "ALTER TABLE SQL in migration",
                                pattern = "ALTER\\s+TABLE",
                                hint = "Use database.execSQL(\"ALTER TABLE ...\") to add a column in the migration",
                            ),
                            CodeValidationRule(
                                name = "@Fts4 annotation on entity",
                                pattern = "@Fts4",
                                hint = "Annotate the FTS entity with @Fts4 (or @Fts5) to enable full-text search indexing",
                            ),
                            CodeValidationRule(
                                name = "MATCH operator used in FTS query",
                                pattern = "MATCH\\s*:",
                                hint = "Use the SQL MATCH operator in the @Query: WHERE notes_fts MATCH :query",
                            ),
                            CodeValidationRule(
                                name = "addMigrations() called on database builder",
                                pattern = "addMigrations\\s*\\(",
                                hint = "Register migrations by calling .addMigrations(MIGRATION_1_2, MIGRATION_2_3) on the database builder",
                            ),
                        ),
                    ),
                    ValidationType.Quiz(
                        listOf(
                            QuizQuestion(
                                question = "What happens if the database version is incremented but no Migration object is provided to Room?",
                                options = listOf(
                                    "Room silently drops and recreates the database",
                                    "Room throws IllegalStateException at the point the database is first opened",
                                    "Room uses a default migration that copies data to the new schema",
                                    "The app launches but queries on the changed table return empty results",
                                ),
                                correctIndex = 1,
                                explanation = "Room validates the expected schema against the actual schema when opening the database. If the versions differ and no matching migration path exists, it throws IllegalStateException — unless fallbackToDestructiveMigration() is set.",
                            ),
                            QuizQuestion(
                                question = "Which SQL operator is used to query an FTS table in Room?",
                                options = listOf(
                                    "LIKE '%query%'",
                                    "CONTAINS(column, 'query')",
                                    "MATCH 'query'",
                                    "SEARCH(column, 'query')",
                                ),
                                correctIndex = 2,
                                explanation = "SQLite FTS tables are queried using the MATCH operator: SELECT * FROM fts_table WHERE fts_table MATCH 'search term'. LIKE works on regular tables but does not use the FTS index.",
                            ),
                            QuizQuestion(
                                question = "What does fallbackToDestructiveMigration() do when added to Room.databaseBuilder()?",
                                options = listOf(
                                    "It logs a warning and skips the migration silently",
                                    "It drops and recreates the database if no migration path is found, losing all data",
                                    "It restores the database to version 1 and reapplies all migrations",
                                    "It retries migration three times before crashing",
                                ),
                                correctIndex = 1,
                                explanation = "fallbackToDestructiveMigration() instructs Room to drop and recreate the database when there is no migration path between versions. All user data is lost. Use only in development or for non-critical data.",
                            ),
                        )
                    ),
                )
            ),
            hints = listOf(
                "Enable schema export (exportSchema = true) and commit the schema JSON files to version control for migration testing",
                "MigrationTestHelper.runMigrationsAndValidate() verifies that the migrated schema matches Room's expected schema",
                "FTS MATCH queries are case-insensitive and support wildcards: 'term*' matches any word starting with 'term'",
            ),
        ),
        Challenge(
            id = "cat2_room_expert",
            categoryId = "cat2",
            title = "Room Query Optimization",
            difficulty = Difficulty.EXPERT,
            theoryContent = """
                As databases grow, query performance becomes critical. SQLite provides the EXPLAIN QUERY PLAN statement to inspect how a query is executed and whether it uses an index or performs a full table scan.

                ```sql
                EXPLAIN QUERY PLAN SELECT * FROM posts WHERE author_id = 'user_1' ORDER BY created_at DESC;
                ```

                The output shows whether the query uses an index scan (fast) or a full table scan (O(n)). In Room, run EXPLAIN via a @RawQuery DAO method in tests.

                Adding an index to a frequently queried column significantly improves performance:

                ```kotlin
                @Entity(
                    tableName = "posts",
                    indices = [Index(value = ["author_id"]), Index(value = ["created_at"])]
                )
                data class PostEntity(
                    @PrimaryKey val id: String,
                    val author_id: String,
                    val created_at: Long,
                    val content: String,
                )
                ```

                Composite indices optimize queries that filter by multiple columns together:

                ```kotlin
                indices = [Index(value = ["author_id", "created_at"])]
                ```

                Room Flow queries re-emit whenever any row in the queried table changes, even if the specific rows in the result set did not change. For high-write tables, use distinctUntilChanged() to suppress redundant emissions:

                ```kotlin
                dao.getAllPosts().distinctUntilChanged().collect { posts ->
                    render(posts)
                }
                ```

                Pagination with Paging 3 (via Room's @RawQuery or PagingSource integration) avoids loading the entire dataset at once. Room provides built-in support via the paging-room artifact:

                ```kotlin
                @Query("SELECT * FROM posts ORDER BY created_at DESC")
                fun getAllPostsPaged(): PagingSource<Int, PostEntity>
                ```
            """.trimIndent(),
            requirements = listOf(
                "Add indices to a Room entity for commonly queried columns",
                "Run EXPLAIN QUERY PLAN in a test to verify index usage",
                "Apply distinctUntilChanged() to a Flow query to prevent redundant UI updates",
                "Expose a PagingSource from a DAO for a large dataset",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.Quiz(
                        listOf(
                            QuizQuestion(
                                question = "What EXPLAIN QUERY PLAN output indicates a full table scan?",
                                options = listOf(
                                    "SCAN TABLE using covering index",
                                    "SEARCH TABLE using index",
                                    "SCAN TABLE (no index used)",
                                    "USE TEMP B-TREE for ORDER BY",
                                ),
                                correctIndex = 2,
                                explanation = "SCAN TABLE without an index qualifier means SQLite reads every row in the table. SEARCH TABLE using index means an index is being used, which is O(log n) or faster.",
                            ),
                            QuizQuestion(
                                question = "When does a Room Flow query re-emit a new value?",
                                options = listOf(
                                    "Only when the exact rows returned by the query change",
                                    "Any time any row in any observed table is inserted, updated, or deleted",
                                    "Any time any row in the specific queried table changes, regardless of whether the result set changed",
                                    "Only when the query is re-executed by calling collectLatest()",
                                ),
                                correctIndex = 2,
                                explanation = "Room's Flow invalidation is at the table level. Any write to a table that a query reads will trigger a re-emission, even if the query result is identical. Use distinctUntilChanged() to filter equal emissions.",
                            ),
                            QuizQuestion(
                                question = "What is the benefit of a composite index over two separate single-column indices for a query filtering on both columns?",
                                options = listOf(
                                    "A composite index takes less disk space than two separate indices",
                                    "SQLite can use a single composite index to satisfy both filter conditions in one lookup, avoiding a merge step",
                                    "Two single-column indices are always equivalent in performance to one composite index",
                                    "Composite indices are required for Room @Relation queries to work correctly",
                                ),
                                correctIndex = 1,
                                explanation = "A composite index (a, b) allows SQLite to filter by both columns in one B-tree lookup. Two separate indices require a merge of their row-ID sets, which is less efficient for combined filter queries.",
                            ),
                            QuizQuestion(
                                question = "Which Room artifact enables returning a PagingSource directly from a DAO query?",
                                options = listOf(
                                    "androidx.room:room-paging",
                                    "androidx.paging:paging-runtime",
                                    "androidx.room:room-ktx",
                                    "androidx.paging:paging-room",
                                ),
                                correctIndex = 0,
                                explanation = "The androidx.room:room-paging artifact provides the Room-Paging integration. It allows DAO methods to return PagingSource<Int, Entity> which the Paging library's Pager uses directly.",
                            ),
                        )
                    ),
                    ValidationType.Checklist(
                        listOf(
                            ChecklistItem(
                                description = "At least one @Entity has an @Index on a column used in a WHERE clause",
                                hint = "Add indices = [Index(value = [\"column_name\"])] to the @Entity annotation",
                            ),
                            ChecklistItem(
                                description = "EXPLAIN QUERY PLAN test confirms index usage for at least one query",
                                hint = "Use a @RawQuery DAO method to run the EXPLAIN statement and assert the result contains 'SEARCH'",
                            ),
                            ChecklistItem(
                                description = "A Flow DAO query uses distinctUntilChanged() before being collected in a ViewModel",
                                hint = "Call .distinctUntilChanged() on the Flow returned by the DAO before exposing it as StateFlow",
                            ),
                        )
                    ),
                )
            ),
            hints = listOf(
                "Use @RawQuery(observedEntities = [Entity::class]) to run raw SQL statements including EXPLAIN in tests",
                "For composite indices, the column order matters — the index is most useful when the query filters on the leftmost column(s)",
                "PagingSource from Room invalidates automatically on table changes, eliminating manual refresh logic",
            ),
        ),
        // endregion

        // region 2.6 Paging 3
        Challenge(
            id = "cat2_paging_junior",
            categoryId = "cat2",
            title = "Basic PagingSource",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                Paging 3 is the AndroidX library for loading large datasets in pages. Its core components are PagingSource (fetches data chunks), Pager (creates a PagingData stream from a PagingSource), and PagingDataAdapter (displays PagingData in a RecyclerView or LazyColumn).

                A PagingSource defines how to load a page. The load() function receives a LoadParams containing the key (page number or cursor) and returns a LoadResult:

                ```kotlin
                class PostsPagingSource(private val api: PostsApi) : PagingSource<Int, Post>() {

                    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Post> {
                        val page = params.key ?: 1
                        return try {
                            val response = api.getPosts(page = page, pageSize = params.loadSize)
                            LoadResult.Page(
                                data = response.posts,
                                prevKey = if (page == 1) null else page - 1,
                                nextKey = if (response.posts.isEmpty()) null else page + 1,
                            )
                        } catch (e: IOException) {
                            LoadResult.Error(e)
                        } catch (e: HttpException) {
                            LoadResult.Error(e)
                        }
                    }

                    override fun getRefreshKey(state: PagingState<Int, Post>): Int? {
                        return state.anchorPosition?.let { anchor ->
                            state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                                ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
                        }
                    }
                }
                ```

                Create a Pager in the Repository and expose it as a Flow:

                ```kotlin
                fun getPostsStream(): Flow<PagingData<Post>> = Pager(
                    config = PagingConfig(pageSize = 20, enablePlaceholders = false),
                    pagingSourceFactory = { PostsPagingSource(api) }
                ).flow
                ```

                In the ViewModel, cache the flow:

                ```kotlin
                val postsFlow = repository.getPostsStream().cachedIn(viewModelScope)
                ```
            """.trimIndent(),
            requirements = listOf(
                "Implement a PagingSource that loads paginated data from a network API",
                "Implement getRefreshKey() to support scroll position restoration after refresh",
                "Expose the paged data as a Flow<PagingData<T>> from the repository",
                "Cache the Flow in the ViewModel using cachedIn(viewModelScope)",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat2PagingJuniorTest",
                codeStub = """
                    import androidx.paging.PagingSource
                    import androidx.paging.PagingState
                    import androidx.paging.Pager
                    import androidx.paging.PagingConfig
                    import androidx.paging.PagingData
                    import androidx.paging.cachedIn
                    import androidx.lifecycle.ViewModel
                    import androidx.lifecycle.viewModelScope
                    import kotlinx.coroutines.flow.Flow
                    import java.io.IOException

                    data class Post(val id: String, val title: String)

                    interface PostsApi {
                        suspend fun getPosts(page: Int, pageSize: Int): PostsResponse
                    }

                    data class PostsResponse(val posts: List<Post>)

                    // TODO: Implement a PagingSource that loads paginated posts from PostsApi
                    class PostsPagingSource(private val api: PostsApi) : PagingSource<Int, Post>() {

                        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Post> {
                            val page = params.key ?: 1
                            return try {
                                val response = api.getPosts(page = page, pageSize = params.loadSize)
                                LoadResult.Page(
                                    data = response.posts,
                                    // TODO: Set prevKey to null on first page, page - 1 otherwise
                                    prevKey = if (page == 1) null else page - 1,
                                    // TODO: Set nextKey to null when response is empty (end of data)
                                    nextKey = if (response.posts.isEmpty()) null else page + 1,
                                )
                            } catch (e: IOException) {
                                LoadResult.Error(e)
                            }
                        }

                        // TODO: Implement getRefreshKey() for scroll position restoration
                        override fun getRefreshKey(state: PagingState<Int, Post>): Int? {
                            return state.anchorPosition?.let { anchor ->
                                state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                                    ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
                            }
                        }
                    }

                    // TODO: Expose paged data as a Flow<PagingData<Post>> from repository
                    class PostsRepository(private val api: PostsApi) {
                        fun getPostsStream(): Flow<PagingData<Post>> = Pager(
                            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
                            pagingSourceFactory = { PostsPagingSource(api) },
                        ).flow
                    }

                    // TODO: Cache the Flow in the ViewModel using cachedIn(viewModelScope)
                    class PostsViewModel(private val repository: PostsRepository) : ViewModel() {
                        val postsFlow = repository.getPostsStream().cachedIn(viewModelScope)
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "PagingSource subclass implemented",
                        pattern = "class\\s+\\w+\\s*:\\s*PagingSource\\s*<",
                        hint = "Extend PagingSource<Int, YourItem> and implement load() and getRefreshKey()",
                    ),
                    CodeValidationRule(
                        name = "LoadResult.Page returned on success",
                        pattern = "LoadResult\\.Page\\s*\\(",
                        hint = "Return LoadResult.Page(data, prevKey, nextKey) when the API call succeeds",
                    ),
                    CodeValidationRule(
                        name = "LoadResult.Error returned on failure",
                        pattern = "LoadResult\\.Error\\s*\\(",
                        hint = "Return LoadResult.Error(exception) in catch blocks for network or HTTP failures",
                    ),
                    CodeValidationRule(
                        name = "getRefreshKey() implemented",
                        pattern = "override\\s+fun\\s+getRefreshKey\\s*\\(",
                        hint = "Implement getRefreshKey() using anchorPosition and closestPageToPosition() for scroll restoration",
                    ),
                    CodeValidationRule(
                        name = "cachedIn(viewModelScope) applied in ViewModel",
                        pattern = "\\.cachedIn\\s*\\(\\s*viewModelScope\\s*\\)",
                        hint = "Call .cachedIn(viewModelScope) on the Flow<PagingData<T>> in the ViewModel to survive configuration changes",
                    ),
                ),
            ),
            hints = listOf(
                "prevKey = null on the first page signals to Paging that there are no more pages in the prepend direction",
                "nextKey = null signals the end of the data set — Paging stops requesting more pages",
                "Test PagingSource.load() directly by calling it with LoadParams.Refresh and asserting on the LoadResult",
            ),
        ),
        Challenge(
            id = "cat2_paging_intermediate",
            categoryId = "cat2",
            title = "RemoteMediator Integration",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                RemoteMediator bridges network pagination and local caching. It is used when you want to store paged data in Room so the user sees cached content immediately while fresh data loads in the background.

                The RemoteMediator.load() function is called by Paging when it needs to fetch more data. It receives a LoadType (REFRESH, PREPEND, APPEND) and a PagingState:

                ```kotlin
                @OptIn(ExperimentalPagingApi::class)
                class PostsRemoteMediator(
                    private val api: PostsApi,
                    private val database: AppDatabase,
                ) : RemoteMediator<Int, PostEntity>() {

                    override suspend fun load(
                        loadType: LoadType,
                        state: PagingState<Int, PostEntity>
                    ): MediatorResult {
                        val page = when (loadType) {
                            LoadType.REFRESH -> 1
                            LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)
                            LoadType.APPEND -> {
                                val lastItem = state.lastItemOrNull()
                                    ?: return MediatorResult.Success(endOfPaginationReached = true)
                                getNextPageForItem(lastItem)
                            }
                        }

                        return try {
                            val posts = api.getPosts(page = page, pageSize = state.config.pageSize)
                            database.withTransaction {
                                if (loadType == LoadType.REFRESH) database.postDao().deleteAll()
                                database.postDao().insertAll(posts.map { it.toEntity() })
                            }
                            MediatorResult.Success(endOfPaginationReached = posts.isEmpty())
                        } catch (e: IOException) {
                            MediatorResult.Error(e)
                        }
                    }
                }
                ```

                Register the RemoteMediator with the Pager:

                ```kotlin
                Pager(
                    config = PagingConfig(pageSize = 20),
                    remoteMediator = PostsRemoteMediator(api, database),
                    pagingSourceFactory = { database.postDao().getAllPostsPaged() }
                ).flow
                ```

                The PagingSource now reads from Room, while RemoteMediator fetches from the network and writes to Room. The PagingSource automatically invalidates when Room data changes.
            """.trimIndent(),
            requirements = listOf(
                "Implement a RemoteMediator that fetches from network and writes to Room",
                "Handle all three LoadType cases: REFRESH, PREPEND, and APPEND",
                "Clear the local cache on REFRESH to avoid stale data",
                "Use database.withTransaction() when modifying Room in the mediator",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.UnitTest(
                        testClassName = "Cat2PagingIntermediateTest",
                        codeStub = """
                            import androidx.paging.ExperimentalPagingApi
                            import androidx.paging.LoadType
                            import androidx.paging.PagingState
                            import androidx.paging.RemoteMediator
                            import androidx.room.withTransaction
                            import java.io.IOException

                            @Entity(tableName = "posts")
                            data class PostEntity(val id: String, val title: String)

                            // TODO: Implement a RemoteMediator that fetches from network and stores in Room
                            @OptIn(ExperimentalPagingApi::class)
                            class PostsRemoteMediator(
                                private val api: PostsApi,
                                private val database: AppDatabase,
                            ) : RemoteMediator<Int, PostEntity>() {

                                override suspend fun load(
                                    loadType: LoadType,
                                    state: PagingState<Int, PostEntity>,
                                ): MediatorResult {
                                    val page = when (loadType) {
                                        // TODO: REFRESH always starts at page 1
                                        LoadType.REFRESH -> 1
                                        // TODO: Return Success(endOfPaginationReached = true) for PREPEND
                                        LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)
                                        LoadType.APPEND -> {
                                            // TODO: Get the last loaded item to determine next page
                                            val lastItem = state.lastItemOrNull()
                                                ?: return MediatorResult.Success(endOfPaginationReached = true)
                                            // TODO: Calculate next page from lastItem
                                            getNextPageForItem(lastItem)
                                        }
                                    }

                                    return try {
                                        val posts = api.getPosts(page = page, pageSize = state.config.pageSize)
                                        // TODO: Use database.withTransaction to atomically clear and insert
                                        database.withTransaction {
                                            if (loadType == LoadType.REFRESH) {
                                                // TODO: Clear all cached posts on REFRESH
                                                database.postDao().deleteAll()
                                            }
                                            database.postDao().insertAll(posts.map { it.toEntity() })
                                        }
                                        MediatorResult.Success(endOfPaginationReached = posts.isEmpty())
                                    } catch (e: IOException) {
                                        MediatorResult.Error(e)
                                    }
                                }

                                private fun getNextPageForItem(item: PostEntity): Int = TODO()
                            }
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "@OptIn(ExperimentalPagingApi::class) applied",
                                pattern = "@OptIn\\s*\\(\\s*ExperimentalPagingApi",
                                hint = "RemoteMediator is experimental — add @OptIn(ExperimentalPagingApi::class) to the class",
                            ),
                            CodeValidationRule(
                                name = "All three LoadType cases handled",
                                pattern = "LoadType\\.REFRESH",
                                hint = "Handle REFRESH, PREPEND, and APPEND in the when expression",
                            ),
                            CodeValidationRule(
                                name = "Cache cleared on REFRESH",
                                pattern = "loadType\\s*==\\s*LoadType\\.REFRESH",
                                hint = "Check loadType == LoadType.REFRESH inside withTransaction and delete all cached rows",
                            ),
                            CodeValidationRule(
                                name = "database.withTransaction() wraps Room writes",
                                pattern = "database\\.withTransaction\\s*\\{",
                                hint = "Wrap all Room insertions and deletions in database.withTransaction { } for atomicity",
                            ),
                            CodeValidationRule(
                                name = "MediatorResult returned correctly",
                                pattern = "MediatorResult\\.(?:Success|Error)",
                                hint = "Return MediatorResult.Success(endOfPaginationReached = ...) on success, MediatorResult.Error(e) on failure",
                            ),
                        ),
                    ),
                    ValidationType.VisualComparison(
                        expectedComposableName = "Cat2PagingIntermediateExpected",
                        codeStub = """
                            import androidx.compose.foundation.layout.Box
                            import androidx.compose.foundation.layout.fillMaxSize
                            import androidx.compose.foundation.layout.fillMaxWidth
                            import androidx.compose.foundation.layout.padding
                            import androidx.compose.foundation.lazy.LazyColumn
                            import androidx.compose.material3.CircularProgressIndicator
                            import androidx.compose.material3.Text
                            import androidx.compose.runtime.Composable
                            import androidx.compose.ui.Alignment
                            import androidx.compose.ui.Modifier
                            import androidx.compose.ui.unit.dp
                            import androidx.paging.LoadState
                            import androidx.paging.compose.LazyPagingItems
                            import androidx.paging.compose.itemKey

                            // TODO: Implement the paged post list screen with loading and error states
                            @Composable
                            fun PagedPostsScreen(
                                modifier: Modifier = Modifier,
                                lazyPagingItems: LazyPagingItems<PostEntity>,
                            ) {
                                Box(modifier = modifier.fillMaxSize()) {
                                    // TODO: Show CircularProgressIndicator when loadState.refresh is Loading
                                    if (lazyPagingItems.loadState.refresh is LoadState.Loading) {
                                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                                    }

                                    // TODO: Show error message with retry button when loadState.refresh is Error
                                    if (lazyPagingItems.loadState.refresh is LoadState.Error) {
                                        // TODO: Display error text and a Retry button
                                    }

                                    // TODO: LazyColumn displaying paged items with itemKey for stable keys
                                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                                        items(
                                            count = lazyPagingItems.itemCount,
                                            key = lazyPagingItems.itemKey { it.id },
                                        ) { index ->
                                            val post = lazyPagingItems[index]
                                            // TODO: Render each post item or a placeholder when post is null
                                            Text(text = post?.title ?: "Loading...")
                                        }

                                        // TODO: Show append loading footer at the bottom of the list
                                        if (lazyPagingItems.loadState.append is LoadState.Loading) {
                                            item {
                                                CircularProgressIndicator(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(16.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "LazyColumn used for paged list",
                                pattern = "LazyColumn\\s*\\(",
                                hint = "Use LazyColumn for infinite scrolling with paged items",
                            ),
                            CodeValidationRule(
                                name = "Loading state shown with CircularProgressIndicator",
                                pattern = "CircularProgressIndicator\\s*\\(",
                                hint = "Show a CircularProgressIndicator when loadState.refresh is LoadState.Loading",
                            ),
                            CodeValidationRule(
                                name = "itemKey used for stable item identity",
                                pattern = "itemKey\\s*\\{",
                                hint = "Pass key = lazyPagingItems.itemKey { it.id } to items() for stable recomposition",
                            ),
                            CodeValidationRule(
                                name = "Append loading footer shown",
                                pattern = "loadState\\.append",
                                hint = "Check lazyPagingItems.loadState.append to show a loading indicator during page appends",
                            ),
                        ),
                        referenceDescription = "A full-screen LazyColumn showing a list of posts loaded via RemoteMediator. A centered CircularProgressIndicator covers the screen during initial load. An error banner with a Retry button appears on refresh failure. A smaller loading spinner appears at the bottom of the list during page appends.",
                    ),
                )
            ),
            hints = listOf(
                "Return MediatorResult.Success(endOfPaginationReached = true) for PREPEND if your API only supports forward pagination",
                "Use a RemoteKeys table to store the page keys corresponding to each item, enabling accurate APPEND page tracking",
                "RemoteMediator requires the @OptIn(ExperimentalPagingApi::class) annotation",
            ),
        ),
        Challenge(
            id = "cat2_paging_advanced",
            categoryId = "cat2",
            title = "Separators and Headers",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                PagingData supports inserting separators, headers, and footers into the paged stream using insertSeparators(), insertHeaderItem(), and insertFooterItem(). These are applied as Flow transformations on the PagingData stream.

                insertSeparators() receives a lambda that is called between each pair of adjacent items. Return a separator item when you want one inserted, or null to skip:

                ```kotlin
                pagingFlow
                    .map { pagingData ->
                        pagingData.map { post -> UiModel.PostItem(post) }
                    }
                    .map { pagingData ->
                        pagingData.insertSeparators { before: UiModel.PostItem?, after: UiModel.PostItem? ->
                            when {
                                before == null -> UiModel.SeparatorItem("Today")
                                after == null -> null
                                before.post.date != after.post.date -> UiModel.SeparatorItem(after.post.date)
                                else -> null
                            }
                        }
                    }
                ```

                Because the item type changes (from Post to a sealed UiModel), the PagingDataAdapter must handle multiple view types:

                ```kotlin
                class PostsAdapter : PagingDataAdapter<UiModel, RecyclerView.ViewHolder>(COMPARATOR) {
                    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
                        is UiModel.PostItem -> VIEW_TYPE_POST
                        is UiModel.SeparatorItem -> VIEW_TYPE_SEPARATOR
                        null -> throw IllegalStateException("Unknown item at position ${'$'}position")
                    }
                }
                ```

                insertHeaderItem() and insertFooterItem() add a static item at the very beginning or end of the paged list. They are typically used for loading state indicators or promotional banners.

                Apply all PagingData transformations before cachedIn() to ensure transformed data is cached correctly:

                ```kotlin
                repository.getPostsStream()
                    .map { pagingData -> pagingData.insertSeparators { ... } }
                    .cachedIn(viewModelScope)
                ```
            """.trimIndent(),
            requirements = listOf(
                "Define a sealed UiModel with PostItem and SeparatorItem subclasses",
                "Apply insertSeparators() to group posts by date",
                "Implement a PagingDataAdapter that handles multiple view types",
                "Apply the transformation before cachedIn() in the ViewModel",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat2PagingAdvancedTest",
                codeStub = """
                    import androidx.paging.PagingDataAdapter
                    import androidx.paging.insertSeparators
                    import androidx.paging.map
                    import androidx.recyclerview.widget.DiffUtil
                    import androidx.recyclerview.widget.RecyclerView
                    import kotlinx.coroutines.flow.map

                    data class Post(val id: String, val date: String, val title: String)

                    // TODO: Define a sealed UiModel with PostItem and SeparatorItem variants
                    sealed interface UiModel {
                        data class PostItem(val post: Post) : UiModel
                        data class SeparatorItem(val label: String) : UiModel
                    }

                    // TODO: Apply insertSeparators() in the ViewModel to group posts by date
                    // Apply BEFORE cachedIn():
                    // repository.getPostsStream()
                    //     .map { pagingData ->
                    //         pagingData.map { post -> UiModel.PostItem(post) }
                    //     }
                    //     .map { pagingData ->
                    //         pagingData.insertSeparators { before: UiModel.PostItem?, after: UiModel.PostItem? ->
                    //             when {
                    //                 before == null -> UiModel.SeparatorItem("Today")
                    //                 after == null -> null
                    //                 before.post.date != after.post.date -> UiModel.SeparatorItem(after.post.date)
                    //                 else -> null
                    //             }
                    //         }
                    //     }
                    //     .cachedIn(viewModelScope)

                    // TODO: Implement a PagingDataAdapter that handles PostItem and SeparatorItem view types
                    class PostsAdapter : PagingDataAdapter<UiModel, RecyclerView.ViewHolder>(COMPARATOR) {

                        companion object {
                            private const val VIEW_TYPE_POST = 0
                            private const val VIEW_TYPE_SEPARATOR = 1

                            val COMPARATOR = object : DiffUtil.ItemCallback<UiModel>() {
                                override fun areItemsTheSame(oldItem: UiModel, newItem: UiModel): Boolean {
                                    // TODO: Compare by identity (e.g., post.id or separator label)
                                    return oldItem == newItem
                                }
                                override fun areContentsTheSame(oldItem: UiModel, newItem: UiModel): Boolean {
                                    // TODO: Use structural equality
                                    return oldItem == newItem
                                }
                            }
                        }

                        // TODO: Implement getItemViewType() to return different view types
                        override fun getItemViewType(position: Int): Int = when (getItem(position)) {
                            is UiModel.PostItem -> VIEW_TYPE_POST
                            is UiModel.SeparatorItem -> VIEW_TYPE_SEPARATOR
                            null -> throw IllegalStateException("Unknown item at position ${'$'}position")
                        }

                        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                            TODO("Create ViewHolder based on viewType")
                        }

                        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                            TODO("Bind item based on holder type")
                        }
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "Sealed UiModel with PostItem and SeparatorItem",
                        pattern = "sealed\\s+(?:class|interface)\\s+UiModel",
                        hint = "Define a sealed interface UiModel with PostItem and SeparatorItem subtypes",
                    ),
                    CodeValidationRule(
                        name = "insertSeparators() called on PagingData",
                        pattern = "\\.insertSeparators\\s*\\{",
                        hint = "Call pagingData.insertSeparators { before, after -> } to add separator items between posts",
                    ),
                    CodeValidationRule(
                        name = "PagingData.map() applied before insertSeparators",
                        pattern = "pagingData\\.map\\s*\\{",
                        hint = "Transform Post items to UiModel.PostItem using pagingData.map { } before calling insertSeparators",
                    ),
                    CodeValidationRule(
                        name = "getItemViewType() returns different types",
                        pattern = "override\\s+fun\\s+getItemViewType\\s*\\(",
                        hint = "Override getItemViewType() in the adapter to return different constants for PostItem and SeparatorItem",
                    ),
                    CodeValidationRule(
                        name = "Transformations applied before cachedIn()",
                        pattern = "\\.cachedIn\\s*\\(\\s*viewModelScope\\s*\\)",
                        hint = "Apply all PagingData transformations (.map, .insertSeparators) before .cachedIn(viewModelScope)",
                    ),
                ),
            ),
            hints = listOf(
                "Use a sealed class or sealed interface as the item type to represent heterogeneous list items",
                "The DiffCallback in PagingDataAdapter must handle all item subtypes correctly",
                "insertSeparators() runs on a background thread — do not reference UI state inside the lambda",
            ),
        ),
        Challenge(
            id = "cat2_paging_expert",
            categoryId = "cat2",
            title = "Paging Performance",
            difficulty = Difficulty.EXPERT,
            theoryContent = """
                Paging 3 has several configuration parameters that affect memory usage, scroll smoothness, and network call frequency.

                PagingConfig options:
                - pageSize: the number of items loaded per page. A good default is 20-50.
                - prefetchDistance: how many items before the end of the loaded data triggers loading the next page. Defaults to pageSize.
                - initialLoadSize: the number of items loaded in the initial REFRESH load. Default is 3 * pageSize.
                - maxSize: the maximum number of items kept in memory before Paging drops distant pages. Default is MAX_SIZE_UNBOUNDED.
                - enablePlaceholders: when true, Paging fills unloaded positions with null to maintain a stable list size. Requires PagingSource to return an exact item count.

                ```kotlin
                PagingConfig(
                    pageSize = 20,
                    prefetchDistance = 10,
                    initialLoadSize = 40,
                    maxSize = 200,
                    enablePlaceholders = false,
                )
                ```

                The DiffCallback in PagingDataAdapter determines how efficiently the RecyclerView updates. A poor DiffCallback that returns false for areContentsTheSame() causes full item rebinds for every update:

                ```kotlin
                val COMPARATOR = object : DiffUtil.ItemCallback<Post>() {
                    override fun areItemsTheSame(oldItem: Post, newItem: Post) = oldItem.id == newItem.id
                    override fun areContentsTheSame(oldItem: Post, newItem: Post) = oldItem == newItem
                }
                ```

                For complex payloads, override getChangePayload() in the DiffCallback to return only the changed fields, allowing partial bind updates.

                LoadState.Loading can be used to show a loading footer at the bottom of the list using withLoadStateFooter():

                ```kotlin
                adapter.withLoadStateFooter(
                    footer = LoadStateAdapter { adapter.retry() }
                )
                ```
            """.trimIndent(),
            requirements = listOf(
                "Configure PagingConfig with appropriate pageSize, prefetchDistance, and maxSize",
                "Implement a correct DiffCallback that uses structural equality for areContentsTheSame()",
                "Add a LoadStateAdapter footer that shows loading and error states",
                "Profile the RecyclerView scroll with the paged adapter and confirm no jank",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.Quiz(
                        listOf(
                            QuizQuestion(
                                question = "What does prefetchDistance control in PagingConfig?",
                                options = listOf(
                                    "The number of pages stored in memory at any time",
                                    "The number of items before the end of the loaded list at which the next page load is triggered",
                                    "The number of items loaded in the initial REFRESH request",
                                    "The timeout in milliseconds before a failed page load is retried",
                                ),
                                correctIndex = 1,
                                explanation = "prefetchDistance tells Paging how many items from the current viewport edge to start loading the next page. A higher value loads sooner, reducing the chance the user sees a loading spinner.",
                            ),
                            QuizQuestion(
                                question = "What happens when maxSize is set in PagingConfig and the loaded item count exceeds it?",
                                options = listOf(
                                    "Paging stops loading new pages",
                                    "Paging drops pages far from the current scroll position to stay within the memory limit",
                                    "The oldest loaded page is saved to disk automatically",
                                    "A OutOfMemoryError is thrown to signal the limit has been exceeded",
                                ),
                                correctIndex = 1,
                                explanation = "When maxSize is set, Paging trims pages at the far end (top or bottom depending on scroll direction) from the in-memory list to stay within bounds. Those items can be reloaded if scrolled back to.",
                            ),
                            QuizQuestion(
                                question = "What should getChangePayload() return in DiffCallback when only a single field changes?",
                                options = listOf(
                                    "null — partial updates are not supported by PagingDataAdapter",
                                    "A Bundle or custom object describing which fields changed, enabling partial bind in onBindViewHolder()",
                                    "true — indicating that a partial update should occur",
                                    "The new item — RecyclerView uses it to update the ViewHolder directly",
                                ),
                                correctIndex = 1,
                                explanation = "getChangePayload() returns a payload object that RecyclerView passes to onBindViewHolder(holder, position, payloads). The adapter can inspect the payload and update only the changed views, avoiding full item rebind.",
                            ),
                        )
                    ),
                    ValidationType.Checklist(
                        listOf(
                            ChecklistItem(
                                description = "PagingConfig sets a non-default prefetchDistance appropriate for the expected item size",
                                hint = "A prefetchDistance of pageSize / 2 is a common starting point for smooth infinite scroll",
                            ),
                            ChecklistItem(
                                description = "DiffCallback.areContentsTheSame() uses data class equals() or field-by-field comparison",
                                hint = "Data classes provide structural equality automatically — use oldItem == newItem for data class items",
                            ),
                            ChecklistItem(
                                description = "A LoadStateAdapter is attached to the PagingDataAdapter for footer loading/error UI",
                                hint = "Call adapter.withLoadStateFooter(footer = LoadStateAdapter { adapter.retry() })",
                            ),
                        )
                    ),
                )
            ),
            hints = listOf(
                "Use Android Studio's Layout Inspector and Profiler to identify list jank caused by unnecessary item rebinds",
                "enablePlaceholders = true requires the PagingSource to return a non-null itemCount — only enable it when the total count is known",
                "The initialLoadSize should be large enough to fill the visible screen on first launch, avoiding immediate append loads",
            ),
        ),
        // endregion

        // region 2.7 WorkManager
        Challenge(
            id = "cat2_work_junior",
            categoryId = "cat2",
            title = "OneTimeWorkRequest",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                WorkManager is the recommended solution for deferrable, guaranteed background work. It schedules work that must run even if the app is closed or the device restarts, using a combination of JobScheduler, AlarmManager, and BroadcastReceiver under the hood depending on the API level.

                Define work by extending Worker (synchronous) or CoroutineWorker (suspending):

                ```kotlin
                class SyncWorker(
                    context: Context,
                    params: WorkerParameters,
                ) : CoroutineWorker(context, params) {

                    override suspend fun doWork(): Result {
                        val userId = inputData.getString("user_id") ?: return Result.failure()
                        return try {
                            repository.syncUser(userId)
                            Result.success()
                        } catch (e: IOException) {
                            if (runAttemptCount < 3) Result.retry() else Result.failure()
                        }
                    }
                }
                ```

                Enqueue a OneTimeWorkRequest:

                ```kotlin
                val inputData = workDataOf("user_id" to userId)
                val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
                    .setInputData(inputData)
                    .setConstraints(
                        Constraints.Builder()
                            .setRequiredNetworkType(NetworkType.CONNECTED)
                            .build()
                    )
                    .build()

                WorkManager.getInstance(context).enqueue(syncRequest)
                ```

                Observe the work state via the returned WorkInfo LiveData:

                ```kotlin
                WorkManager.getInstance(context)
                    .getWorkInfoByIdLiveData(syncRequest.id)
                    .observe(lifecycleOwner) { info ->
                        if (info?.state == WorkInfo.State.SUCCEEDED) {
                            showSuccess()
                        }
                    }
                ```
            """.trimIndent(),
            requirements = listOf(
                "Implement a CoroutineWorker that reads input data and performs a suspending operation",
                "Return Result.retry() on transient failures and Result.failure() after max retries",
                "Enqueue a OneTimeWorkRequest with network connectivity constraints",
                "Write a unit test using TestWorkerBuilder to test the worker in isolation",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat2WorkJuniorTest",
                codeStub = """
                    import android.content.Context
                    import androidx.work.CoroutineWorker
                    import androidx.work.Data
                    import androidx.work.OneTimeWorkRequestBuilder
                    import androidx.work.WorkManager
                    import androidx.work.WorkerParameters
                    import androidx.work.Constraints
                    import androidx.work.NetworkType
                    import androidx.work.workDataOf
                    import java.io.IOException

                    // TODO: Implement a CoroutineWorker that reads input data and performs a network sync
                    class SyncWorker(
                        context: Context,
                        params: WorkerParameters,
                    ) : CoroutineWorker(context, params) {

                        override suspend fun doWork(): Result {
                            // TODO: Read user_id from inputData, return failure if missing
                            val userId = inputData.getString("user_id") ?: return Result.failure()
                            return try {
                                // TODO: Perform the suspending sync operation
                                // repository.syncUser(userId)
                                Result.success()
                            } catch (e: IOException) {
                                // TODO: Retry on transient failures, fail after max retries
                                if (runAttemptCount < 3) Result.retry() else Result.failure()
                            }
                        }
                    }

                    // TODO: Enqueue a OneTimeWorkRequest with network constraint
                    fun enqueueSyncWork(context: Context, userId: String) {
                        val inputData = workDataOf("user_id" to userId)
                        val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
                            .setInputData(inputData)
                            .setConstraints(
                                Constraints.Builder()
                                    .setRequiredNetworkType(NetworkType.CONNECTED)
                                    .build()
                            )
                            .build()

                        WorkManager.getInstance(context).enqueue(syncRequest)
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "CoroutineWorker subclass implemented",
                        pattern = "class\\s+\\w+\\s*\\([^)]*\\)\\s*:\\s*CoroutineWorker\\s*\\(",
                        hint = "Extend CoroutineWorker(context, params) and override suspend fun doWork(): Result",
                    ),
                    CodeValidationRule(
                        name = "Input data read from inputData",
                        pattern = "inputData\\.getString\\s*\\(",
                        hint = "Read the user_id from inputData.getString(\"user_id\") and return Result.failure() if null",
                    ),
                    CodeValidationRule(
                        name = "Result.retry() returned on transient failure",
                        pattern = "Result\\.retry\\s*\\(\\s*\\)",
                        hint = "Return Result.retry() for transient failures and Result.failure() after max retries",
                    ),
                    CodeValidationRule(
                        name = "runAttemptCount used to limit retries",
                        pattern = "runAttemptCount",
                        hint = "Check runAttemptCount < maxRetries to decide between retry and permanent failure",
                    ),
                    CodeValidationRule(
                        name = "Network constraint set on WorkRequest",
                        pattern = "setRequiredNetworkType\\s*\\(\\s*NetworkType\\.CONNECTED",
                        hint = "Add Constraints requiring NetworkType.CONNECTED to the OneTimeWorkRequestBuilder",
                    ),
                    CodeValidationRule(
                        name = "workDataOf() used to build input data",
                        pattern = "workDataOf\\s*\\(",
                        hint = "Use workDataOf(\"key\" to value) to build the input Data for the WorkRequest",
                    ),
                ),
            ),
            hints = listOf(
                "Use workDataOf() to build input Data — it accepts vararg Pairs",
                "TestWorkerBuilder.from(context, SyncWorker::class.java).build().doWork() runs the worker synchronously in tests",
                "runAttemptCount is a built-in CoroutineWorker property that increments on each retry",
            ),
        ),
        Challenge(
            id = "cat2_work_intermediate",
            categoryId = "cat2",
            title = "Worker Chain with Constraints",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                WorkManager supports chaining multiple workers sequentially or in parallel using WorkContinuation. The output Data from one worker can be used as input Data for the next, enabling complex multi-step pipelines.

                Sequential chain:

                ```kotlin
                WorkManager.getInstance(context)
                    .beginWith(OneTimeWorkRequestBuilder<DownloadWorker>().build())
                    .then(OneTimeWorkRequestBuilder<ProcessWorker>().build())
                    .then(OneTimeWorkRequestBuilder<UploadWorker>().build())
                    .enqueue()
                ```

                Parallel merge — fan-out then fan-in:

                ```kotlin
                val downloadA = OneTimeWorkRequestBuilder<DownloadAWorker>().build()
                val downloadB = OneTimeWorkRequestBuilder<DownloadBWorker>().build()
                val merge = OneTimeWorkRequestBuilder<MergeWorker>().build()

                WorkManager.getInstance(context)
                    .beginWith(listOf(downloadA, downloadB))
                    .then(merge)
                    .enqueue()
                ```

                When two workers are merged, MergeWorker receives a list of all output Data from the upstream workers. Access it using inputMerger — by default, ArrayCreatingInputMerger combines arrays, and OverwritingInputMerger uses only the last upstream's output.

                Constraints apply to individual WorkRequest objects:

                ```kotlin
                val constraints = Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.UNMETERED)
                    .setRequiresBatteryNotLow(true)
                    .setRequiresStorageNotLow(true)
                    .build()
                ```

                Unique work chains prevent duplicate enqueuing:

                ```kotlin
                WorkManager.getInstance(context)
                    .beginUniqueWork("sync_chain", ExistingWorkPolicy.KEEP, firstRequest)
                    .then(secondRequest)
                    .enqueue()
                ```
            """.trimIndent(),
            requirements = listOf(
                "Create a three-step sequential work chain: download, process, upload",
                "Pass output Data from the download worker as input to the process worker",
                "Apply different constraints to each step in the chain",
                "Use beginUniqueWork() with ExistingWorkPolicy.KEEP to prevent duplicate chains",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat2WorkIntermediateTest",
                codeStub = """
                    import android.content.Context
                    import androidx.work.CoroutineWorker
                    import androidx.work.ExistingWorkPolicy
                    import androidx.work.OneTimeWorkRequestBuilder
                    import androidx.work.WorkManager
                    import androidx.work.WorkerParameters
                    import androidx.work.Constraints
                    import androidx.work.NetworkType
                    import androidx.work.workDataOf

                    // TODO: Implement DownloadWorker that passes a file path to the next worker
                    class DownloadWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
                        override suspend fun doWork(): Result {
                            // TODO: Download the file and return success with the file path as output data
                            val filePath = "/data/downloads/file.zip"
                            return Result.success(workDataOf("file_path" to filePath))
                        }
                    }

                    // TODO: Implement ProcessWorker that reads the file path from inputData
                    class ProcessWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
                        override suspend fun doWork(): Result {
                            // TODO: Read file_path from inputData, process the file
                            val filePath = inputData.getString("file_path") ?: return Result.failure()
                            return Result.success(workDataOf("processed_path" to filePath))
                        }
                    }

                    // TODO: Implement UploadWorker that reads the processed file path
                    class UploadWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
                        override suspend fun doWork(): Result {
                            val processedPath = inputData.getString("processed_path") ?: return Result.failure()
                            // TODO: Upload the processed file
                            return Result.success()
                        }
                    }

                    // TODO: Build a sequential 3-step chain with unique work policy
                    fun enqueueWorkChain(context: Context) {
                        val downloadRequest = OneTimeWorkRequestBuilder<DownloadWorker>()
                            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                            .build()
                        val processRequest = OneTimeWorkRequestBuilder<ProcessWorker>().build()
                        val uploadRequest = OneTimeWorkRequestBuilder<UploadWorker>()
                            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.UNMETERED).build())
                            .build()

                        // TODO: Use beginUniqueWork with ExistingWorkPolicy.KEEP
                        WorkManager.getInstance(context)
                            .beginUniqueWork("sync_chain", ExistingWorkPolicy.KEEP, downloadRequest)
                            .then(processRequest)
                            .then(uploadRequest)
                            .enqueue()
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "Three workers defined in sequence",
                        pattern = "class\\s+(?:Download|Process|Upload)Worker",
                        hint = "Implement three separate CoroutineWorker subclasses: Download, Process, and Upload",
                    ),
                    CodeValidationRule(
                        name = "Output data passed between workers",
                        pattern = "Result\\.success\\s*\\(\\s*workDataOf\\s*\\(",
                        hint = "Use Result.success(workDataOf(\"key\" to value)) to pass data to the next worker in the chain",
                    ),
                    CodeValidationRule(
                        name = "Input data read in downstream workers",
                        pattern = "inputData\\.getString\\s*\\(",
                        hint = "Read the output of the previous worker from inputData in each downstream worker",
                    ),
                    CodeValidationRule(
                        name = "beginUniqueWork() used for the chain",
                        pattern = "beginUniqueWork\\s*\\(",
                        hint = "Use WorkManager.beginUniqueWork(\"name\", ExistingWorkPolicy.KEEP, firstRequest) to prevent duplicate chains",
                    ),
                    CodeValidationRule(
                        name = "ExistingWorkPolicy.KEEP used",
                        pattern = "ExistingWorkPolicy\\.KEEP",
                        hint = "Pass ExistingWorkPolicy.KEEP so a running chain is not cancelled when enqueued again",
                    ),
                    CodeValidationRule(
                        name = "Different constraints applied per step",
                        pattern = "setConstraints\\s*\\(",
                        hint = "Apply different Constraints to each WorkRequest — e.g., CONNECTED for download, UNMETERED for upload",
                    ),
                ),
            ),
            hints = listOf(
                "Use Result.success(workDataOf(\"key\" to value)) to pass data to the next worker",
                "In tests, use TestListenableWorkerBuilder to build workers with pre-configured inputData",
                "ExistingWorkPolicy.REPLACE cancels the existing chain and starts fresh; KEEP ignores the new enqueue request",
            ),
        ),
        Challenge(
            id = "cat2_work_advanced",
            categoryId = "cat2",
            title = "PeriodicWork and Retry Policy",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                PeriodicWorkRequest schedules work that repeats at a minimum interval. The minimum repeat interval is 15 minutes (enforced by WorkManager regardless of the value you set). This is different from a recurring alarm — WorkManager considers device health and battery, and may run the work slightly later than scheduled.

                ```kotlin
                val periodicSync = PeriodicWorkRequestBuilder<SyncWorker>(
                    repeatInterval = 1,
                    repeatIntervalTimeUnit = TimeUnit.HOURS,
                    flexTimeInterval = 15,
                    flexTimeIntervalUnit = TimeUnit.MINUTES,
                )
                    .setConstraints(
                        Constraints.Builder()
                            .setRequiredNetworkType(NetworkType.CONNECTED)
                            .build()
                    )
                    .build()

                WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                    "periodic_sync",
                    ExistingPeriodicWorkPolicy.KEEP,
                    periodicSync,
                )
                ```

                The flex interval defines a window at the end of each period during which WorkManager will execute the work. This allows the system to batch work more efficiently.

                Retry policy uses BackoffPolicy — LINEAR or EXPONENTIAL — combined with an initial backoff delay:

                ```kotlin
                OneTimeWorkRequestBuilder<SyncWorker>()
                    .setBackoffCriteria(
                        BackoffPolicy.EXPONENTIAL,
                        WorkRequest.MIN_BACKOFF_MILLIS,
                        TimeUnit.MILLISECONDS,
                    )
                    .build()
                ```

                With EXPONENTIAL backoff starting at 10 seconds, the delays are: 10s, 20s, 40s, 80s, ... capped at WorkRequest.MAX_BACKOFF_MILLIS (5 hours). The worker returns Result.retry() to trigger the backoff.

                In tests, use TestDriver to control WorkManager's internal clock and advance intervals:

                ```kotlin
                val testDriver = WorkManagerTestInitHelper.getTestDriver(context)!!
                testDriver.setInitialDelayMet(periodicRequest.id)
                testDriver.setPeriodDelayMet(periodicRequest.id)
                ```
            """.trimIndent(),
            requirements = listOf(
                "Schedule a PeriodicWorkRequest with a 1-hour interval and 15-minute flex window",
                "Use enqueueUniquePeriodicWork() with ExistingPeriodicWorkPolicy.KEEP",
                "Configure EXPONENTIAL backoff for a OneTimeWorkRequest",
                "Test periodic execution using TestDriver.setPeriodDelayMet()",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.UnitTest(
                        testClassName = "Cat2WorkAdvancedTest",
                        codeStub = """
                            import android.content.Context
                            import androidx.work.BackoffPolicy
                            import androidx.work.Constraints
                            import androidx.work.CoroutineWorker
                            import androidx.work.ExistingPeriodicWorkPolicy
                            import androidx.work.NetworkType
                            import androidx.work.OneTimeWorkRequestBuilder
                            import androidx.work.PeriodicWorkRequestBuilder
                            import androidx.work.WorkManager
                            import androidx.work.WorkRequest
                            import androidx.work.WorkerParameters
                            import java.util.concurrent.TimeUnit

                            class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
                                override suspend fun doWork(): Result = Result.success()
                            }

                            // TODO: Schedule a PeriodicWorkRequest with 1-hour interval and 15-minute flex window
                            fun schedulePeriodicSync(context: Context) {
                                val periodicSync = PeriodicWorkRequestBuilder<SyncWorker>(
                                    repeatInterval = 1,
                                    repeatIntervalTimeUnit = TimeUnit.HOURS,
                                    flexTimeInterval = 15,
                                    flexTimeIntervalUnit = TimeUnit.MINUTES,
                                )
                                    .setConstraints(
                                        Constraints.Builder()
                                            .setRequiredNetworkType(NetworkType.CONNECTED)
                                            .build()
                                    )
                                    .build()

                                // TODO: Use enqueueUniquePeriodicWork with ExistingPeriodicWorkPolicy.KEEP
                                WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                                    "periodic_sync",
                                    ExistingPeriodicWorkPolicy.KEEP,
                                    periodicSync,
                                )
                            }

                            // TODO: Configure EXPONENTIAL backoff for a one-time retry request
                            fun buildRetryableRequest(): androidx.work.OneTimeWorkRequest {
                                return OneTimeWorkRequestBuilder<SyncWorker>()
                                    .setBackoffCriteria(
                                        BackoffPolicy.EXPONENTIAL,
                                        WorkRequest.MIN_BACKOFF_MILLIS,
                                        TimeUnit.MILLISECONDS,
                                    )
                                    .build()
                            }

                            // In tests, advance time with TestDriver:
                            // val testDriver = WorkManagerTestInitHelper.getTestDriver(context)!!
                            // testDriver.setPeriodDelayMet(periodicRequest.id)
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "PeriodicWorkRequestBuilder used",
                                pattern = "PeriodicWorkRequestBuilder\\s*<",
                                hint = "Use PeriodicWorkRequestBuilder<Worker>(interval, timeUnit) to create a repeating request",
                            ),
                            CodeValidationRule(
                                name = "Flex window configured",
                                pattern = "flexTimeInterval\\s*=",
                                hint = "Configure a flex window by passing flexTimeInterval and flexTimeIntervalUnit to the builder",
                            ),
                            CodeValidationRule(
                                name = "enqueueUniquePeriodicWork with KEEP policy",
                                pattern = "enqueueUniquePeriodicWork\\s*\\(",
                                hint = "Use enqueueUniquePeriodicWork(\"name\", ExistingPeriodicWorkPolicy.KEEP, request)",
                            ),
                            CodeValidationRule(
                                name = "EXPONENTIAL BackoffPolicy configured",
                                pattern = "BackoffPolicy\\.EXPONENTIAL",
                                hint = "Use setBackoffCriteria(BackoffPolicy.EXPONENTIAL, delay, timeUnit) for exponential retry delays",
                            ),
                            CodeValidationRule(
                                name = "TestDriver used to advance period in tests",
                                pattern = "setPeriodDelayMet\\s*\\(",
                                hint = "Call testDriver.setPeriodDelayMet(requestId) in tests to trigger the next periodic execution",
                            ),
                        ),
                    ),
                    ValidationType.Quiz(
                        listOf(
                            QuizQuestion(
                                question = "What is the minimum repeat interval enforced by WorkManager for PeriodicWorkRequest?",
                                options = listOf(
                                    "5 minutes",
                                    "10 minutes",
                                    "15 minutes",
                                    "30 minutes",
                                ),
                                correctIndex = 2,
                                explanation = "WorkManager enforces a minimum repeat interval of 15 minutes for PeriodicWorkRequest, regardless of the value specified. Values below 15 minutes are silently promoted to 15 minutes.",
                            ),
                            QuizQuestion(
                                question = "How does EXPONENTIAL BackoffPolicy affect retry delays compared to LINEAR?",
                                options = listOf(
                                    "EXPONENTIAL uses a fixed delay for all retries; LINEAR doubles it each time",
                                    "EXPONENTIAL doubles the delay after each retry; LINEAR adds a fixed increment each time",
                                    "Both are identical for the first three retries, then EXPONENTIAL grows faster",
                                    "EXPONENTIAL adds the initial delay multiplied by the attempt count; LINEAR keeps the initial delay constant",
                                ),
                                correctIndex = 1,
                                explanation = "With EXPONENTIAL backoff starting at D, retries are at D, 2D, 4D, 8D, ... up to the maximum. With LINEAR backoff, retries are at D, 2D, 3D, 4D, ... (each retry adds one more D).",
                            ),
                            QuizQuestion(
                                question = "What does ExistingPeriodicWorkPolicy.UPDATE do (introduced in WorkManager 2.8)?",
                                options = listOf(
                                    "It behaves identically to REPLACE",
                                    "It updates the constraints and parameters of an existing periodic work while preserving its run history",
                                    "It cancels the existing work and enqueues a new one with the updated parameters",
                                    "It only updates the flex interval, leaving all other parameters unchanged",
                                ),
                                correctIndex = 1,
                                explanation = "ExistingPeriodicWorkPolicy.UPDATE (added in WorkManager 2.8) updates the constraints, backoff, and other parameters of an existing periodic work without cancelling it or resetting its next execution time.",
                            ),
                        )
                    ),
                )
            ),
            hints = listOf(
                "Use WorkManagerTestInitHelper.initializeTestWorkManager(context) before enqueueing work in tests",
                "TestDriver.setAllConstraintsMet() removes all constraint gates in tests, allowing immediate execution",
                "ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE is equivalent to the old REPLACE — use it when you need to reset the schedule",
            ),
        ),
        Challenge(
            id = "cat2_work_expert",
            categoryId = "cat2",
            title = "Multi-Process Worker",
            difficulty = Difficulty.EXPERT,
            theoryContent = """
                By default, WorkManager runs in the application's main process. For apps that use multiple processes (e.g., a :tools process for background processing), WorkManager must be initialized in each process where it will enqueue or execute work.

                To use WorkManager in a secondary process, configure it with a RemoteWorkManager by using the multiprocess WorkManager artifact (work-multiprocess) and extending RemoteCoroutineWorker:

                ```kotlin
                // In the secondary process
                class DataProcessingWorker(
                    context: Context,
                    params: WorkerParameters,
                ) : RemoteCoroutineWorker(context, params) {

                    override suspend fun doRemoteWork(): Result {
                        val data = inputData.getString("batch_id") ?: return Result.failure()
                        return try {
                            processor.processBatch(data)
                            Result.success()
                        } catch (e: IOException) {
                            Result.retry()
                        }
                    }
                }
                ```

                Initialize WorkManager in the secondary process's Application.onCreate():

                ```kotlin
                class ToolsApplication : Application() {
                    override fun onCreate() {
                        super.onCreate()
                        val config = Configuration.Builder()
                            .setWorkerFactory(MyWorkerFactory())
                            .build()
                        WorkManager.initialize(this, config)
                    }
                }
                ```

                Custom WorkerFactory is required when workers have constructor dependencies (e.g., injected repositories). Hilt provides HiltWorkerFactory automatically when the @HiltWorker annotation is used:

                ```kotlin
                @HiltWorker
                class SyncWorker @AssistedInject constructor(
                    @Assisted context: Context,
                    @Assisted params: WorkerParameters,
                    private val repository: UserRepository,
                ) : CoroutineWorker(context, params) {
                    override suspend fun doWork(): Result { ... }
                }
                ```

                Disable WorkManager's default auto-initialization in the manifest to use manual initialization with Hilt:

                ```xml
                <provider
                    android:name="androidx.startup.InitializationProvider"
                    android:authorities="${'$'}{applicationId}.androidx-startup"
                    tools:node="remove" />
                ```
            """.trimIndent(),
            requirements = listOf(
                "Configure WorkManager with a custom Configuration and WorkerFactory",
                "Use @HiltWorker and @AssistedInject to inject a repository into a CoroutineWorker",
                "Disable WorkManager's default auto-initialization in the manifest",
                "Write a test that uses a custom WorkerFactory to inject a fake repository",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.UnitTest(
                        testClassName = "Cat2WorkExpertTest",
                        codeStub = """
                            import android.content.Context
                            import androidx.hilt.work.HiltWorker
                            import androidx.work.Configuration
                            import androidx.work.CoroutineWorker
                            import androidx.work.WorkManager
                            import androidx.work.WorkerParameters
                            import dagger.assisted.Assisted
                            import dagger.assisted.AssistedInject

                            // TODO: Annotate with @HiltWorker and use @AssistedInject constructor
                            @HiltWorker
                            class SyncWorker @AssistedInject constructor(
                                @Assisted context: Context,
                                @Assisted params: WorkerParameters,
                                // TODO: Inject a repository dependency (not @Assisted)
                                private val repository: UserRepository,
                            ) : CoroutineWorker(context, params) {

                                override suspend fun doWork(): Result {
                                    return try {
                                        repository.sync()
                                        Result.success()
                                    } catch (e: java.io.IOException) {
                                        if (runAttemptCount < 3) Result.retry() else Result.failure()
                                    }
                                }
                            }

                            interface UserRepository {
                                suspend fun sync()
                            }

                            // TODO: In your Application class, initialize WorkManager with HiltWorkerFactory
                            // @HiltAndroidApp
                            // class MyApplication : Application(), Configuration.Provider {
                            //     @Inject lateinit var workerFactory: HiltWorkerFactory
                            //
                            //     override fun getWorkManagerConfiguration() = Configuration.Builder()
                            //         .setWorkerFactory(workerFactory)
                            //         .build()
                            // }

                            // AndroidManifest.xml — disable auto-init:
                            // <provider
                            //     android:name="androidx.startup.InitializationProvider"
                            //     android:authorities="${'$'}{applicationId}.androidx-startup"
                            //     tools:node="remove" />
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "@HiltWorker annotation present",
                                pattern = "@HiltWorker",
                                hint = "Annotate the CoroutineWorker class with @HiltWorker to enable Hilt injection",
                            ),
                            CodeValidationRule(
                                name = "@AssistedInject constructor used",
                                pattern = "@AssistedInject\\s+constructor",
                                hint = "Use @AssistedInject constructor instead of @Inject for HiltWorker",
                            ),
                            CodeValidationRule(
                                name = "Context and WorkerParameters annotated with @Assisted",
                                pattern = "@Assisted\\s+(?:context|params)",
                                hint = "Annotate Context and WorkerParameters parameters with @Assisted in the constructor",
                            ),
                            CodeValidationRule(
                                name = "WorkManager auto-init disabled in manifest",
                                pattern = "tools:node\\s*=\\s*[\"']remove[\"']",
                                hint = "Add tools:node=\"remove\" to the InitializationProvider in AndroidManifest.xml",
                            ),
                            CodeValidationRule(
                                name = "HiltWorkerFactory used in Configuration",
                                pattern = "HiltWorkerFactory",
                                hint = "Inject HiltWorkerFactory and pass it to Configuration.Builder().setWorkerFactory()",
                            ),
                        ),
                    ),
                    ValidationType.Quiz(
                        listOf(
                            QuizQuestion(
                                question = "Why is WorkManager's default auto-initialization incompatible with Hilt dependency injection?",
                                options = listOf(
                                    "Hilt's component is not initialized when WorkManager's ContentProvider runs",
                                    "WorkManager uses reflection to create workers, bypassing Hilt's injector",
                                    "The default initialization runs before Application.onCreate() where the Hilt component is built, so injected dependencies are not available yet",
                                    "Hilt does not support injecting into workers under any configuration",
                                ),
                                correctIndex = 2,
                                explanation = "WorkManager's default initialization via androidx.startup runs during ContentProvider.onCreate(), which executes before Application.onCreate(). Hilt's component graph is built in Application.onCreate(), so it is not ready when WorkManager initializes.",
                            ),
                            QuizQuestion(
                                question = "Which annotation marks a CoroutineWorker for Hilt dependency injection?",
                                options = listOf(
                                    "@Inject",
                                    "@HiltWorker",
                                    "@WorkerInject",
                                    "@AndroidEntryPoint",
                                ),
                                correctIndex = 1,
                                explanation = "@HiltWorker marks a Worker class for Hilt. The constructor must use @AssistedInject. Hilt generates a WorkerFactory that the worker's Context and WorkerParameters are provided via @Assisted parameters.",
                            ),
                            QuizQuestion(
                                question = "What is the role of WorkerFactory in WorkManager's Configuration?",
                                options = listOf(
                                    "It schedules work on the correct thread pool",
                                    "It creates Worker instances, allowing the app to inject constructor dependencies",
                                    "It registers which worker classes are allowed to run in this process",
                                    "It provides the custom Logger implementation for WorkManager",
                                ),
                                correctIndex = 1,
                                explanation = "By default, WorkManager uses reflection to instantiate Workers with a (Context, WorkerParameters) constructor. A custom WorkerFactory intercepts instantiation, enabling dependency injection via the factory.",
                            ),
                        )
                    ),
                )
            ),
            hints = listOf(
                "Add tools:node=\"remove\" on the InitializationProvider in the manifest — not tools:replace",
                "Call WorkManager.initialize(this, config) in Application.onCreate() before any WorkManager usage",
                "HiltWorkerFactory is automatically provided by Hilt — inject it into your Application and pass it to the WorkManager Configuration",
            ),
        ),
        // endregion

        // region 2.8 Baseline Profiles
        Challenge(
            id = "cat2_baseline_junior",
            categoryId = "cat2",
            title = "Baseline Profile Concepts",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                Baseline Profiles are a set of pre-compiled code rules that tell the Android Runtime (ART) which classes and methods to ahead-of-time (AOT) compile during app installation. Without them, ART uses a just-in-time (JIT) compiler the first time each method executes, causing "jank" during cold startup and initial interactions.

                The problem: On first launch after install, ART has no profile information. It compiles and optimizes code on-the-fly during execution. This increases CPU usage and latency exactly when the user is forming their first impression of app quality.

                The solution: A Baseline Profile is a binary file (baseline.prof) included in the APK. During installation, ART uses this file to AOT-compile the specified hot paths before the user ever launches the app. The result is consistently faster startup and scrolling performance from the very first launch.

                ```
                // Example human-readable Baseline Profile rule format (.txt, before compilation):
                HSPLcom/example/MainActivity;->onCreate(Landroid/os/Bundle;)V
                HSPLcom/example/viewmodel/HomeViewModel;-><init>()V
                Lcom/example/model/User;
                ```

                The prefix letters encode the type of compilation hint:
                - H: Hot method — AOT compiled
                - S: Startup method — included in startup code path
                - P: Post-startup method
                - L: Class definition — pre-verified but not necessarily compiled

                Baseline Profiles improve startup time and reduce jank for the critical user journey. They are most impactful for Compose-heavy apps because Compose's initial composition involves significant code that benefits from AOT compilation.
            """.trimIndent(),
            requirements = listOf(
                "Understand the difference between AOT and JIT compilation in the context of ART",
                "Describe what a Baseline Profile file contains and how it is used at install time",
                "Identify which types of methods are most beneficial to include in a Baseline Profile",
                "Know the minimum API level at which Baseline Profiles are applied (API 28)",
            ),
            validationType = ValidationType.Quiz(
                listOf(
                    QuizQuestion(
                        question = "What is the primary benefit of including a Baseline Profile in an APK?",
                        options = listOf(
                            "It reduces the APK size by deduplicating compiled code",
                            "It allows the app to run on older API levels by providing polyfills",
                            "It enables ART to AOT-compile hot code paths before the user's first launch, improving startup and initial scroll performance",
                            "It enables ProGuard to remove dead code more aggressively",
                        ),
                        correctIndex = 2,
                        explanation = "A Baseline Profile tells ART which methods to compile ahead of time during installation. This eliminates JIT compilation overhead on first launch, resulting in faster startup and smoother initial interactions.",
                    ),
                    QuizQuestion(
                        question = "What does the 'H' prefix mean in a Baseline Profile rule such as 'HSPLcom/example/Foo;->bar()V'?",
                        options = listOf(
                            "The method is a Handler callback",
                            "The method is marked as Hot and will be AOT compiled",
                            "The method belongs to a helper class",
                            "The method is excluded from obfuscation",
                        ),
                        correctIndex = 1,
                        explanation = "In the Baseline Profile text format, 'H' marks a Hot method that ART should AOT compile. 'S' marks a Startup-critical method, and 'P' marks a Post-startup method.",
                    ),
                    QuizQuestion(
                        question = "From which minimum Android API level do Baseline Profiles have an effect?",
                        options = listOf(
                            "API 21 (Android 5.0)",
                            "API 24 (Android 7.0)",
                            "API 28 (Android 9.0)",
                            "API 31 (Android 12)",
                        ),
                        correctIndex = 2,
                        explanation = "Baseline Profiles require ART's profile-guided dexopt, which is supported from Android 9 (API 28). On older devices, the profile is ignored and JIT compilation is used as usual.",
                    ),
                    QuizQuestion(
                        question = "Why are Baseline Profiles particularly impactful for Jetpack Compose applications?",
                        options = listOf(
                            "Compose requires AOT compilation to function correctly — JIT is unsupported",
                            "Compose's initial composition executes a large amount of new code, which benefits significantly from AOT optimization",
                            "The Compose compiler generates profile rules automatically without a separate profiling step",
                            "Baseline Profiles replace the Compose compiler's intermediate representation optimization",
                        ),
                        correctIndex = 1,
                        explanation = "Compose-heavy screens invoke a large number of composable functions and layout calculations on first render. Including these in the Baseline Profile ensures they are AOT compiled, eliminating JIT overhead during the first composition.",
                    ),
                )
            ),
            hints = listOf(
                "Think of a Baseline Profile as a 'warm-up hint' you bundle with your app at build time",
                "JIT compiles on-demand during runtime; AOT compiles before the user even opens the app",
                "The profile file is stored as assets/dexopt/baseline.prof inside the APK",
            ),
        ),
        Challenge(
            id = "cat2_baseline_intermediate",
            categoryId = "cat2",
            title = "Generating Baseline Profiles",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                Baseline Profiles are generated by running a Macrobenchmark test with a BaselineProfileRule. The test drives the app through critical user journeys, and the framework records which code was executed. The output is a human-readable .txt file that gets compiled into the binary baseline.prof.

                Setup requires the :macrobenchmark Gradle module with the com.android.test plugin, and the app module configured with a profileInstaller dependency.

                ```kotlin
                // macrobenchmark module
                @ExperimentalBaselineProfilesApi
                class BaselineProfileGenerator {
                    @get:Rule
                    val baselineProfileRule = BaselineProfileRule()

                    @Test
                    fun startup() = baselineProfileRule.collect(
                        packageName = "com.example.app",
                    ) {
                        pressHome()
                        startActivityAndWait()
                    }
                }
                ```

                Run the test on a rooted device or emulator with API 28+ to generate the profile:

                ```
                ./gradlew :macrobenchmark:connectedCheck -P android.testInstrumentationRunnerArguments.androidx.benchmark.enabledRules=BaselineProfile
                ```

                The generated profile is written to the macrobenchmark module's output directory and can be copied to app/src/main/baseline-prof.txt. The AGP (Android Gradle Plugin) compiles it into the APK during the release build.

                The profileInstaller library in the app module allows the profile to be installed on devices that received the app from sources other than the Play Store (e.g., direct APK install during testing):

                ```kotlin
                // app/build.gradle
                dependencies {
                    implementation("androidx.profileinstaller:profileinstaller:1.3.1")
                }
                ```
            """.trimIndent(),
            requirements = listOf(
                "Create a :macrobenchmark module with the com.android.test plugin",
                "Write a BaselineProfileRule test that covers the app's startup journey",
                "Add profileinstaller as a dependency in the app module",
                "Copy the generated baseline-prof.txt to app/src/main/ for inclusion in the APK",
            ),
            validationType = ValidationType.Checklist(
                listOf(
                    ChecklistItem(
                        description = "macrobenchmark module created with com.android.test plugin and connected to the target app module",
                        hint = "Add targetProjectPath = ':app' in the macrobenchmark module's build.gradle",
                    ),
                    ChecklistItem(
                        description = "BaselineProfileGenerator test covers at least the cold startup journey (pressHome + startActivityAndWait)",
                        hint = "Use pressHome() before startActivityAndWait() to ensure a cold start measurement",
                    ),
                    ChecklistItem(
                        description = "profileinstaller library added as a dependency in the app module",
                        hint = "This is required for profile installation on non-Play-Store installs used during CI profiling",
                    ),
                    ChecklistItem(
                        description = "Generated baseline-prof.txt is committed to app/src/main/ and AGP includes it in the release build",
                        hint = "AGP automatically picks up baseline-prof.txt from src/main/ when building release variants",
                    ),
                )
            ),
            hints = listOf(
                "Run the generator on a physical device with a rooted OS for more accurate real-world profile data",
                "Use the Macrobenchmark Gradle plugin (com.android.test) — not the regular androidTest setup",
                "The generated profile covers only the code paths actually executed during the test — make the test comprehensive",
            ),
        ),
        Challenge(
            id = "cat2_baseline_advanced",
            categoryId = "cat2",
            title = "Custom Critical User Journeys",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                A Critical User Journey (CUJ) is a key interaction path that significantly affects user perception of app quality. For Baseline Profiles, profiling CUJs beyond startup captures the code that runs during high-value interactions like navigating to the main feed, opening a detail screen, or completing a checkout flow.

                A comprehensive BaselineProfile test captures multiple journeys:

                ```kotlin
                @ExperimentalBaselineProfilesApi
                class BaselineProfileGenerator {
                    @get:Rule
                    val baselineProfileRule = BaselineProfileRule()

                    @Test
                    fun criticalJourneys() = baselineProfileRule.collect(
                        packageName = "com.example.app",
                        includeInStartupProfile = true,
                    ) {
                        // CUJ 1: Cold startup to home screen
                        pressHome()
                        startActivityAndWait()
                        device.waitForIdle()

                        // CUJ 2: Navigate to the product list
                        val productTab = device.findObject(By.res("com.example.app:id/tab_products"))
                        productTab.click()
                        device.waitForIdle()

                        // CUJ 3: Open a product detail
                        val firstProduct = device.findObject(By.res("com.example.app:id/product_item"))
                        firstProduct.click()
                        device.waitForIdle()
                    }
                }
                ```

                includeInStartupProfile = true adds the profiled code to the startup profile in addition to the baseline profile. The startup profile is a more aggressive AOT hint used by Play Store for cloud-side optimization.

                After generating, verify the profile by measuring startup time with StartupTimingMetric:

                ```kotlin
                @Test
                fun measureStartup() = benchmarkRule.measureRepeated(
                    packageName = "com.example.app",
                    metrics = listOf(StartupTimingMetric()),
                    iterations = 5,
                    startupMode = StartupMode.COLD,
                ) {
                    pressHome()
                    startActivityAndWait()
                }
                ```

                Compare startup times before and after adding the Baseline Profile to quantify the improvement.
            """.trimIndent(),
            requirements = listOf(
                "Define at least three distinct CUJs in the BaselineProfileGenerator test",
                "Use device.waitForIdle() between journey steps to ensure complete rendering",
                "Set includeInStartupProfile = true for startup-critical journeys",
                "Add a StartupTimingMetric benchmark to measure improvement before and after the profile",
            ),
            validationType = ValidationType.Checklist(
                listOf(
                    ChecklistItem(
                        description = "BaselineProfileGenerator test covers at least three distinct user journeys beyond startup",
                        hint = "Good CUJs include: scroll through a list, open a detail, complete a primary action (e.g., add to cart)",
                    ),
                    ChecklistItem(
                        description = "device.waitForIdle() is called after each journey step to capture full rendering code",
                        hint = "Without waitForIdle(), the test may advance before animations and compositions finish, missing important code paths",
                    ),
                    ChecklistItem(
                        description = "A separate StartupTimingMetric benchmark quantifies startup improvement",
                        hint = "Run the benchmark before committing the generated profile to establish a baseline, then again after to verify improvement",
                    ),
                    ChecklistItem(
                        description = "The generated profile is re-generated and committed when major new features are added",
                        hint = "Profiles become stale as code changes — re-generate before each major release to keep coverage current",
                    ),
                )
            ),
            hints = listOf(
                "Use By.res(packageName + ':id/' + viewId) with UiAutomator to interact with views by resource ID in the test",
                "includeInStartupProfile ensures Play Store's cloud compilation includes your journey in startup optimization",
                "Profile generation is slow (several minutes on device) — run it on CI only for release builds, not every PR",
            ),
        ),
        // endregion
    )
)
