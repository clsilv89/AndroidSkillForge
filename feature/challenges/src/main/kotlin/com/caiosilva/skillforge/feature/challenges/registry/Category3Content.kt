package com.caiosilva.skillforge.feature.challenges.registry

import com.caiosilva.skillforge.core.model.Category
import com.caiosilva.skillforge.core.model.Challenge
import com.caiosilva.skillforge.core.model.ChecklistItem
import com.caiosilva.skillforge.core.model.CodeValidationRule
import com.caiosilva.skillforge.core.model.Difficulty
import com.caiosilva.skillforge.core.model.QuizQuestion
import com.caiosilva.skillforge.core.model.ValidationType

internal fun buildCategory3Full(): Category = Category(
    id = "cat3",
    title = "Business Logic & Networking",
    description = "Coroutines, Flow, serialization, networking with Retrofit and OkHttp.",
    iconName = "business_logic",
    challenges = listOf(
        // ── Background & Services ────────────────────────────────────────────────

        Challenge(
            id = "cat3_bg_junior",
            categoryId = "cat3",
            title = "Coroutine in ViewModel",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                Coroutines are Kotlin's solution for asynchronous programming. Unlike threads, coroutines are lightweight — you can launch thousands of them without exhausting system resources. They are built on the concept of suspension: a coroutine can suspend its execution at a suspension point and resume later, freeing the underlying thread while waiting.

                In Android, the recommended way to launch coroutines is from a ViewModel using viewModelScope. This scope is tied to the ViewModel lifecycle and cancels automatically when the ViewModel is cleared, preventing memory leaks and unnecessary work.

                The basic builder is launch, which fires a coroutine and does not return a result. For I/O operations, always switch to the IO dispatcher:

                ```
                viewModelScope.launch(Dispatchers.IO) {
                    val result = repository.fetchData()
                    withContext(Dispatchers.Main) {
                        _uiState.value = result
                    }
                }
                ```

                Error handling in coroutines is done with try/catch blocks or a CoroutineExceptionHandler installed at the scope level. Structured concurrency ensures that if a child coroutine throws, its parent and siblings are also cancelled, maintaining consistency.

                Always prefer StateFlow over LiveData for exposing state from a ViewModel. StateFlow is a coroutine-native, lifecycle-unaware hot flow that replays the latest value to new collectors, making it ideal for UI state.
            """.trimIndent(),
            requirements = listOf(
                "Create a ViewModel with a viewModelScope.launch block",
                "Perform a suspend function call inside the coroutine",
                "Expose the result via StateFlow<UiState>",
                "Handle exceptions with try/catch and emit an Error state",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat3BgJuniorTest",
                codeStub = """
                    import androidx.lifecycle.ViewModel
                    import androidx.lifecycle.viewModelScope
                    import kotlinx.coroutines.Dispatchers
                    import kotlinx.coroutines.flow.MutableStateFlow
                    import kotlinx.coroutines.flow.StateFlow
                    import kotlinx.coroutines.launch
                    import kotlinx.coroutines.withContext

                    sealed interface UiState {
                        data object Loading : UiState
                        data class Success(val data: String) : UiState
                        data class Error(val message: String) : UiState
                    }

                    class MyViewModel(
                        private val repository: MyRepository,
                    ) : ViewModel() {

                        private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
                        val uiState: StateFlow<UiState> = _uiState

                        fun loadData() {
                            viewModelScope.launch {
                                // TODO: call repository.fetchData() on IO dispatcher
                                // TODO: update _uiState with Success or Error
                            }
                        }
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "ViewModel subclass",
                        pattern = "class\\s+\\w+\\s*\\([^)]*\\)\\s*:\\s*ViewModel\\s*\\(\\s*\\)",
                        hint = "Your class must extend ViewModel().",
                    ),
                    CodeValidationRule(
                        name = "viewModelScope.launch",
                        pattern = "viewModelScope\\.launch",
                        hint = "Use viewModelScope.launch to start the coroutine so it is cancelled when the ViewModel is cleared.",
                    ),
                    CodeValidationRule(
                        name = "Dispatchers.IO usage",
                        pattern = "Dispatchers\\.IO",
                        hint = "Switch to Dispatchers.IO for the network or database call using withContext(Dispatchers.IO).",
                    ),
                    CodeValidationRule(
                        name = "StateFlow exposed",
                        pattern = "StateFlow<",
                        hint = "Expose the UI state as a StateFlow<UiState> so collectors always receive the latest value.",
                    ),
                    CodeValidationRule(
                        name = "Error state emitted",
                        pattern = "UiState\\.Error|Error\\s*\\(",
                        hint = "Catch exceptions and emit an Error state so the UI can display error feedback.",
                    ),
                ),
            ),
            hints = listOf(
                "Use viewModelScope.launch for fire-and-forget work",
                "Switch dispatchers with withContext rather than passing them to launch",
            ),
            relatedTopics = listOf("Coroutines", "ViewModel", "StateFlow"),
        ),

        Challenge(
            id = "cat3_bg_intermediate",
            categoryId = "cat3",
            title = "ForegroundService",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                A ForegroundService is an Android Service that performs a noticeable operation and must show a persistent notification for as long as it runs. Unlike background services, foreground services are much less likely to be killed by the system under memory pressure, making them suitable for music playback, GPS tracking, or file uploads.

                To start a foreground service on API 26+, call startForeground(notificationId, notification) inside onStartCommand. On Android 12 (API 31) and above you must also declare the foreground service type in the manifest and request the FOREGROUND_SERVICE permission:

                ```
                <service
                    android:name=".UploadService"
                    android:foregroundServiceType="dataSync"
                    android:exported="false" />
                ```

                Communication between a foreground service and the rest of the app can be achieved in several ways: broadcasts, bound service callbacks, or shared state via a repository/ViewModel exposed through a singleton. The cleanest modern approach is to inject a shared repository into the service via Hilt and emit updates into a SharedFlow.

                Stopping a foreground service is done by calling stopSelf() from within the service or stopService() from outside. Always remove the foreground notification by calling stopForeground(STOP_FOREGROUND_REMOVE) before stopping, or Android will orphan the notification.

                On Android 14+, Google introduced exact foreground service type restrictions. Declare the correct type (camera, location, mediaPlayback, microphone, phoneCall, dataSync, connectedDevice, mediaProjection, remoteMessaging, or systemExempted) to avoid SecurityExceptions at runtime.
            """.trimIndent(),
            requirements = listOf(
                "Create a Service subclass that calls startForeground in onStartCommand",
                "Build and post a persistent notification with a PendingIntent",
                "Declare correct permissions and foregroundServiceType in the manifest",
                "Implement stopSelf and stopForeground cleanup",
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.Checklist(
                        items = listOf(
                            ChecklistItem(
                                description = "Service calls startForeground with a valid Notification",
                                hint = "Call startForeground(NOTIFICATION_ID, notification) inside onStartCommand before returning START_STICKY",
                            ),
                            ChecklistItem(
                                description = "Manifest declares foregroundServiceType and FOREGROUND_SERVICE permission",
                                hint = "Add android:foregroundServiceType=\"dataSync\" to the <service> tag in AndroidManifest.xml",
                            ),
                            ChecklistItem(
                                description = "Service stops itself and removes the notification when work finishes",
                                hint = "Call stopForeground(STOP_FOREGROUND_REMOVE) then stopSelf()",
                            ),
                            ChecklistItem(
                                description = "Activity starts and stops the service with Intents",
                                hint = "Use startForegroundService(intent) on API 26+ instead of startService",
                            ),
                        ),
                    ),
                    ValidationType.Quiz(
                        questions = listOf(
                            QuizQuestion(
                                question = "Which method must be called inside onStartCommand to keep a service in the foreground?",
                                options = listOf("startForeground()", "setForeground()", "promoteForeground()", "runForeground()"),
                                correctIndex = 0,
                                explanation = "startForeground(id, notification) promotes the service to foreground status and displays the required persistent notification.",
                            ),
                            QuizQuestion(
                                question = "What happens if you do NOT call startForeground within 5 seconds of starting a foreground service on Android 12+?",
                                options = listOf(
                                    "The service continues running silently",
                                    "A ForegroundServiceDidNotStartInTimeException is thrown",
                                    "The notification is delayed",
                                    "The service is converted to a background service",
                                ),
                                correctIndex = 1,
                                explanation = "Android 12 introduced a strict 5-second window for calling startForeground. Failure causes a ForegroundServiceDidNotStartInTimeException ANR.",
                            ),
                            QuizQuestion(
                                question = "Which return value from onStartCommand tells the OS to recreate the service with a null Intent after it is killed?",
                                options = listOf("START_NOT_STICKY", "START_STICKY", "START_REDELIVER_INTENT", "START_FLAG_REDELIVERY"),
                                correctIndex = 1,
                                explanation = "START_STICKY causes the OS to recreate the service with a null Intent after killing it. START_REDELIVER_INTENT recreates it with the last Intent redelivered.",
                            ),
                        ),
                    ),
                ),
            ),
            hints = listOf(
                "On API 26+ use ContextCompat.startForegroundService to handle version differences",
                "Use NotificationChannels on API 26+ or the notification will not appear",
            ),
            relatedTopics = listOf("Services", "Notifications", "Lifecycle"),
        ),

        Challenge(
            id = "cat3_bg_advanced",
            categoryId = "cat3",
            title = "Bound Service with AIDL",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                A Bound Service allows components — activities, fragments, or other services — to bind to it and interact with it through a client-server interface. When all clients unbind, the service is eligible for destruction. This lifecycle differs fundamentally from started services, which run until explicitly stopped.

                For simple in-process binding, you return an IBinder from onBind backed by a plain Binder subclass. For cross-process communication (IPC), Android provides AIDL (Android Interface Definition Language). AIDL lets you define a strongly-typed interface that the Android build system converts into Java/Kotlin Proxy and Stub classes for marshalling calls across process boundaries.

                Define an AIDL interface in an .aidl file:

                ```
                // IDownloadService.aidl
                interface IDownloadService {
                    void startDownload(String url);
                    int getProgress();
                }
                ```

                Implement the generated Stub in your service, return it from onBind, and connect from the client by casting the IBinder to the generated interface:

                ```
                val connection = object : ServiceConnection {
                    override fun onServiceConnected(name: ComponentName, binder: IBinder) {
                        service = IDownloadService.Stub.asInterface(binder)
                    }
                    override fun onServiceDisconnected(name: ComponentName) { service = null }
                }
                bindService(intent, connection, Context.BIND_AUTO_CREATE)
                ```

                AIDL supports primitive types, String, CharSequence, List, Map, Parcelable, and other AIDL interfaces. Complex objects must implement Parcelable. Keep AIDL interfaces minimal — each call crosses a process boundary and involves serialization overhead.

                For single-process apps, prefer Messenger over AIDL. Messenger wraps AIDL in a simpler message-passing model using Handler and is sufficient when you do not need concurrent access from multiple threads.
            """.trimIndent(),
            requirements = listOf(
                "Create an .aidl file defining at least two methods",
                "Implement the Stub in a Service subclass",
                "Bind to the service from an Activity using ServiceConnection",
                "Call AIDL methods from the bound client and display the result",
                "Properly unbind in onStop to prevent leaks",
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.UnitTest(
                        testClassName = "Cat3BgAdvancedTest",
                        codeStub = """
                            // IDownloadService.aidl  (place in src/main/aidl/<package>/)
                            // interface IDownloadService {
                            //     void startDownload(String url);
                            //     int getProgress();
                            // }

                            import android.app.Service
                            import android.content.ComponentName
                            import android.content.Intent
                            import android.content.ServiceConnection
                            import android.os.IBinder

                            class DownloadService : Service() {

                                private val binder = object : IDownloadService.Stub() {
                                    override fun startDownload(url: String?) {
                                        // TODO: implement download logic
                                    }
                                    override fun getProgress(): Int {
                                        // TODO: return current progress
                                        return 0
                                    }
                                }

                                override fun onBind(intent: Intent): IBinder = binder
                            }

                            // In your Activity:
                            // private var service: IDownloadService? = null
                            // private val connection = object : ServiceConnection {
                            //     override fun onServiceConnected(name: ComponentName, binder: IBinder) {
                            //         service = IDownloadService.Stub.asInterface(binder)
                            //     }
                            //     override fun onServiceDisconnected(name: ComponentName) { service = null }
                            // }
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "AIDL interface defined",
                                pattern = "IDownloadService",
                                hint = "Define an AIDL interface named IDownloadService (or equivalent) with at least two methods.",
                            ),
                            CodeValidationRule(
                                name = "Stub implementation",
                                pattern = "\\.Stub\\(\\)",
                                hint = "Implement the generated Stub class inside your Service and return it from onBind.",
                            ),
                            CodeValidationRule(
                                name = "onBind returns binder",
                                pattern = "override\\s+fun\\s+onBind",
                                hint = "Override onBind and return the Stub implementation as IBinder.",
                            ),
                            CodeValidationRule(
                                name = "ServiceConnection implemented",
                                pattern = "ServiceConnection",
                                hint = "Create a ServiceConnection to receive the IBinder when the client binds to the service.",
                            ),
                            CodeValidationRule(
                                name = "Stub.asInterface used",
                                pattern = "Stub\\.asInterface",
                                hint = "Cast the IBinder to your AIDL interface with IDownloadService.Stub.asInterface(binder).",
                            ),
                            CodeValidationRule(
                                name = "unbindService called",
                                pattern = "unbindService",
                                hint = "Call unbindService(connection) in onStop to prevent connection leaks.",
                            ),
                        ),
                    ),
                    ValidationType.Quiz(
                        questions = listOf(
                            QuizQuestion(
                                question = "What does AIDL stand for?",
                                options = listOf(
                                    "Android Interface Definition Language",
                                    "Android Internal Data Layer",
                                    "Application Interface Design Logic",
                                    "Android IPC Development Layer",
                                ),
                                correctIndex = 0,
                                explanation = "AIDL stands for Android Interface Definition Language. It is used to define the programming interface for IPC between processes.",
                            ),
                            QuizQuestion(
                                question = "When should you use Messenger instead of AIDL?",
                                options = listOf(
                                    "When you need concurrent multi-threaded access to the service",
                                    "When all clients are in the same process",
                                    "When you need simple sequential message-passing and not simultaneous multi-threaded calls",
                                    "When performance is critical and marshalling overhead must be zero",
                                ),
                                correctIndex = 2,
                                explanation = "Messenger handles one call at a time via a Handler, making it simpler but not suitable for concurrent multi-threaded IPC. AIDL supports concurrent calls.",
                            ),
                            QuizQuestion(
                                question = "What must custom objects implement to be passed through AIDL?",
                                options = listOf("Serializable", "Parcelable", "Cloneable", "Externalizable"),
                                correctIndex = 1,
                                explanation = "AIDL requires objects passed across process boundaries to implement Parcelable, which provides efficient binary serialization.",
                            ),
                        ),
                    ),
                ),
            ),
            hints = listOf(
                "Place .aidl files in src/main/aidl matching your package structure",
                "Call unbindService in onStop, not onDestroy, to avoid leaking the connection",
            ),
            relatedTopics = listOf("AIDL", "IPC", "Bound Services", "Binder"),
        ),

        Challenge(
            id = "cat3_bg_expert",
            categoryId = "cat3",
            title = "Background Strategy Comparison",
            difficulty = Difficulty.EXPERT,
            theoryContent = """
                Android imposes strict constraints on background work to preserve battery life and memory. Choosing the wrong background mechanism results in either wasted battery, unreliable execution, or ANRs. Understanding the trade-offs between WorkManager, ForegroundService, JobScheduler, AlarmManager, and coroutine-based approaches is essential for expert-level Android development.

                WorkManager is the recommended solution for deferrable, guaranteed background work. It survives app restarts and device reboots by persisting tasks in a Room database. It integrates with battery-saving features (Doze, App Standby) by design and coalesces tasks for efficiency. Use WorkManager for data sync, log uploads, and any task that must complete even if the user closes the app.

                ForegroundService is appropriate for user-initiated operations that must run to completion without interruption: music playback, navigation, and active file transfers. The persistent notification signals to the user that the app is consuming resources. Since Android 12, starting foreground services from the background requires the SCHEDULE_EXACT_ALARM permission or use of WorkManager expedited jobs.

                AlarmManager delivers a PendingIntent at an exact or inexact time. It is suitable for calendar reminders and scheduled notifications but is not designed for long-running work. On Doze-mode devices, only setExactAndAllowWhileIdle fires reliably. For recurring background sync, WorkManager PeriodicWorkRequest is preferable.

                Coroutines with viewModelScope or lifecycleScope are bound to UI lifecycle and should not be used for work that must outlive the screen. Application-scoped coroutines (using a singleton CoroutineScope) can survive orientation changes but not process death. For production workloads needing persistence, always delegate to WorkManager or a ForegroundService.

                The expert trade-off matrix: short-lived UI work means use coroutines; guaranteed persistent work means use WorkManager; real-time user-visible work means use ForegroundService; exact-time triggers means use AlarmManager with WorkManager fallback; cross-process work means use AIDL or Bound Service.
            """.trimIndent(),
            requirements = listOf(
                "Identify the correct background mechanism for five given scenarios",
                "Explain WorkManager constraint system (network, battery, storage)",
                "Describe Doze mode impact on AlarmManager and WorkManager",
                "Compare expedited WorkManager jobs versus ForegroundService",
                "Outline the lifecycle of a PeriodicWorkRequest",
            ),
            validationType = ValidationType.Quiz(
                questions = listOf(
                    QuizQuestion(
                        question = "A music streaming app plays audio indefinitely. Which mechanism is most appropriate?",
                        options = listOf(
                            "WorkManager OneTimeWorkRequest",
                            "ForegroundService with mediaPlayback type",
                            "AlarmManager with ELAPSED_REALTIME_WAKEUP",
                            "CoroutineScope(SupervisorJob()) launched in Application",
                        ),
                        correctIndex = 1,
                        explanation = "Continuous audio playback is user-visible and must not be interrupted. A ForegroundService with foregroundServiceType=\"mediaPlayback\" is the correct choice.",
                    ),
                    QuizQuestion(
                        question = "Which WorkManager constraint ensures work only runs when battery is not low?",
                        options = listOf(
                            "Constraints.requiresCharging(true)",
                            "Constraints.requiresBatteryNotLow(true)",
                            "Constraints.requiresStorageNotLow(true)",
                            "Constraints.requiresDeviceIdle(true)",
                        ),
                        correctIndex = 1,
                        explanation = "requiresBatteryNotLow(true) defers work until the battery level is above the low threshold, preventing work from draining a nearly empty battery.",
                    ),
                    QuizQuestion(
                        question = "During Doze mode, which AlarmManager method still fires alarms reliably?",
                        options = listOf("setExact()", "setRepeating()", "setExactAndAllowWhileIdle()", "setInexactRepeating()"),
                        correctIndex = 2,
                        explanation = "setExactAndAllowWhileIdle() is the only AlarmManager method that can fire during Doze mode, though Android limits its frequency to once per 9 minutes.",
                    ),
                    QuizQuestion(
                        question = "What is the minimum interval for a WorkManager PeriodicWorkRequest?",
                        options = listOf("1 minute", "5 minutes", "15 minutes", "30 minutes"),
                        correctIndex = 2,
                        explanation = "WorkManager enforces a minimum periodic interval of 15 minutes to prevent battery drain from overly frequent background work.",
                    ),
                    QuizQuestion(
                        question = "When should you use an expedited WorkManager job over a ForegroundService?",
                        options = listOf(
                            "For indefinite operations like music playback",
                            "For short important tasks (under 3 minutes) that can start from the background on Android 12+",
                            "For tasks that require GPS location access",
                            "For tasks that must show a persistent notification",
                        ),
                        correctIndex = 1,
                        explanation = "Expedited jobs handle short but important tasks and can be started from the background on Android 12+. WorkManager manages the foreground service promotion automatically.",
                    ),
                ),
            ),
            hints = listOf(
                "Review the Android background processing guide in the official docs",
                "Consider Doze mode, App Standby buckets, and battery optimization when selecting a strategy",
            ),
            relatedTopics = listOf("WorkManager", "ForegroundService", "AlarmManager", "Doze Mode"),
        ),

        // ── Coroutines & Flow ────────────────────────────────────────────────────

        Challenge(
            id = "cat3_coroutines_junior",
            categoryId = "cat3",
            title = "launch, async, withContext",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                Kotlin coroutines provide three fundamental building blocks: launch, async, and withContext. Understanding when to use each is the foundation of effective coroutine programming.

                launch starts a new coroutine and returns a Job. It is fire-and-forget — the caller does not receive a result. Use launch for side-effecting operations like saving to a database, logging, or updating UI state:

                ```
                viewModelScope.launch {
                    repository.saveUser(user)
                }
                ```

                async starts a coroutine that computes a value and returns a Deferred<T>. Call .await() to suspend until the result is ready. Use async when you need to run two independent computations concurrently and combine their results:

                ```
                val deferredUser = async { repository.getUser(id) }
                val deferredPosts = async { repository.getPosts(id) }
                val user = deferredUser.await()
                val posts = deferredPosts.await()
                ```

                withContext suspends the current coroutine, runs a block on a different dispatcher, and resumes on the original dispatcher with the result. It is the preferred way to switch contexts without creating a new coroutine:

                ```
                val result = withContext(Dispatchers.IO) {
                    heavyDatabaseQuery()
                }
                updateUi(result) // back on Main
                ```

                Dispatchers.Main runs on the Android main thread. Dispatchers.IO is optimized for blocking I/O (up to 64 threads). Dispatchers.Default is optimized for CPU-intensive work. Dispatchers.Unconfined should only be used in tests or specialized scenarios.

                A critical rule: never block the main thread. Even a 16ms block causes a dropped frame. Always move blocking work off the main thread with withContext(Dispatchers.IO) or Dispatchers.Default.
            """.trimIndent(),
            requirements = listOf(
                "Use launch to perform a fire-and-forget database write",
                "Use async/await to fetch two resources concurrently",
                "Use withContext(Dispatchers.IO) for blocking I/O work",
                "Verify results appear on the main thread",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat3CoroutinesJuniorTest",
                codeStub = """
                    import kotlinx.coroutines.Dispatchers
                    import kotlinx.coroutines.async
                    import kotlinx.coroutines.coroutineScope
                    import kotlinx.coroutines.withContext

                    suspend fun saveItem(item: Item) {
                        // TODO: use launch (fire-and-forget) inside a viewModelScope to save to the database
                    }

                    suspend fun fetchUserAndPosts(userId: Int): Pair<User, List<Post>> = coroutineScope {
                        // TODO: use async to fetch user and posts concurrently, then await both
                        val deferredUser = async { TODO() }
                        val deferredPosts = async { TODO() }
                        Pair(deferredUser.await(), deferredPosts.await())
                    }

                    suspend fun readFromDisk(): String {
                        // TODO: use withContext(Dispatchers.IO) to read from disk off the main thread
                        return withContext(Dispatchers.IO) {
                            TODO()
                        }
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "launch for fire-and-forget",
                        pattern = "\\.launch\\s*\\{",
                        hint = "Use viewModelScope.launch { } for fire-and-forget operations that do not return a value.",
                    ),
                    CodeValidationRule(
                        name = "async used for concurrent work",
                        pattern = "\\basync\\s*\\{",
                        hint = "Use async { } to start concurrent operations and call .await() to retrieve each result.",
                    ),
                    CodeValidationRule(
                        name = "await called on Deferred",
                        pattern = "\\.await\\(\\)",
                        hint = "Call .await() on each Deferred to suspend until the concurrent result is ready.",
                    ),
                    CodeValidationRule(
                        name = "withContext for dispatcher switch",
                        pattern = "withContext\\s*\\(",
                        hint = "Use withContext(Dispatchers.IO) to move blocking I/O work off the main thread.",
                    ),
                    CodeValidationRule(
                        name = "Dispatchers.IO specified",
                        pattern = "Dispatchers\\.IO",
                        hint = "Pass Dispatchers.IO to withContext for database or file I/O operations.",
                    ),
                ),
            ),
            hints = listOf(
                "Wrap async blocks inside a coroutineScope to ensure structured concurrency",
                "withContext returns the value — you can assign it directly to a val",
            ),
            relatedTopics = listOf("Coroutines", "Dispatchers", "async/await"),
        ),

        Challenge(
            id = "cat3_coroutines_intermediate",
            categoryId = "cat3",
            title = "Flow Operators",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                Kotlin Flow is a cold, asynchronous stream that emits values sequentially. Unlike channels, a flow does not produce values until it is collected. This lazy nature makes flows composable and safe to pass around without starting work prematurely.

                The operator library transforms flows before collection. map transforms each emitted value, filter drops values that do not match a predicate, flatMapLatest cancels the previous inner flow when a new value arrives (ideal for search queries), and combine merges two flows by emitting a pair whenever either source emits:

                ```
                val results = searchQuery
                    .debounce(300)
                    .distinctUntilChanged()
                    .flatMapLatest { query ->
                        repository.search(query)
                    }
                    .catch { emit(emptyList()) }
                ```

                debounce waits for a quiet period before emitting, preventing API calls on every keystroke. distinctUntilChanged avoids re-querying when the user types and immediately deletes to the same string.

                Terminal operators collect the flow: collect, toList, first, single, and reduce. In Compose, use collectAsStateWithLifecycle() to safely collect a flow tied to the Composition lifecycle.

                Error handling in flows uses the catch operator, which intercepts upstream exceptions and lets you emit a fallback value or rethrow. Place catch before the terminal operator:

                ```
                repository.observeData()
                    .map { it.toDomainModel() }
                    .catch { e -> emit(DomainModel.Empty) }
                    .collect { _state.value = it }
                ```

                onEach is useful for side effects like logging without consuming the flow. retry and retryWhen implement retry policies with exponential backoff for transient network failures.
            """.trimIndent(),
            requirements = listOf(
                "Build a search flow using debounce and distinctUntilChanged",
                "Transform results with map and flatMapLatest",
                "Handle errors with the catch operator",
                "Collect the flow in a ViewModel using stateIn",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat3CoroutinesIntermediateTest",
                codeStub = """
                    import androidx.lifecycle.ViewModel
                    import androidx.lifecycle.viewModelScope
                    import kotlinx.coroutines.flow.Flow
                    import kotlinx.coroutines.flow.MutableStateFlow
                    import kotlinx.coroutines.flow.StateFlow
                    import kotlinx.coroutines.flow.catch
                    import kotlinx.coroutines.flow.debounce
                    import kotlinx.coroutines.flow.distinctUntilChanged
                    import kotlinx.coroutines.flow.flatMapLatest
                    import kotlinx.coroutines.flow.map
                    import kotlinx.coroutines.flow.stateIn
                    import kotlinx.coroutines.flow.SharingStarted

                    class SearchViewModel(
                        private val repository: SearchRepository,
                    ) : ViewModel() {

                        private val _query = MutableStateFlow("")

                        // TODO: build the search results flow using debounce, distinctUntilChanged,
                        //       flatMapLatest, map, and catch, then convert to StateFlow with stateIn
                        val results: StateFlow<List<SearchResult>> = _query
                            .debounce(300L)
                            .distinctUntilChanged()
                            .flatMapLatest { query ->
                                // TODO: call repository.search(query)
                                TODO()
                            }
                            .map { items ->
                                // TODO: transform each item to a domain model
                                TODO()
                            }
                            .catch { emit(emptyList()) }
                            .stateIn(
                                scope = viewModelScope,
                                started = SharingStarted.WhileSubscribed(5_000),
                                initialValue = emptyList(),
                            )

                        fun onQueryChanged(query: String) {
                            _query.value = query
                        }
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "debounce applied",
                        pattern = "\\.debounce\\s*\\(",
                        hint = "Apply .debounce(300L) to the query flow to wait for the user to stop typing before searching.",
                    ),
                    CodeValidationRule(
                        name = "distinctUntilChanged applied",
                        pattern = "\\.distinctUntilChanged\\s*\\(",
                        hint = "Apply .distinctUntilChanged() after debounce to avoid re-querying when the value has not changed.",
                    ),
                    CodeValidationRule(
                        name = "flatMapLatest for search",
                        pattern = "\\.flatMapLatest\\s*\\{",
                        hint = "Use .flatMapLatest { query -> repository.search(query) } so a new query cancels the previous search.",
                    ),
                    CodeValidationRule(
                        name = "catch for error handling",
                        pattern = "\\.catch\\s*\\{",
                        hint = "Add .catch { emit(emptyList()) } to handle upstream exceptions gracefully.",
                    ),
                    CodeValidationRule(
                        name = "stateIn conversion",
                        pattern = "\\.stateIn\\s*\\(",
                        hint = "Convert the cold Flow to a hot StateFlow using .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()).",
                    ),
                ),
            ),
            hints = listOf(
                "Use Turbine in tests to assert emitted values step by step",
                "stateIn converts a cold Flow to a hot StateFlow for the UI layer",
            ),
            relatedTopics = listOf("Flow", "Operators", "StateFlow", "Turbine"),
        ),

        Challenge(
            id = "cat3_coroutines_advanced",
            categoryId = "cat3",
            title = "StateFlow vs SharedFlow",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                StateFlow and SharedFlow are hot flows — they emit values regardless of whether there are active collectors. Both live inside a CoroutineScope and serve different purposes in an Android architecture.

                StateFlow holds a single current value and replays it to new collectors. It requires an initial value and conflates emissions — if values are emitted faster than they are consumed, intermediate values are dropped. StateFlow is ideal for UI state that always has a meaningful current value:

                ```
                private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
                val uiState: StateFlow<UiState> = _uiState.asStateFlow()
                ```

                SharedFlow is more configurable. You choose the replay cache size (how many past values new collectors see), the extraBufferCapacity (how many undelivered values to buffer), and the onBufferOverflow strategy (SUSPEND, DROP_OLDEST, DROP_LATEST). Use SharedFlow for one-shot events like navigation commands or error snackbars that should not replay on recomposition:

                ```
                private val _events = MutableSharedFlow<UiEvent>()
                val events: SharedFlow<UiEvent> = _events.asSharedFlow()
                ```

                A common pitfall: using StateFlow for one-shot events causes the event to replay when the screen is recreated (e.g., rotation), triggering duplicate navigation. SharedFlow with replay=0 prevents this.

                Conversely, using SharedFlow for persistent UI state requires the collector to always be active to receive updates, which is fragile. StateFlow's initial value guarantee makes it safer for state.

                When converting a cold Flow to a hot StateFlow for the UI, use the stateIn extension with SharingStarted.WhileSubscribed(5_000). The 5-second timeout keeps the upstream active briefly after the last subscriber disappears, surviving configuration changes without restarting the upstream pipeline.
            """.trimIndent(),
            requirements = listOf(
                "Expose UI state as StateFlow with an initial Loading value",
                "Emit one-shot navigation events via SharedFlow with replay=0",
                "Convert a repository Flow to StateFlow using stateIn with WhileSubscribed(5000)",
                "Write a test using Turbine verifying the correct event order",
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.UnitTest(
                        testClassName = "Cat3CoroutinesAdvancedTest",
                        codeStub = """
                            import androidx.lifecycle.ViewModel
                            import androidx.lifecycle.viewModelScope
                            import kotlinx.coroutines.flow.MutableSharedFlow
                            import kotlinx.coroutines.flow.MutableStateFlow
                            import kotlinx.coroutines.flow.SharedFlow
                            import kotlinx.coroutines.flow.StateFlow
                            import kotlinx.coroutines.flow.SharingStarted
                            import kotlinx.coroutines.flow.asSharedFlow
                            import kotlinx.coroutines.flow.asStateFlow
                            import kotlinx.coroutines.flow.stateIn
                            import kotlinx.coroutines.launch

                            sealed interface UiState {
                                data object Loading : UiState
                                data class Success(val items: List<Item>) : UiState
                                data class Error(val message: String) : UiState
                            }

                            sealed interface UiEvent {
                                data class NavigateToDetail(val id: String) : UiEvent
                                data class ShowSnackbar(val message: String) : UiEvent
                            }

                            class ItemViewModel(
                                private val repository: ItemRepository,
                            ) : ViewModel() {

                                // TODO: expose UI state as StateFlow with initial Loading value
                                private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
                                val uiState: StateFlow<UiState> = _uiState.asStateFlow()

                                // TODO: expose one-shot events as SharedFlow with replay=0
                                private val _events = MutableSharedFlow<UiEvent>()
                                val events: SharedFlow<UiEvent> = _events.asSharedFlow()

                                // TODO: convert repository Flow to StateFlow using stateIn with WhileSubscribed(5000)
                                val items: StateFlow<List<Item>> = repository.observeItems()
                                    .stateIn(
                                        scope = viewModelScope,
                                        started = SharingStarted.WhileSubscribed(5_000),
                                        initialValue = emptyList(),
                                    )

                                fun onItemClicked(id: String) {
                                    viewModelScope.launch {
                                        // TODO: emit a NavigateToDetail event
                                    }
                                }
                            }
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "StateFlow for UI state",
                                pattern = "MutableStateFlow<",
                                hint = "Use MutableStateFlow<UiState>(UiState.Loading) so the UI always has a current state to display.",
                            ),
                            CodeValidationRule(
                                name = "StateFlow exposed via asStateFlow",
                                pattern = "StateFlow<",
                                hint = "Expose the backing MutableStateFlow as a read-only StateFlow using .asStateFlow().",
                            ),
                            CodeValidationRule(
                                name = "SharedFlow for one-shot events",
                                pattern = "MutableSharedFlow<",
                                hint = "Use MutableSharedFlow<UiEvent>() with default replay=0 to prevent events from replaying on recomposition.",
                            ),
                            CodeValidationRule(
                                name = "stateIn with WhileSubscribed",
                                pattern = "WhileSubscribed\\s*\\(\\s*5[_]?000",
                                hint = "Use SharingStarted.WhileSubscribed(5_000) in stateIn to survive configuration changes without restarting the upstream.",
                            ),
                            CodeValidationRule(
                                name = "Events emitted via launch",
                                pattern = "viewModelScope\\.launch",
                                hint = "Emit SharedFlow events inside viewModelScope.launch { _events.emit(...) }.",
                            ),
                        ),
                    ),
                    ValidationType.Quiz(
                        questions = listOf(
                            QuizQuestion(
                                question = "What is the key difference between StateFlow and SharedFlow?",
                                options = listOf(
                                    "StateFlow is cold, SharedFlow is hot",
                                    "StateFlow always holds a current value and replays it; SharedFlow is configurable with no required initial value",
                                    "StateFlow supports multiple collectors, SharedFlow does not",
                                    "SharedFlow is only for UI state, StateFlow is for events",
                                ),
                                correctIndex = 1,
                                explanation = "StateFlow requires an initial value and always replays the latest value. SharedFlow has configurable replay, buffer, and overflow, making it flexible for events.",
                            ),
                            QuizQuestion(
                                question = "Why should one-shot UI events (like navigation) use SharedFlow with replay=0 instead of StateFlow?",
                                options = listOf(
                                    "StateFlow is not thread-safe",
                                    "StateFlow replays the last value to new collectors, causing events to fire again on recomposition or rotation",
                                    "SharedFlow is faster than StateFlow",
                                    "StateFlow cannot emit null values",
                                ),
                                correctIndex = 1,
                                explanation = "StateFlow replays its current value to every new collector. After a rotation, the ViewModel reattaches and the navigation event fires again. SharedFlow with replay=0 prevents this.",
                            ),
                            QuizQuestion(
                                question = "What does SharingStarted.WhileSubscribed(5_000) do in stateIn?",
                                options = listOf(
                                    "It buffers 5000 values before dropping",
                                    "It keeps the upstream flow active for 5 seconds after the last subscriber disappears",
                                    "It limits the flow to 5000 subscribers",
                                    "It delays the first emission by 5 seconds",
                                ),
                                correctIndex = 1,
                                explanation = "WhileSubscribed(5_000) stops the upstream flow 5 seconds after the last collector stops. This survives config changes without restarting the network or database call.",
                            ),
                            QuizQuestion(
                                question = "Which SharedFlow overflow strategy should you use to preserve the latest values and drop the oldest when the buffer is full?",
                                options = listOf("BufferOverflow.SUSPEND", "BufferOverflow.DROP_LATEST", "BufferOverflow.DROP_OLDEST", "BufferOverflow.THROW"),
                                correctIndex = 2,
                                explanation = "DROP_OLDEST discards the oldest buffered value to make room for new ones, preserving the most recent data when the consumer is slow.",
                            ),
                        ),
                    ),
                ),
            ),
            hints = listOf(
                "Check replay and extraBufferCapacity when SharedFlow events are missed",
                "Use viewModelScope.launch to emit into a MutableSharedFlow",
            ),
            relatedTopics = listOf("StateFlow", "SharedFlow", "Hot Flows", "stateIn"),
        ),

        Challenge(
            id = "cat3_coroutines_expert",
            categoryId = "cat3",
            title = "Structured Concurrency",
            difficulty = Difficulty.EXPERT,
            theoryContent = """
                Structured concurrency is the principle that coroutines are organized in a parent-child hierarchy where the lifetime of child coroutines is bounded by their parent. A parent coroutine waits for all its children to complete before completing itself. If a child fails, the parent and all sibling coroutines are cancelled.

                This model prevents the common async pitfall of fire-and-forget coroutines that outlive their scope and continue running after their context (a Fragment, ViewModel, or use case) has been destroyed. Every coroutine must belong to a scope, and every scope has a CoroutineContext containing a Job, Dispatcher, ExceptionHandler, and CoroutineName.

                SupervisorJob changes the failure propagation: a child failure does NOT cancel the parent or siblings. Use SupervisorJob in scopes where you want individual operations to be independent:

                ```
                val supervisorScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
                supervisorScope.launch { riskyOperation() }
                ```

                coroutineScope and supervisorScope are scope functions for local structured concurrency inside a suspend function. coroutineScope propagates child failures upward; supervisorScope does not:

                ```
                suspend fun fetchAll(): Results = coroutineScope {
                    val a = async { fetchA() }
                    val b = async { fetchB() }
                    Results(a.await(), b.await())
                }
                ```

                CancellationException is special — it propagates cancellation but is not rethrown to the parent as an error. Never catch CancellationException without rethrowing it, or you will break cancellation:

                ```
                try {
                    suspendOperation()
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    handleError(e)
                }
                ```

                CoroutineExceptionHandler is a last-resort handler for unhandled exceptions in root coroutines (launched directly in a scope, not inside coroutineScope). It does not prevent the exception from cancelling the parent; it only handles uncaught exceptions after the cancellation propagates.
            """.trimIndent(),
            requirements = listOf(
                "Demonstrate how coroutineScope cancels all children when one fails",
                "Use SupervisorJob to isolate failures between independent operations",
                "Install a CoroutineExceptionHandler on a root coroutine scope",
                "Show correct CancellationException re-throw behavior",
                "Write a test verifying cancellation propagation with Job.cancel()",
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.UnitTest(
                        testClassName = "Cat3CoroutinesExpertTest",
                        codeStub = """
                            import kotlinx.coroutines.CoroutineExceptionHandler
                            import kotlinx.coroutines.CoroutineScope
                            import kotlinx.coroutines.Dispatchers
                            import kotlinx.coroutines.SupervisorJob
                            import kotlinx.coroutines.async
                            import kotlinx.coroutines.coroutineScope
                            import kotlinx.coroutines.launch
                            import kotlinx.coroutines.supervisorScope

                            // TODO: demonstrate coroutineScope cancelling all children when one fails
                            suspend fun fetchAllOrFail(): Pair<String, String> = coroutineScope {
                                val a = async { fetchA() }
                                val b = async { fetchB() }
                                // if fetchA() throws, fetchB() is cancelled too
                                Pair(a.await(), b.await())
                            }

                            // TODO: demonstrate SupervisorJob isolating failures between children
                            val supervisorScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

                            fun launchIndependent(block: suspend () -> Unit) {
                                supervisorScope.launch { block() }
                            }

                            // TODO: install CoroutineExceptionHandler on a root scope
                            val handler = CoroutineExceptionHandler { _, throwable ->
                                // handle uncaught exceptions
                            }

                            // TODO: show correct CancellationException re-throw behavior
                            suspend fun safeSuspend() {
                                try {
                                    // suspendable work
                                } catch (e: Exception) {
                                    if (e is kotlinx.coroutines.CancellationException) throw e
                                    // handle non-cancellation error
                                }
                            }
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "coroutineScope used",
                                pattern = "\\bcoroutineScope\\s*\\{",
                                hint = "Use coroutineScope { } to create a scope where a child failure cancels all siblings.",
                            ),
                            CodeValidationRule(
                                name = "SupervisorJob used",
                                pattern = "SupervisorJob\\s*\\(\\s*\\)",
                                hint = "Use SupervisorJob() in the CoroutineScope constructor so child failures do not cancel siblings.",
                            ),
                            CodeValidationRule(
                                name = "CoroutineExceptionHandler installed",
                                pattern = "CoroutineExceptionHandler",
                                hint = "Install a CoroutineExceptionHandler in the root CoroutineScope to handle uncaught exceptions.",
                            ),
                            CodeValidationRule(
                                name = "CancellationException re-thrown",
                                pattern = "is\\s+CancellationException.*throw|CancellationException.*rethrow",
                                hint = "Always re-throw CancellationException after catching Exception to preserve cooperative cancellation.",
                            ),
                            CodeValidationRule(
                                name = "async used for concurrent fetches",
                                pattern = "\\basync\\s*\\{",
                                hint = "Use async { } inside coroutineScope for concurrent operations whose results you need to combine.",
                            ),
                        ),
                    ),
                    ValidationType.Quiz(
                        questions = listOf(
                            QuizQuestion(
                                question = "What happens when a child coroutine throws an exception inside coroutineScope?",
                                options = listOf(
                                    "Only the failed child is cancelled; siblings continue",
                                    "The exception is silently swallowed",
                                    "The scope cancels all sibling coroutines and propagates the exception to the parent",
                                    "The CoroutineExceptionHandler intercepts it before siblings are affected",
                                ),
                                correctIndex = 2,
                                explanation = "coroutineScope uses a regular Job, so any child failure cancels all siblings and propagates the exception upward. Use supervisorScope to isolate failures.",
                            ),
                            QuizQuestion(
                                question = "Why must you never silently swallow CancellationException in a catch block?",
                                options = listOf(
                                    "It causes a memory leak",
                                    "It prevents the coroutine from completing normally",
                                    "It breaks cooperative cancellation — the coroutine continues running even after its scope is cancelled",
                                    "It causes an ANR on the main thread",
                                ),
                                correctIndex = 2,
                                explanation = "Swallowing CancellationException prevents the coroutine from honoring cancellation requests. The coroutine continues running past its intended lifetime, wasting resources.",
                            ),
                            QuizQuestion(
                                question = "Where does CoroutineExceptionHandler take effect?",
                                options = listOf(
                                    "In any coroutine that has the handler in its context",
                                    "Only in root coroutines launched directly in a scope (not inside coroutineScope or supervisorScope)",
                                    "In async blocks but not launch blocks",
                                    "Only in Dispatchers.IO coroutines",
                                ),
                                correctIndex = 1,
                                explanation = "CoroutineExceptionHandler only handles exceptions in root coroutines. Coroutines launched inside coroutineScope propagate exceptions to the parent instead of the handler.",
                            ),
                            QuizQuestion(
                                question = "What is the difference between Job and SupervisorJob?",
                                options = listOf(
                                    "SupervisorJob is faster because it skips exception propagation",
                                    "With a regular Job, a failed child cancels the parent and siblings; with SupervisorJob, children fail independently",
                                    "SupervisorJob auto-restarts failed children",
                                    "Job is for IO work; SupervisorJob is for CPU work",
                                ),
                                correctIndex = 1,
                                explanation = "SupervisorJob modifies failure semantics: child failures do not propagate to the parent or cancel sibling coroutines, enabling independent error handling per child.",
                            ),
                        ),
                    ),
                ),
            ),
            hints = listOf(
                "Use TestCoroutineScheduler and runTest from kotlinx-coroutines-test for unit tests",
                "Job.children lets you iterate active child coroutines in tests",
            ),
            relatedTopics = listOf("Structured Concurrency", "SupervisorJob", "CoroutineExceptionHandler", "CancellationException"),
        ),

        // ── JSON & Serialization ─────────────────────────────────────────────────

        Challenge(
            id = "cat3_json_junior",
            categoryId = "cat3",
            title = "kotlinx.serialization Basics",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                kotlinx.serialization is the Kotlin-first serialization library maintained by JetBrains. Unlike Gson and Moshi, it uses a Kotlin compiler plugin to generate serializers at compile time rather than at runtime via reflection, making it faster, null-safe, and compatible with Kotlin Multiplatform.

                To use it, apply the plugin and add the runtime dependency:

                ```
                plugins {
                    kotlin("plugin.serialization") version "1.9.0"
                }
                dependencies {
                    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")
                }
                ```

                Annotate your data classes with @Serializable and the library generates everything:

                ```
                @Serializable
                data class User(
                    val id: Int,
                    val name: String,
                    @SerialName("email_address") val email: String,
                    val role: String = "guest",
                )
                ```

                The @SerialName annotation maps the Kotlin field name to a different JSON key. Fields with default values are optional in deserialization. Use val for all fields — mutable classes are not required.

                Serialize and deserialize using the Json object:

                ```
                val json = Json { ignoreUnknownKeys = true }
                val jsonString = json.encodeToString(user)
                val parsed = json.decodeFromString<User>(jsonString)
                ```

                Configure the Json instance with ignoreUnknownKeys = true for forward-compatible APIs, prettyPrint = true for debugging, and isLenient = true to accept unquoted strings. Create a single Json instance and reuse it — construction is not free.
            """.trimIndent(),
            requirements = listOf(
                "Create a @Serializable data class with @SerialName annotations",
                "Serialize an instance to a JSON string",
                "Deserialize a JSON string back to the data class",
                "Configure the Json instance with ignoreUnknownKeys = true",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat3JsonJuniorTest",
                codeStub = """
                    import kotlinx.serialization.SerialName
                    import kotlinx.serialization.Serializable
                    import kotlinx.serialization.json.Json

                    // TODO: annotate with @Serializable
                    data class UserDto(
                        val id: Int,
                        val name: String,
                        // TODO: map "email_address" JSON key to this field using @SerialName
                        val email: String,
                        val role: String = "guest",
                    )

                    // TODO: create a Json instance with ignoreUnknownKeys = true
                    val json = Json {
                        ignoreUnknownKeys = true
                    }

                    fun serializeUser(user: UserDto): String {
                        // TODO: encode user to JSON string
                        return ""
                    }

                    fun deserializeUser(jsonString: String): UserDto {
                        // TODO: decode JSON string back to UserDto
                        TODO()
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "@Serializable annotation",
                        pattern = "@Serializable",
                        hint = "Annotate your data class with @Serializable so the compiler plugin generates the serializer.",
                    ),
                    CodeValidationRule(
                        name = "@SerialName annotation",
                        pattern = "@SerialName\\s*\\(",
                        hint = "Use @SerialName(\"email_address\") to map snake_case JSON keys to camelCase Kotlin field names.",
                    ),
                    CodeValidationRule(
                        name = "Json instance with ignoreUnknownKeys",
                        pattern = "ignoreUnknownKeys\\s*=\\s*true",
                        hint = "Set ignoreUnknownKeys = true on the Json instance to handle forward-compatible APIs that add new fields.",
                    ),
                    CodeValidationRule(
                        name = "encodeToString called",
                        pattern = "encodeToString\\s*\\(",
                        hint = "Call json.encodeToString(user) to serialize the data class to a JSON string.",
                    ),
                    CodeValidationRule(
                        name = "decodeFromString called",
                        pattern = "decodeFromString\\s*<",
                        hint = "Call json.decodeFromString<UserDto>(jsonString) to deserialize the JSON string back to the data class.",
                    ),
                ),
            ),
            hints = listOf(
                "Add the kotlin serialization plugin in the module's build.gradle.kts",
                "Use @SerialName to map snake_case JSON keys to camelCase Kotlin fields",
            ),
            relatedTopics = listOf("kotlinx.serialization", "JSON", "Data Classes"),
        ),

        Challenge(
            id = "cat3_json_intermediate",
            categoryId = "cat3",
            title = "Moshi Custom Adapters",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                Moshi is a modern JSON library for Android and Java developed by Square. It uses reflection or code generation (via moshi-kotlin-codegen) for serialization. While kotlinx.serialization is preferred for new KMP projects, Moshi remains widely used in Android codebases that predate KMP adoption.

                Custom JsonAdapters allow you to control how specific types serialize and deserialize. This is essential for types that do not map cleanly to JSON: sealed classes, enums with custom values, dates, and multi-format union types.

                A JsonAdapter is a pair of methods: fromJson reads from a JsonReader and toJson writes to a JsonWriter:

                ```
                class DateAdapter : JsonAdapter<Date>() {
                    private val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)

                    @FromJson
                    override fun fromJson(reader: JsonReader): Date? {
                        return if (reader.peek() == JsonReader.Token.NULL) {
                            reader.nextNull()
                        } else {
                            formatter.parse(reader.nextString())
                        }
                    }

                    @ToJson
                    override fun toJson(writer: JsonWriter, value: Date?) {
                        if (value == null) writer.nullValue()
                        else writer.value(formatter.format(value))
                    }
                }
                ```

                Register adapters when building the Moshi instance:

                ```
                val moshi = Moshi.Builder()
                    .add(DateAdapter())
                    .add(KotlinJsonAdapterFactory())
                    .build()
                ```

                For sealed classes, use the moshi-sealed library from the Slack/Square ecosystem, which adds a @JsonClass annotation to dispatch based on a discriminator field. PolymorphicJsonAdapterFactory handles simple polymorphism without external libraries. Register it with the base type, the discriminator field name, and subtypes.
            """.trimIndent(),
            requirements = listOf(
                "Write a custom JsonAdapter for a LocalDate field",
                "Register the adapter with Moshi.Builder",
                "Handle null values in both fromJson and toJson",
                "Test the adapter with a round-trip serialize/deserialize",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat3JsonIntermediateTest",
                codeStub = """
                    import com.squareup.moshi.FromJson
                    import com.squareup.moshi.JsonAdapter
                    import com.squareup.moshi.JsonReader
                    import com.squareup.moshi.JsonWriter
                    import com.squareup.moshi.Moshi
                    import com.squareup.moshi.ToJson
                    import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
                    import java.time.LocalDate
                    import java.time.format.DateTimeFormatter

                    class LocalDateAdapter : JsonAdapter<LocalDate>() {
                        private val formatter = DateTimeFormatter.ISO_LOCAL_DATE

                        @FromJson
                        override fun fromJson(reader: JsonReader): LocalDate? {
                            // TODO: check for NULL token, then parse nextString() with formatter
                            return null
                        }

                        @ToJson
                        override fun toJson(writer: JsonWriter, value: LocalDate?) {
                            // TODO: write nullValue() when null, otherwise write formatted string
                        }
                    }

                    // TODO: build a Moshi instance that registers LocalDateAdapter
                    val moshi: Moshi = Moshi.Builder()
                        // .add(LocalDateAdapter())
                        // .add(KotlinJsonAdapterFactory())
                        .build()
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "JsonAdapter subclass",
                        pattern = ":\\s*JsonAdapter<",
                        hint = "Extend JsonAdapter<LocalDate>() and implement fromJson and toJson.",
                    ),
                    CodeValidationRule(
                        name = "NULL token checked in fromJson",
                        pattern = "peek\\s*\\(\\s*\\).*NULL|JsonReader\\.Token\\.NULL",
                        hint = "Check reader.peek() == JsonReader.Token.NULL before calling nextString() to avoid a JsonDataException.",
                    ),
                    CodeValidationRule(
                        name = "nullValue written in toJson",
                        pattern = "writer\\.nullValue\\s*\\(\\s*\\)|nullValue\\s*\\(\\)",
                        hint = "Call writer.nullValue() when the value is null to write a JSON null token.",
                    ),
                    CodeValidationRule(
                        name = "Moshi.Builder with adapter",
                        pattern = "Moshi\\.Builder\\s*\\(\\s*\\)",
                        hint = "Create the Moshi instance with Moshi.Builder().add(LocalDateAdapter()).add(KotlinJsonAdapterFactory()).build().",
                    ),
                    CodeValidationRule(
                        name = "KotlinJsonAdapterFactory added",
                        pattern = "KotlinJsonAdapterFactory",
                        hint = "Add KotlinJsonAdapterFactory() last in the Moshi builder chain to support Kotlin default values and null safety.",
                    ),
                ),
            ),
            hints = listOf(
                "Always check reader.peek() for NULL before calling nextString() to avoid JsonDataException",
                "Add KotlinJsonAdapterFactory last in the builder chain to handle Kotlin defaults",
            ),
            relatedTopics = listOf("Moshi", "JSON Adapters", "Serialization"),
        ),

        Challenge(
            id = "cat3_json_advanced",
            categoryId = "cat3",
            title = "Library Migration",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                Migrating from Gson to kotlinx.serialization or Moshi in a large codebase is a common task as projects modernize. Each library has behavioral differences that can silently change app behavior if not handled carefully during migration.

                Gson differences: Gson uses reflection by default and does not require annotations. It serializes null fields by default. It uses Java type tokens for generics. Non-null Kotlin properties can receive null values from JSON without throwing, breaking null safety.

                kotlinx.serialization differences: The compiler plugin enforces null safety — a non-null field without a JSON key throws SerializationException. Fields with default values are optional. The library is KMP-compatible. Gson-specific patterns like @SerializedName become @SerialName, and GsonBuilder configuration becomes the Json DSL.

                Migration strategy: identify all Gson usages with grep searching for @SerializedName, Gson(), GsonBuilder, fromJson, toJson. Add the kotlinx.serialization plugin and dependency. Annotate models incrementally — start with leaf models (no nested custom types). Replace Gson instances with Json instances in repositories and network adapters. Run the full test suite after each batch of model migrations. Handle edge cases: anonymous classes, TypeToken generics, custom TypeAdapters.

                Retrofit converters must also change from GsonConverterFactory to a kotlinx.serialization converter:

                ```
                // Before
                Retrofit.Builder().addConverterFactory(GsonConverterFactory.create())
                // After
                Retrofit.Builder().addConverterFactory(
                    Json { ignoreUnknownKeys = true }
                        .asConverterFactory("application/json".toMediaType())
                )
                ```

                Common pitfalls: Gson silently ignores unknown keys but kotlinx.serialization throws by default — set ignoreUnknownKeys = true. Gson handles unquoted values leniently — kotlinx.serialization does not unless isLenient = true.
            """.trimIndent(),
            requirements = listOf(
                "Migrate a Gson-annotated model class to kotlinx.serialization",
                "Replace the Retrofit GsonConverterFactory with a kotlinx.serialization converter",
                "Ensure ignoreUnknownKeys is set to maintain forward compatibility",
                "Update unit tests to use the new serialization library",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat3JsonAdvancedTest",
                codeStub = """
                    // BEFORE (Gson)
                    // import com.google.gson.annotations.SerializedName
                    // data class ProductDto(
                    //     val id: Int,
                    //     val title: String,
                    //     @SerializedName("unit_price") val unitPrice: Double,
                    // )

                    // TODO: migrate to kotlinx.serialization
                    import kotlinx.serialization.SerialName
                    import kotlinx.serialization.Serializable
                    import kotlinx.serialization.json.Json
                    import okhttp3.MediaType.Companion.toMediaType
                    import retrofit2.Retrofit
                    import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory

                    @Serializable
                    data class ProductDto(
                        val id: Int,
                        val title: String,
                        // TODO: use @SerialName to map "unit_price"
                        val unitPrice: Double,
                    )

                    // TODO: build a Retrofit instance using the kotlinx.serialization converter
                    //       instead of GsonConverterFactory
                    fun buildRetrofit(baseUrl: String): Retrofit {
                        val json = Json { ignoreUnknownKeys = true }
                        return Retrofit.Builder()
                            .baseUrl(baseUrl)
                            // TODO: replace GsonConverterFactory with json.asConverterFactory(...)
                            .build()
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "@Serializable replaces Gson model",
                        pattern = "@Serializable",
                        hint = "Add @Serializable to the data class to replace Gson's reflection-based serialization.",
                    ),
                    CodeValidationRule(
                        name = "@SerialName replaces @SerializedName",
                        pattern = "@SerialName\\s*\\(",
                        hint = "Replace @SerializedName(\"unit_price\") with @SerialName(\"unit_price\") from kotlinx.serialization.",
                    ),
                    CodeValidationRule(
                        name = "Json configured with ignoreUnknownKeys",
                        pattern = "ignoreUnknownKeys\\s*=\\s*true",
                        hint = "Set ignoreUnknownKeys = true to maintain forward compatibility, mirroring Gson's default lenient behavior.",
                    ),
                    CodeValidationRule(
                        name = "asConverterFactory used for Retrofit",
                        pattern = "asConverterFactory\\s*\\(",
                        hint = "Use json.asConverterFactory(\"application/json\".toMediaType()) to replace GsonConverterFactory in the Retrofit builder.",
                    ),
                    CodeValidationRule(
                        name = "GsonConverterFactory removed",
                        pattern = "GsonConverterFactory",
                        required = false,
                        hint = "Remove GsonConverterFactory.create() once the kotlinx.serialization converter is in place.",
                    ),
                ),
            ),
            hints = listOf(
                "Use kotlinx-serialization-json-okio for streaming serialization with OkHttp",
                "Check for Gson TypeToken usages and replace with reified inline type parameters",
            ),
            relatedTopics = listOf("Gson", "kotlinx.serialization", "Migration", "Retrofit"),
        ),

        Challenge(
            id = "cat3_json_expert",
            categoryId = "cat3",
            title = "Serialization Performance",
            difficulty = Difficulty.EXPERT,
            theoryContent = """
                Serialization performance matters in high-throughput scenarios: paginated lists, WebSocket message streams, and offline-first sync engines. At scale, the choice of library, configuration, and parsing strategy significantly impacts frame rate and battery consumption.

                Benchmark findings across libraries (approximate, measured on Pixel 6): Gson is the slowest due to reflection with no null safety. Moshi with KotlinJsonAdapterFactory is moderate and reflection-based. Moshi with codegen is faster using compile-time adapters. kotlinx.serialization is fastest for most models and KMP-compatible. Manual JsonReader and JsonWriter usage is the fastest possible but brittle.

                Streaming vs. DOM parsing: Gson's JsonReader and Moshi's JsonReader parse token by token without loading the entire document into memory. This matters for responses larger than a few MB. kotlinx.serialization uses a buffered approach internally but handles most real-world payloads well.

                For large list payloads, avoid decoding the entire response into a List<T>. Instead, stream individual objects using Moshi's JsonAdapter.fromJson(BufferedSource) with OkHttp's response body:

                ```
                val adapter = moshi.adapter(Item::class.java)
                response.body()?.source()?.use { source ->
                    val reader = JsonReader.of(source)
                    reader.beginArray()
                    while (reader.hasNext()) {
                        val item = adapter.fromJson(reader)
                        channel.send(item)
                    }
                    reader.endArray()
                }
                ```

                Caching serializers: both kotlinx.serialization and Moshi have per-type adapter lookup overhead. Cache Moshi's JsonAdapter and kotlinx.serialization's KSerializer at the class level rather than requesting them on every call.

                Profiling: use Android Studio's CPU profiler with the System Trace method to identify serialization hot spots. Look for time spent in fromJson, encodeToString, or reflection calls. Even 5ms of serialization on the main thread causes jank at 60fps.
            """.trimIndent(),
            requirements = listOf(
                "Benchmark Gson vs kotlinx.serialization for a 1000-item list",
                "Implement streaming JSON parsing for a large response body",
                "Cache JsonAdapter instances at the class level",
                "Profile serialization time and document results",
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.Quiz(
                        questions = listOf(
                            QuizQuestion(
                                question = "Why is Gson generally slower than Moshi with codegen for serialization?",
                                options = listOf(
                                    "Gson does not support Kotlin data classes",
                                    "Gson uses runtime reflection to discover fields, while Moshi codegen generates adapters at compile time",
                                    "Gson always performs DOM parsing, never streaming",
                                    "Moshi uses hardware acceleration for JSON parsing",
                                ),
                                correctIndex = 1,
                                explanation = "Gson discovers fields via reflection at runtime on every deserialization, incurring JVM reflection overhead. Moshi codegen produces concrete adapter classes at compile time, eliminating that cost.",
                            ),
                            QuizQuestion(
                                question = "What is the primary advantage of streaming JSON parsing over full DOM parsing?",
                                options = listOf(
                                    "Streaming is always faster for small payloads",
                                    "Streaming avoids loading the entire document into memory, enabling processing of arbitrarily large responses",
                                    "Streaming supports more JSON features than DOM parsing",
                                    "Streaming works only with Moshi, not kotlinx.serialization",
                                ),
                                correctIndex = 1,
                                explanation = "Streaming parsers (JsonReader) process one token at a time without building an in-memory tree, making them suitable for large datasets where memory is constrained.",
                            ),
                            QuizQuestion(
                                question = "Where should you cache Moshi JsonAdapter instances for best performance?",
                                options = listOf(
                                    "Inside each function call that needs serialization",
                                    "In a companion object or class-level property, created once",
                                    "In Application.onCreate to pre-warm the cache",
                                    "In a lazy delegate on the ViewModel",
                                ),
                                correctIndex = 1,
                                explanation = "JsonAdapter lookup involves type matching inside the Moshi registry. Caching the adapter at the class level ensures the lookup happens only once, eliminating per-call overhead.",
                            ),
                            QuizQuestion(
                                question = "Which Android Studio tool is best suited for identifying serialization performance hot spots?",
                                options = listOf("Layout Inspector", "Memory Profiler", "CPU Profiler with System Trace", "Network Inspector"),
                                correctIndex = 2,
                                explanation = "The CPU Profiler with System Trace mode shows method-level timing, making it possible to identify serialization calls that block the main thread or consume excessive CPU time.",
                            ),
                        ),
                    ),
                    ValidationType.Checklist(
                        items = listOf(
                            ChecklistItem(
                                description = "JsonAdapter or KSerializer is cached at the class level, not recreated per call",
                                hint = "Declare the adapter as a companion object val or top-level val to ensure it is created only once",
                            ),
                            ChecklistItem(
                                description = "Large list responses are parsed with streaming (JsonReader) rather than full deserialization",
                                hint = "Use JsonReader.beginArray() / hasNext() / endArray() to process items one by one without building the full list in memory",
                            ),
                            ChecklistItem(
                                description = "Serialization benchmarks are run off the main thread and results are documented",
                                hint = "Use Jetpack Microbenchmark or a simple System.nanoTime() loop to measure throughput of 1000 items",
                            ),
                        ),
                    ),
                ),
            ),
            hints = listOf(
                "Use the Jetpack Microbenchmark library for reliable performance measurements",
                "Avoid calling Moshi.adapter() repeatedly — each call traverses the adapter chain",
            ),
            relatedTopics = listOf("Performance", "JSON Parsing", "Streaming", "Benchmarking"),
        ),

        // ── Networking ───────────────────────────────────────────────────────────

        Challenge(
            id = "cat3_network_junior",
            categoryId = "cat3",
            title = "Retrofit with Coroutines",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                Retrofit is the de facto HTTP client library for Android. It turns HTTP API declarations into Kotlin interfaces, hiding the boilerplate of URL building, request serialization, and response parsing. Combined with coroutines, it provides clean, sequential-looking async network code.

                Define your API as a Kotlin interface using Retrofit annotations:

                ```
                interface UserApi {
                    @GET("users/{id}")
                    suspend fun getUser(@Path("id") userId: Int): UserDto

                    @POST("users")
                    suspend fun createUser(@Body request: CreateUserRequest): UserDto

                    @GET("users")
                    suspend fun listUsers(@Query("page") page: Int): List<UserDto>
                }
                ```

                Build a Retrofit instance once (singleton via Hilt) and create the API interface:

                ```
                val retrofit = Retrofit.Builder()
                    .baseUrl("https://api.example.com/")
                    .addConverterFactory(
                        Json { ignoreUnknownKeys = true }
                            .asConverterFactory("application/json".toMediaType())
                    )
                    .client(okHttpClient)
                    .build()

                val userApi: UserApi = retrofit.create(UserApi::class.java)
                ```

                Suspend functions in Retrofit interfaces are supported natively since Retrofit 2.6. The coroutine suspends while the network call is in progress and resumes on the calling dispatcher when the response arrives.

                Wrap calls in a try/catch or use a safeApiCall wrapper to handle HttpException (4xx/5xx), IOException (network failures), and SerializationException (malformed JSON):

                ```
                suspend fun <T> safeApiCall(call: suspend () -> T): Result<T> = try {
                    Result.success(call())
                } catch (e: HttpException) {
                    Result.failure(e)
                } catch (e: IOException) {
                    Result.failure(e)
                }
                ```
            """.trimIndent(),
            requirements = listOf(
                "Define a Retrofit interface with at least GET and POST suspend functions",
                "Build a Retrofit instance with a kotlinx.serialization converter",
                "Call the API from a repository and return Result<T>",
                "Handle HttpException and IOException separately",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat3NetworkJuniorTest",
                codeStub = """
                    import kotlinx.serialization.Serializable
                    import retrofit2.http.Body
                    import retrofit2.http.GET
                    import retrofit2.http.POST
                    import retrofit2.http.Path
                    import retrofit2.http.Query
                    import java.io.IOException

                    @Serializable
                    data class UserDto(val id: Int, val name: String, val email: String)

                    @Serializable
                    data class CreateUserRequest(val name: String, val email: String)

                    // TODO: define the Retrofit API interface with suspend functions
                    interface UserApi {
                        @GET("users/{id}")
                        suspend fun getUser(@Path("id") userId: Int): UserDto

                        @POST("users")
                        suspend fun createUser(@Body request: CreateUserRequest): UserDto

                        @GET("users")
                        suspend fun listUsers(@Query("page") page: Int): List<UserDto>
                    }

                    // TODO: implement the repository calling UserApi and returning Result<T>
                    class UserRepository(private val api: UserApi) {

                        suspend fun fetchUser(id: Int): Result<UserDto> {
                            return try {
                                Result.success(api.getUser(id))
                            } catch (e: retrofit2.HttpException) {
                                Result.failure(e)
                            } catch (e: IOException) {
                                Result.failure(e)
                            }
                        }
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "Retrofit interface with suspend functions",
                        pattern = "suspend\\s+fun\\s+\\w+\\s*\\(",
                        hint = "Declare API methods as suspend functions so Retrofit integrates natively with coroutines.",
                    ),
                    CodeValidationRule(
                        name = "@GET annotation",
                        pattern = "@GET\\s*\\(",
                        hint = "Annotate GET requests with @GET(\"path\"), using @Path for path parameters and @Query for query parameters.",
                    ),
                    CodeValidationRule(
                        name = "@POST annotation",
                        pattern = "@POST\\s*\\(",
                        hint = "Annotate POST requests with @POST(\"path\") and @Body to send the request payload.",
                    ),
                    CodeValidationRule(
                        name = "HttpException caught",
                        pattern = "HttpException",
                        hint = "Catch retrofit2.HttpException to handle 4xx and 5xx error responses from the server.",
                    ),
                    CodeValidationRule(
                        name = "IOException caught",
                        pattern = "IOException",
                        hint = "Catch java.io.IOException to handle network failures such as no connection or timeout.",
                    ),
                    CodeValidationRule(
                        name = "Result<T> returned",
                        pattern = "Result\\.success|Result\\.failure",
                        hint = "Wrap the API result in Result.success() or Result.failure() so callers can handle success and error uniformly.",
                    ),
                ),
            ),
            hints = listOf(
                "Use MockWebServer from OkHttp in tests to simulate server responses",
                "Never call Retrofit APIs from the main thread — always wrap in withContext(Dispatchers.IO)",
            ),
            relatedTopics = listOf("Retrofit", "Coroutines", "HTTP", "REST"),
        ),

        Challenge(
            id = "cat3_network_intermediate",
            categoryId = "cat3",
            title = "OkHttp Interceptors",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                OkHttp interceptors are a powerful mechanism to observe, modify, and short-circuit HTTP calls. They form a chain: each interceptor calls chain.proceed(request) to pass the request to the next interceptor or the actual network, and then processes the response on the way back.

                There are two types of interceptors in OkHttp: application interceptors and network interceptors. Application interceptors are added via addInterceptor() and run once per logical call. They see the original request and final response and can short-circuit without touching the network. Network interceptors are added via addNetworkInterceptor() and run once per actual network call, including redirects and retries.

                An authentication interceptor adds an Authorization header to every request:

                ```
                class AuthInterceptor(private val tokenProvider: TokenProvider) : Interceptor {
                    override fun intercept(chain: Interceptor.Chain): Response {
                        val request = chain.request().newBuilder()
                            .addHeader("Authorization", "Bearer ${'$'}{tokenProvider.getToken()}")
                            .build()
                        return chain.proceed(request)
                    }
                }
                ```

                A logging interceptor records request and response details. The OkHttp HttpLoggingInterceptor handles this well for debugging but must be disabled in release builds to avoid leaking sensitive headers.

                A retry interceptor retries failed requests with exponential backoff. Always call response.close() before retrying to release the connection back to the pool. Failing to do so leaks connections and eventually exhausts the connection pool.
            """.trimIndent(),
            requirements = listOf(
                "Implement an AuthInterceptor that adds a Bearer token to every request",
                "Implement a RetryInterceptor with exponential backoff for 5xx responses",
                "Add both interceptors to OkHttpClient.Builder",
                "Verify interceptor behavior with MockWebServer and OkHttp's RecordedRequest",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat3NetworkIntermediateTest",
                codeStub = """
                    import okhttp3.Interceptor
                    import okhttp3.OkHttpClient
                    import okhttp3.Response
                    import kotlin.math.pow

                    interface TokenProvider {
                        fun getToken(): String
                    }

                    // TODO: implement the auth interceptor that injects a Bearer token
                    class AuthInterceptor(private val tokenProvider: TokenProvider) : Interceptor {
                        override fun intercept(chain: Interceptor.Chain): Response {
                            val request = chain.request().newBuilder()
                                .addHeader("Authorization", "Bearer ${'$'}{tokenProvider.getToken()}")
                                .build()
                            return chain.proceed(request)
                        }
                    }

                    // TODO: implement the retry interceptor with exponential backoff for 5xx responses
                    class RetryInterceptor(private val maxRetries: Int = 3) : Interceptor {
                        override fun intercept(chain: Interceptor.Chain): Response {
                            var response = chain.proceed(chain.request())
                            var attempt = 0
                            while (!response.isSuccessful && response.code in 500..599 && attempt < maxRetries) {
                                response.close()
                                val delayMs = (2.0.pow(attempt) * 1000).toLong()
                                Thread.sleep(delayMs)
                                response = chain.proceed(chain.request())
                                attempt++
                            }
                            return response
                        }
                    }

                    // TODO: build OkHttpClient with both interceptors
                    fun buildOkHttpClient(tokenProvider: TokenProvider): OkHttpClient =
                        OkHttpClient.Builder()
                            // .addInterceptor(AuthInterceptor(tokenProvider))
                            // .addInterceptor(RetryInterceptor())
                            .build()
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "Interceptor interface implemented",
                        pattern = ":\\s*Interceptor",
                        hint = "Implement the okhttp3.Interceptor interface and override the intercept(chain) method.",
                    ),
                    CodeValidationRule(
                        name = "Authorization header added",
                        pattern = "addHeader\\s*\\(\\s*[\"']Authorization[\"']",
                        hint = "Add the Authorization header with addHeader(\"Authorization\", \"Bearer ${'$'}{token}\") on the request builder.",
                    ),
                    CodeValidationRule(
                        name = "chain.proceed called",
                        pattern = "chain\\.proceed\\s*\\(",
                        hint = "Always call chain.proceed(request) to pass the (possibly modified) request to the next interceptor or network.",
                    ),
                    CodeValidationRule(
                        name = "5xx retry logic",
                        pattern = "response\\.code.*500|500.*response\\.code|in\\s+500\\.\\.",
                        hint = "Check response.code in 500..599 to identify server errors that warrant a retry.",
                    ),
                    CodeValidationRule(
                        name = "response.close before retry",
                        pattern = "response\\.close\\s*\\(\\s*\\)",
                        hint = "Call response.close() before retrying to release the connection back to the pool and avoid a connection leak.",
                    ),
                ),
            ),
            hints = listOf(
                "Use addInterceptor for auth (application interceptor) and addNetworkInterceptor for logging",
                "Call response.close() before retrying to avoid leaking the response body",
            ),
            relatedTopics = listOf("OkHttp", "Interceptors", "Authentication", "Retry Logic"),
        ),

        Challenge(
            id = "cat3_network_advanced",
            categoryId = "cat3",
            title = "HTTP Caching and Pinning",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                HTTP caching reduces latency, saves bandwidth, and improves offline resilience. OkHttp implements the full HTTP caching spec, honoring Cache-Control, ETag, Last-Modified, and Vary headers automatically when a Cache instance is configured.

                Configure caching by providing a Cache to OkHttpClient:

                ```
                val cacheDir = File(context.cacheDir, "http_cache")
                val cache = Cache(cacheDir, maxSize = 50L * 1024 * 1024)
                val client = OkHttpClient.Builder()
                    .cache(cache)
                    .build()
                ```

                For APIs that do not send cache headers, you can force caching with a network interceptor that adds Cache-Control to the response.

                Certificate pinning protects against man-in-the-middle attacks by validating that the server's certificate matches a known pin. OkHttp provides CertificatePinner:

                ```
                val pinner = CertificatePinner.Builder()
                    .add("api.example.com", "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
                    .add("api.example.com", "sha256/BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB=")
                    .build()

                val client = OkHttpClient.Builder()
                    .certificatePinner(pinner)
                    .build()
                ```

                Always pin at least two certificates (current and backup) to allow rotation without forcing an app update. Extract the SHA-256 pin from the certificate using openssl or from the SSLPeerUnverifiedException message that OkHttp throws when pinning is incorrect.

                Offline-first strategy: combine HTTP caching with a Room database. The network layer writes responses to Room via a repository. The UI reads from Room. A background WorkManager task refreshes the cache periodically. This pattern survives network failures gracefully and provides instant data on cold start.
            """.trimIndent(),
            requirements = listOf(
                "Configure an OkHttp Cache with a 50MB limit",
                "Add a network interceptor to inject Cache-Control headers for non-caching APIs",
                "Configure CertificatePinner with two pins for the API host",
                "Test cache behavior with MockWebServer using cached and non-cached responses",
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.UnitTest(
                        testClassName = "Cat3NetworkAdvancedTest",
                        codeStub = """
                            import android.content.Context
                            import okhttp3.Cache
                            import okhttp3.CertificatePinner
                            import okhttp3.Interceptor
                            import okhttp3.OkHttpClient
                            import okhttp3.Response
                            import java.io.File

                            // TODO: configure OkHttp cache with 50MB limit
                            fun buildCache(context: Context): Cache {
                                val cacheDir = File(context.cacheDir, "http_cache")
                                return Cache(cacheDir, maxSize = 50L * 1024 * 1024)
                            }

                            // TODO: implement a network interceptor that injects Cache-Control headers
                            class CacheControlInterceptor : Interceptor {
                                override fun intercept(chain: Interceptor.Chain): Response {
                                    val response = chain.proceed(chain.request())
                                    return response.newBuilder()
                                        // TODO: add Cache-Control: max-age=60 header
                                        .build()
                                }
                            }

                            // TODO: configure CertificatePinner with a primary and backup pin
                            val certificatePinner = CertificatePinner.Builder()
                                // .add("api.example.com", "sha256/PRIMARY_PIN_HERE=")
                                // .add("api.example.com", "sha256/BACKUP_PIN_HERE=")
                                .build()

                            // TODO: build OkHttpClient with cache, caching interceptor, and certificate pinner
                            fun buildOkHttpClient(context: Context): OkHttpClient =
                                OkHttpClient.Builder()
                                    .cache(buildCache(context))
                                    .addNetworkInterceptor(CacheControlInterceptor())
                                    .certificatePinner(certificatePinner)
                                    .build()
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "Cache configured with 50MB limit",
                                pattern = "Cache\\s*\\([^)]*50[_\\s]*\\*[^)]*1024",
                                hint = "Create Cache(cacheDir, maxSize = 50L * 1024 * 1024) and attach it to OkHttpClient.Builder().cache(...).",
                            ),
                            CodeValidationRule(
                                name = "Network interceptor for Cache-Control",
                                pattern = "addNetworkInterceptor\\s*\\(",
                                hint = "Use addNetworkInterceptor() (not addInterceptor()) so the Cache-Control header is applied to the actual network response.",
                            ),
                            CodeValidationRule(
                                name = "Cache-Control header injected",
                                pattern = "Cache-Control|cache-control",
                                hint = "Add the Cache-Control response header (e.g., max-age=60) inside the network interceptor.",
                            ),
                            CodeValidationRule(
                                name = "CertificatePinner configured",
                                pattern = "CertificatePinner\\.Builder\\s*\\(\\s*\\)",
                                hint = "Build a CertificatePinner with at least two SHA-256 pins and attach it to OkHttpClient.Builder().certificatePinner(...).",
                            ),
                            CodeValidationRule(
                                name = "Two pins added for rotation",
                                pattern = "\\.add\\s*\\(\\s*[\"'][^\"']+[\"']\\s*,\\s*[\"']sha256/",
                                hint = "Add both a primary and a backup pin to allow certificate rotation without forcing an immediate app update.",
                            ),
                        ),
                    ),
                    ValidationType.Quiz(
                        questions = listOf(
                            QuizQuestion(
                                question = "Why should you always configure at least two certificate pins?",
                                options = listOf(
                                    "Two pins provide stronger encryption than one",
                                    "One pin is for HTTP and one for HTTPS",
                                    "To allow certificate rotation — when the primary expires, the backup prevents a forced app update",
                                    "OkHttp requires exactly two pins to enable certificate pinning",
                                ),
                                correctIndex = 2,
                                explanation = "With a single pin, rotating the server certificate breaks all pinned app versions in production. A backup pin allows the server to rotate to the backup while you release a new app version with updated pins.",
                            ),
                            QuizQuestion(
                                question = "Which HTTP header does OkHttp's cache primarily use to determine if a cached response is still valid?",
                                options = listOf("Authorization", "Content-Type", "Cache-Control", "Accept-Encoding"),
                                correctIndex = 2,
                                explanation = "The Cache-Control header (max-age, no-cache, no-store) is the primary signal OkHttp's cache uses to determine freshness. ETag and Last-Modified are used for conditional requests.",
                            ),
                            QuizQuestion(
                                question = "What is the difference between addInterceptor and addNetworkInterceptor when applying a Cache-Control override?",
                                options = listOf(
                                    "addInterceptor runs before the cache check; addNetworkInterceptor runs after the cache check and only for actual network calls",
                                    "addInterceptor is for response headers; addNetworkInterceptor is for request headers",
                                    "They are interchangeable for caching purposes",
                                    "addNetworkInterceptor runs before addInterceptor in the chain",
                                ),
                                correctIndex = 0,
                                explanation = "Application interceptors (addInterceptor) run before the cache is consulted. Network interceptors (addNetworkInterceptor) run only when an actual network request is made, which is needed to override Cache-Control on the actual response from the server.",
                            ),
                        ),
                    ),
                ),
            ),
            hints = listOf(
                "Generate SHA-256 pins with openssl s_client then pipe through openssl x509, openssl pkey, openssl dgst, and base64",
                "Use CacheControl.FORCE_NETWORK to bypass cache for pull-to-refresh scenarios",
            ),
            relatedTopics = listOf("HTTP Caching", "Certificate Pinning", "OkHttp", "Security"),
        ),

        Challenge(
            id = "cat3_network_expert",
            categoryId = "cat3",
            title = "Network Optimization",
            difficulty = Difficulty.EXPERT,
            theoryContent = """
                Expert-level network optimization encompasses connection management, request batching, compression, protocol selection, and graceful degradation under poor connectivity. These techniques separate apps that work well on 3G from those that only work on Wi-Fi.

                Connection pooling: OkHttp maintains a connection pool (default: 5 idle connections, 5-minute keep-alive). For apps that make many concurrent requests to the same host, tune the pool:

                ```
                val connectionPool = ConnectionPool(
                    maxIdleConnections = 10,
                    keepAliveDuration = 10,
                    timeUnit = TimeUnit.MINUTES,
                )
                val client = OkHttpClient.Builder()
                    .connectionPool(connectionPool)
                    .build()
                ```

                HTTP/2 multiplexing allows multiple requests over a single TCP connection, dramatically reducing latency for concurrent API calls. OkHttp supports HTTP/2 automatically when the server supports it. Verify with okhttp3.Protocol.HTTP_2 in the response.

                GZIP compression: OkHttp automatically accepts gzip-encoded responses by adding Accept-Encoding: gzip by default. For request bodies, explicitly compress with GzipRequestInterceptor when posting large JSON payloads.

                Request coalescing: when multiple parts of the app request the same resource simultaneously, use a single in-flight request and share the result. Implement with a ConcurrentHashMap tracking active Deferred values.

                Adaptive timeout strategy: adjust timeouts based on network quality detected via ConnectivityManager and NetworkCapabilities. Use short timeouts on fast Wi-Fi and longer timeouts on cellular to balance responsiveness against premature failures.

                Graceful degradation: implement a NetworkMonitor using ConnectivityManager.registerNetworkCallback to detect connectivity changes. Expose connectivity state as a Flow and pause non-critical requests when offline, resuming them automatically when connectivity is restored.
            """.trimIndent(),
            requirements = listOf(
                "Configure a custom ConnectionPool with tuned parameters",
                "Implement request coalescing for duplicate concurrent requests",
                "Add a NetworkMonitor that exposes connectivity as a StateFlow",
                "Implement adaptive timeouts based on network type (WiFi vs cellular)",
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.Quiz(
                        questions = listOf(
                            QuizQuestion(
                                question = "What is the primary benefit of HTTP/2 multiplexing over HTTP/1.1 for Android apps?",
                                options = listOf(
                                    "HTTP/2 uses stronger encryption than HTTP/1.1",
                                    "Multiple requests can share a single TCP connection, eliminating head-of-line blocking and reducing connection overhead",
                                    "HTTP/2 compresses headers using gzip, reducing payload size",
                                    "HTTP/2 is supported on all Android versions from API 1",
                                ),
                                correctIndex = 1,
                                explanation = "HTTP/2 multiplexing allows concurrent requests over one connection, eliminating the need to open multiple TCP connections per host and reducing latency significantly.",
                            ),
                            QuizQuestion(
                                question = "What problem does request coalescing solve?",
                                options = listOf(
                                    "It prevents duplicate data in the local cache",
                                    "It ensures only one network request is in-flight for a given resource at a time, preventing N identical requests from N simultaneous callers",
                                    "It compresses multiple small requests into a single larger batch request",
                                    "It retries failed requests automatically",
                                ),
                                correctIndex = 1,
                                explanation = "Without coalescing, if three UI components request the same user profile simultaneously, three network calls are made. Coalescing ensures only one call is made and all three callers share the result.",
                            ),
                            QuizQuestion(
                                question = "Which API do you use to observe network connectivity changes reactively in a modern Android app?",
                                options = listOf(
                                    "BroadcastReceiver with CONNECTIVITY_ACTION intent",
                                    "ConnectivityManager.registerNetworkCallback with a NetworkCallback",
                                    "WifiManager.startScan() polled periodically",
                                    "NetworkInfo.isConnected() checked on a background thread",
                                ),
                                correctIndex = 1,
                                explanation = "registerNetworkCallback is the modern API for reactive network monitoring. CONNECTIVITY_ACTION broadcast was deprecated in API 28. NetworkInfo is deprecated in API 29.",
                            ),
                            QuizQuestion(
                                question = "How does OkHttp handle GZIP compression for response bodies by default?",
                                options = listOf(
                                    "GZIP is disabled by default and must be explicitly enabled with a network interceptor",
                                    "OkHttp automatically adds Accept-Encoding: gzip to requests and transparently decompresses gzip responses",
                                    "GZIP is only enabled when the response is larger than 1MB",
                                    "GZIP requires a separate OkHttp plugin dependency",
                                ),
                                correctIndex = 1,
                                explanation = "OkHttp automatically handles GZIP: it adds the Accept-Encoding: gzip header to every request and transparently decompresses the response body, so callers receive the raw uncompressed data.",
                            ),
                        ),
                    ),
                    ValidationType.Checklist(
                        items = listOf(
                            ChecklistItem(
                                description = "OkHttpClient uses a custom ConnectionPool with maxIdleConnections >= 10",
                                hint = "Instantiate ConnectionPool(maxIdleConnections = 10, keepAliveDuration = 10, TimeUnit.MINUTES) and pass it to OkHttpClient.Builder().connectionPool()",
                            ),
                            ChecklistItem(
                                description = "NetworkMonitor exposes connectivity state as StateFlow<Boolean>",
                                hint = "Use ConnectivityManager.registerNetworkCallback inside a callbackFlow and convert to StateFlow with stateIn(WhileSubscribed(5000))",
                            ),
                            ChecklistItem(
                                description = "Request coalescing prevents duplicate concurrent requests for the same URL",
                                hint = "Use ConcurrentHashMap<String, Deferred<T>> to track in-flight requests; new callers await the existing Deferred rather than starting a new request",
                            ),
                            ChecklistItem(
                                description = "Timeouts are adjusted based on NetworkCapabilities (TRANSPORT_WIFI vs TRANSPORT_CELLULAR)",
                                hint = "Query NetworkCapabilities.hasTransport() in the OkHttpClient factory and build separate clients with different connectTimeout and readTimeout values",
                            ),
                        ),
                    ),
                ),
            ),
            hints = listOf(
                "Use callbackFlow to bridge ConnectivityManager.NetworkCallback into a Kotlin Flow",
                "Inspect HTTP/2 usage in debug builds by logging response.protocol()",
            ),
            relatedTopics = listOf("Network Optimization", "Connection Pooling", "HTTP/2", "Connectivity"),
        ),
    ),
)
