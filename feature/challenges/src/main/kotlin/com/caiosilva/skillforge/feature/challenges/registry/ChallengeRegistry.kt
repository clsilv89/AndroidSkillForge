package com.caiosilva.skillforge.feature.challenges.registry

import com.caiosilva.skillforge.core.model.Category
import com.caiosilva.skillforge.core.model.Challenge
import com.caiosilva.skillforge.core.model.ChecklistItem
import com.caiosilva.skillforge.core.model.CodeValidationRule
import com.caiosilva.skillforge.core.model.Difficulty
import com.caiosilva.skillforge.core.model.QuizQuestion
import com.caiosilva.skillforge.core.model.ValidationType
import com.caiosilva.skillforge.feature.home.ChallengeDataSource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChallengeRegistry @Inject constructor() : ChallengeDataSource {

    private val categories: List<Category> by lazy { buildCategories() }

    override fun getAllCategories(): List<Category> = categories

    override fun getChallengeById(challengeId: String): Challenge? =
        categories.flatMap { it.challenges }.find { it.id == challengeId }

    override fun getCategoryById(categoryId: String): Category? =
        categories.find { it.id == categoryId }

    private fun buildCategories(): List<Category> = listOf(
        buildCategory0(),
        buildCategory1Full(),
        buildCategory2Full(),
        buildCategory3Full(),
        buildCategory4Full(),
        buildCategory5Full(),
        buildCategory6Full(),
    )

    private fun buildCategory0(): Category = Category(
        id = "cat0",
        title = "Android Framework Fundamentals",
        description = "Core Android platform concepts: Intents, serialization, lifecycle, and process management.",
        iconName = "framework",
        challenges = listOf(
            Challenge(
                id = "cat0_intent_junior",
                categoryId = "cat0",
                title = "Explicit Intent with Extras",
                difficulty = Difficulty.JUNIOR,
                theoryContent = """
                    An Intent is the fundamental messaging object in Android used to request an action from another app component. There are two types of intents: explicit and implicit.

                    Explicit intents specify the exact component to start by providing the target class name. This is commonly used to start activities within your own app.

                    ```kotlin
                    val intent = Intent(this, DetailActivity::class.java).apply {
                        putExtra("user_id", 42)
                        putExtra("user_name", "John Doe")
                    }
                    startActivity(intent)
                    ```

                    In the target Activity, retrieve data using getIntent().extras or the typed getXxxExtra() methods:

                    ```kotlin
                    val userId = intent.getIntExtra("user_id", -1)
                    val userName = intent.getStringExtra("user_name")
                    ```

                    Extras are stored as key-value pairs in a Bundle internally. You can pass primitive types, Strings, Parcelable, and Serializable objects. Be mindful of the Bundle size limit (roughly 1MB for IPC transactions via Binder).
                """.trimIndent(),
                requirements = listOf(
                    "Create a data class UserInfo with name (String) and age (Int)",
                    "Create a function that builds an explicit Intent with UserInfo fields as extras",
                    "Create a function that extracts UserInfo from an Intent's extras",
                    "Handle the case where extras are missing (return default values)",
                ),
                validationType = ValidationType.UnitTest(
                    testClassName = "Cat0IntentJuniorTest",
                    codeStub = """
                        import android.content.Context
                        import android.content.Intent

                        // TODO: Create a data class UserInfo with two properties:
                        //   - name: String
                        //   - age: Int

                        // TODO: Create a function buildIntent(context: Context, userInfo: UserInfo): Intent
                        // The function must:
                        //   - Create an explicit Intent targeting DetailActivity
                        //   - Add userInfo.name as a String extra with key "user_name"
                        //   - Add userInfo.age as an Int extra with key "user_age"

                        // TODO: Create a function extractUserInfo(intent: Intent): UserInfo
                        // The function must:
                        //   - Read "user_name" from intent extras, defaulting to "" if missing
                        //   - Read "user_age" from intent extras, defaulting to 0 if missing
                        //   - Return a UserInfo with the extracted values
                    """.trimIndent(),
                    validationRules = listOf(
                        CodeValidationRule(
                            name = "UserInfo data class",
                            pattern = "data\\s+class\\s+UserInfo",
                            hint = "Define a data class named UserInfo with name and age properties",
                        ),
                        CodeValidationRule(
                            name = "buildIntent function",
                            pattern = "fun\\s+buildIntent\\s*\\(",
                            hint = "Create a function named buildIntent that accepts a Context and UserInfo",
                        ),
                        CodeValidationRule(
                            name = "Intent creation",
                            pattern = "Intent\\s*\\(",
                            hint = "Create an Intent instance inside buildIntent",
                        ),
                        CodeValidationRule(
                            name = "putExtra usage",
                            pattern = "putExtra\\s*\\(",
                            hint = "Use putExtra() to add the name and age fields to the Intent",
                        ),
                        CodeValidationRule(
                            name = "extractUserInfo function",
                            pattern = "fun\\s+extractUserInfo\\s*\\(",
                            hint = "Create a function named extractUserInfo that accepts an Intent",
                        ),
                        CodeValidationRule(
                            name = "getStringExtra or getIntExtra usage",
                            pattern = "getStringExtra|getIntExtra",
                            hint = "Use getStringExtra() and getIntExtra() to read values from the Intent",
                        ),
                    ),
                ),
                hints = listOf(
                    "Use Intent.putExtra() with typed keys",
                    "Check for null when reading String extras",
                    "Use getIntExtra() with a default value parameter",
                ),
            ),
            Challenge(
                id = "cat0_intent_intermediate",
                categoryId = "cat0",
                title = "Deep Linking with Implicit Intents",
                difficulty = Difficulty.INTERMEDIATE,
                theoryContent = """
                    Implicit intents don't specify a target component. Instead, they declare a general action to perform, and the Android system finds the appropriate component by matching the intent against IntentFilters declared in app manifests.

                    An IntentFilter specifies the types of intents a component can handle. It can filter by action, category, and data (URI scheme, host, path).

                    ```xml
                    <activity android:name=".ProductActivity">
                        <intent-filter>
                            <action android:name="android.intent.action.VIEW" />
                            <category android:name="android.intent.category.DEFAULT" />
                            <category android:name="android.intent.category.BROWSABLE" />
                            <data
                                android:scheme="https"
                                android:host="example.com"
                                android:pathPrefix="/product" />
                        </intent-filter>
                    </activity>
                    ```

                    When the system receives a URI like https://example.com/product/123, it resolves it against all registered IntentFilters. If your app matches, the Activity is launched and you extract the data:

                    ```kotlin
                    val productId = intent.data?.lastPathSegment
                    ```

                    Always call intent.resolveActivity(packageManager) before startActivity() with implicit intents to avoid ActivityNotFoundException.
                """.trimIndent(),
                requirements = listOf(
                    "Define an IntentFilter for a custom URI scheme (skillforge://challenge/{id})",
                    "Create a function that builds an implicit Intent for the custom URI",
                    "Extract the challenge ID from the Intent data URI",
                    "Handle malformed URIs gracefully",
                ),
                validationType = ValidationType.UnitTest(
                    testClassName = "Cat0IntentIntermediateTest",
                    codeStub = """
                        import android.content.Intent
                        import android.net.Uri

                        // The custom URI scheme for this app is: skillforge://challenge/{id}

                        // TODO: Create a function buildDeepLinkIntent(challengeId: String): Intent
                        // The function must:
                        //   - Create an implicit Intent with action Intent.ACTION_VIEW
                        //   - Set the data URI to "skillforge://challenge/${'$'}{challengeId}"
                        //   - Add CATEGORY_DEFAULT and CATEGORY_BROWSABLE categories

                        // TODO: Create a function extractChallengeId(intent: Intent): String?
                        // The function must:
                        //   - Read the URI from intent.data
                        //   - Return the last path segment of the URI (the challenge ID)
                        //   - Return null if the URI is missing or malformed

                        // TODO: Create a function isSupportedDeepLink(uri: Uri): Boolean
                        // The function must:
                        //   - Return true if the URI has scheme "skillforge" and host "challenge"
                        //   - Return false otherwise
                    """.trimIndent(),
                    validationRules = listOf(
                        CodeValidationRule(
                            name = "buildDeepLinkIntent function",
                            pattern = "fun\\s+buildDeepLinkIntent\\s*\\(",
                            hint = "Create a function named buildDeepLinkIntent that accepts a challengeId String",
                        ),
                        CodeValidationRule(
                            name = "Uri.parse usage",
                            pattern = "Uri\\.parse\\s*\\(",
                            hint = "Use Uri.parse() to construct the deep link URI from the challenge ID",
                        ),
                        CodeValidationRule(
                            name = "ACTION_VIEW intent",
                            pattern = "Intent\\.ACTION_VIEW|ACTION_VIEW",
                            hint = "Use Intent.ACTION_VIEW as the action for the implicit intent",
                        ),
                        CodeValidationRule(
                            name = "CATEGORY_BROWSABLE",
                            pattern = "CATEGORY_BROWSABLE",
                            hint = "Add CATEGORY_BROWSABLE so the intent can be triggered from a browser",
                        ),
                        CodeValidationRule(
                            name = "extractChallengeId function",
                            pattern = "fun\\s+extractChallengeId\\s*\\(",
                            hint = "Create a function named extractChallengeId that reads the ID from the Intent URI",
                        ),
                        CodeValidationRule(
                            name = "lastPathSegment usage",
                            pattern = "lastPathSegment",
                            hint = "Use uri.lastPathSegment to extract the challenge ID from the URI path",
                        ),
                    ),
                ),
                hints = listOf(
                    "Use Uri.parse() to construct the URI",
                    "intent.data returns the URI; use pathSegments to parse it",
                    "Add CATEGORY_DEFAULT and CATEGORY_BROWSABLE for deep links",
                ),
            ),
            Challenge(
                id = "cat0_intent_advanced",
                categoryId = "cat0",
                title = "PendingIntent for Notifications",
                difficulty = Difficulty.ADVANCED,
                theoryContent = """
                    A PendingIntent is a token that wraps an Intent, granting another application (or the system) the right to perform the wrapped operation as if it were your app. This is essential for notifications, alarm scheduling, and widget updates.

                    PendingIntents are created using static factory methods: getActivity(), getBroadcast(), getService(), or getForegroundService(). Since Android 12 (API 31), you must explicitly specify mutability with FLAG_IMMUTABLE or FLAG_MUTABLE.

                    ```kotlin
                    val intent = Intent(context, DetailActivity::class.java).apply {
                        putExtra("notification_id", 1001)
                    }
                    val pendingIntent = PendingIntent.getActivity(
                        context,
                        REQUEST_CODE,
                        intent,
                        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                    )
                    ```

                    Use FLAG_IMMUTABLE when the PendingIntent does not need to be modified by the receiving app. Use FLAG_MUTABLE only when the PendingIntent's extras need to be filled in by the system (e.g., direct reply notifications).

                    Notification channels (required since Android 8.0) group notifications and let users control their behavior:

                    ```kotlin
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        "Challenges",
                        NotificationManager.IMPORTANCE_DEFAULT
                    )
                    notificationManager.createNotificationChannel(channel)
                    ```
                """.trimIndent(),
                requirements = listOf(
                    "Create a notification channel for challenge reminders",
                    "Build a PendingIntent that opens a specific challenge screen",
                    "Use FLAG_IMMUTABLE appropriately",
                    "Display the notification using NotificationCompat.Builder",
                ),
                validationType = ValidationType.Combined(
                    listOf(
                        ValidationType.Checklist(
                            listOf(
                                ChecklistItem("Created a notification channel with appropriate importance", "Use NotificationManager.createNotificationChannel()"),
                                ChecklistItem("Built a PendingIntent with FLAG_IMMUTABLE", "PendingIntent.getActivity() with FLAG_IMMUTABLE"),
                                ChecklistItem("Notification displays correctly with title, text, and icon", "Use NotificationCompat.Builder with setContentTitle, setContentText, setSmallIcon"),
                                ChecklistItem("Tapping the notification opens the correct screen", "Set the PendingIntent as contentIntent on the notification"),
                            )
                        ),
                        ValidationType.Quiz(
                            listOf(
                                QuizQuestion(
                                    question = "When should you use FLAG_MUTABLE instead of FLAG_IMMUTABLE for a PendingIntent?",
                                    options = listOf(
                                        "When the PendingIntent will be used only once",
                                        "When the receiving app needs to modify the Intent extras (e.g., direct reply)",
                                        "When targeting Android 11 or lower",
                                        "When the PendingIntent wraps a BroadcastReceiver",
                                    ),
                                    correctIndex = 1,
                                    explanation = "FLAG_MUTABLE is needed when the system or another app must fill in extras, such as with inline reply actions in notifications.",
                                ),
                                QuizQuestion(
                                    question = "What happens if you create a PendingIntent without specifying FLAG_IMMUTABLE or FLAG_MUTABLE on Android 12+?",
                                    options = listOf(
                                        "The system defaults to FLAG_IMMUTABLE",
                                        "The PendingIntent is created with no flags",
                                        "An IllegalArgumentException is thrown",
                                        "The app crashes with a SecurityException",
                                    ),
                                    correctIndex = 2,
                                    explanation = "Starting with Android 12 (API 31), you must explicitly specify FLAG_IMMUTABLE or FLAG_MUTABLE. Omitting both throws IllegalArgumentException.",
                                ),
                                QuizQuestion(
                                    question = "What does FLAG_UPDATE_CURRENT do when combined with PendingIntent creation?",
                                    options = listOf(
                                        "Creates a new PendingIntent every time",
                                        "Cancels any existing PendingIntent with the same request code",
                                        "Updates the extras of an existing PendingIntent with matching request code",
                                        "Prevents the PendingIntent from being cancelled",
                                    ),
                                    correctIndex = 2,
                                    explanation = "FLAG_UPDATE_CURRENT keeps the existing PendingIntent but replaces its extras with the new Intent's extras. The request code is used for matching.",
                                ),
                            )
                        ),
                    )
                ),
                hints = listOf(
                    "On Android 8.0+ you must create a notification channel before posting",
                    "Always specify FLAG_IMMUTABLE unless you specifically need mutability",
                    "Use a unique request code for each distinct PendingIntent",
                ),
            ),
            Challenge(
                id = "cat0_intent_expert",
                categoryId = "cat0",
                title = "Inter-Process Communication with PendingIntent",
                difficulty = Difficulty.EXPERT,
                theoryContent = """
                    PendingIntents are a secure mechanism for inter-process communication (IPC). When you create a PendingIntent, you're giving another process the ability to execute the wrapped Intent with your app's identity and permissions, even if your app isn't running.

                    This is how the system alarm manager, notification service, and app widgets work. The system process holds onto your PendingIntent and executes it on your behalf when triggered.

                    Security considerations are critical. A PendingIntent should be made immutable whenever possible to prevent other apps from modifying the Intent's action, data, or extras. The combination of request code and Intent (action, data, type, package, component, categories) determines PendingIntent identity for matching.

                    ```kotlin
                    // Sender app creates a PendingIntent for the receiver
                    val intent = Intent("com.example.ACTION_DATA_READY").apply {
                        setPackage("com.example.receiver")
                        putExtra("data_key", "payload")
                    }
                    val pi = PendingIntent.getBroadcast(
                        context, 0, intent,
                        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_ONE_SHOT
                    )
                    // Pass pi to the other process via AIDL, ContentProvider, etc.
                    ```

                    FLAG_ONE_SHOT ensures the PendingIntent can only be used once, adding an extra layer of security against replay attacks.
                """.trimIndent(),
                requirements = listOf(
                    "Create a BroadcastReceiver that handles a custom action",
                    "Build a PendingIntent.getBroadcast() with proper security flags",
                    "Demonstrate FLAG_ONE_SHOT preventing reuse",
                    "Explain the security implications of mutable PendingIntents",
                ),
                validationType = ValidationType.Combined(
                    listOf(
                        ValidationType.UnitTest(
                            testClassName = "Cat0IntentExpertTest",
                            codeStub = """
                                import android.content.BroadcastReceiver
                                import android.content.Context
                                import android.content.Intent
                                import android.app.PendingIntent

                                const val ACTION_DATA_READY = "com.example.ACTION_DATA_READY"
                                const val EXTRA_PAYLOAD = "data_key"

                                // TODO: Create a class DataReadyReceiver that extends BroadcastReceiver
                                // The receiver must:
                                //   - Override onReceive(context: Context, intent: Intent)
                                //   - Read the EXTRA_PAYLOAD string from the intent extras
                                //   - Store the received payload so tests can verify it

                                // TODO: Create a function buildSecurePendingIntent(context: Context, payload: String): PendingIntent
                                // The function must:
                                //   - Create an Intent with action ACTION_DATA_READY
                                //   - Set the package to limit which app can receive the broadcast
                                //   - Add payload as a string extra with key EXTRA_PAYLOAD
                                //   - Wrap it in PendingIntent.getBroadcast() with FLAG_IMMUTABLE and FLAG_ONE_SHOT

                                // TODO: Create a function buildMutablePendingIntent(context: Context): PendingIntent
                                // This function demonstrates the INSECURE pattern for comparison.
                                // Use FLAG_MUTABLE (and no FLAG_ONE_SHOT) so tests can verify the difference.
                            """.trimIndent(),
                            validationRules = listOf(
                                CodeValidationRule(
                                    name = "BroadcastReceiver subclass",
                                    pattern = "class\\s+\\w+\\s*:\\s*BroadcastReceiver\\s*\\(\\s*\\)",
                                    hint = "Create a class that extends BroadcastReceiver and overrides onReceive",
                                ),
                                CodeValidationRule(
                                    name = "onReceive override",
                                    pattern = "override\\s+fun\\s+onReceive\\s*\\(",
                                    hint = "Override the onReceive method in your BroadcastReceiver",
                                ),
                                CodeValidationRule(
                                    name = "PendingIntent.getBroadcast usage",
                                    pattern = "PendingIntent\\.getBroadcast\\s*\\(",
                                    hint = "Use PendingIntent.getBroadcast() to create the PendingIntent",
                                ),
                                CodeValidationRule(
                                    name = "FLAG_IMMUTABLE",
                                    pattern = "FLAG_IMMUTABLE",
                                    hint = "Add FLAG_IMMUTABLE to the PendingIntent flags for security",
                                ),
                                CodeValidationRule(
                                    name = "FLAG_ONE_SHOT",
                                    pattern = "FLAG_ONE_SHOT",
                                    hint = "Add FLAG_ONE_SHOT to ensure the PendingIntent can only be fired once",
                                ),
                                CodeValidationRule(
                                    name = "setPackage to restrict receiver",
                                    pattern = "setPackage\\s*\\(",
                                    hint = "Call setPackage() on the Intent to restrict which app can receive the broadcast",
                                ),
                            ),
                        ),
                        ValidationType.Quiz(
                            listOf(
                                QuizQuestion(
                                    question = "How does the system determine if two PendingIntents are 'the same' for matching purposes?",
                                    options = listOf(
                                        "By comparing the request code only",
                                        "By comparing the request code, action, data, type, package, component, and categories of the wrapped Intent",
                                        "By comparing the request code and all extras",
                                        "By comparing the object reference in memory",
                                    ),
                                    correctIndex = 1,
                                    explanation = "PendingIntent matching uses the request code plus the Intent's action, data, type, identity (package/component), and categories. Extras are NOT part of the matching.",
                                ),
                                QuizQuestion(
                                    question = "What is the security risk of using FLAG_MUTABLE with a PendingIntent sent to another process?",
                                    options = listOf(
                                        "The PendingIntent expires faster",
                                        "The receiving process can modify the Intent and execute it with your app's permissions",
                                        "The PendingIntent consumes more memory",
                                        "There is no security risk; it is the recommended approach",
                                    ),
                                    correctIndex = 1,
                                    explanation = "A mutable PendingIntent allows the receiving process to modify the wrapped Intent's extras (and potentially other fields) before execution, which could be exploited to perform unintended operations with the sender's identity.",
                                ),
                                QuizQuestion(
                                    question = "What does FLAG_ONE_SHOT guarantee?",
                                    options = listOf(
                                        "The PendingIntent can only be created once per app lifecycle",
                                        "The PendingIntent can only be sent (fired) once, then becomes invalid",
                                        "The wrapped Intent can only have one extra",
                                        "Only one process can hold a reference to the PendingIntent",
                                    ),
                                    correctIndex = 1,
                                    explanation = "FLAG_ONE_SHOT means the PendingIntent can be used once. After it is sent, subsequent calls to send() will fail. This prevents replay attacks.",
                                ),
                            )
                        ),
                    )
                ),
                hints = listOf(
                    "Use FLAG_IMMUTABLE | FLAG_ONE_SHOT for maximum security",
                    "setPackage() limits which app can receive the broadcast",
                    "Remember that extras are not used for PendingIntent matching",
                ),
            ),
            // Serializable vs Parcelable
            Challenge(
                id = "cat0_serial_junior",
                categoryId = "cat0",
                title = "Serializable Data Class",
                difficulty = Difficulty.JUNIOR,
                theoryContent = """
                    Java's Serializable interface is the simplest way to make objects transferable between components. By implementing Serializable (a marker interface with no methods), you tell the JVM that the class can be converted to a byte stream.

                    ```kotlin
                    data class User(
                        val id: Int,
                        val name: String,
                        val email: String,
                    ) : java.io.Serializable
                    ```

                    You can then pass it via Intent extras:

                    ```kotlin
                    intent.putExtra("user", user) // works because User is Serializable
                    val user = intent.getSerializableExtra("user") as? User
                    ```

                    Serializable uses reflection under the hood to inspect and serialize each field, which makes it slower than Parcelable on Android. However, it requires zero boilerplate beyond the interface declaration, making it suitable for simple cases where performance is not critical.

                    Caveats: All fields must also be Serializable. Transient fields are skipped. The serialVersionUID controls version compatibility.
                """.trimIndent(),
                requirements = listOf(
                    "Create a Serializable data class Product with id, name, price, and inStock fields",
                    "Write a function that serializes a Product to a ByteArray",
                    "Write a function that deserializes a ByteArray back to a Product",
                    "Verify round-trip equality (serialize then deserialize produces equal object)",
                ),
                validationType = ValidationType.UnitTest(
                    testClassName = "Cat0SerialJuniorTest",
                    codeStub = """
                        import java.io.ByteArrayInputStream
                        import java.io.ByteArrayOutputStream
                        import java.io.ObjectInputStream
                        import java.io.ObjectOutputStream

                        // TODO: Create a Serializable data class Product with these properties:
                        //   - id: Int
                        //   - name: String
                        //   - price: Double
                        //   - inStock: Boolean
                        // The class must implement java.io.Serializable

                        // TODO: Create a function serializeProduct(product: Product): ByteArray
                        // The function must:
                        //   - Write the product to a ByteArrayOutputStream using ObjectOutputStream
                        //   - Return the resulting byte array

                        // TODO: Create a function deserializeProduct(bytes: ByteArray): Product
                        // The function must:
                        //   - Read a Product from the ByteArray using ObjectInputStream
                        //   - Return the deserialized Product
                    """.trimIndent(),
                    validationRules = listOf(
                        CodeValidationRule(
                            name = "Product data class",
                            pattern = "data\\s+class\\s+Product",
                            hint = "Define a data class named Product with id, name, price, and inStock fields",
                        ),
                        CodeValidationRule(
                            name = "Serializable implementation",
                            pattern = "java\\.io\\.Serializable|:\\s*Serializable",
                            hint = "Make the Product class implement java.io.Serializable",
                        ),
                        CodeValidationRule(
                            name = "serializeProduct function",
                            pattern = "fun\\s+serializeProduct\\s*\\(",
                            hint = "Create a function named serializeProduct that accepts a Product and returns a ByteArray",
                        ),
                        CodeValidationRule(
                            name = "ObjectOutputStream usage",
                            pattern = "ObjectOutputStream\\s*\\(",
                            hint = "Use ObjectOutputStream to write the object to the stream",
                        ),
                        CodeValidationRule(
                            name = "deserializeProduct function",
                            pattern = "fun\\s+deserializeProduct\\s*\\(",
                            hint = "Create a function named deserializeProduct that accepts a ByteArray and returns a Product",
                        ),
                        CodeValidationRule(
                            name = "ObjectInputStream usage",
                            pattern = "ObjectInputStream\\s*\\(",
                            hint = "Use ObjectInputStream to read the object from the byte array",
                        ),
                    ),
                ),
                hints = listOf(
                    "Use ObjectOutputStream to serialize and ObjectInputStream to deserialize",
                    "Wrap the streams in ByteArrayOutputStream/ByteArrayInputStream",
                ),
            ),
            Challenge(
                id = "cat0_serial_intermediate",
                categoryId = "cat0",
                title = "Parcelable with @Parcelize",
                difficulty = Difficulty.INTERMEDIATE,
                theoryContent = """
                    Android's Parcelable interface is the platform-optimized alternative to Serializable for IPC (Inter-Process Communication). It avoids reflection by requiring you to explicitly define how each field is written to and read from a Parcel.

                    The kotlin-parcelize plugin automates this with the @Parcelize annotation:

                    ```kotlin
                    @Parcelize
                    data class User(
                        val id: Int,
                        val name: String,
                        val roles: List<String>,
                    ) : Parcelable
                    ```

                    The compiler generates the writeToParcel() and CREATOR implementations. Supported types include primitives, String, List, Map, other Parcelable objects, and enums.

                    Parcelable is significantly faster than Serializable (10x or more in benchmarks) because it doesn't use reflection and writes data directly to a memory buffer. This matters for IPC operations (Activity results, Binder transactions) where data crosses process boundaries through the kernel.

                    ```kotlin
                    // Passing Parcelable in Intent
                    intent.putExtra("user", user) // uses Parcelable path
                    val user = intent.getParcelableExtra<User>("user")
                    ```
                """.trimIndent(),
                requirements = listOf(
                    "Create a @Parcelize data class with at least 5 fields of different types",
                    "Include a List and an enum field",
                    "Write the Parcelable to a Parcel and read it back",
                    "Verify that the round-trip produces an equal object",
                ),
                validationType = ValidationType.UnitTest(
                    testClassName = "Cat0SerialIntermediateTest",
                    codeStub = """
                        import android.os.Parcelable
                        import kotlinx.parcelize.Parcelize

                        // TODO: Define an enum class ProductCategory with at least 3 values
                        // Example: ELECTRONICS, CLOTHING, FOOD

                        // TODO: Create a @Parcelize data class ShopItem that implements Parcelable
                        // The class must have at least 5 fields of different types, including:
                        //   - id: Int
                        //   - name: String
                        //   - price: Double
                        //   - tags: List<String>
                        //   - category: ProductCategory (the enum you defined above)
                        //   - available: Boolean

                        // The @Parcelize annotation and Parcelable interface are required.
                        // The compiler generates writeToParcel() and CREATOR automatically.

                        // No additional functions are needed — the tests will write a ShopItem
                        // to a Parcel, read it back, and verify equality.
                    """.trimIndent(),
                    validationRules = listOf(
                        CodeValidationRule(
                            name = "@Parcelize annotation",
                            pattern = "@Parcelize",
                            hint = "Annotate the data class with @Parcelize to generate Parcelable code automatically",
                        ),
                        CodeValidationRule(
                            name = "Parcelable implementation",
                            pattern = ":\\s*Parcelable",
                            hint = "Make the data class implement Parcelable alongside @Parcelize",
                        ),
                        CodeValidationRule(
                            name = "ShopItem data class",
                            pattern = "data\\s+class\\s+ShopItem",
                            hint = "Define a data class named ShopItem with at least 5 fields",
                        ),
                        CodeValidationRule(
                            name = "List field present",
                            pattern = "List\\s*<",
                            hint = "Include a List field (e.g., List<String> for tags) in the data class",
                        ),
                        CodeValidationRule(
                            name = "Enum class defined",
                            pattern = "enum\\s+class\\s+\\w+",
                            hint = "Define an enum class (e.g., ProductCategory) and use it as a field type",
                        ),
                    ),
                ),
                hints = listOf(
                    "Add id 'kotlin-parcelize' to your module's plugins block",
                    "Use Parcel.obtain() to create a test Parcel, remember to recycle() it",
                ),
            ),
            Challenge(
                id = "cat0_serial_advanced",
                categoryId = "cat0",
                title = "Manual Parcelable Implementation",
                difficulty = Difficulty.ADVANCED,
                theoryContent = """
                    Understanding manual Parcelable implementation reveals how Android's IPC serialization works. You must implement two things: the writeToParcel() method and a CREATOR companion object.

                    The order in which you write fields MUST match the order you read them. The Parcel is essentially a sequential byte buffer.

                    ```kotlin
                    data class Order(
                        val id: Long,
                        val items: List<OrderItem>,
                        val status: OrderStatus,
                        val metadata: Map<String, String>,
                    ) : Parcelable {

                        override fun writeToParcel(dest: Parcel, flags: Int) {
                            dest.writeLong(id)
                            dest.writeTypedList(items)
                            dest.writeString(status.name)
                            dest.writeInt(metadata.size)
                            metadata.forEach { (k, v) ->
                                dest.writeString(k)
                                dest.writeString(v)
                            }
                        }

                        override fun describeContents(): Int = 0

                        companion object CREATOR : Parcelable.Creator<Order> {
                            override fun createFromParcel(source: Parcel): Order {
                                val id = source.readLong()
                                val items = source.createTypedArrayList(OrderItem.CREATOR) ?: emptyList()
                                val status = OrderStatus.valueOf(source.readString()!!)
                                val metaSize = source.readInt()
                                val metadata = buildMap {
                                    repeat(metaSize) {
                                        put(source.readString()!!, source.readString()!!)
                                    }
                                }
                                return Order(id, items, status, metadata)
                            }

                            override fun newArray(size: Int): Array<Order?> = arrayOfNulls(size)
                        }
                    }
                    ```

                    For nullable fields, use writeInt(1)/writeInt(0) as a presence flag before writing the value. For enums, write the name or ordinal. For nested Parcelables, use writeTypedList/createTypedArrayList or writeParcelable/readParcelable.
                """.trimIndent(),
                requirements = listOf(
                    "Implement Parcelable manually (without @Parcelize) for a class with at least 6 fields",
                    "Include nullable types, a List of Parcelable objects, and an enum",
                    "Include a Map<String, String> field",
                    "Write the CREATOR companion object correctly",
                    "All fields must round-trip correctly through Parcel",
                ),
                validationType = ValidationType.UnitTest(
                    testClassName = "Cat0SerialAdvancedTest",
                    codeStub = """
                        import android.os.Parcel
                        import android.os.Parcelable

                        // TODO: Define an enum class OrderStatus with values: PENDING, PROCESSING, SHIPPED, DELIVERED

                        // TODO: Create a Parcelable data class OrderItem (this will be nested in Order)
                        // Fields:
                        //   - productId: String
                        //   - quantity: Int
                        //   - unitPrice: Double
                        // Implement Parcelable manually (no @Parcelize):
                        //   - Override writeToParcel() writing fields in order
                        //   - Implement describeContents() returning 0
                        //   - Add a CREATOR companion object

                        // TODO: Create a Parcelable data class Order with at least 6 fields:
                        //   - id: Long
                        //   - customerId: String
                        //   - note: String? (nullable)
                        //   - items: List<OrderItem>
                        //   - status: OrderStatus
                        //   - metadata: Map<String, String>
                        // Implement Parcelable manually:
                        //   - Write and read ALL fields in the EXACT SAME ORDER
                        //   - For nullable String note, write an Int flag (1 if present, 0 if null) before the value
                        //   - For items, use writeTypedList / createTypedArrayList
                        //   - For metadata, write the size then iterate key/value pairs
                        //   - Add a CREATOR companion object with createFromParcel and newArray
                    """.trimIndent(),
                    validationRules = listOf(
                        CodeValidationRule(
                            name = "OrderStatus enum",
                            pattern = "enum\\s+class\\s+OrderStatus",
                            hint = "Define an enum class named OrderStatus",
                        ),
                        CodeValidationRule(
                            name = "OrderItem Parcelable",
                            pattern = "class\\s+OrderItem.*Parcelable",
                            hint = "Create an OrderItem class that implements Parcelable",
                        ),
                        CodeValidationRule(
                            name = "Order Parcelable",
                            pattern = "class\\s+Order.*Parcelable",
                            hint = "Create an Order class that implements Parcelable",
                        ),
                        CodeValidationRule(
                            name = "writeToParcel override",
                            pattern = "override\\s+fun\\s+writeToParcel\\s*\\(",
                            hint = "Override writeToParcel() and write all fields in a consistent order",
                        ),
                        CodeValidationRule(
                            name = "CREATOR companion object",
                            pattern = "companion\\s+object\\s+CREATOR\\s*:\\s*Parcelable\\.Creator",
                            hint = "Add a CREATOR companion object that implements Parcelable.Creator",
                        ),
                        CodeValidationRule(
                            name = "writeTypedList for OrderItem list",
                            pattern = "writeTypedList\\s*\\(",
                            hint = "Use writeTypedList() to serialize the List<OrderItem> field",
                        ),
                    ),
                ),
                hints = listOf(
                    "Write and read fields in the exact same order",
                    "For nullable Strings, use a 1/0 flag before writing the value",
                    "Use writeTypedList/createTypedArrayList for List<Parcelable>",
                ),
            ),
            Challenge(
                id = "cat0_serial_expert",
                categoryId = "cat0",
                title = "Serialization Trade-offs Analysis",
                difficulty = Difficulty.EXPERT,
                theoryContent = """
                    Choosing between Serializable, Parcelable, and modern alternatives like kotlinx.serialization requires understanding the trade-offs across multiple dimensions: performance, maintainability, cross-platform compatibility, and use case suitability.

                    Serializable uses Java reflection to inspect the object graph at runtime, which is slow (especially in Android's Dalvik/ART environment). It also creates many temporary objects, increasing GC pressure. However, it works across JVM platforms and requires no Android-specific code.

                    Parcelable is Android-specific and optimized for IPC. Data is written sequentially to a Parcel (a flat memory buffer), avoiding reflection. This makes it 5-10x faster than Serializable for typical objects. The trade-off is more code (though @Parcelize eliminates this).

                    kotlinx.serialization is a Kotlin-first library that generates serializers at compile time (no reflection). It supports JSON, Protobuf, CBOR, and other formats. It's cross-platform (works with KMP) and type-safe, but doesn't implement Parcelable for Android IPC.

                    Key considerations:
                    - Bundle size limit: ~1MB per Binder transaction. Large objects should use content URIs or files.
                    - Process death: saved instance state uses Bundles (Parcelable preferred). ViewModels avoid this.
                    - Cross-module: Parcelable requires all modules to share the class. Serialization to JSON/Proto is more flexible.
                """.trimIndent(),
                requirements = listOf(
                    "Answer all quiz questions correctly (score >= 70%)",
                ),
                validationType = ValidationType.Quiz(
                    listOf(
                        QuizQuestion(
                            question = "Why is Parcelable faster than Serializable on Android?",
                            options = listOf(
                                "Parcelable compresses data before writing",
                                "Parcelable uses direct memory writes without reflection, while Serializable relies on runtime reflection",
                                "Parcelable uses native C++ code for serialization",
                                "Parcelable skips null fields automatically",
                            ),
                            correctIndex = 1,
                            explanation = "Parcelable writes fields directly to a flat memory buffer (Parcel) without any reflection. Serializable uses reflection to discover and access fields at runtime, which is significantly slower.",
                        ),
                        QuizQuestion(
                            question = "What is the approximate size limit for data passed through Android's Binder IPC (e.g., via Intent extras)?",
                            options = listOf(
                                "64 KB",
                                "512 KB",
                                "1 MB (the Binder transaction buffer)",
                                "Unlimited, as long as memory is available",
                            ),
                            correctIndex = 2,
                            explanation = "The Binder transaction buffer is approximately 1MB total, shared across all ongoing transactions for the process. TransactionTooLargeException is thrown if exceeded.",
                        ),
                        QuizQuestion(
                            question = "In which scenario would kotlinx.serialization be preferred over Parcelable?",
                            options = listOf(
                                "Passing data between Activities in the same app",
                                "Storing data in saved instance state Bundle",
                                "Serializing data for network API calls or cross-platform (KMP) shared code",
                                "Passing data to a RemoteViews widget",
                            ),
                            correctIndex = 2,
                            explanation = "kotlinx.serialization excels at JSON/Protobuf serialization for network APIs and is cross-platform compatible with KMP. For Android-specific IPC (Activities, Bundles, RemoteViews), Parcelable is the standard.",
                        ),
                        QuizQuestion(
                            question = "What happens if you add a new field to a Serializable class without updating serialVersionUID?",
                            options = listOf(
                                "The new field is silently ignored during deserialization",
                                "InvalidClassException is thrown if the computed serialVersionUID changes",
                                "The new field gets a default value automatically",
                                "Nothing; serialVersionUID is optional and has no effect",
                            ),
                            correctIndex = 1,
                            explanation = "If serialVersionUID is not explicitly declared, it is computed from the class structure. Adding a field changes the computed UID, causing InvalidClassException when deserializing old data. Explicitly declaring serialVersionUID avoids this.",
                        ),
                        QuizQuestion(
                            question = "Which statement about @Parcelize is correct?",
                            options = listOf(
                                "It works on any Kotlin class, including those with custom getters",
                                "It generates writeToParcel() and CREATOR at compile time for primary constructor properties",
                                "It requires all properties to be var (mutable)",
                                "It uses reflection at runtime to serialize fields",
                            ),
                            correctIndex = 1,
                            explanation = "@Parcelize generates Parcelable implementation code at compile time for all primary constructor properties. Properties must be supported Parcelable types. It does not use reflection.",
                        ),
                    )
                ),
                hints = listOf(
                    "Think about the underlying mechanism each approach uses",
                    "Consider both development convenience and runtime performance",
                ),
            ),
            // Lifecycle
            Challenge(
                id = "cat0_lifecycle_junior",
                categoryId = "cat0",
                title = "Activity Lifecycle Logging",
                difficulty = Difficulty.JUNIOR,
                theoryContent = """
                    Every Android Activity goes through a series of lifecycle callbacks as the user navigates through, leaves, and returns to the app. Understanding this lifecycle is fundamental to building robust Android applications.

                    The key callbacks in order are:
                    onCreate() -> onStart() -> onResume() -> [Activity Running] -> onPause() -> onStop() -> onDestroy()

                    ```kotlin
                    class MainActivity : AppCompatActivity() {
                        override fun onCreate(savedInstanceState: Bundle?) {
                            super.onCreate(savedInstanceState)
                            Log.d(TAG, "onCreate")
                        }

                        override fun onStart() {
                            super.onStart()
                            Log.d(TAG, "onStart")
                        }
                        // ... and so on
                    }
                    ```

                    When a configuration change occurs (like device rotation), the Activity is destroyed and recreated: onPause -> onStop -> onDestroy -> onCreate -> onStart -> onResume.

                    onPause() is called when the Activity is partially obscured (e.g., a dialog appears). onStop() is called when the Activity is no longer visible. onDestroy() is called when the Activity is finishing or being destroyed by the system.
                """.trimIndent(),
                requirements = listOf(
                    "Implement all six lifecycle callbacks with logging",
                    "Answer the quiz questions about callback ordering",
                    "Verify the callbacks complete the checklist items",
                ),
                validationType = ValidationType.Combined(
                    listOf(
                        ValidationType.Checklist(
                            listOf(
                                ChecklistItem("Implemented onCreate with super call and logging", "Always call super.onCreate(savedInstanceState) first"),
                                ChecklistItem("Implemented onStart, onResume, onPause, onStop, onDestroy", "Each callback must call its super method"),
                                ChecklistItem("Verified callback order on app launch via logs", "Use Logcat to observe: onCreate -> onStart -> onResume"),
                                ChecklistItem("Verified callback order on device rotation", "Observe: onPause -> onStop -> onDestroy -> onCreate -> onStart -> onResume"),
                            )
                        ),
                        ValidationType.Quiz(
                            listOf(
                                QuizQuestion(
                                    question = "In what order are callbacks called when the user presses the Home button?",
                                    options = listOf(
                                        "onPause -> onStop",
                                        "onPause -> onStop -> onDestroy",
                                        "onStop -> onPause",
                                        "onPause only",
                                    ),
                                    correctIndex = 0,
                                    explanation = "When the user presses Home, the Activity goes to the background: onPause() is called first (Activity partially obscured), then onStop() (Activity no longer visible). onDestroy() is NOT called unless the system kills the process.",
                                ),
                                QuizQuestion(
                                    question = "Which callback is guaranteed to be called before the Activity is killed by the system?",
                                    options = listOf(
                                        "onDestroy()",
                                        "onStop()",
                                        "onPause()",
                                        "None are guaranteed",
                                    ),
                                    correctIndex = 2,
                                    explanation = "onPause() is the only callback guaranteed to be called. In low-memory situations, the system may kill the process after onPause() without calling onStop() or onDestroy().",
                                ),
                                QuizQuestion(
                                    question = "What happens to the Activity lifecycle when a transparent/dialog Activity is launched on top?",
                                    options = listOf(
                                        "onPause -> onStop",
                                        "onPause only (the Activity is still partially visible)",
                                        "onStop only",
                                        "No callbacks are triggered",
                                    ),
                                    correctIndex = 1,
                                    explanation = "When a dialog or transparent Activity appears on top, the underlying Activity is still partially visible, so only onPause() is called. onStop() is called only when the Activity is completely hidden.",
                                ),
                            )
                        ),
                    )
                ),
                hints = listOf(
                    "Use Log.d() with a consistent TAG for easy filtering in Logcat",
                    "Always call the super implementation before your own code",
                ),
            ),
            Challenge(
                id = "cat0_lifecycle_intermediate",
                categoryId = "cat0",
                title = "State Preservation across Config Changes",
                difficulty = Difficulty.INTERMEDIATE,
                theoryContent = """
                    Configuration changes (rotation, locale change, dark mode toggle) destroy and recreate the Activity. To preserve UI state, Android provides onSaveInstanceState(), which is called before onStop().

                    ```kotlin
                    override fun onSaveInstanceState(outState: Bundle) {
                        super.onSaveInstanceState(outState)
                        outState.putInt("counter", currentCounter)
                        outState.putString("user_input", editText.text.toString())
                    }
                    ```

                    Restore the state in onCreate() or onRestoreInstanceState():

                    ```kotlin
                    override fun onCreate(savedInstanceState: Bundle?) {
                        super.onCreate(savedInstanceState)
                        if (savedInstanceState != null) {
                            currentCounter = savedInstanceState.getInt("counter", 0)
                            val userInput = savedInstanceState.getString("user_input", "")
                        }
                    }
                    ```

                    Important: onSaveInstanceState() is NOT called when the user explicitly closes the Activity (pressing back). It is only called when the system might destroy the Activity (config change, going to background).

                    Modern approach: Use ViewModel for UI state (survives config changes without serialization) and SavedStateHandle for state that must survive process death.
                """.trimIndent(),
                requirements = listOf(
                    "Create a counter that increments on button press",
                    "Save the counter value in onSaveInstanceState",
                    "Restore the counter value in onCreate from savedInstanceState",
                    "Verify the counter survives device rotation",
                ),
                validationType = ValidationType.UnitTest(
                    testClassName = "Cat0LifecycleIntermediateTest",
                    codeStub = """
                        import android.os.Bundle

                        // Simulate an Activity that preserves a counter across configuration changes.
                        // The tests will call saveState() and restoreState() directly to verify behavior.

                        const val KEY_COUNTER = "counter"
                        const val KEY_USER_INPUT = "user_input"

                        // TODO: Create a class CounterState that holds:
                        //   - counter: Int (starts at 0)
                        //   - userInput: String (starts as empty string)

                        // TODO: Create a function saveState(state: CounterState, outBundle: Bundle)
                        // The function must:
                        //   - Save state.counter to the bundle with key KEY_COUNTER
                        //   - Save state.userInput to the bundle with key KEY_USER_INPUT

                        // TODO: Create a function restoreState(savedInstanceState: Bundle?): CounterState
                        // The function must:
                        //   - Return a CounterState with default values if savedInstanceState is null
                        //   - Otherwise read KEY_COUNTER (default 0) and KEY_USER_INPUT (default "")
                        //   - Return a CounterState populated with those values

                        // TODO: Create a function incrementCounter(state: CounterState): CounterState
                        // Return a copy of state with counter incremented by 1
                    """.trimIndent(),
                    validationRules = listOf(
                        CodeValidationRule(
                            name = "CounterState class",
                            pattern = "class\\s+CounterState|data\\s+class\\s+CounterState",
                            hint = "Define a CounterState class with counter (Int) and userInput (String) properties",
                        ),
                        CodeValidationRule(
                            name = "saveState function",
                            pattern = "fun\\s+saveState\\s*\\(",
                            hint = "Create a function named saveState that writes state to a Bundle",
                        ),
                        CodeValidationRule(
                            name = "Bundle putInt usage",
                            pattern = "\\.putInt\\s*\\(",
                            hint = "Use bundle.putInt() to save the counter value",
                        ),
                        CodeValidationRule(
                            name = "Bundle putString usage",
                            pattern = "\\.putString\\s*\\(",
                            hint = "Use bundle.putString() to save the userInput value",
                        ),
                        CodeValidationRule(
                            name = "restoreState function",
                            pattern = "fun\\s+restoreState\\s*\\(",
                            hint = "Create a function named restoreState that reads state from a nullable Bundle",
                        ),
                        CodeValidationRule(
                            name = "null check on savedInstanceState",
                            pattern = "savedInstanceState\\s*!=\\s*null|savedInstanceState\\s*==\\s*null|savedInstanceState\\?\\.",
                            hint = "Check whether savedInstanceState is null before reading from it",
                        ),
                    ),
                ),
                hints = listOf(
                    "Check if savedInstanceState is non-null before reading",
                    "Use getInt() with a default value for safety",
                ),
            ),
            Challenge(
                id = "cat0_lifecycle_advanced",
                categoryId = "cat0",
                title = "Fragment Lifecycle Interaction",
                difficulty = Difficulty.ADVANCED,
                theoryContent = """
                    Fragments have their own lifecycle that is interleaved with the host Activity's lifecycle. Understanding this interaction is critical for managing resources, avoiding crashes, and building correct UIs.

                    Fragment lifecycle callbacks include: onAttach -> onCreate -> onCreateView -> onViewCreated -> onStart -> onResume -> onPause -> onStop -> onDestroyView -> onDestroy -> onDetach.

                    Key differences from Activity:
                    - onCreateView()/onDestroyView() manage the Fragment's view hierarchy. The Fragment itself may outlive its view (e.g., when placed on the back stack).
                    - onAttach()/onDetach() signal when the Fragment is associated with its host Activity.

                    ```kotlin
                    class MyFragment : Fragment() {
                        override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
                            super.onViewCreated(view, savedInstanceState)
                            // Safe to access view references here
                            // viewLifecycleOwner scope for coroutines that need the view
                        }
                    }
                    ```

                    When a Fragment is replaced (not added) and put on the back stack, onDestroyView() is called but NOT onDestroy(). When popped, onCreateView() is called again. This means the Fragment instance persists but the view does not.

                    Use viewLifecycleOwner (not the Fragment itself) for observing LiveData or collecting Flows that update the UI. The Fragment's lifecycle is longer than its view lifecycle.
                """.trimIndent(),
                requirements = listOf(
                    "Answer quiz questions about Fragment lifecycle",
                    "Implement a Fragment with proper lifecycle-aware resource management",
                ),
                validationType = ValidationType.Combined(
                    listOf(
                        ValidationType.Quiz(
                            listOf(
                                QuizQuestion(
                                    question = "When a Fragment is replaced and added to the back stack, then the user presses Back, which callbacks are called?",
                                    options = listOf(
                                        "onDestroy -> onCreate -> onCreateView -> onViewCreated",
                                        "onDestroyView (on replace) -> onCreateView -> onViewCreated (on Back)",
                                        "onDetach -> onAttach -> onCreateView -> onViewCreated",
                                        "The Fragment is fully destroyed and a new instance is created",
                                    ),
                                    correctIndex = 1,
                                    explanation = "When replaced and on the back stack, only the view is destroyed (onDestroyView). The Fragment instance stays. When popped, onCreateView/onViewCreated are called again to recreate the view.",
                                ),
                                QuizQuestion(
                                    question = "Why should you use viewLifecycleOwner instead of 'this' when observing LiveData in a Fragment?",
                                    options = listOf(
                                        "viewLifecycleOwner is faster for UI updates",
                                        "The Fragment's lifecycle is longer than its view lifecycle, which could cause updates to a destroyed view",
                                        "viewLifecycleOwner is required by the API; using 'this' won't compile",
                                        "There is no difference; both work the same way",
                                    ),
                                    correctIndex = 1,
                                    explanation = "A Fragment on the back stack has its view destroyed but remains alive. If you observe with the Fragment's lifecycle, observers stay active and may try to update views that no longer exist, causing crashes.",
                                ),
                                QuizQuestion(
                                    question = "In which Fragment callback is it safe to access views for the first time?",
                                    options = listOf(
                                        "onAttach()",
                                        "onCreate()",
                                        "onCreateView()",
                                        "onViewCreated()",
                                    ),
                                    correctIndex = 3,
                                    explanation = "onViewCreated() is called after onCreateView() returns the inflated view. It is the recommended place to set up view references, click listeners, and observers.",
                                ),
                            )
                        ),
                        ValidationType.UnitTest(
                            testClassName = "Cat0LifecycleAdvancedTest",
                            codeStub = """
                                import androidx.lifecycle.DefaultLifecycleObserver
                                import androidx.lifecycle.LifecycleOwner

                                // Simulate a Fragment that manages a lifecycle-aware resource.
                                // The tests will create a LifecycleRegistry and drive it through states.

                                // TODO: Create a class ResourceManager that:
                                //   - Has a read-only property isActive: Boolean (starts as false)
                                //   - Has a read-only property eventLog: List<String> that records each event

                                // TODO: Create a class FragmentLifecycleObserver that implements DefaultLifecycleObserver
                                // Constructor parameter: resourceManager: ResourceManager
                                // The observer must:
                                //   - Override onStart() to set resourceManager active and log "onStart"
                                //   - Override onStop() to set resourceManager inactive and log "onStop"
                                //   - Override onDestroy() to perform final cleanup and log "onDestroy"

                                // The tests will:
                                //   1. Create a ResourceManager and FragmentLifecycleObserver
                                //   2. Add the observer to a LifecycleRegistry
                                //   3. Drive the lifecycle through STARTED -> CREATED -> DESTROYED
                                //   4. Assert isActive transitions and eventLog entries
                            """.trimIndent(),
                            validationRules = listOf(
                                CodeValidationRule(
                                    name = "ResourceManager class",
                                    pattern = "class\\s+ResourceManager",
                                    hint = "Create a ResourceManager class that tracks its active state and event history",
                                ),
                                CodeValidationRule(
                                    name = "isActive property",
                                    pattern = "val\\s+isActive|var\\s+isActive",
                                    hint = "Add an isActive Boolean property to ResourceManager",
                                ),
                                CodeValidationRule(
                                    name = "eventLog property",
                                    pattern = "eventLog",
                                    hint = "Add an eventLog List<String> property that records lifecycle events",
                                ),
                                CodeValidationRule(
                                    name = "DefaultLifecycleObserver implementation",
                                    pattern = "DefaultLifecycleObserver",
                                    hint = "Implement DefaultLifecycleObserver in FragmentLifecycleObserver",
                                ),
                                CodeValidationRule(
                                    name = "onStart override",
                                    pattern = "override\\s+fun\\s+onStart\\s*\\(",
                                    hint = "Override onStart() to activate the resource and log the event",
                                ),
                                CodeValidationRule(
                                    name = "onStop override",
                                    pattern = "override\\s+fun\\s+onStop\\s*\\(",
                                    hint = "Override onStop() to deactivate the resource and log the event",
                                ),
                            ),
                        ),
                    )
                ),
                hints = listOf(
                    "Fragments on the back stack keep their instance but destroy their view",
                    "Use viewLifecycleOwner for anything related to the UI",
                ),
            ),
            Challenge(
                id = "cat0_lifecycle_expert",
                categoryId = "cat0",
                title = "Custom LifecycleObserver",
                difficulty = Difficulty.EXPERT,
                theoryContent = """
                    Lifecycle-aware components allow you to create reusable objects that automatically respond to lifecycle events without leaking resources. The Lifecycle API (part of AndroidX) provides LifecycleOwner and LifecycleObserver interfaces.

                    ```kotlin
                    class LocationTracker(
                        private val context: Context,
                        private val onLocationUpdate: (Location) -> Unit,
                    ) : DefaultLifecycleObserver {

                        override fun onStart(owner: LifecycleOwner) {
                            startTracking()
                        }

                        override fun onStop(owner: LifecycleOwner) {
                            stopTracking()
                        }
                    }
                    ```

                    Usage in an Activity or Fragment:
                    ```kotlin
                    lifecycle.addObserver(LocationTracker(this) { location ->
                        updateUI(location)
                    })
                    ```

                    DefaultLifecycleObserver provides default (empty) implementations of all lifecycle methods, so you only override what you need. This is cleaner than the annotation-based approach with @OnLifecycleEvent (now deprecated).

                    For lifecycle-aware coroutines, use repeatOnLifecycle() in combination with Lifecycle.State:

                    ```kotlin
                    lifecycleScope.launch {
                        repeatOnLifecycle(Lifecycle.State.STARTED) {
                            viewModel.uiState.collect { state ->
                                updateUI(state)
                            }
                        }
                    }
                    ```

                    This ensures the collection only runs when the lifecycle is at least STARTED, and automatically cancels when the lifecycle drops below STARTED.
                """.trimIndent(),
                requirements = listOf(
                    "Create a custom DefaultLifecycleObserver that manages a resource",
                    "The observer must start the resource on ON_START and stop on ON_STOP",
                    "Implement proper cleanup to prevent memory leaks",
                    "Write tests verifying the observer responds to lifecycle transitions",
                ),
                validationType = ValidationType.UnitTest(
                    testClassName = "Cat0LifecycleExpertTest",
                    codeStub = """
                        import android.content.Context
                        import androidx.lifecycle.DefaultLifecycleObserver
                        import androidx.lifecycle.LifecycleOwner

                        // TODO: Create an interface TrackerCallback with a single function:
                        //   fun onUpdate(data: String)

                        // TODO: Create a class DataTracker(
                        //     private val context: Context,
                        //     private val onUpdate: TrackerCallback,
                        // ) that implements DefaultLifecycleObserver
                        // The tracker must:
                        //   - Have a read-only property isRunning: Boolean (starts as false)
                        //   - Override onStart() to start tracking (set isRunning = true)
                        //   - Override onStop() to stop tracking (set isRunning = false)
                        //   - Have a fun release() method that cleans up resources
                        //     and sets a read-only property isReleased = true

                        // Constraints:
                        //   - Use DefaultLifecycleObserver, NOT the deprecated @OnLifecycleEvent
                        //   - Calling release() after onStop() must not throw
                        //   - Calling onStart() after release() must not restart tracking
                    """.trimIndent(),
                    validationRules = listOf(
                        CodeValidationRule(
                            name = "TrackerCallback interface",
                            pattern = "interface\\s+TrackerCallback",
                            hint = "Define a TrackerCallback interface with an onUpdate function",
                        ),
                        CodeValidationRule(
                            name = "DataTracker class",
                            pattern = "class\\s+DataTracker",
                            hint = "Create a class named DataTracker",
                        ),
                        CodeValidationRule(
                            name = "DefaultLifecycleObserver implementation",
                            pattern = "DefaultLifecycleObserver",
                            hint = "DataTracker must implement DefaultLifecycleObserver (not the deprecated @OnLifecycleEvent)",
                        ),
                        CodeValidationRule(
                            name = "isRunning property",
                            pattern = "isRunning",
                            hint = "Add an isRunning Boolean property that reflects the current tracking state",
                        ),
                        CodeValidationRule(
                            name = "onStart override",
                            pattern = "override\\s+fun\\s+onStart\\s*\\(",
                            hint = "Override onStart() to begin tracking and set isRunning to true",
                        ),
                        CodeValidationRule(
                            name = "onStop override",
                            pattern = "override\\s+fun\\s+onStop\\s*\\(",
                            hint = "Override onStop() to pause tracking and set isRunning to false",
                        ),
                        CodeValidationRule(
                            name = "release function",
                            pattern = "fun\\s+release\\s*\\(",
                            hint = "Add a release() function that performs cleanup and sets isReleased to true",
                        ),
                    ),
                ),
                hints = listOf(
                    "Use DefaultLifecycleObserver instead of the deprecated @OnLifecycleEvent",
                    "Test using LifecycleRegistry to simulate lifecycle transitions",
                ),
            ),
            // Processes
            Challenge(
                id = "cat0_process_junior",
                categoryId = "cat0",
                title = "Android Process Model",
                difficulty = Difficulty.JUNIOR,
                theoryContent = """
                    Every Android application runs in its own Linux process with its own instance of the ART (Android Runtime). The system starts the process when any component of the app needs to execute and shuts it down when it's no longer needed or when memory is needed for other apps.

                    The Application class is the first object created when the process starts. It has a lifecycle that spans the entire process lifetime. Override it for global initialization:

                    ```kotlin
                    class MyApp : Application() {
                        override fun onCreate() {
                            super.onCreate()
                            // Initialize global libraries (Timber, Hilt, analytics, etc.)
                        }
                    }
                    ```

                    Android assigns process importance levels that determine which processes are killed first under memory pressure:
                    1. Foreground - Activity the user is interacting with
                    2. Visible - Activity visible but not in foreground (e.g., behind a dialog)
                    3. Service - Running a foreground service
                    4. Cached - Background processes (most likely to be killed)

                    The main thread (UI thread) handles all UI operations and callbacks. Never perform long-running operations on the main thread, as this causes ANRs (Application Not Responding) after ~5 seconds for Activities.
                """.trimIndent(),
                requirements = listOf(
                    "Answer all quiz questions correctly",
                ),
                validationType = ValidationType.Quiz(
                    listOf(
                        QuizQuestion(
                            question = "What is the first component created when an Android app process starts?",
                            options = listOf(
                                "The main Activity specified in the manifest",
                                "The Application class",
                                "The ContentProvider",
                                "The first Service declared in the manifest",
                            ),
                            correctIndex = 1,
                            explanation = "The Application class is instantiated first, followed by ContentProviders (in order), and then the component that triggered the process start. Note: ContentProviders are initialized before Application.onCreate().",
                        ),
                        QuizQuestion(
                            question = "How long can the main thread be blocked before the system shows an ANR dialog?",
                            options = listOf(
                                "1 second",
                                "3 seconds",
                                "Approximately 5 seconds for input events",
                                "10 seconds",
                            ),
                            correctIndex = 2,
                            explanation = "The system shows an ANR if the main thread doesn't respond to an input event within 5 seconds, or if a BroadcastReceiver doesn't finish within 10 seconds.",
                        ),
                        QuizQuestion(
                            question = "Which process importance level is most likely to be killed by the system?",
                            options = listOf(
                                "Foreground process",
                                "Visible process",
                                "Service process",
                                "Cached (background) process",
                            ),
                            correctIndex = 3,
                            explanation = "Cached (background) processes are the first to be killed when the system needs memory. Foreground processes are killed only as a last resort.",
                        ),
                        QuizQuestion(
                            question = "What initializes before Application.onCreate() is called?",
                            options = listOf(
                                "Activities",
                                "Services",
                                "ContentProviders",
                                "BroadcastReceivers",
                            ),
                            correctIndex = 2,
                            explanation = "ContentProviders are initialized between Application instantiation and Application.onCreate(). This is why ContentProvider initialization can affect cold start time.",
                        ),
                    )
                ),
                hints = listOf(
                    "Think about the order of component initialization",
                    "Consider what happens when memory is low",
                ),
            ),
            Challenge(
                id = "cat0_process_intermediate",
                categoryId = "cat0",
                title = "App Startup Library",
                difficulty = Difficulty.INTERMEDIATE,
                theoryContent = """
                    The AndroidX App Startup library provides a performant way to initialize components at application startup. Instead of using ContentProviders (which are expensive) or cramming everything into Application.onCreate(), you define Initializer classes.

                    ```kotlin
                    class TimberInitializer : Initializer<Unit> {
                        override fun create(context: Context) {
                            Timber.plant(Timber.DebugTree())
                        }

                        override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()
                    }
                    ```

                    For initializers with dependencies:
                    ```kotlin
                    class AnalyticsInitializer : Initializer<Analytics> {
                        override fun create(context: Context): Analytics {
                            return Analytics.init(context)
                        }

                        override fun dependencies(): List<Class<out Initializer<*>>> =
                            listOf(TimberInitializer::class.java)
                    }
                    ```

                    Register in the manifest under the InitializationProvider:
                    ```xml
                    <provider
                        android:name="androidx.startup.InitializationProvider"
                        android:authorities="${'$'}{applicationId}.androidx-startup"
                        tools:node="merge">
                        <meta-data
                            android:name="com.example.AnalyticsInitializer"
                            android:value="androidx.startup" />
                    </provider>
                    ```

                    The library uses a single ContentProvider for all initializers and handles the dependency graph automatically.
                """.trimIndent(),
                requirements = listOf(
                    "Create an Initializer that sets up a simple singleton",
                    "Create a second Initializer that depends on the first",
                    "Verify that initialization order is respected",
                ),
                validationType = ValidationType.UnitTest(
                    testClassName = "Cat0ProcessIntermediateTest",
                    codeStub = """
                        import android.content.Context
                        import androidx.startup.Initializer

                        // TODO: Create a singleton class AppConfig that holds app-wide config.
                        // Fields:
                        //   - isDebug: Boolean
                        //   - appName: String
                        // The class must be a singleton (companion object or object).
                        // Add a fun initialize(context: Context) that sets isDebug and appName.
                        // Add a val isInitialized: Boolean that tracks if initialize() has been called.

                        // TODO: Create a class AppConfigInitializer that implements Initializer<AppConfig>
                        // The initializer must:
                        //   - Override create(context: Context): AppConfig
                        //     Initialize AppConfig and return the instance
                        //   - Override dependencies(): List<Class<out Initializer<*>>>
                        //     Return an empty list (no dependencies)

                        // TODO: Create a class AnalyticsService with a property isReady: Boolean
                        // Add a fun setup(config: AppConfig) that marks the service as ready.

                        // TODO: Create a class AnalyticsInitializer that implements Initializer<AnalyticsService>
                        // The initializer must:
                        //   - Override create(context: Context): AnalyticsService
                        //     Create an AnalyticsService, call setup() with the AppConfig, and return it
                        //   - Override dependencies(): List<Class<out Initializer<*>>>
                        //     Return listOf(AppConfigInitializer::class.java) to enforce ordering
                    """.trimIndent(),
                    validationRules = listOf(
                        CodeValidationRule(
                            name = "AppConfig singleton",
                            pattern = "object\\s+AppConfig|class\\s+AppConfig",
                            hint = "Define AppConfig as an object or singleton class with isDebug and appName fields",
                        ),
                        CodeValidationRule(
                            name = "AppConfigInitializer class",
                            pattern = "class\\s+AppConfigInitializer\\s*:\\s*Initializer",
                            hint = "Create AppConfigInitializer implementing Initializer<AppConfig>",
                        ),
                        CodeValidationRule(
                            name = "create override in AppConfigInitializer",
                            pattern = "override\\s+fun\\s+create\\s*\\(",
                            hint = "Override the create() function to initialize and return the component",
                        ),
                        CodeValidationRule(
                            name = "dependencies override",
                            pattern = "override\\s+fun\\s+dependencies\\s*\\(",
                            hint = "Override dependencies() to declare which initializers must run before this one",
                        ),
                        CodeValidationRule(
                            name = "AnalyticsInitializer depends on AppConfigInitializer",
                            pattern = "AppConfigInitializer::class\\.java",
                            hint = "Return listOf(AppConfigInitializer::class.java) from AnalyticsInitializer.dependencies()",
                        ),
                        CodeValidationRule(
                            name = "AnalyticsInitializer class",
                            pattern = "class\\s+AnalyticsInitializer\\s*:\\s*Initializer",
                            hint = "Create AnalyticsInitializer implementing Initializer<AnalyticsService>",
                        ),
                    ),
                ),
                hints = listOf(
                    "The dependencies() method defines the initialization order",
                    "The create() method returns the initialized component",
                ),
            ),
            Challenge(
                id = "cat0_process_advanced",
                categoryId = "cat0",
                title = "Multi-Process Configuration",
                difficulty = Difficulty.ADVANCED,
                theoryContent = """
                    Android allows components to run in separate processes using the android:process attribute in the manifest. This is useful for isolating crash-prone components, running services that need to survive app closure, or managing memory independently.

                    ```xml
                    <service
                        android:name=".SyncService"
                        android:process=":sync" />
                    ```

                    A process name starting with ':' is private to the app. Without ':', it's a global process that other apps can share. Each process has its own instance of Application, static variables, and SharedPreferences cache.

                    Key implications of multi-process:
                    - Static variables are NOT shared between processes
                    - SharedPreferences in MODE_MULTI_PROCESS is deprecated and unreliable
                    - ContentProvider is the recommended IPC mechanism
                    - Room databases can be accessed from multiple processes but need proper configuration
                    - Hilt/Dagger must be set up independently in each process

                    For reliable cross-process data sharing, use ContentProvider, Binder/AIDL, or file-based mechanisms with proper locking.
                """.trimIndent(),
                requirements = listOf(
                    "Configure a Service to run in a separate process",
                    "Demonstrate that static variables are not shared",
                    "Implement cross-process data sharing via ContentProvider or similar",
                ),
                validationType = ValidationType.Checklist(
                    listOf(
                        ChecklistItem("Added android:process attribute to a component in the manifest", "Use ':processname' for private process"),
                        ChecklistItem("Verified that Application.onCreate() runs in each process", "Log the process name from Application"),
                        ChecklistItem("Demonstrated that singletons/statics are independent per process", "Set a value in one process, verify it's not visible in the other"),
                        ChecklistItem("Implemented a reliable cross-process communication mechanism", "ContentProvider, Binder, or file with proper locking"),
                    )
                ),
                hints = listOf(
                    "Use Process.myPid() and Thread.currentThread().name to identify the process",
                    "SharedPreferences MODE_MULTI_PROCESS is unreliable; use ContentProvider instead",
                ),
            ),
            Challenge(
                id = "cat0_process_expert",
                categoryId = "cat0",
                title = "Cold Start Optimization",
                difficulty = Difficulty.EXPERT,
                theoryContent = """
                    Cold start occurs when the app's process is not running and must be created from scratch. This is the most expensive startup type and directly impacts user experience. Google recommends < 500ms for the initial frame.

                    Phases of cold start:
                    1. Process creation (fork from Zygote)
                    2. Application initialization (ContentProviders, Application.onCreate())
                    3. Activity creation and first frame draw

                    Baseline Profiles tell ART (Android Runtime) which code paths are critical, enabling Ahead-of-Time (AOT) compilation during install. This eliminates JIT compilation overhead during startup.

                    ```kotlin
                    // Macrobenchmark for generating Baseline Profile
                    @RunWith(AndroidJUnit4::class)
                    class BaselineProfileGenerator {
                        @get:Rule
                        val rule = BaselineProfileRule()

                        @Test
                        fun generateProfile() {
                            rule.collect(packageName = "com.example.app") {
                                pressHome()
                                startActivityAndWait()
                                // Navigate through critical flows
                            }
                        }
                    }
                    ```

                    Other optimization techniques:
                    - Defer non-critical initialization (lazy init, App Startup library)
                    - Minimize ContentProviders (merge using App Startup)
                    - Reduce main thread work in Application.onCreate()
                    - Use splash screen API (SplashScreen) for perceived performance
                    - Profile with Perfetto/Systrace to identify bottlenecks
                """.trimIndent(),
                requirements = listOf(
                    "Profile the app's cold start time",
                    "Identify the top 3 startup bottlenecks",
                    "Implement at least 2 optimizations with measurable impact",
                    "Document before/after metrics",
                ),
                validationType = ValidationType.Checklist(
                    listOf(
                        ChecklistItem("Measured cold start time using adb or Macrobenchmark", "Use 'adb shell am start-activity -W' to measure TotalTime"),
                        ChecklistItem("Identified initialization bottlenecks in Application.onCreate()", "Use Perfetto trace or Debug.startMethodTracing"),
                        ChecklistItem("Deferred non-critical initialization using lazy or App Startup", "Move analytics, crash reporting init to background or on-demand"),
                        ChecklistItem("Generated and applied Baseline Profile", "Use Macrobenchmark to generate, verify profile in APK"),
                        ChecklistItem("Documented measurable improvement in startup time", "Compare before/after times, aim for >10% improvement"),
                    )
                ),
                hints = listOf(
                    "Use 'adb shell am start-activity -S -W package/.Activity' for cold start measurement",
                    "Check Application.onCreate() for synchronous library init that could be deferred",
                ),
            ),
        ),
    )
}
