package com.caiosilva.skillforge.feature.challenges.registry

import com.caiosilva.skillforge.core.model.Category
import com.caiosilva.skillforge.core.model.Challenge
import com.caiosilva.skillforge.core.model.ChecklistItem
import com.caiosilva.skillforge.core.model.Difficulty
import com.caiosilva.skillforge.core.model.QuizQuestion
import com.caiosilva.skillforge.core.model.ValidationType

internal fun buildCategory3Full(): Category = Category(
    id = "cat3",
    title = "Business Logic & Networking",
    description = "Coroutines, Flow, serialization, networking with Retrofit and OkHttp.",
    iconName = "business_logic",
    challenges = listOf(
        // ─────────────────────────────────────────────────────────────────────
        // 3.1 Background Tasks
        // ─────────────────────────────────────────────────────────────────────
        Challenge(
            id = "cat3_bg_junior",
            categoryId = "cat3",
            title = "Coroutine in ViewModel",
            difficulty = Difficulty.JUNIOR,
            theoryContent ="""
                Kotlin coroutines are a concurrency design pattern that you can use on Android to simplify code that executes asynchronously. A coroutine is a suspendable computation — it can suspend its execution at certain points and resume later without blocking a thread. This makes them far more efficient than traditional thread-based approaches.

                The `viewModelScope` is a `CoroutineScope` provided by the `androidx.lifecycle:lifecycle-viewmodel-ktx` artifact. Every coroutine launched in this scope is automatically cancelled when the ViewModel is cleared, preventing memory leaks. You launch work inside a ViewModel like this:

                ```kotlin
                class MyViewModel : ViewModel() {
                    fun loadData() {
                        viewModelScope.launch {
                            val result = repository.fetchData() // suspend function
                            _uiState.value = result
                        }
                    }
                }
                ```

                The `launch` builder starts a new coroutine and returns a `Job`. It is fire-and-forget: the caller does not wait for the result. The `suspend` modifier on a function means it can be paused and resumed later. Marking a function `suspend` does not make it run on a background thread automatically — you must use a `Dispatcher` such as `Dispatchers.IO` for blocking I/O work:

                ```kotlin
                suspend fun fetchData(): String = withContext(Dispatchers.IO) {
                    // blocking network or disk call here
                    api.getData()
                }
                ```

                For testing coroutines in ViewModels you use `runTest` from `kotlinx-coroutines-test`, which replaces the real coroutine scheduler with a `TestCoroutineScheduler`. You also inject a `TestDispatcher` (e.g. `UnconfinedTestDispatcher` or `StandardTestDispatcher`) and set it as the main dispatcher via `Dispatchers.setMain`:

                ```kotlin
                @Test
                fun loadData_success_updatesUiState() = runTest {
                    Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
                    val vm = MyViewModel(fakeRepository)
                    vm.loadData()
                    assertEquals(expectedState, vm.uiState.value)
                }
                ```

                Always call `Dispatchers.resetMain()` in `@AfterEach` to avoid polluting other tests. Prefer injecting dispatchers rather than hardcoding `Dispatchers.IO` inside your ViewModel so that tests remain deterministic.
            """.trimIndent(),
            requirements = listOf(
                "Launch a coroutine inside viewModelScope to fetch data from a repository",
                "Use a suspend function that offloads work to Dispatchers.IO via withContext",
                "Expose UI state through StateFlow updated inside the coroutine",
                "Write a unit test using runTest and UnconfinedTestDispatcher",
                "Cancel any in-flight work when the user navigates away (rely on viewModelScope cancellation)"
            ),
            hints = listOf(
                "Inject a CoroutineDispatcher parameter and default it to Dispatchers.IO so tests can substitute a TestDispatcher",
                "Use Dispatchers.setMain(testDispatcher) in @BeforeEach and Dispatchers.resetMain() in @AfterEach",
                "Collect StateFlow values in tests with turbine or by asserting .value after the coroutine completes"
            ),
            validationType = ValidationType.UnitTest("Cat3BgJuniorTest")
        ),

        Challenge(
            id = "cat3_bg_intermediate",
            categoryId = "cat3",
            title = "ForegroundService",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent ="""
                A `ForegroundService` is a type of Android Service that performs an operation the user is actively aware of, such as playing music or tracking location. Because it runs in the foreground from the user's perspective, the system is far less likely to kill it under memory pressure compared to a regular background service.

                To create a foreground service you extend `Service`, override `onStartCommand`, and call `startForeground(notificationId, notification)` within a few seconds of starting. Failing to call `startForeground` promptly causes an ANR or `ForegroundServiceDidNotStartInTimeException` on Android 12+. The notification you provide must have a valid channel (required on Android 8+):

                ```kotlin
                class MusicService : Service() {
                    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
                        val notification = buildNotification()
                        startForeground(NOTIFICATION_ID, notification)
                        // start actual work
                        return START_STICKY
                    }
                    override fun onBind(intent: Intent?): IBinder? = null
                }
                ```

                On Android 9 (API 28) and above, you must declare the `android.permission.FOREGROUND_SERVICE` permission in the manifest. On Android 14 (API 34) you must also declare the foreground service type (e.g. `mediaPlayback`, `location`) both in the manifest `<service>` tag and programmatically when calling `startForeground`:

                ```xml
                <service
                    android:name=".MusicService"
                    android:foregroundServiceType="mediaPlayback" />
                ```

                To stop a foreground service call `stopForeground(STOP_FOREGROUND_REMOVE)` followed by `stopSelf()`, or call `stopService(intent)` from the caller. The return value of `onStartCommand` controls restart behavior: `START_STICKY` restarts the service with a null intent after it is killed; `START_NOT_STICKY` does not restart; `START_REDELIVER_INTENT` restarts with the original intent.
            """.trimIndent(),
            requirements = listOf(
                "Extend Service and override onStartCommand to call startForeground within the method",
                "Create a NotificationChannel for Android 8+ and build a valid Notification with a content title and intent",
                "Declare FOREGROUND_SERVICE permission and the service entry in AndroidManifest.xml",
                "Return START_STICKY from onStartCommand and implement graceful shutdown via stopForeground and stopSelf",
                "Handle Android 14 foreground service type requirements"
            ),
            hints = listOf(
                "Create the NotificationChannel in the Application class or early in Activity.onCreate to guarantee it exists before the service starts",
                "Use a PendingIntent with FLAG_IMMUTABLE (required on Android 12+) for the notification tap action",
                "Test service lifecycle with ServiceTestRule from the androidx.test.rule:service-testing artifact"
            ),
            validationType = ValidationType.Combined(
                checklist = listOf(
                    ChecklistItem("Service extends Service and calls startForeground in onStartCommand"),
                    ChecklistItem("NotificationChannel created for API 26+"),
                    ChecklistItem("FOREGROUND_SERVICE permission declared in manifest"),
                    ChecklistItem("stopForeground and stopSelf called on completion")
                ),
                quiz = listOf(
                    QuizQuestion(
                        question = "What happens if startForeground is not called within the required time after starting a foreground service on Android 12+?",
                        options = listOf(
                            "The service runs silently in the background without a notification",
                            "The system throws ForegroundServiceDidNotStartInTimeException",
                            "The service is silently converted to a background service",
                            "The application is immediately force-stopped"
                        ),
                        correctIndex = 1
                    ),
                    QuizQuestion(
                        question = "Which return value from onStartCommand causes the service to restart after being killed, but with a null intent?",
                        options = listOf(
                            "START_NOT_STICKY",
                            "START_REDELIVER_INTENT",
                            "START_STICKY",
                            "START_FLAG_RETRY"
                        ),
                        correctIndex = 2
                    ),
                    QuizQuestion(
                        question = "Starting with Android 14 (API 34), what additional step is required when calling startForeground?",
                        options = listOf(
                            "Pass a WakeLock to prevent CPU suspension",
                            "Specify the foreground service type matching the manifest declaration",
                            "Acquire BIND_FOREGROUND_SERVICE permission at runtime",
                            "Register a BroadcastReceiver before starting the service"
                        ),
                        correctIndex = 1
                    )
                )
            )
        ),

        Challenge(
            id = "cat3_bg_advanced",
            categoryId = "cat3",
            title = "Bound Service with AIDL",
            difficulty = Difficulty.ADVANCED,
            theoryContent ="""
                A bound service allows other application components (or even other processes) to bind to it and interact with it through a defined interface. When all clients unbind, the service is destroyed. Binding is done by calling `bindService(intent, serviceConnection, flags)` and receiving the binder in `ServiceConnection.onServiceConnected`.

                For same-process communication, you return a local `Binder` subclass from `onBind`. For inter-process communication (IPC), Android provides the Android Interface Definition Language (AIDL). AIDL generates stub code that marshals method calls across process boundaries using Binder transactions. You define the interface in an `.aidl` file:

                ```aidl
                // IRemoteCalculator.aidl
                interface IRemoteCalculator {
                    int add(int a, int b);
                }
                ```

                The build system generates a Java/Kotlin class with `Stub` (server-side, extend it in your service) and `Stub.asInterface` (client-side, wrap the IBinder you receive). Your service returns the stub from `onBind`:

                ```kotlin
                class CalculatorService : Service() {
                    private val binder = object : IRemoteCalculator.Stub() {
                        override fun add(a: Int, b: Int): Int = a + b
                    }
                    override fun onBind(intent: Intent): IBinder = binder
                }
                ```

                For lighter-weight IPC without AIDL, you can use a `Messenger`. You wrap a `Handler` in a `Messenger`, send it to the client via the binder, and the client sends `Message` objects back. This is simpler but serial — all messages are processed one at a time.

                `ServiceConnection` must be managed carefully: call `unbindService` in `onStop` or `onDestroy` to avoid leaks. The `BIND_AUTO_CREATE` flag starts the service if it is not already running. The `onServiceDisconnected` callback fires when the process hosting the service crashes — handle this to reconnect if needed.
            """.trimIndent(),
            requirements = listOf(
                "Define an AIDL interface with at least two methods and place the .aidl file in the correct source set",
                "Implement the AIDL Stub inside the Service and return it from onBind",
                "Bind to the service from an Activity using ServiceConnection and BIND_AUTO_CREATE",
                "Unbind from the service in the appropriate lifecycle method to prevent leaks",
                "Write a unit test that verifies the binder method logic independently of the IPC layer"
            ),
            hints = listOf(
                "Place .aidl files under src/main/aidl mirroring the package structure, e.g. src/main/aidl/com/example/IMyService.aidl",
                "Use Messenger instead of AIDL when you only need one-way or simple two-way messaging without custom Parcelable types",
                "Test the Stub implementation directly by instantiating it in a unit test — no need for a running service"
            ),
            validationType = ValidationType.Combined(
                checklist = null,
                quiz = listOf(
                    QuizQuestion(
                        question = "What is the primary purpose of AIDL in Android development?",
                        options = listOf(
                            "To define layouts in a declarative way similar to XML",
                            "To generate marshaling code for inter-process communication via Binder",
                            "To configure build variants and product flavors",
                            "To describe REST API interfaces similar to Retrofit annotations"
                        ),
                        correctIndex = 1
                    ),
                    QuizQuestion(
                        question = "Which ServiceConnection callback is called when the remote process hosting the service crashes unexpectedly?",
                        options = listOf(
                            "onServiceConnected",
                            "onBindingDied",
                            "onServiceDisconnected",
                            "onNullBinding"
                        ),
                        correctIndex = 2
                    ),
                    QuizQuestion(
                        question = "When is a bound service destroyed by the system?",
                        options = listOf(
                            "When the device screen turns off",
                            "When all clients have called unbindService",
                            "After a fixed timeout determined by the system",
                            "When available RAM drops below a threshold"
                        ),
                        correctIndex = 1
                    )
                ),
                unitTestClass = "Cat3BgAdvancedTest"
            )
        ),

        Challenge(
            id = "cat3_bg_expert",
            categoryId = "cat3",
            title = "Background Strategy Comparison",
            difficulty = Difficulty.EXPERT,
            theoryContent ="""
                Android imposes increasingly strict limits on background execution to preserve battery life. Choosing the right background mechanism requires understanding the guarantees, constraints, and appropriate use cases for each option.

                `WorkManager` is the recommended solution for deferrable, guaranteed background work that must survive process death and device restarts. It uses JobScheduler, AlarmManager, or Firebase JobDispatcher under the hood depending on API level. WorkManager respects Doze mode and battery optimization. It is ideal for uploading logs, syncing data, or processing images:

                ```kotlin
                val request = OneTimeWorkRequestBuilder<SyncWorker>()
                    .setConstraints(Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build())
                    .build()
                WorkManager.getInstance(context).enqueue(request)
                ```

                `ForegroundService` is required when work must run immediately and continuously while the user is aware of it. Music playback, navigation, and ongoing file downloads are canonical examples. It cannot be deferred and is not subject to Doze restrictions as long as it is running. However, it requires a visible notification and must not be used for deferrable work.

                Coroutines with `CoroutineScope` tied to a component lifecycle (e.g. `viewModelScope`, `lifecycleScope`) are the right choice for work that should live and die with the UI. They are not suitable for work that must outlive the process. For short-lived network or database calls triggered by user actions, coroutines inside a ViewModel are the simplest and most idiomatic solution.

                The decision matrix: if the work is user-visible and must run now, use ForegroundService. If the work is deferrable and must be guaranteed even after a reboot, use WorkManager. If the work is tied to the UI lifetime and does not need to survive process death, use coroutines in viewModelScope or lifecycleScope.
            """.trimIndent(),
            requirements = listOf(
                "Identify the correct background mechanism for at least three distinct real-world scenarios",
                "Explain why WorkManager is not a replacement for ForegroundService for immediate user-visible work",
                "Describe the effect of Doze mode on each mechanism",
                "Demonstrate awareness of Android 12 and 14 restrictions on background starts and foreground service types"
            ),
            hints = listOf(
                "Review the official Background Work guide at developer.android.com/guide/background to understand the decision tree",
                "Consider what happens when the user force-stops the app — WorkManager work is cancelled while ForegroundService is already running"
            ),
            validationType = ValidationType.Quiz(
                questions = listOf(
                    QuizQuestion(
                        question = "You need to upload a large file to a server. The upload must complete even if the user leaves the app and the device restarts. Which mechanism is most appropriate?",
                        options = listOf(
                            "viewModelScope coroutine",
                            "ForegroundService",
                            "WorkManager",
                            "BroadcastReceiver"
                        ),
                        correctIndex = 2
                    ),
                    QuizQuestion(
                        question = "Which of the following is NOT subject to Doze mode restrictions while it is actively running?",
                        options = listOf(
                            "WorkManager periodic task",
                            "AlarmManager inexact alarm",
                            "ForegroundService",
                            "Handler postDelayed"
                        ),
                        correctIndex = 2
                    ),
                    QuizQuestion(
                        question = "A music player app needs to continue playing audio when the screen is off and the user has swiped away the app. Which solution is correct?",
                        options = listOf(
                            "Start a WorkManager task with KEEP conflict policy",
                            "Launch a coroutine in GlobalScope",
                            "Start a ForegroundService with foregroundServiceType mediaPlayback",
                            "Use a BroadcastReceiver with a WakeLock"
                        ),
                        correctIndex = 2
                    ),
                    QuizQuestion(
                        question = "What constraint does WorkManager support natively that coroutines do not?",
                        options = listOf(
                            "Running code on a background thread",
                            "Retrying work automatically with exponential backoff on failure",
                            "Updating StateFlow from a background thread",
                            "Cancelling work when the ViewModel is cleared"
                        ),
                        correctIndex = 1
                    ),
                    QuizQuestion(
                        question = "Starting from Android 12, which of these background start restrictions was introduced?",
                        options = listOf(
                            "Apps can no longer use ForegroundService at all",
                            "Apps can no longer start activities from the background in most cases",
                            "WorkManager periodic tasks are limited to once per day",
                            "Coroutines are automatically cancelled when the app is backgrounded"
                        ),
                        correctIndex = 1
                    )
                )
            )
        ),

        // ─────────────────────────────────────────────────────────────────────
        // 3.2 Coroutines & Flow
        // ─────────────────────────────────────────────────────────────────────
        Challenge(
            id = "cat3_coroutines_junior",
            categoryId = "cat3",
            title = "launch, async, withContext",
            difficulty = Difficulty.JUNIOR,
            theoryContent ="""
                Kotlin coroutines provide three primary builders for launching asynchronous work. Understanding when to use each is foundational to writing correct concurrent code.

                `launch` starts a coroutine and returns a `Job`. The caller does not receive a result — it is fire-and-forget. Use it when you want to perform a side effect such as updating a database or writing a log. You can cancel the work by calling `job.cancel()` or by cancelling the parent scope:

                ```kotlin
                val job = scope.launch {
                    repository.sync()
                }
                // later:
                job.cancel()
                ```

                `async` starts a coroutine and returns a `Deferred<T>`. You retrieve the result by calling `.await()`, which suspends the calling coroutine until the result is ready. Use `async` when you need a return value, especially to run multiple operations concurrently and combine results:

                ```kotlin
                val deferredUser = async { repository.getUser(id) }
                val deferredSettings = async { repository.getSettings() }
                val user = deferredUser.await()
                val settings = deferredSettings.await()
                ```

                `withContext` does not start a new coroutine — it switches the context (dispatcher) of the current coroutine, suspends until the block completes, and returns the result. It is the idiomatic way to move work to a different thread pool:

                ```kotlin
                suspend fun readFile(): String = withContext(Dispatchers.IO) {
                    File("data.txt").readText()
                }
                ```

                `Dispatchers.Main` runs on the Android main thread and is required for UI updates. `Dispatchers.IO` is optimized for blocking I/O with a thread pool that can expand up to 64 threads. `Dispatchers.Default` is optimized for CPU-intensive work and is limited to the number of CPU cores. For testing, inject a `TestDispatcher` and call `Dispatchers.setMain` so that `Dispatchers.Main` resolves to it:

                ```kotlin
                @BeforeEach
                fun setup() {
                    testDispatcher = UnconfinedTestDispatcher()
                    Dispatchers.setMain(testDispatcher)
                }
                ```
            """.trimIndent(),
            requirements = listOf(
                "Demonstrate launch for a fire-and-forget operation that does not return a value",
                "Use async/await to execute two suspend functions concurrently and combine their results",
                "Use withContext(Dispatchers.IO) to wrap a blocking I/O call inside a suspend function",
                "Write a unit test using runTest with an injected TestDispatcher",
                "Verify that cancelling the parent scope cancels all child coroutines"
            ),
            hints = listOf(
                "When using async for concurrent work, start both Deferred values before calling await on either one — calling await immediately creates sequential execution",
                "Prefer withContext over launch + channel patterns for simple result-returning suspend functions",
                "UnconfinedTestDispatcher executes coroutines eagerly in tests; StandardTestDispatcher requires advanceUntilIdle() to run them"
            ),
            validationType = ValidationType.UnitTest("Cat3CoroutinesJuniorTest")
        ),

        Challenge(
            id = "cat3_coroutines_intermediate",
            categoryId = "cat3",
            title = "Flow Operators",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent ="""
                Kotlin `Flow` is a cold asynchronous data stream that emits values sequentially. Unlike channels, a cold flow does not produce values until a collector subscribes. Flow provides a rich set of operators for transforming and combining streams in a declarative style similar to RxJava but integrated with Kotlin's suspend machinery.

                The `map` operator transforms each emitted value. It accepts a suspend lambda so you can perform async work inside it:

                ```kotlin
                flow { emit(1); emit(2); emit(3) }
                    .map { value -> value * 2 }
                    .collect { println(it) } // 2, 4, 6
                ```

                The `filter` operator only passes values downstream that match the predicate. The `take(n)` operator completes the flow after collecting `n` items, which is useful for one-shot results from an infinite stream.

                `combine` merges the latest values from two (or more) flows whenever any of them emits. It is ideal for combining UI state:

                ```kotlin
                combine(nameFlow, ageFlow) { name, age -> "${'$'}name (${'$'}age)" }
                    .collect { label -> updateUi(label) }
                ```

                `flatMapLatest` is one of the most important operators in reactive UI development. When the upstream emits a new value, it cancels the previous inner flow and starts a new one. This is perfect for search queries where each new character should cancel the previous network call:

                ```kotlin
                searchQuery
                    .debounce(300)
                    .flatMapLatest { query -> repository.search(query) }
                    .collect { results -> showResults(results) }
                ```

                When testing flows, use the Turbine library. Its `test` extension function collects all emissions in order and exposes them via `awaitItem()`, `awaitComplete()`, and `awaitError()`:

                ```kotlin
                myFlow.test {
                    assertEquals(1, awaitItem())
                    assertEquals(2, awaitItem())
                    awaitComplete()
                }
                ```
            """.trimIndent(),
            requirements = listOf(
                "Apply map and filter operators to transform a Flow of domain objects into UI models",
                "Use combine to merge two StateFlows representing different pieces of UI state",
                "Use flatMapLatest to react to a search query flow by cancelling stale network requests",
                "Apply debounce before flatMapLatest to avoid firing on every keystroke",
                "Write Flow tests using Turbine's awaitItem and awaitComplete"
            ),
            hints = listOf(
                "Remember that combine requires both flows to have emitted at least once before producing values — seed your flows with an initial value if necessary",
                "flatMapConcat and flatMapMerge are alternatives to flatMapLatest; prefer flatMapLatest for user-input scenarios where only the latest result matters",
                "Use flowOf() or MutableStateFlow for test inputs so you control emissions precisely"
            ),
            validationType = ValidationType.UnitTest("Cat3CoroutinesIntermediateTest")
        ),

        Challenge(
            id = "cat3_coroutines_advanced",
            categoryId = "cat3",
            title = "StateFlow vs SharedFlow",
            difficulty = Difficulty.ADVANCED,
            theoryContent ="""
                Both `StateFlow` and `SharedFlow` are hot flows — they produce values regardless of whether there are active collectors. This distinguishes them from cold flows, which only run when collected. Understanding the differences is essential for correct ViewModel state management.

                `StateFlow` is a state-holder that always has a current value and replays it to new collectors. It requires an initial value and uses `equals` comparison to suppress duplicate emissions. It is the standard replacement for `LiveData` in Compose-based apps:

                ```kotlin
                private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
                val uiState: StateFlow<UiState> = _uiState.asStateFlow()
                ```

                `SharedFlow` is more flexible. It does not require an initial value and supports configuring a replay cache (how many past values new collectors receive), extra buffer capacity, and overflow behavior. A `replay = 0` SharedFlow acts like an event bus — new collectors do not receive past events:

                ```kotlin
                private val _events = MutableSharedFlow<UiEvent>(
                    replay = 0,
                    extraBufferCapacity = 1,
                    onBufferOverflow = BufferOverflow.DROP_OLDEST
                )
                val events: SharedFlow<UiEvent> = _events.asSharedFlow()
                ```

                The key practical rule: use `StateFlow` for UI state (screens, loading indicators, data) and `SharedFlow` for one-time events (navigation events, error messages that should only appear once). A `StateFlow` with `replay = 1` is almost always what you want for UI state.

                The `buffer` operator can be applied to any flow to decouple producer and consumer speeds. It creates an internal channel with the specified capacity. When the buffer is full, the behavior is controlled by `onBufferOverflow`: `SUSPEND` (back-pressure), `DROP_OLDEST`, or `DROP_LATEST`.
            """.trimIndent(),
            requirements = listOf(
                "Use MutableStateFlow to hold UI state in a ViewModel and expose it as StateFlow",
                "Use MutableSharedFlow with replay = 0 to model one-time navigation events",
                "Demonstrate that a new StateFlow collector receives the current value immediately",
                "Demonstrate that a new SharedFlow collector with replay = 0 does not receive past events",
                "Write tests using Turbine to verify both behaviors"
            ),
            hints = listOf(
                "Collect SharedFlow events in a separate coroutine and cancel it in teardown to avoid test hangs",
                "Use .stateIn(scope, SharingStarted.WhileSubscribed(5000), initialValue) to convert a cold flow into StateFlow in a ViewModel",
                "Avoid emitting navigation events from init — prefer emitting in response to explicit user actions"
            ),
            validationType = ValidationType.Combined(
                unitTestClass = "Cat3CoroutinesAdvancedTest",
                quiz = listOf(
                    QuizQuestion(
                        question = "What happens when a new collector subscribes to a StateFlow?",
                        options = listOf(
                            "It receives no values until the next emission",
                            "It immediately receives the current value",
                            "It receives all values emitted since the flow was created",
                            "It throws IllegalStateException if the flow has already emitted"
                        ),
                        correctIndex = 1
                    ),
                    QuizQuestion(
                        question = "You want to send a one-time navigation event from a ViewModel to the UI, ensuring it is not re-delivered on recomposition. Which is the best approach?",
                        options = listOf(
                            "MutableStateFlow<NavigationEvent?>",
                            "MutableSharedFlow<NavigationEvent> with replay = 0",
                            "LiveData<NavigationEvent>",
                            "Channel<NavigationEvent> exposed as Flow via receiveAsFlow()"
                        ),
                        correctIndex = 1
                    ),
                    QuizQuestion(
                        question = "Which property does StateFlow use to decide whether to emit a new value to existing collectors?",
                        options = listOf(
                            "It always emits every update regardless of the value",
                            "It compares by reference identity (===)",
                            "It compares using equals() and skips emission if the value is unchanged",
                            "It checks a custom Comparator supplied at construction"
                        ),
                        correctIndex = 2
                    ),
                    QuizQuestion(
                        question = "What does SharingStarted.WhileSubscribed(5000) do when used with stateIn?",
                        options = listOf(
                            "Keeps the upstream flow active for 5000 milliseconds after the last subscriber disappears",
                            "Delays the start of the upstream flow by 5000 milliseconds",
                            "Limits the flow to a maximum of 5000 emissions",
                            "Replays the last 5000 items to new subscribers"
                        ),
                        correctIndex = 0
                    )
                ),
                checklist = null
            )
        ),

        Challenge(
            id = "cat3_coroutines_expert",
            categoryId = "cat3",
            title = "Structured Concurrency",
            difficulty = Difficulty.EXPERT,
            theoryContent ="""
                Structured concurrency is the principle that coroutines form a parent-child hierarchy, and the lifetime of child coroutines is bounded by the lifetime of their parent. When a parent scope is cancelled, all its children are cancelled. When all children complete, the parent completes. This eliminates the class of bugs where background work outlives its logical owner.

                Every coroutine builder (`launch`, `async`) inherits the `Job` of the enclosing scope as its parent. Cancellation propagates downward: cancelling a parent cancels all descendants. Failure propagates upward by default: if a child fails with an unhandled exception, it cancels its parent and all siblings. This is sometimes desirable, but not always.

                `SupervisorJob` changes failure propagation: a child failure does not cancel the parent or siblings. `supervisorScope` creates a new coroutine scope with a `SupervisorJob` as its parent. Use it when you want to run multiple independent tasks and allow some to fail without disrupting others:

                ```kotlin
                supervisorScope {
                    val a = launch { riskyOperation() }
                    val b = launch { safeOperation() }
                    // if a fails, b continues
                }
                ```

                Exception handling in coroutines has two distinct mechanisms. For `launch`, install a `CoroutineExceptionHandler` on the scope or the builder. For `async`, exceptions are stored in the `Deferred` and re-thrown when `.await()` is called — wrap the await in try/catch:

                ```kotlin
                val handler = CoroutineExceptionHandler { _, throwable ->
                    log.error("Unhandled exception", throwable)
                }
                scope.launch(handler) {
                    // exceptions handled by handler
                }

                // For async:
                val result = runCatching { deferred.await() }
                ```

                `CancellationException` is special: it is never propagated to parent or `CoroutineExceptionHandler`. Rethrowing it is required when you catch `Exception` inside a coroutine, otherwise cancellation will not work correctly:

                ```kotlin
                try {
                    suspendingOperation()
                } catch (e: CancellationException) {
                    throw e // always rethrow
                } catch (e: IOException) {
                    handleError(e)
                }
                ```
            """.trimIndent(),
            requirements = listOf(
                "Demonstrate how cancellation propagates from a parent scope to child coroutines",
                "Use SupervisorJob or supervisorScope to prevent one failing child from cancelling its siblings",
                "Install a CoroutineExceptionHandler to catch unhandled exceptions from launch",
                "Handle exceptions from async by wrapping await in try/catch or runCatching",
                "Always rethrow CancellationException when catching Exception inside a coroutine"
            ),
            hints = listOf(
                "Use a TestScope with a SupervisorJob in tests that launch multiple coroutines so that one test failure does not cancel others",
                "If a CoroutineExceptionHandler installed on a child launch does not seem to fire, remember it only works on root coroutines — install it on the scope instead",
                "Use ensureActive() at the start of long loops inside coroutines to check for cancellation cooperatively"
            ),
            validationType = ValidationType.Combined(
                unitTestClass = "Cat3CoroutinesExpertTest",
                quiz = listOf(
                    QuizQuestion(
                        question = "A child coroutine launched with launch throws an unhandled RuntimeException. With a regular Job parent, what happens to sibling coroutines?",
                        options = listOf(
                            "They continue running unaffected",
                            "They are cancelled because the parent is also cancelled",
                            "They receive the exception and decide individually whether to continue",
                            "They pause until the failed coroutine is restarted"
                        ),
                        correctIndex = 1
                    ),
                    QuizQuestion(
                        question = "Which of the following correctly handles exceptions from an async block?",
                        options = listOf(
                            "Installing a CoroutineExceptionHandler on the async builder",
                            "Wrapping the deferred.await() call in a try/catch block",
                            "Using launch instead of async to automatically suppress exceptions",
                            "Calling deferred.getCompleted() instead of deferred.await()"
                        ),
                        correctIndex = 1
                    ),
                    QuizQuestion(
                        question = "Why must CancellationException be rethrown when caught inside a coroutine?",
                        options = listOf(
                            "Because it extends Error and must propagate to the JVM",
                            "Because swallowing it prevents the coroutine from being cancelled cooperatively",
                            "Because it causes a memory leak if not rethrown",
                            "Because the coroutine dispatcher cannot resume after a CancellationException"
                        ),
                        correctIndex = 1
                    ),
                    QuizQuestion(
                        question = "What is the difference between coroutineScope and supervisorScope?",
                        options = listOf(
                            "coroutineScope uses Dispatchers.Default; supervisorScope uses Dispatchers.IO",
                            "In coroutineScope, a child failure cancels all siblings; in supervisorScope it does not",
                            "supervisorScope automatically retries failed children",
                            "coroutineScope is for CPU work; supervisorScope is for I/O work"
                        ),
                        correctIndex = 1
                    )
                ),
                checklist = null
            )
        ),

        // ─────────────────────────────────────────────────────────────────────
        // 3.3 JSON Serialization
        // ─────────────────────────────────────────────────────────────────────
        Challenge(
            id = "cat3_json_junior",
            categoryId = "cat3",
            title = "kotlinx.serialization Basics",
            difficulty = Difficulty.JUNIOR,
            theoryContent ="""
                `kotlinx.serialization` is the official Kotlin serialization library maintained by JetBrains. Unlike reflection-based libraries (Gson), it uses a Kotlin compiler plugin to generate serialization code at compile time, resulting in zero-reflection overhead and full support for Kotlin-specific constructs like data classes, sealed classes, and default parameter values.

                To serialize a class, annotate it with `@Serializable`. The compiler plugin generates a `KSerializer` for it automatically. By default, property names are used as JSON keys. You can override a key name with `@SerialName`:

                ```kotlin
                @Serializable
                data class User(
                    val id: Int,
                    @SerialName("full_name") val name: String,
                    val email: String
                )
                ```

                To encode to JSON string use `Json.encodeToString(value)`. To decode from JSON string use `Json.decodeFromString<T>(string)`. The `Json` object is configurable — common options are `ignoreUnknownKeys` (useful when the server adds new fields), `isLenient` (accepts malformed JSON like unquoted strings), and `prettyPrint`:

                ```kotlin
                val json = Json {
                    ignoreUnknownKeys = true
                    prettyPrint = false
                    isLenient = false
                }

                val user = json.decodeFromString<User>("{\"id\":1,\"full_name\":\"Caio\",\"email\":\"c@test.com\"}")
                val encoded = json.encodeToString(user)
                ```

                For nullable and optional fields, `kotlinx.serialization` respects Kotlin's null-safety. A property with a default value is optional in the JSON input — the default is used if the key is absent. To use the library with Retrofit, add the `retrofit2-kotlinx-serialization-converter` artifact and configure the `Converter.Factory`.
            """.trimIndent(),
            requirements = listOf(
                "Annotate a data class with @Serializable and use @SerialName for at least one property",
                "Configure a Json instance with ignoreUnknownKeys = true",
                "Encode an object to a JSON string using Json.encodeToString",
                "Decode a JSON string to an object using Json.decodeFromString",
                "Write unit tests that verify round-trip serialization and @SerialName mapping"
            ),
            hints = listOf(
                "Add the kotlinx-serialization-json artifact and apply the kotlin-plugin-serialization Gradle plugin — both are required",
                "Use @EncodeDefault(ALWAYS) to force serialization of properties with default values that would otherwise be omitted",
                "For polymorphic serialization (sealed classes), configure Json { serializersModule = ... } with a SerializersModule block"
            ),
            validationType = ValidationType.UnitTest("Cat3JsonJuniorTest")
        ),

        Challenge(
            id = "cat3_json_intermediate",
            categoryId = "cat3",
            title = "Moshi Custom Adapters",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent ="""
                Moshi is a modern JSON library for Android and Java developed by Square. It strikes a balance between the zero-configuration convenience of Gson and the compile-time safety of kotlinx.serialization. For Kotlin data classes, Moshi recommends using the `moshi-kotlin-codegen` annotation processor, which generates `JsonAdapter` implementations at compile time without reflection.

                Annotate your class with `@JsonClass(generateAdapter = true)`. Property names map to JSON keys by default. Use `@Json(name = "...")` to override a key:

                ```kotlin
                @JsonClass(generateAdapter = true)
                data class Product(
                    val id: Int,
                    @Json(name = "product_name") val name: String,
                    val price: Double
                )
                ```

                When a type requires custom serialization logic (e.g. mapping a string to an enum, or handling a legacy date format), you write a custom `JsonAdapter`:

                ```kotlin
                class DateAdapter {
                    @FromJson
                    fun fromJson(dateString: String): Date =
                        SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateString)!!

                    @ToJson
                    fun toJson(date: Date): String =
                        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)
                }
                ```

                Register the adapter when building the `Moshi` instance:

                ```kotlin
                val moshi = Moshi.Builder()
                    .add(DateAdapter())
                    .addLast(KotlinJsonAdapterFactory()) // fallback for non-codegen classes
                    .build()
                ```

                Unlike Gson, Moshi is strict by default: it throws `JsonDataException` for missing required fields and unknown keys (unless you use `lenient()` on the `JsonReader`). This strictness is a feature — it surfaces contract violations early rather than silently producing null fields.
            """.trimIndent(),
            requirements = listOf(
                "Annotate a data class with @JsonClass(generateAdapter = true) and use @Json(name) for custom key names",
                "Write a custom JsonAdapter for a type that cannot be handled automatically (e.g., a date string or a sealed class)",
                "Register the custom adapter in a Moshi.Builder",
                "Demonstrate that Moshi throws JsonDataException for missing required fields",
                "Write unit tests that verify custom adapter encoding and decoding"
            ),
            hints = listOf(
                "Add both moshi and moshi-kotlin-codegen dependencies — the codegen artifact is a kapt/ksp processor, not a runtime dependency",
                "KotlinJsonAdapterFactory uses reflection and should be addLast as a fallback only — prefer codegen for performance",
                "Test adapters directly by calling moshi.adapter(YourClass::class.java).fromJson(jsonString)"
            ),
            validationType = ValidationType.UnitTest("Cat3JsonIntermediateTest")
        ),

        Challenge(
            id = "cat3_json_advanced",
            categoryId = "cat3",
            title = "Library Migration: Gson to Moshi",
            difficulty = Difficulty.ADVANCED,
            theoryContent ="""
                Migrating a serialization library in a production Android app is a common maintenance task that must be done carefully to avoid runtime crashes from subtle behavioral differences. Gson and Moshi have different defaults and different ways of handling edge cases.

                Key behavioral differences to account for during migration:

                1. **Null safety**: Gson silently sets missing fields to null even if the Kotlin property is non-nullable. Moshi with codegen enforces non-nullability and throws `JsonDataException` for missing required fields. Audit all data classes for properties that may arrive as null from the server.

                2. **Default values**: Gson ignores Kotlin default parameter values — if a field is missing in JSON, the property gets the JVM default (null, 0, false), not the Kotlin default. Moshi codegen respects Kotlin default values correctly.

                3. **`transient` keyword**: In Gson, annotate fields with `@Transient` or `transient` (Java keyword) to exclude them. In Moshi codegen, use `@Transient` from the Kotlin standard library or simply do not annotate — all non-annotated properties are serialized.

                4. **Custom serialization**: Gson uses `TypeAdapter<T>` and `JsonDeserializer<T>`. In Moshi, replace these with `@FromJson`/`@ToJson` annotated methods in a plain class (no interface required).

                A safe migration strategy is to run both libraries in parallel during a transition period, using Moshi for new code and Gson for existing code, then removing Gson once all usages are migrated. Always run the full test suite after migrating each model class.

                ```kotlin
                // Before (Gson)
                val user = Gson().fromJson(json, User::class.java)

                // After (Moshi)
                val adapter = moshi.adapter(User::class.java)
                val user = adapter.fromJson(json)
                ```
            """.trimIndent(),
            requirements = listOf(
                "Identify at least three behavioral differences between Gson and Moshi that could cause runtime issues during migration",
                "Migrate a data class annotated for Gson to Moshi with @JsonClass(generateAdapter = true)",
                "Replace a Gson TypeAdapter with an equivalent Moshi @FromJson/@ToJson adapter",
                "Ensure that Kotlin default values are preserved correctly after migration",
                "Write unit tests that verify the migrated models produce identical results for the same JSON input"
            ),
            hints = listOf(
                "Use the kotlin-reflect artifact with Moshi's KotlinJsonAdapterFactory as a temporary crutch during migration before adding codegen to each class",
                "Watch for Long vs Int mismatches — Gson automatically widens JSON numbers while Moshi is strict about numeric types",
                "Run grep across the codebase for GsonBuilder, fromJson, and toJson to find all migration sites before starting"
            ),
            validationType = ValidationType.UnitTest("Cat3JsonAdvancedTest")
        ),

        Challenge(
            id = "cat3_json_expert",
            categoryId = "cat3",
            title = "Serialization Performance",
            difficulty = Difficulty.EXPERT,
            theoryContent ="""
                JSON serialization performance matters in latency-sensitive code paths such as parsing large API responses on the main thread, processing batches of records, or deserializing data in tight loops. The choice of library and configuration can have a measurable impact.

                **Reflection vs. codegen**: Gson relies entirely on Java reflection. Moshi with `KotlinJsonAdapterFactory` also uses reflection. Both libraries incur reflection cost on the first parse of each type (adapter creation), after which adapters are cached. Moshi with `moshi-kotlin-codegen` and `kotlinx.serialization` generate adapter code at compile time, eliminating reflection entirely for serialization.

                **Benchmark methodology**: Use `androidx.benchmark:benchmark-junit4` or `benchmark-macro` for accurate measurement. Microbenchmarks must use `BenchmarkRule` to avoid JIT warm-up skewing results. Always benchmark realistic payloads — parsing a 10-field object looks different from parsing a 10,000-element array.

                ```kotlin
                @get:Rule
                val benchmarkRule = BenchmarkRule()

                @Test
                fun parseUserList() {
                    val json = loadJsonFixture("users.json")
                    benchmarkRule.measureRepeated {
                        moshi.adapter<List<User>>().fromJson(json)
                    }
                }
                ```

                **Practical guidance**: For most Android apps, serialization performance is not a bottleneck. Prefer the library that offers the best developer experience and correctness guarantees. Optimize only after profiling shows serialization is actually expensive. When it is, switching from Gson-reflection to kotlinx.serialization or Moshi-codegen is the most effective change.

                **Streaming vs. in-memory**: For very large payloads, consider streaming parsers (`JsonReader` in Moshi, `JsonDecoder` in kotlinx.serialization) that process the JSON token by token without building a full in-memory representation first.
            """.trimIndent(),
            requirements = listOf(
                "Explain the performance difference between reflection-based and codegen-based serialization",
                "Set up a microbenchmark using BenchmarkRule to compare at least two serialization libraries",
                "Identify when streaming parsing is preferable to in-memory parsing",
                "Profile a realistic JSON payload (at least 100 records) and interpret the results"
            ),
            hints = listOf(
                "Run benchmarks on a physical device, not an emulator — JIT behavior and memory pressure differ significantly",
                "Warm up the benchmark by calling the serialization code at least once before measuring to fill the adapter cache",
                "Consider payload size as a variable — a library may be faster for small objects but slower for large arrays due to different allocation strategies"
            ),
            validationType = ValidationType.Combined(
                quiz = listOf(
                    QuizQuestion(
                        question = "Why does kotlinx.serialization generally outperform Gson for repeated deserialization of the same type?",
                        options = listOf(
                            "It uses a faster JSON tokenizer written in C",
                            "It generates serializer code at compile time, avoiding runtime reflection",
                            "It caches parsed strings in a global LRU cache",
                            "It skips null-safety checks for better throughput"
                        ),
                        correctIndex = 1
                    ),
                    QuizQuestion(
                        question = "Which benchmarking approach produces the most reliable results for Android serialization performance?",
                        options = listOf(
                            "Measuring System.currentTimeMillis() before and after parsing in a debug build",
                            "Using BenchmarkRule from the androidx.benchmark library on a physical device",
                            "Counting the number of GC events during parsing in Android Studio Memory Profiler",
                            "Running the benchmark in a unit test with JUnit's @Timeout annotation"
                        ),
                        correctIndex = 1
                    ),
                    QuizQuestion(
                        question = "When is streaming JSON parsing preferable to full in-memory deserialization?",
                        options = listOf(
                            "When the JSON payload is smaller than 1 KB",
                            "When you need random access to any field in the JSON document",
                            "When the JSON payload is very large and you want to process records without holding the entire document in memory",
                            "When the JSON contains nested objects more than three levels deep"
                        ),
                        correctIndex = 2
                    ),
                    QuizQuestion(
                        question = "A reflection-based adapter has high first-parse latency but fast subsequent parses. What is the cause of the fast subsequent parses?",
                        options = listOf(
                            "The JVM compiles the reflection calls to native code after the first use",
                            "Adapters are cached after creation so reflection only occurs once per type",
                            "The JSON is cached in memory so the string is not re-parsed",
                            "The runtime switches to codegen mode after detecting repeated calls"
                        ),
                        correctIndex = 1
                    )
                ),
                checklist = listOf(
                    ChecklistItem("Benchmark project configured with com.android.library and androidx.benchmark plugin"),
                    ChecklistItem("At least two serialization libraries compared with identical JSON payloads"),
                    ChecklistItem("Benchmarks run on a physical device with clock locking enabled")
                ),
                unitTestClass = null
            )
        ),

        // ─────────────────────────────────────────────────────────────────────
        // 3.4 Networking
        // ─────────────────────────────────────────────────────────────────────
        Challenge(
            id = "cat3_network_junior",
            categoryId = "cat3",
            title = "Retrofit with Coroutines",
            difficulty = Difficulty.JUNIOR,
            theoryContent ="""
                Retrofit is the de facto HTTP client library for Android. It turns your HTTP API into a Kotlin interface with annotated functions. Combined with coroutines support via `suspend` functions, it provides a clean, type-safe way to make network calls without callbacks.

                Define your API interface with `@GET`, `@POST`, `@PUT`, `@DELETE` annotations. Mark each function as `suspend` so Retrofit executes it asynchronously and returns the result when the coroutine is resumed:

                ```kotlin
                interface UserApi {
                    @GET("users/{id}")
                    suspend fun getUser(@Path("id") userId: Int): User

                    @POST("users")
                    suspend fun createUser(@Body user: CreateUserRequest): User
                }
                ```

                Build the `Retrofit` instance with a base URL, a `Converter.Factory` (e.g. `GsonConverterFactory`, `MoshiConverterFactory`, or the kotlinx.serialization converter), and an `OkHttpClient`:

                ```kotlin
                val retrofit = Retrofit.Builder()
                    .baseUrl("https://api.example.com/")
                    .client(okHttpClient)
                    .addConverterFactory(MoshiConverterFactory.create(moshi))
                    .build()

                val api: UserApi = retrofit.create(UserApi::class.java)
                ```

                For testing, use `MockWebServer` from OkHttp. It runs a real HTTP server on localhost and lets you enqueue canned responses. This tests your Retrofit setup end-to-end (URL construction, headers, request body) without a real network:

                ```kotlin
                val server = MockWebServer()
                server.enqueue(MockResponse().setBody("{\"id\":1,\"name\":\"Caio\"}"))
                val api = buildApi(server.url("/"))
                val user = api.getUser(1)
                assertEquals("Caio", user.name)
                server.shutdown()
                ```
            """.trimIndent(),
            requirements = listOf(
                "Define a Retrofit interface with at least one GET and one POST suspend function",
                "Build a Retrofit instance with a MoshiConverterFactory or kotlinx.serialization converter",
                "Call the API from a ViewModel using viewModelScope.launch and update StateFlow with the result",
                "Handle HTTP errors by checking Response<T> or catching HttpException",
                "Write a unit test using MockWebServer that verifies request construction and response parsing"
            ),
            hints = listOf(
                "Use Response<T> as the return type instead of T when you need access to HTTP status codes and headers",
                "Wrap Retrofit calls in a runCatching block to convert exceptions into Result<T> for cleaner error handling in the ViewModel",
                "In MockWebServer tests, verify the request with server.takeRequest() to confirm the correct URL, method, and headers were sent"
            ),
            validationType = ValidationType.UnitTest("Cat3NetworkJuniorTest")
        ),

        Challenge(
            id = "cat3_network_intermediate",
            categoryId = "cat3",
            title = "OkHttp Interceptors",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent ="""
                OkHttp interceptors are a powerful mechanism for observing, modifying, and retrying HTTP calls. They form a chain — each interceptor calls `chain.proceed(request)` to pass the request to the next interceptor and receives the response back. There are two types: application interceptors and network interceptors.

                **Application interceptors** run between your application code and OkHttp's core. They see the original request and the final response. They can short-circuit the chain (e.g. return a cached response without hitting the network). They run once per logical call, even if the call is followed (redirects) or retried.

                **Network interceptors** run between OkHttp's core and the network. They can see the actual network request and response, including headers added by OkHttp (e.g. `Content-Encoding`). They are not called if the response is served from cache.

                A common use case is an authentication interceptor that adds an `Authorization` header to every request:

                ```kotlin
                class AuthInterceptor(private val tokenProvider: TokenProvider) : Interceptor {
                    override fun intercept(chain: Interceptor.Chain): Response {
                        val original = chain.request()
                        val authenticated = original.newBuilder()
                            .header("Authorization", "Bearer ${'$'}{tokenProvider.getToken()}")
                            .build()
                        return chain.proceed(authenticated)
                    }
                }
                ```

                A logging interceptor (HttpLoggingInterceptor from OkHttp) should be added as a network interceptor so it logs what is actually sent and received, including encoding headers. An auth interceptor should be an application interceptor so it adds the token before any caching decision is made.

                To add interceptors to OkHttpClient:

                ```kotlin
                val client = OkHttpClient.Builder()
                    .addInterceptor(AuthInterceptor(tokenProvider))     // application
                    .addNetworkInterceptor(HttpLoggingInterceptor())    // network
                    .build()
                ```
            """.trimIndent(),
            requirements = listOf(
                "Implement an application interceptor that adds an Authorization header to every outgoing request",
                "Implement a network interceptor that logs request and response details",
                "Register both interceptors on OkHttpClient using the correct method (addInterceptor vs addNetworkInterceptor)",
                "Write a unit test using MockWebServer that verifies the Authorization header is present in intercepted requests",
                "Demonstrate awareness of interceptor ordering and its effect on behavior"
            ),
            hints = listOf(
                "Use chain.request().newBuilder() to create a modified copy of the request — OkHttp Request objects are immutable",
                "In tests, use server.takeRequest() to inspect the headers that OkHttp actually sent, confirming the interceptor ran",
                "Avoid making network calls inside an interceptor (e.g. to refresh a token) without guarding against infinite recursion — use a tag or a flag on the request"
            ),
            validationType = ValidationType.UnitTest("Cat3NetworkIntermediateTest")
        ),

        Challenge(
            id = "cat3_network_advanced",
            categoryId = "cat3",
            title = "HTTP Caching and Certificate Pinning",
            difficulty = Difficulty.ADVANCED,
            theoryContent ="""
                HTTP caching reduces latency and bandwidth by storing responses and reusing them for subsequent requests. OkHttp has a built-in HTTP cache that respects standard `Cache-Control` and `ETag` headers. To enable it, provide a `Cache` object with a directory and a maximum size:

                ```kotlin
                val cacheDir = File(context.cacheDir, "http_cache")
                val cache = Cache(cacheDir, maxSize = 10L * 1024 * 1024) // 10 MB
                val client = OkHttpClient.Builder()
                    .cache(cache)
                    .build()
                ```

                When the server responds with `Cache-Control: max-age=60`, OkHttp serves the cached response for 60 seconds without hitting the network. When the response includes an `ETag`, OkHttp sends `If-None-Match` on the next request; if nothing changed, the server responds with `304 Not Modified` and OkHttp returns the cached body with 0 bytes transferred.

                You can override caching behavior programmatically. Add `Cache-Control: no-cache` to force a network request even if a valid cached response exists. Add `Cache-Control: only-if-cached` to return a cached response or fail — useful for offline mode:

                ```kotlin
                val request = Request.Builder()
                    .url(url)
                    .cacheControl(CacheControl.FORCE_CACHE)
                    .build()
                ```

                **Certificate Pinning** defends against man-in-the-middle attacks by requiring the server's certificate (or its public key hash) to match a known value. OkHttp's `CertificatePinner` makes this straightforward:

                ```kotlin
                val pinner = CertificatePinner.Builder()
                    .add("api.example.com", "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
                    .build()
                val client = OkHttpClient.Builder()
                    .certificatePinner(pinner)
                    .build()
                ```

                Pin the public key hash (not the certificate) to survive certificate renewals with the same key. Always pin at least two certificates (leaf + intermediate or backup) to avoid locking yourself out if a key is compromised.
            """.trimIndent(),
            requirements = listOf(
                "Configure an OkHttpClient with a disk cache of at least 10 MB",
                "Demonstrate ETag-based conditional requests using If-None-Match",
                "Add a CacheControl.FORCE_CACHE request to enable offline mode fallback",
                "Configure CertificatePinner with a SHA-256 public key hash for a test host",
                "Write a unit test using MockWebServer that verifies cache hits and 304 handling"
            ),
            hints = listOf(
                "Use MockWebServer with dispatcher logic to return 304 on the second request when the If-None-Match header matches",
                "Retrieve the certificate pin hash by running: openssl s_client -connect api.example.com:443 | openssl x509 -pubkey -noout | openssl pkey -pubin -outform der | openssl dgst -sha256 -binary | base64",
                "Test offline behavior by disabling the MockWebServer and confirming CacheControl.FORCE_CACHE returns the previously cached response"
            ),
            validationType = ValidationType.Combined(
                unitTestClass = "Cat3NetworkAdvancedTest",
                quiz = listOf(
                    QuizQuestion(
                        question = "When OkHttp receives a 304 Not Modified response, what does it return to the caller?",
                        options = listOf(
                            "An empty response body with status 304",
                            "The original cached response body with status 200",
                            "A network error indicating the resource has not changed",
                            "A null response that the caller must handle"
                        ),
                        correctIndex = 1
                    ),
                    QuizQuestion(
                        question = "Why is it recommended to pin the public key hash rather than the certificate hash?",
                        options = listOf(
                            "Public key hashes are shorter and faster to compute",
                            "Certificate hashes change when the certificate is renewed even if the key remains the same",
                            "Public key pinning is the only approach supported by OkHttp",
                            "Certificate pinning is deprecated in Android 12+"
                        ),
                        correctIndex = 1
                    ),
                    QuizQuestion(
                        question = "What does CacheControl.FORCE_CACHE do when no cached response exists?",
                        options = listOf(
                            "It makes a network request as a fallback",
                            "It throws an IOException with a 504 Gateway Timeout message",
                            "It returns an empty 200 response",
                            "It blocks indefinitely until a network connection is available"
                        ),
                        correctIndex = 1
                    )
                ),
                checklist = null
            )
        ),

        Challenge(
            id = "cat3_network_expert",
            categoryId = "cat3",
            title = "Network Optimization",
            difficulty = Difficulty.EXPERT,
            theoryContent ="""
                Network performance on mobile is constrained by latency, bandwidth, and battery. Optimizing HTTP interactions requires understanding connection lifecycle, protocol features, and request patterns.

                **Connection pooling**: OkHttp maintains a connection pool that reuses TCP connections for requests to the same host. By default it holds up to 5 idle connections for up to 5 minutes. Reusing connections avoids the 3-way TCP handshake (typically 20-100ms on mobile) and TLS negotiation (another 100-300ms). Configure the pool for your workload:

                ```kotlin
                val connectionPool = ConnectionPool(
                    maxIdleConnections = 10,
                    keepAliveDuration = 10,
                    timeUnit = TimeUnit.MINUTES
                )
                val client = OkHttpClient.Builder()
                    .connectionPool(connectionPool)
                    .build()
                ```

                **HTTP/2 multiplexing**: HTTP/2 allows multiple concurrent requests over a single TCP connection. OkHttp supports HTTP/2 automatically when the server supports it via ALPN negotiation in the TLS handshake. This eliminates head-of-line blocking from HTTP/1.1's request queuing and reduces the number of parallel connections needed.

                **Request coalescing and deduplication**: Avoid making the same request multiple times concurrently. A repository layer using `SharedFlow` or a `Mutex`-protected in-flight request map can deduplicate concurrent callers waiting for the same resource:

                ```kotlin
                private val inFlight = ConcurrentHashMap<String, Deferred<User>>()

                suspend fun getUser(id: String): User {
                    return inFlight.getOrPut(id) {
                        coroutineScope { async { api.getUser(id) } }
                    }.await().also { inFlight.remove(id) }
                }
                ```

                **Compression**: OkHttp automatically adds `Accept-Encoding: gzip` and decompresses gzip responses. For request bodies, you can apply gzip compression manually with a `GzipRequestInterceptor` for large payloads. Response compression typically reduces transfer size by 60-80% for JSON.

                **Timeout tuning**: Set separate `connectTimeout`, `readTimeout`, and `writeTimeout` based on your server SLA. On mobile, a 10-second connect timeout and 30-second read timeout are common defaults. For streaming endpoints, set `readTimeout` to 0 (no timeout) to avoid premature disconnection.
            """.trimIndent(),
            requirements = listOf(
                "Configure a ConnectionPool with appropriate maxIdleConnections and keepAliveDuration for a high-traffic API client",
                "Explain how HTTP/2 multiplexing reduces latency compared to HTTP/1.1 persistent connections",
                "Implement request deduplication in a repository layer to prevent concurrent identical requests",
                "Apply appropriate connect, read, and write timeouts to an OkHttpClient",
                "Measure the impact of connection pooling using OkHttp's EventListener API"
            ),
            hints = listOf(
                "Use OkHttpClient.Builder().eventListener(object : EventListener() { ... }) to trace connection events like connectStart, connectEnd, and connectionAcquired",
                "Verify HTTP/2 is being used by checking response.protocol == Protocol.HTTP_2 in a network interceptor",
                "For the deduplication pattern, use a Mutex around the inFlight map access to make it safe for concurrent coroutines"
            ),
            validationType = ValidationType.Combined(
                quiz = listOf(
                    QuizQuestion(
                        question = "What is the primary performance benefit of HTTP/2 multiplexing over HTTP/1.1 persistent connections?",
                        options = listOf(
                            "HTTP/2 uses UDP instead of TCP, eliminating connection setup time",
                            "Multiple requests can share a single TCP connection concurrently without head-of-line blocking",
                            "HTTP/2 compresses headers using gzip, reducing payload size",
                            "HTTP/2 eliminates the need for TLS, reducing handshake overhead"
                        ),
                        correctIndex = 1
                    ),
                    QuizQuestion(
                        question = "OkHttp's default ConnectionPool holds up to 5 idle connections. What happens when a 6th request is made to the same host while 5 connections are idle?",
                        options = listOf(
                            "The request fails with a ConnectionPoolExhaustedException",
                            "OkHttp opens a new connection and the least-recently-used idle connection is evicted",
                            "The request waits until one of the idle connections is freed",
                            "OkHttp reuses one of the idle connections immediately"
                        ),
                        correctIndex = 3
                    ),
                    QuizQuestion(
                        question = "When should you set OkHttp's readTimeout to 0?",
                        options = listOf(
                            "When you want to retry requests automatically after a timeout",
                            "For streaming or long-polling endpoints where the response takes an indefinite time",
                            "For all production requests to avoid false positives from slow servers",
                            "When the server is on localhost and network latency is negligible"
                        ),
                        correctIndex = 1
                    ),
                    QuizQuestion(
                        question = "Which OkHttp API allows you to observe connection lifecycle events such as DNS resolution time and TLS handshake duration?",
                        options = listOf(
                            "Interceptor",
                            "CookieJar",
                            "EventListener",
                            "Authenticator"
                        ),
                        correctIndex = 2
                    )
                ),
                checklist = listOf(
                    ChecklistItem("ConnectionPool configured with explicit maxIdleConnections and keepAliveDuration"),
                    ChecklistItem("Request deduplication implemented using ConcurrentHashMap or Mutex-protected map"),
                    ChecklistItem("EventListener subclass attached to measure connection acquisition time"),
                    ChecklistItem("Timeouts explicitly configured — no reliance on OkHttp defaults for production code")
                ),
                unitTestClass = null
            )
        )
    )
)
