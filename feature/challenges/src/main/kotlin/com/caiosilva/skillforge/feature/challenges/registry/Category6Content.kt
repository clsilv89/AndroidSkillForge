package com.caiosilva.skillforge.feature.challenges.registry

import com.caiosilva.skillforge.core.model.Category
import com.caiosilva.skillforge.core.model.Challenge
import com.caiosilva.skillforge.core.model.ChecklistItem
import com.caiosilva.skillforge.core.model.Difficulty
import com.caiosilva.skillforge.core.model.QuizQuestion
import com.caiosilva.skillforge.core.model.CodeValidationRule
import com.caiosilva.skillforge.core.model.ValidationType

internal fun buildCategory6Full(): Category = Category(
    id = "cat6",
    title = "Build System & Release",
    description = "Build variants, code optimization with R8, APK/AAB analysis, and release engineering.",
    iconName = "build_release",
    challenges = listOf(
        Challenge(
            id = "cat6_variants_junior",
            categoryId = "cat6",
            title = "Build Types Configuration",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                Build types in Gradle define how the app is compiled and packaged. Every Android project starts with two built-in types: debug and release. The debug type has debuggable = true and uses a default debug signing key. The release type has debuggable = false and requires an explicit signingConfig to be publishable.

                ```groovy
                android {
                    buildTypes {
                        debug {
                            applicationIdSuffix ".debug"
                            versionNameSuffix "-debug"
                            buildConfigField("String", "API_BASE_URL", "\"https://dev.api.example.com\"")
                        }
                        release {
                            minifyEnabled true
                            shrinkResources true
                            proguardFiles getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro"
                            signingConfig signingConfigs.release
                            buildConfigField("String", "API_BASE_URL", "\"https://api.example.com\"")
                        }
                    }
                }
                ```

                buildConfigField injects a constant into the generated BuildConfig class, accessible at runtime as BuildConfig.API_BASE_URL. This is the correct way to embed build-time constants that differ per build type without hardcoding them in source.

                manifestPlaceholders substitute values into the AndroidManifest.xml at build time using the ${'$'}{placeholder} syntax, commonly used for switching deep link host names or analytics keys per build type:

                ```groovy
                debug {
                    manifestPlaceholders["deepLinkHost"] = "dev.example.com"
                }
                release {
                    manifestPlaceholders["deepLinkHost"] = "example.com"
                }
                ```

                In the manifest: android:host="${'$'}{deepLinkHost}". Placeholders are resolved by the build system before the manifest is merged into the APK.
            """.trimIndent(),
            requirements = listOf(
                "Configure a debug build type with applicationIdSuffix and a custom buildConfigField",
                "Configure a release build type with minifyEnabled true, shrinkResources true, and a proguardFiles reference",
                "Add at least one manifestPlaceholders entry that differs between debug and release",
                "Reference BuildConfig.FIELD_NAME in Kotlin code to consume the injected field",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.Checklist(
                        listOf(
                            ChecklistItem(
                                description = "debug build type has applicationIdSuffix set to a non-empty string",
                                hint = "applicationIdSuffix \".debug\" appends to the base applicationId, allowing both builds to coexist on a device",
                            ),
                            ChecklistItem(
                                description = "release build type has minifyEnabled = true and references proguard-rules.pro",
                                hint = "getDefaultProguardFile(\"proguard-android-optimize.txt\") provides R8-optimized default rules",
                            ),
                            ChecklistItem(
                                description = "At least one buildConfigField is defined with different values in debug and release",
                                hint = "buildConfigField(\"String\", \"API_URL\", \"\\\"https://...\\\"\"): note the escaped inner quotes",
                            ),
                            ChecklistItem(
                                description = "manifestPlaceholders used to inject at least one value that differs per build type",
                                hint = "Use \${placeholder} syntax in the manifest to reference the injected value",
                            ),
                        )
                    ),
                    ValidationType.Quiz(
                        listOf(
                            QuizQuestion(
                                question = "What is the purpose of shrinkResources in a release build type?",
                                options = listOf(
                                    "It compresses PNG and WebP images using lossless compression",
                                    "It removes unused resource files from the APK after R8 has removed unused code",
                                    "It limits the app's RAM usage at runtime",
                                    "It strips debug-only resources from the debug build",
                                ),
                                correctIndex = 1,
                                explanation = "shrinkResources removes resource files (layouts, drawables, strings, etc.) that are unreachable after code shrinking. It requires minifyEnabled = true to work because it relies on the reachability analysis done by R8.",
                            ),
                            QuizQuestion(
                                question = "What type does buildConfigField generate in the BuildConfig class when you specify \"String\" as the first argument?",
                                options = listOf(
                                    "A Kotlin String? (nullable)",
                                    "A Java String field (public static final String)",
                                    "A Kotlin val of type String",
                                    "A resource reference of type @string",
                                ),
                                correctIndex = 1,
                                explanation = "buildConfigField generates Java-style public static final fields in the BuildConfig class. When the type is \"String\", the value must include escaped double quotes in the Groovy/Kotlin DSL so the generated Java code contains a valid string literal.",
                            ),
                            QuizQuestion(
                                question = "How does applicationIdSuffix \".debug\" affect the app installed on a device?",
                                options = listOf(
                                    "The app is signed with the debug keystore instead of the release keystore",
                                    "The app's package name becomes com.example.app.debug, allowing it to coexist with the release version",
                                    "It adds a DEBUG label to the launcher icon automatically",
                                    "It disables ProGuard for the debug build",
                                ),
                                correctIndex = 1,
                                explanation = "applicationIdSuffix appends to the base applicationId, changing the package identifier used by the OS. This allows the debug and release variants to be installed simultaneously on the same device as they are treated as distinct apps.",
                            ),
                        )
                    ),
                )
            ),
            hints = listOf(
                "In Kotlin DSL (build.gradle.kts), use buildConfigField(\"String\", \"KEY\", \"\\\"value\\\"\") — the escaped quotes form a Java string literal",
                "applicationIdSuffix starts with a dot by convention: \".debug\" not \"debug\"",
                "Run ./gradlew assembleDebug and ./gradlew assembleRelease to verify both build types compile",
            ),
        ),
        Challenge(
            id = "cat6_variants_intermediate",
            categoryId = "cat6",
            title = "Product Flavors",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                Product flavors create different versions of your app from the same source code. Each flavor can have its own applicationId, resources, source files, and dependencies. When combined with build types, each flavor-plus-type pair forms a build variant (e.g., freeDebug, paidRelease).

                Flavors must be grouped into at least one flavorDimension:

                ```groovy
                android {
                    flavorDimensions += "tier"

                    productFlavors {
                        free {
                            dimension "tier"
                            applicationIdSuffix ".free"
                            versionNameSuffix "-free"
                            buildConfigField("Boolean", "IS_PAID", "false")
                        }
                        paid {
                            dimension "tier"
                            buildConfigField("Boolean", "IS_PAID", "true")
                        }
                    }
                }
                ```

                Source sets allow each flavor to override or supplement the main source set. Files in src/free/ take precedence over src/main/ for the free flavor:

                ```
                src/
                  main/         <- shared code and resources
                  free/         <- free-only code and resources
                    res/
                      values/
                        strings.xml   <- overrides main strings for free flavor
                    kotlin/
                      com/example/
                        FeatureFlag.kt  <- free-specific implementation
                  paid/
                    kotlin/
                      com/example/
                        FeatureFlag.kt  <- paid-specific implementation
                ```

                With multiple flavorDimensions, each flavor in one dimension is combined with each flavor in the other, creating a matrix. For example, dimensions tier and environment with flavors free/paid and dev/prod produce variants: freeDevDebug, freeProdRelease, paidDevDebug, paidProdRelease, etc.

                versionNameSuffix appends to the versionName from defaultConfig, helping distinguish versions in crash reports and the Play Console.
            """.trimIndent(),
            requirements = listOf(
                "Define at least two product flavors within a flavorDimension",
                "Use applicationIdSuffix and versionNameSuffix on at least one flavor",
                "Add a buildConfigField that differs between flavors",
                "Create flavor-specific source sets with at least one overriding resource (e.g., a string or color)",
                "Demonstrate a second flavorDimension with at least two flavors, producing a variant matrix",
            ),
            validationType = ValidationType.Checklist(
                listOf(
                    ChecklistItem(
                        description = "flavorDimensions declared and every productFlavor assigned to a dimension",
                        hint = "Omitting the dimension assignment causes a build error: 'flavor must belong to a named flavor dimension'",
                    ),
                    ChecklistItem(
                        description = "At least two flavors defined with different applicationIdSuffix or buildConfigField values",
                        hint = "Flavors without applicationIdSuffix inherit the base applicationId from defaultConfig",
                    ),
                    ChecklistItem(
                        description = "src/<flavorName>/res/ directory exists with at least one overriding resource file",
                        hint = "Resource files in flavor source sets are merged with main; conflicting values in the flavor take precedence",
                    ),
                    ChecklistItem(
                        description = "Second flavorDimension defined with at least two flavors, forming a variant matrix",
                        hint = "Use flavorDimensions += \"env\" and productFlavors { dev { dimension \"env\" } prod { dimension \"env\" } }",
                    ),
                    ChecklistItem(
                        description = "Build variants panel in Android Studio shows the expected flavor-type combinations",
                        hint = "Open Build > Select Build Variant or the Build Variants tool window to verify all expected combinations appear",
                    ),
                )
            ),
            hints = listOf(
                "In Kotlin DSL, use flavorDimensions += \"tier\" to append to the list rather than assigning it",
                "Flavor-specific Kotlin source files go in src/<flavorName>/kotlin/ following the same package structure as main",
                "Each variant's full applicationId is: defaultConfig.applicationId + flavor.applicationIdSuffix + buildType.applicationIdSuffix",
            ),
        ),
        Challenge(
            id = "cat6_variants_advanced",
            categoryId = "cat6",
            title = "Variant-Aware Dependencies",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                Gradle's variant-aware dependency system allows you to declare dependencies that apply only to specific build types, flavors, or their combinations. This keeps production APKs lean by excluding test utilities and debug tools.

                The configuration name is formed by combining the variant name with the dependency type. For build types:

                ```groovy
                dependencies {
                    debugImplementation("com.facebook.flipper:flipper:0.190.0")
                    debugImplementation("com.facebook.soloader:soloader:0.10.5")
                    releaseImplementation("com.example:prod-monitoring:1.0.0")
                }
                ```

                For product flavors, prefix the flavor name:

                ```groovy
                dependencies {
                    freeImplementation("com.example:ad-sdk:2.0.0")
                    paidImplementation("com.example:analytics-premium:3.0.0")
                }
                ```

                For specific variant combinations (flavor + build type):

                ```groovy
                dependencies {
                    freeDebugImplementation("com.example:free-debug-only:1.0.0")
                }
                ```

                Source sets follow the same naming: src/debug/, src/release/, src/free/, src/freeDebug/. Files in more specific source sets override less specific ones in this priority order: build variant > build type > flavor > main.

                The variant-aware dependency resolution also applies to library modules in multi-module projects. When module A depends on module B, Gradle automatically selects the matching variant of B that corresponds to the consuming variant of A. This means a debug build of A will consume the debug variant of B, and a release build will consume the release variant.

                ```groovy
                // In a library module, you can expose variant-specific APIs
                android {
                    publishNonDefault true // deprecated but illustrative
                }
                ```

                Modern multi-module setups handle this automatically without publishNonDefault.
            """.trimIndent(),
            requirements = listOf(
                "Declare a debugImplementation dependency that is excluded from the release APK",
                "Declare a flavor-specific dependency using freeImplementation or paidImplementation",
                "Create a flavor-specific source set directory with a Kotlin file that is only compiled for that flavor",
                "Verify the release APK does not contain the debug-only dependency class",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.UnitTest(
                        testClassName = "Cat6VariantsAdvancedTest",
                        codeStub = """
                            // In app/build.gradle.kts
                            android {
                                flavorDimensions += "tier"
                                productFlavors {
                                    create("free") {
                                        dimension = "tier"
                                        applicationIdSuffix = ".free"
                                    }
                                    create("paid") {
                                        dimension = "tier"
                                    }
                                }
                                buildTypes {
                                    getByName("debug") {
                                        // TODO: no extra configuration needed for debug
                                    }
                                    getByName("release") {
                                        isMinifyEnabled = true
                                    }
                                }
                            }

                            dependencies {
                                // TODO: Add a debugImplementation dependency (e.g., Flipper or LeakCanary)
                                // TODO: Add a freeImplementation dependency (e.g., an ad SDK)
                                // TODO: Add a paidImplementation dependency (e.g., a premium analytics lib)
                            }
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "debugImplementation dependency declared",
                                pattern = "debugImplementation\\s*\\(",
                                hint = "Use debugImplementation(\"...\") to add a library only to debug builds.",
                            ),
                            CodeValidationRule(
                                name = "flavor-specific implementation declared",
                                pattern = "freeImplementation\\s*\\(|paidImplementation\\s*\\(",
                                hint = "Use freeImplementation or paidImplementation to scope dependencies to a specific flavor.",
                            ),
                            CodeValidationRule(
                                name = "flavor source set directory",
                                pattern = "src/(free|paid)/",
                                hint = "Create a flavor-specific source set directory (e.g., src/free/kotlin/) with at least one Kotlin file.",
                            ),
                            CodeValidationRule(
                                name = "flavorDimensions declared",
                                pattern = "flavorDimensions",
                                hint = "Declare at least one flavorDimension and assign every productFlavor to it.",
                            ),
                        ),
                    ),
                    ValidationType.Quiz(
                        listOf(
                            QuizQuestion(
                                question = "Which dependency configuration adds a library only to the free flavor's compiled output?",
                                options = listOf(
                                    "implementation(\"lib\") { flavor = \"free\" }",
                                    "freeImplementation(\"lib\")",
                                    "productFlavors { free { implementation(\"lib\") } }",
                                    "configurations.freeOnly.add(\"lib\")",
                                ),
                                correctIndex = 1,
                                explanation = "freeImplementation is the variant-aware configuration generated by Gradle for the free product flavor. It adds the dependency only when building a variant that includes the free flavor.",
                            ),
                            QuizQuestion(
                                question = "When module A (release) depends on module B in a multi-module project, which variant of B does Gradle select?",
                                options = listOf(
                                    "Always the debug variant, because it contains more code",
                                    "The release variant of B, because Gradle matches the consuming variant",
                                    "The variant is selected randomly unless you specify matchingFallbacks",
                                    "Gradle flattens all variants of B into one merged artifact",
                                ),
                                correctIndex = 1,
                                explanation = "Gradle's variant-aware dependency resolution automatically selects the matching variant of a local module dependency. A release consumer gets the release variant of the dependency, a debug consumer gets debug, etc.",
                            ),
                            QuizQuestion(
                                question = "What is the correct priority order when the same resource file exists in multiple source sets?",
                                options = listOf(
                                    "main > flavor > build type > build variant",
                                    "build variant > build type > flavor > main",
                                    "alphabetical order of source set name",
                                    "last registered source set in build.gradle wins",
                                ),
                                correctIndex = 1,
                                explanation = "More specific source sets override less specific ones. Build variant (freeDebug) is most specific, then build type (debug), then flavor (free), then main. This allows precise overrides without touching shared code.",
                            ),
                        )
                    ),
                )
            ),
            hints = listOf(
                "Run ./gradlew dependencies --configuration freeDebugRuntimeClasspath to inspect the resolved dependency tree for a specific variant",
                "debugImplementation dependencies are not included in the release APK — verify using APK Analyzer",
                "If a library module only has a release variant and your app builds a customType variant, declare matchingFallbacks = [\"release\"] in the customType build type",
            ),
        ),
        Challenge(
            id = "cat6_r8_junior",
            categoryId = "cat6",
            title = "R8 Fundamentals",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                R8 is the Android build tool that replaces ProGuard for code shrinking, obfuscation, and optimization. It runs automatically on release builds when minifyEnabled = true.

                R8 performs four transformations in a single pass, unlike ProGuard which processed them sequentially:

                1. Shrinking (tree shaking): removes classes, methods, and fields that are not reachable from any entry point (Activities, Services, Broadcast Receivers, Content Providers, and keep rules).
                2. Obfuscation: renames classes, methods, and fields to short meaningless names (a, b, c...), reducing DEX file size and making reverse engineering harder.
                3. Optimization: inlines short methods, removes dead code branches, simplifies constant expressions.
                4. Dexing: converts optimized bytecode to DEX format.

                ```groovy
                buildTypes {
                    release {
                        minifyEnabled true
                        shrinkResources true
                        proguardFiles getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro"
                    }
                }
                ```

                proguard-android-optimize.txt is R8-tuned and enables aggressive optimizations. proguard-android.txt (the older default) is more conservative.

                The key difference from ProGuard: R8 is fully integrated with D8 (the dexer) and performs whole-program analysis. This enables optimizations that were not possible when the tools were separate. R8 is also faster than running ProGuard + D8 sequentially.

                R8 produces a mapping.txt file in the build/outputs/mapping/ directory. This file is required to retrace obfuscated stack traces and must be retained alongside each release build.
            """.trimIndent(),
            requirements = listOf(
                "Enable R8 for the release build type with minifyEnabled = true",
                "Reference both the default R8 ProGuard file and a custom proguard-rules.pro",
                "Explain the four operations R8 performs and the order they are applied",
                "Locate the mapping.txt output file path for a release build",
            ),
            validationType = ValidationType.Quiz(
                listOf(
                    QuizQuestion(
                        question = "What does R8's shrinking step remove from the final APK?",
                        options = listOf(
                            "Duplicate string resources across modules",
                            "Classes, methods, and fields that are not reachable from any entry point",
                            "Debug log statements matching android.util.Log calls",
                            "Unused XML layout attributes",
                        ),
                        correctIndex = 1,
                        explanation = "Shrinking (tree shaking) removes unreachable code. R8 starts from entry points (manifest-registered components and -keep rules) and marks everything reachable. Everything unmarked is removed.",
                    ),
                    QuizQuestion(
                        question = "Which file must you retain alongside each release APK to retrace crash stack traces after obfuscation?",
                        options = listOf(
                            "proguard-rules.pro",
                            "mapping.txt",
                            "R8-output.dex",
                            "proguard-android-optimize.txt",
                        ),
                        correctIndex = 1,
                        explanation = "mapping.txt maps obfuscated names back to the original. Without it, stack traces from crash reporters show meaningless obfuscated class and method names. Upload it to the Play Console or your crash reporting service alongside each release.",
                    ),
                    QuizQuestion(
                        question = "How does R8 differ architecturally from its predecessor ProGuard?",
                        options = listOf(
                            "R8 only supports Kotlin; ProGuard supported Java and Kotlin equally",
                            "R8 performs shrinking, obfuscation, optimization, and dexing in a single integrated pass; ProGuard ran them as separate sequential steps",
                            "R8 requires a separate Gradle plugin; ProGuard was built into the Android Gradle plugin",
                            "R8 does not support shrinkResources; ProGuard handled resource shrinking",
                        ),
                        correctIndex = 1,
                        explanation = "R8 is integrated with D8 and performs whole-program analysis in one pass, enabling cross-step optimizations. ProGuard ran as a separate pre-dex step, limiting what it could optimize.",
                    ),
                    QuizQuestion(
                        question = "What is the purpose of proguard-android-optimize.txt compared to proguard-android.txt?",
                        options = listOf(
                            "proguard-android-optimize.txt enables more aggressive code optimizations that are safe for most apps",
                            "proguard-android-optimize.txt disables obfuscation to make debugging easier",
                            "proguard-android-optimize.txt is for library modules; proguard-android.txt is for app modules",
                            "proguard-android-optimize.txt adds keep rules for all Jetpack Compose components",
                        ),
                        correctIndex = 0,
                        explanation = "proguard-android-optimize.txt includes optimization flags that proguard-android.txt omits for safety. For most apps it is the better default, producing smaller output. Use proguard-android.txt only if you encounter optimization-related bugs.",
                    ),
                )
            ),
            hints = listOf(
                "minifyEnabled true is required for both code shrinking and resource shrinking (shrinkResources)",
                "Build the release APK and check build/outputs/mapping/release/mapping.txt to confirm R8 ran",
                "Use the --info flag with Gradle (./gradlew assembleRelease --info) to see R8 output in the build log",
            ),
        ),
        Challenge(
            id = "cat6_r8_intermediate",
            categoryId = "cat6",
            title = "ProGuard Rules",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                ProGuard and R8 share the same rules syntax. Rules tell R8 which classes and members to keep, which warnings to suppress, and which optimizations to skip. They are written in proguard-rules.pro for your app module, or in consumer-rules.pro for library modules.

                The most common rules:

                ```
                # Keep an entire class and its members
                -keep class com.example.api.response.UserResponse { *; }

                # Keep only public members of a class (obfuscate private internals)
                -keepclassmembers class com.example.api.response.** {
                    public <fields>;
                    public <methods>;
                }

                # Keep all classes annotated with @Keep
                -keep @androidx.annotation.Keep class * { *; }
                -keepclassmembers class * {
                    @androidx.annotation.Keep *;
                }

                # Suppress warnings for a library that has optional dependencies
                -dontwarn okio.**
                -dontwarn javax.annotation.**
                ```

                Common rules for popular libraries: Retrofit requires keeping model classes used as request/response bodies (typically annotated for Gson/Moshi/kotlinx.serialization). Room entity classes must not be obfuscated. Hilt's generated code is handled by Hilt's own consumer rules.

                ```
                # Retrofit + Gson
                -keepattributes Signature
                -keepattributes *Annotation*
                -keep class com.example.network.model.** { *; }

                # Room
                -keep class * extends androidx.room.RoomDatabase
                -keep @androidx.room.Entity class * { *; }
                ```

                Consumer ProGuard rules in a library module (consumer-rules.pro or configured via consumerProguardFiles) are automatically applied to any app that depends on the library, preventing library users from needing to copy rules manually.

                ```groovy
                android {
                    defaultConfig {
                        consumerProguardFiles("consumer-rules.pro")
                    }
                }
                ```
            """.trimIndent(),
            requirements = listOf(
                "Write a -keep rule that preserves a data class used as a Retrofit response body",
                "Write a -keepclassmembers rule that keeps all annotated fields in a given package",
                "Add -dontwarn rules for at least two known safe warnings from third-party libraries",
                "Configure consumerProguardFiles in a library module's build.gradle",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.Checklist(
                        listOf(
                            ChecklistItem(
                                description = "-keep rule written for at least one data/model class used in network responses",
                                hint = "Use -keep class com.example.model.** { *; } to keep all classes in a package, or target individual classes for tighter control",
                            ),
                            ChecklistItem(
                                description = "-keepattributes Signature present to support generics used by Gson/Retrofit",
                                hint = "Without -keepattributes Signature, R8 strips generic type information, breaking Gson/Retrofit deserialization of parameterized types like List<User>",
                            ),
                            ChecklistItem(
                                description = "-dontwarn added for at least two third-party packages",
                                hint = "-dontwarn okhttp3.** and -dontwarn retrofit2.** are common safe suppressions when those libraries have optional dependencies",
                            ),
                            ChecklistItem(
                                description = "consumerProguardFiles configured in a library module so consumers inherit the rules automatically",
                                hint = "Place consumer-rules.pro in the library module root and reference it with consumerProguardFiles(\"consumer-rules.pro\") in defaultConfig",
                            ),
                        )
                    ),
                    ValidationType.Quiz(
                        listOf(
                            QuizQuestion(
                                question = "What is the difference between -keep and -keepclassmembers?",
                                options = listOf(
                                    "-keep preserves the class name and all its members; -keepclassmembers preserves specified members but allows the class name to be obfuscated",
                                    "-keep applies to classes only; -keepclassmembers applies to interfaces only",
                                    "-keep works at compile time; -keepclassmembers works at runtime via reflection",
                                    "There is no functional difference; they are aliases",
                                ),
                                correctIndex = 0,
                                explanation = "-keep prevents both the class and its specified members from being removed or renamed. -keepclassmembers only preserves the listed members; the class itself can still be renamed by obfuscation.",
                            ),
                            QuizQuestion(
                                question = "Why does a Retrofit model class need a -keep rule when R8 is enabled?",
                                options = listOf(
                                    "Retrofit uses annotation processing that generates code referencing the class by name",
                                    "Gson/Moshi use reflection to map JSON field names to class field names; obfuscating those names breaks deserialization",
                                    "Retrofit's OkHttp interceptors use Class.forName() to load model classes at startup",
                                    "R8 removes all data classes from release builds by default",
                                ),
                                correctIndex = 1,
                                explanation = "JSON converters like Gson use reflection to find fields by their original names. After obfuscation, a field named userId becomes a or b, so the JSON key \"userId\" no longer maps to it. -keep rules (or @SerializedName annotations) prevent this mismatch.",
                            ),
                            QuizQuestion(
                                question = "Where should ProGuard rules for a library be placed so that apps depending on it receive them automatically?",
                                options = listOf(
                                    "In the app module's proguard-rules.pro",
                                    "In consumer-rules.pro referenced by the library's consumerProguardFiles",
                                    "In the root project's proguard-rules.pro",
                                    "In the library's src/main/resources/META-INF/proguard/ directory",
                                ),
                                correctIndex = 1,
                                explanation = "consumerProguardFiles in the library module's defaultConfig packages the rules into the AAR. When an app depends on the AAR, Gradle automatically merges these consumer rules into the app's R8 invocation.",
                            ),
                        )
                    ),
                )
            ),
            hints = listOf(
                "-keepattributes *Annotation* preserves runtime annotations required by many reflection-based libraries",
                "Run ./gradlew assembleRelease -Pandroid.enableR8.fullMode=true and check the build output for unresolved reference warnings",
                "Add -printusage build/outputs/usage.txt to see exactly which classes and members R8 removed",
            ),
        ),
        Challenge(
            id = "cat6_r8_advanced",
            categoryId = "cat6",
            title = "Debugging R8 Issues",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                R8 issues typically manifest as ClassNotFoundException, NoSuchMethodException, or incorrect runtime behavior in release builds that do not reproduce in debug builds. The debugging approach follows a systematic pattern.

                Step 1 — Identify the failing class. The stack trace (if not obfuscated) directly names the culprit. If obfuscated, retrace using the mapping.txt file:

                ```bash
                # Using the retrace tool bundled with Android build tools
                java -jar retrace.jar mapping.txt obfuscated_stacktrace.txt

                # Or via the ProGuard standalone retrace
                retrace.sh mapping.txt obfuscated_stacktrace.txt
                ```

                Step 2 — Diagnose the cause. Common root causes:
                - Reflection: Class.forName(), getDeclaredMethod(), and similar calls reference classes by String name. R8 cannot trace these statically and may remove or rename the target.
                - Serialization: Kotlin data classes used with kotlinx.serialization, Gson, or Moshi need either -keep rules or @Keep annotations.
                - Enum.values() and Enum.valueOf(): R8 may optimize enum access; add -keepclassmembers class * extends java.lang.Enum { ... } if needed.
                - Dynamic feature modules: classes in a dynamic feature are not visible to the base module at R8 time; use keep rules in the feature module.

                Step 3 — Add a targeted -keep rule and rebuild:

                ```
                -keep class com.example.MyReflectedClass { *; }
                -keepclassmembers class com.example.serializable.** {
                    <init>(...);
                    <fields>;
                }
                ```

                Step 4 — Use -printusage to confirm the class was previously removed:

                ```
                -printusage build/outputs/r8_usage.txt
                ```

                Open r8_usage.txt and search for the problematic class name. If it appears in the usage output, R8 removed it, confirming the fix direction.

                Step 5 — Enable full-mode R8 locally to catch issues earlier:

                ```bash
                ./gradlew assembleRelease -Pandroid.enableR8.fullMode=true
                ```

                Full mode is the default in AGP 8.0+. It performs more aggressive shrinking and will surface issues that compat mode hides.
            """.trimIndent(),
            requirements = listOf(
                "Set up retrace tooling to decode an obfuscated stack trace using a mapping.txt file",
                "Add -printusage to the ProGuard rules and locate a removed class in the output",
                "Write a targeted -keep rule for a class accessed via reflection",
                "Demonstrate that a ClassNotFoundException in release is resolved by the correct keep rule",
                "Add -keepclassmembers for an enum class to prevent values() and valueOf() from being stripped",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat6R8AdvancedTest",
                codeStub = """
                    // In proguard-rules.pro

                    # TODO: Add a -keep rule for a class accessed via reflection
                    # -keep class com.example.MyReflectedClass { *; }

                    # TODO: Add -keepclassmembers for enums to preserve values() and valueOf()
                    # -keepclassmembers class * extends java.lang.Enum {
                    #     public static **[] values();
                    #     public static ** valueOf(java.lang.String);
                    # }

                    # TODO: Add -printusage to a file so removed classes can be inspected
                    # -printusage build/outputs/r8_usage.txt

                    # Kotlin: always needed
                    -keepattributes *Annotation*
                    -keepattributes Signature
                    -dontwarn kotlin.**
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "-keep rule for reflected class",
                        pattern = "-keep\\s+class\\s+\\S+\\s*\\{",
                        hint = "Add a -keep rule targeting the class that is loaded via Class.forName() or similar reflection.",
                    ),
                    CodeValidationRule(
                        name = "-keepclassmembers for enums",
                        pattern = "-keepclassmembers\\s+class\\s+\\*\\s+extends\\s+java\\.lang\\.Enum",
                        hint = "Use -keepclassmembers class * extends java.lang.Enum to preserve values() and valueOf().",
                    ),
                    CodeValidationRule(
                        name = "-printusage directive",
                        pattern = "-printusage",
                        hint = "Add -printusage build/outputs/r8_usage.txt to see exactly what R8 removes.",
                    ),
                    CodeValidationRule(
                        name = "-keepattributes Signature",
                        pattern = "-keepattributes\\s+Signature",
                        hint = "Include -keepattributes Signature to preserve generic type information for Gson/Retrofit.",
                    ),
                    CodeValidationRule(
                        name = "-keepattributes Annotation",
                        pattern = "-keepattributes\\s+\\*Annotation\\*",
                        hint = "Include -keepattributes *Annotation* to preserve runtime annotations required by reflection-based libs.",
                    ),
                ),
            ),
            hints = listOf(
                "The mapping.txt from a release build is at build/outputs/mapping/release/mapping.txt",
                "Use @Keep on individual classes or members as an alternative to rules in proguard-rules.pro — it is less error-prone for app code",
                "If retrace produces 'no mapping found', the class was likely removed entirely rather than renamed — check -printusage output",
            ),
        ),
        Challenge(
            id = "cat6_apk_junior",
            categoryId = "cat6",
            title = "APK vs AAB",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                An APK (Android Package) is a self-contained archive installable directly on a device. It contains all code, resources, and assets for all device configurations (densities, languages, ABIs) packaged together. This means a user's device downloads code and resources it will never use.

                An AAB (Android App Bundle) is a publishing format, not an installable format. It contains all of the app's compiled code and resources but defers APK generation to Google Play. Play uses the AAB to generate split APKs — small, device-optimized APKs — through a process called Dynamic Delivery.

                ```
                AAB structure:
                  base/                 <- base module
                    dex/              <- compiled code
                    res/              <- resources
                    assets/
                    manifest/
                  feature1/             <- dynamic feature module
                  feature2/
                ```

                When a user installs from the Play Store, Play delivers only the splits relevant to their device:
                - base APK: code and resources required for all devices
                - config APK (density): resources for the device's screen density only
                - config APK (language): string resources for the device's language only
                - config APK (ABI): native libraries for the device's CPU architecture only

                App size savings from AAB vs universal APK typically range from 15 to 65 percent depending on the number of languages, densities, and ABI libraries the app includes.

                As of August 2021, Google Play requires new apps to be published as AABs rather than APKs. Existing apps can still use APKs but are encouraged to migrate.

                Dynamic feature modules extend AAB beyond size savings: optional features can be downloaded on demand after install using the Play Feature Delivery API.
            """.trimIndent(),
            requirements = listOf(
                "Explain the structural difference between an APK and an AAB",
                "Describe what split APKs are and how Play generates them from an AAB",
                "Identify the three types of configuration splits that Dynamic Delivery generates",
                "State the Play Store publishing requirement for new apps as of 2021",
            ),
            validationType = ValidationType.Quiz(
                listOf(
                    QuizQuestion(
                        question = "What is the primary advantage of publishing an AAB instead of a universal APK?",
                        options = listOf(
                            "AABs can be installed directly without Google Play",
                            "Google Play generates device-optimized split APKs, reducing the download size for each user",
                            "AABs support Kotlin multiplatform code that APKs do not",
                            "AABs bypass R8 minification, resulting in faster builds",
                        ),
                        correctIndex = 1,
                        explanation = "Play uses the AAB to generate split APKs tailored to each device's density, language, and ABI. This eliminates resources the device will never use, shrinking the user-facing download size significantly compared to a universal APK.",
                    ),
                    QuizQuestion(
                        question = "Which of the following correctly describes the three types of configuration split APKs generated from an AAB?",
                        options = listOf(
                            "Debug splits, release splits, and staging splits",
                            "Screen density splits, language splits, and ABI (CPU architecture) splits",
                            "Feature splits, permission splits, and manifest splits",
                            "Minimum SDK splits, target SDK splits, and compile SDK splits",
                        ),
                        correctIndex = 1,
                        explanation = "Dynamic Delivery generates three types of configuration splits from the AAB: one for screen density (mdpi/hdpi/xhdpi/etc.), one for language, and one for CPU architecture (arm64-v8a/x86/etc.). Each device receives only the splits relevant to it.",
                    ),
                    QuizQuestion(
                        question = "What does the Play Feature Delivery API enable that standard AAB publishing does not?",
                        options = listOf(
                            "Publishing APKs larger than 100MB",
                            "Downloading optional app modules on-demand after the initial install",
                            "Bypassing Play Store review for hotfixes",
                            "Running code before the Application class is initialized",
                        ),
                        correctIndex = 1,
                        explanation = "Play Feature Delivery (dynamic feature modules) allows you to ship optional features as separate modules that users download only when needed. This reduces initial install size for apps with large optional features.",
                    ),
                    QuizQuestion(
                        question = "Can an AAB be installed directly on a device using adb install?",
                        options = listOf(
                            "Yes, using adb install --bundle app.aab",
                            "Yes, but only on devices running Android 10 or higher",
                            "No, an AAB is a publishing format; use bundletool to extract APKs for local testing",
                            "No, AABs require the Play Store app to be installed on the device",
                        ),
                        correctIndex = 2,
                        explanation = "AABs cannot be installed directly. They are submitted to the Play Store, which generates split APKs. For local testing, use bundletool to build an APKS set from the AAB and deploy it via bundletool install-apks.",
                    ),
                )
            ),
            hints = listOf(
                "Use bundletool (bundletool build-apks --bundle=app.aab --output=app.apks) to simulate Play's split generation locally",
                "adb install-multiple can install a set of split APKs onto a connected device for local testing",
                "The Play Console shows the estimated download size per device configuration after you upload an AAB",
            ),
        ),
        Challenge(
            id = "cat6_apk_intermediate",
            categoryId = "cat6",
            title = "APK Analyzer",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                APK Analyzer is a tool built into Android Studio (Build > Analyze APK) that lets you inspect the contents and size of any APK or AAB file without installing it on a device.

                The main panels and their uses:

                DEX files: Shows all .dex files in the APK and the class/method count. The method reference count must stay below 65,536 per DEX file (the DEX limit). Enabling multidex allows multiple DEX files. The class tree lets you drill into packages and see which libraries consume the most method references.

                Resources (res/): Lists all resource files, their raw and download size. Sort by download size to identify large drawables, raw assets, or layout files. A single 2MB PNG can often be replaced by a vector drawable or compressed WebP at 90% size reduction.

                Assets (assets/): Raw files bundled into the APK. Often contains fonts, ML model files, or bundled databases. These are not processed by aapt2 and cannot be compressed beyond their own format's compression.

                AndroidManifest.xml: Displays the merged manifest in a human-readable form, useful for verifying that no unwanted permissions or components were added by transitive library dependencies.

                Comparing two APKs: APK Analyzer supports side-by-side comparison. Drag a second APK onto the comparison area to see the size delta per file. This is invaluable for measuring the size impact of adding or removing a dependency.

                ```bash
                # Command-line equivalent using apkanalyzer (bundled with SDK build-tools)
                apkanalyzer dex packages app-release.apk
                apkanalyzer manifest print app-release.apk
                apkanalyzer files list app-release.apk
                apkanalyzer apk file-size app-release.apk
                ```

                The download size shown by APK Analyzer is an estimate of the compressed size after Play's delivery compression, not the raw file size on disk.
            """.trimIndent(),
            requirements = listOf(
                "Open an APK in APK Analyzer and identify the three largest files by download size",
                "Inspect the DEX method reference count and identify the top two packages by method count",
                "Examine the merged AndroidManifest.xml and verify no unexpected permissions were added by a library",
                "Compare two APK builds (before and after adding a dependency) and quantify the size increase",
                "Use the apkanalyzer command-line tool to print the list of classes in the largest DEX file",
            ),
            validationType = ValidationType.Checklist(
                listOf(
                    ChecklistItem(
                        description = "Three largest files by download size identified and listed with their sizes",
                        hint = "Sort by the 'Download Size' column in the APK Analyzer file browser; common culprits are large PNGs in drawable-xxhdpi or fonts in assets/",
                    ),
                    ChecklistItem(
                        description = "DEX method reference count noted and top two contributing packages identified",
                        hint = "Expand classes.dex in APK Analyzer; the root shows total reference count. Expand packages to see which contribute the most (Kotlin stdlib and support libraries are frequent top contributors)",
                    ),
                    ChecklistItem(
                        description = "Merged manifest reviewed and any unexpected permissions or components documented",
                        hint = "Search for <uses-permission> in the manifest view; libraries like Facebook SDK or Firebase add permissions that may not be immediately obvious",
                    ),
                    ChecklistItem(
                        description = "APK comparison performed; size delta per changed file recorded",
                        hint = "In APK Analyzer, File > Compare with opens a second APK for comparison; green rows are additions, red rows are removals, yellow rows are changed files",
                    ),
                    ChecklistItem(
                        description = "apkanalyzer CLI used successfully to print DEX package tree from the command line",
                        hint = "Run: apkanalyzer dex packages --defined-only app-release.apk to show only classes defined in your code, not referenced externals",
                    ),
                )
            ),
            hints = listOf(
                "APK Analyzer is at Build > Analyze APK in Android Studio, or drag-and-drop an APK file onto the Android Studio window",
                "Large PNGs in res/drawable-xxhdpi/ are one of the most common avoidable size issues; convert them to WebP with lossy compression",
                "apkanalyzer is located at ANDROID_HOME/build-tools/<version>/apkanalyzer",
            ),
        ),
        Challenge(
            id = "cat6_apk_advanced",
            categoryId = "cat6",
            title = "Dynamic Feature Modules",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                Dynamic feature modules allow parts of an app to be downloaded and installed on demand after the initial install, reducing the size of the base APK. They are declared in the AAB structure and delivered by the Play Feature Delivery API.

                A dynamic feature module is a regular Gradle module with a special manifest declaration:

                ```xml
                <!-- feature_module/src/main/AndroidManifest.xml -->
                <manifest xmlns:android="http://schemas.android.com/apk/res/android"
                    xmlns:dist="http://schemas.android.com/apk/distribution">

                    <dist:module
                        dist:instant="false"
                        dist:title="@string/feature_title">
                        <dist:delivery>
                            <dist:on-demand />
                        </dist:delivery>
                        <dist:fusing dist:include="true" />
                    </dist:module>
                </manifest>
                ```

                dist:delivery modes:
                - on-demand: downloaded only when explicitly requested via SplitInstallManager
                - install-time: bundled with the initial install but as a separate split (not a true on-demand feature)
                - conditional: delivered at install time only if device conditions are met (country, min API, etc.)

                Requesting an on-demand module at runtime:

                ```kotlin
                val splitInstallManager = SplitInstallManagerFactory.create(context)
                val request = SplitInstallRequest.newBuilder()
                    .addModule("premium_feature")
                    .build()

                splitInstallManager.startInstall(request)
                    .addOnSuccessListener { sessionId -> /* module installed */ }
                    .addOnFailureListener { exception -> /* handle error */ }
                ```

                Monitor the install state for progress updates using SplitInstallStateUpdatedListener. The install goes through states: PENDING, DOWNLOADING, DOWNLOADED, INSTALLING, INSTALLED.

                After installation, restart the Activity or use SplitCompat.install(context) to make the module's classes available to the current process without restarting. For Activities inside a dynamic feature, declare them in the feature manifest with splitCompat="true" on the application element.

                Conditional delivery uses dist:conditions to target specific device properties:

                ```xml
                <dist:delivery>
                    <dist:install-time>
                        <dist:conditions>
                            <dist:min-sdk dist:value="29" />
                            <dist:user-countries dist:exclude="false">
                                <dist:country dist:code="CA" />
                            </dist:user-countries>
                        </dist:conditions>
                    </dist:install-time>
                </dist:delivery>
                ```
            """.trimIndent(),
            requirements = listOf(
                "Create a dynamic feature module with on-demand delivery configured in its manifest",
                "Request the feature module installation at runtime using SplitInstallManager",
                "Handle the INSTALLED state in a SplitInstallStateUpdatedListener",
                "Call SplitCompat.install(context) to make the module available without a process restart",
            ),
            validationType = ValidationType.Combined(
                listOf(
                    ValidationType.Checklist(
                        listOf(
                            ChecklistItem(
                                description = "Dynamic feature module has dist:delivery with dist:on-demand in its manifest",
                                hint = "The feature manifest must include the dist namespace: xmlns:dist=\"http://schemas.android.com/apk/distribution\"",
                            ),
                            ChecklistItem(
                                description = "SplitInstallRequest built with the correct module name matching the Gradle module name",
                                hint = "The module name in addModule() must match the Gradle module directory name exactly (case-sensitive)",
                            ),
                            ChecklistItem(
                                description = "SplitInstallStateUpdatedListener registered and INSTALLED state handled",
                                hint = "Use splitInstallManager.registerListener(listener) and unregister in onStop/onDestroy to avoid leaks",
                            ),
                            ChecklistItem(
                                description = "SplitCompat.install(context) called after INSTALLED state to enable class access without restart",
                                hint = "Alternatively, override attachBaseContext in Application with SplitCompat.installActivity(base) for all dynamic features",
                            ),
                        )
                    ),
                    ValidationType.Quiz(
                        listOf(
                            QuizQuestion(
                                question = "What does dist:fusing dist:include=\"true\" control in a dynamic feature module manifest?",
                                options = listOf(
                                    "Whether the module is included in multi-APK builds for devices that do not support split APKs",
                                    "Whether the module's resources are merged into the base APK's resource table",
                                    "Whether the module can be removed by the user after installation",
                                    "Whether the module is visible to other installed apps via ContentProvider",
                                ),
                                correctIndex = 0,
                                explanation = "dist:fusing controls whether the feature is included in multi-APK builds for older devices (pre-Lollipop or devices that do not support splits). Setting it to true ensures those devices get the feature bundled at install time.",
                            ),
                            QuizQuestion(
                                question = "Which SplitInstall state indicates the module is fully downloaded and installed and its code is safe to use?",
                                options = listOf(
                                    "DOWNLOADED",
                                    "INSTALLING",
                                    "INSTALLED",
                                    "REQUIRES_USER_CONFIRMATION",
                                ),
                                correctIndex = 2,
                                explanation = "INSTALLED is the terminal success state. DOWNLOADED means the bytes arrived but installation has not completed. Only after reaching INSTALLED (and optionally calling SplitCompat.install) is the module's code accessible.",
                            ),
                            QuizQuestion(
                                question = "What is the difference between on-demand delivery and install-time delivery for a dynamic feature module?",
                                options = listOf(
                                    "On-demand modules are downloaded only when explicitly requested at runtime; install-time modules are included with the initial install as a separate split",
                                    "On-demand modules are compressed; install-time modules are uncompressed",
                                    "On-demand modules can contain Activities; install-time modules can only contain libraries",
                                    "There is no functional difference; they are equivalent delivery modes with different names",
                                ),
                                correctIndex = 0,
                                explanation = "On-demand modules are not present after the initial install and must be downloaded via SplitInstallManager. Install-time modules are delivered at install time (like the base module) but as a separate APK split, so they do not reduce initial install size the same way on-demand does.",
                            ),
                        )
                    ),
                )
            ),
            hints = listOf(
                "Add the Play Feature Delivery library: implementation(\"com.google.android.play:feature-delivery:2.1.0\")",
                "Test locally using bundletool with --local-testing flag to simulate dynamic delivery without uploading to the Play Console",
                "Declare SplitCompatApplication or call SplitCompat.install() in Application.attachBaseContext() so dynamic feature Activities work after SplitCompat install",
            ),
        ),
    ),
)
