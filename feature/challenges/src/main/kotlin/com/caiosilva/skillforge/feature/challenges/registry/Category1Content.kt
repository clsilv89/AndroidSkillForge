package com.caiosilva.skillforge.feature.challenges.registry

import com.caiosilva.skillforge.core.model.Category
import com.caiosilva.skillforge.core.model.Challenge
import com.caiosilva.skillforge.core.model.ChecklistItem
import com.caiosilva.skillforge.core.model.Difficulty
import com.caiosilva.skillforge.core.model.QuizQuestion
import com.caiosilva.skillforge.core.model.CodeValidationRule
import com.caiosilva.skillforge.core.model.ValidationType

internal fun buildCategory1Full(): Category = Category(
    id = "cat1",
    title = "UI - Views & Components",
    description = "Traditional Android Views, custom components, accessibility, and Material Design.",
    iconName = "ui_views",
    challenges = listOf(

        // region 1.1 Views & Custom Views

        Challenge(
            id = "cat1_views_junior",
            categoryId = "cat1",
            title = "ConstraintLayout Basics",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                ConstraintLayout is a ViewGroup that allows you to position and size widgets in a flexible way without deeply nested view hierarchies. Each child must have at least one horizontal and one vertical constraint attached to the layout boundary, another view, or a guideline.

                Constraints connect a side of a view (top, bottom, start, end) to the corresponding side of another element. Setting both start and end to the parent and adjusting the bias shifts the view horizontally. The same applies vertically.

                ```xml
                <androidx.constraintlayout.widget.ConstraintLayout
                    android:layout_width="match_parent"
                    android:layout_height="match_parent">

                    <TextView
                        android:id="@+id/titleView"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="parent"
                        android:layout_marginTop="16dp" />
                </androidx.constraintlayout.widget.ConstraintLayout>
                ```

                Guidelines are invisible reference lines at a fixed position or percentage of the layout. Chains link two or more views and allow spread, spread_inside, or packed distribution along an axis. Barriers position themselves relative to the most extreme view in a set, which is useful when content lengths vary.

                Using `android:layout_width="0dp"` with start and end constraints makes the view fill the constrained space — this is preferred over `match_parent` inside ConstraintLayout. Always prefer ConstraintLayout at the top level to avoid nested linear or relative layouts that inflate the view hierarchy depth.
            """.trimIndent(),
            requirements = listOf(
                "Build a layout with a title TextView pinned to the top of the parent with 16dp margins",
                "Add a body TextView below the title using a top-to-bottom constraint with 8dp gap",
                "Add a Button centered horizontally at the bottom with a 24dp bottom margin",
                "Use a horizontal Guideline at 50% to position an image in the upper half",
            ),
            validationType = ValidationType.VisualComparison(
                expectedComposableName = "Cat1ViewsJuniorExpected",
                codeStub = """
                    <?xml version="1.0" encoding="utf-8"?>
                    <androidx.constraintlayout.widget.ConstraintLayout
                        xmlns:android="http://schemas.android.com/apk/res/android"
                        xmlns:app="http://schemas.android.com/apk/res-auto"
                        android:layout_width="match_parent"
                        android:layout_height="match_parent">

                        <!-- TODO: Add a title TextView pinned to the top with 16dp margins -->

                        <!-- TODO: Add a body TextView below the title with 8dp gap -->

                        <!-- TODO: Add a Button centered horizontally at the bottom with 24dp margin -->

                        <!-- TODO: Add a horizontal Guideline at 50% and position an image in the upper half -->

                    </androidx.constraintlayout.widget.ConstraintLayout>
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "ConstraintLayout root",
                        pattern = "androidx\\.constraintlayout\\.widget\\.ConstraintLayout",
                        hint = "The root element must be a ConstraintLayout.",
                    ),
                    CodeValidationRule(
                        name = "Title TextView constrained to top",
                        pattern = "layout_constraintTop_toTopOf\\s*=\\s*[\"']parent[\"']",
                        hint = "The title TextView must be constrained to the top of the parent.",
                    ),
                    CodeValidationRule(
                        name = "Body below title constraint",
                        pattern = "layout_constraintTop_toBottomOf",
                        hint = "The body TextView must use a top-to-bottom constraint relative to the title.",
                    ),
                    CodeValidationRule(
                        name = "Button bottom constraint",
                        pattern = "layout_constraintBottom_toBottomOf\\s*=\\s*[\"']parent[\"']",
                        hint = "The Button must be constrained to the bottom of the parent.",
                    ),
                    CodeValidationRule(
                        name = "Horizontal Guideline at 50 percent",
                        pattern = "layout_constraintGuide_percent\\s*=\\s*[\"']0\\.5[\"']",
                        hint = "Add a horizontal Guideline with app:layout_constraintGuide_percent=\"0.5\".",
                    ),
                    CodeValidationRule(
                        name = "0dp width with start and end constraints",
                        pattern = "layout_width\\s*=\\s*[\"']0dp[\"']",
                        hint = "Use android:layout_width=\"0dp\" together with start and end constraints to fill the constrained space.",
                    ),
                ),
                referenceDescription = "A ConstraintLayout screen with a title TextView pinned near the top spanning the full width, a body TextView directly below it, a Button centered at the bottom, and an image positioned in the upper half delimited by a horizontal guideline at 50 percent.",
            ),
            hints = listOf(
                "Use app:layout_constraintHorizontal_bias to offset a view from center",
                "A Guideline with app:layout_constraintGuide_percent=\"0.5\" sits at the vertical midpoint",
                "Setting width to 0dp with start/end constraints is equivalent to match_constraint",
            ),
            relatedTopics = listOf("ConstraintLayout", "ViewGroups", "XML Layouts"),
        ),

        Challenge(
            id = "cat1_views_intermediate",
            categoryId = "cat1",
            title = "Custom View with Canvas",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                Creating a custom View involves subclassing View and overriding at minimum `onDraw(canvas: Canvas)`. Before drawing, the system calls `onMeasure` to determine the view's dimensions based on the MeasureSpec constraints provided by the parent.

                The Canvas object is the drawing surface. Combined with a Paint object, it exposes primitives such as drawRect, drawCircle, drawPath, drawText, and drawBitmap. Paint controls color, stroke width, text size, anti-aliasing, and shader effects.

                ```kotlin
                class CircleProgressView @JvmOverloads constructor(
                    context: Context,
                    attrs: AttributeSet? = null,
                ) : View(context, attrs) {

                    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeWidth = 8f
                        color = Color.BLUE
                    }

                    var progress: Float = 0f
                        set(value) { field = value.coerceIn(0f, 1f); invalidate() }

                    override fun onDraw(canvas: Canvas) {
                        val sweep = 360f * progress
                        val rect = RectF(strokeWidth, strokeWidth,
                            width - strokeWidth, height - strokeWidth)
                        canvas.drawArc(rect, -90f, sweep, false, paint)
                    }
                }
                ```

                Always allocate Paint and Path objects outside `onDraw` — the method is called on every frame invalidation, and allocating inside it causes excessive garbage collection. Call `invalidate()` to request a redraw and `requestLayout()` when the view's size needs to change.

                Custom attributes are declared in `res/values/attrs.xml` and read in the constructor using `context.obtainStyledAttributes`. Always call `recycle()` on the TypedArray after reading to avoid memory leaks.
            """.trimIndent(),
            requirements = listOf(
                "Subclass View and override onDraw to draw a circle with a configurable fill color",
                "Add a custom XML attribute for the circle color and read it in the constructor",
                "Animate the circle radius using a ValueAnimator when a public method is called",
                "Override onMeasure to enforce a 1:1 aspect ratio",
            ),
            validationType = ValidationType.VisualComparison(
                expectedComposableName = "Cat1ViewsIntermediateExpected",
                codeStub = """
                    class CircleView @JvmOverloads constructor(
                        context: Context,
                        attrs: AttributeSet? = null,
                    ) : View(context, attrs) {

                        // TODO: Declare a Paint object outside onDraw
                        // TODO: Read a custom color attribute from attrs

                        var circleColor: Int = Color.BLUE
                            set(value) { field = value; invalidate() }

                        private var animatedRadius: Float = 0f

                        // TODO: Override onMeasure to enforce a 1:1 aspect ratio

                        override fun onDraw(canvas: Canvas) {
                            // TODO: Draw a filled circle using the current animatedRadius and circleColor
                        }

                        fun animateRadius(targetRadius: Float) {
                            // TODO: Use ValueAnimator to animate animatedRadius to targetRadius
                        }
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "View subclass",
                        pattern = "class\\s+\\w+\\s*[^:]*:\\s*View\\s*\\(",
                        hint = "Subclass View and use the @JvmOverloads constructor pattern.",
                    ),
                    CodeValidationRule(
                        name = "Paint allocated outside onDraw",
                        pattern = "private\\s+val\\s+\\w*[Pp]aint\\s*=\\s*Paint",
                        hint = "Declare the Paint as a class-level val, not inside onDraw.",
                    ),
                    CodeValidationRule(
                        name = "onDraw override",
                        pattern = "override\\s+fun\\s+onDraw\\s*\\(\\s*canvas\\s*:\\s*Canvas",
                        hint = "Override onDraw(canvas: Canvas) to perform drawing.",
                    ),
                    CodeValidationRule(
                        name = "onMeasure override for 1:1 ratio",
                        pattern = "override\\s+fun\\s+onMeasure\\s*\\(",
                        hint = "Override onMeasure and call setMeasuredDimension with equal width and height.",
                    ),
                    CodeValidationRule(
                        name = "ValueAnimator for radius animation",
                        pattern = "ValueAnimator\\.ofFloat",
                        hint = "Use ValueAnimator.ofFloat and addUpdateListener to animate the radius.",
                    ),
                    CodeValidationRule(
                        name = "Custom attribute reading",
                        pattern = "obtainStyledAttributes",
                        hint = "Read custom attributes with context.obtainStyledAttributes and call recycle() after.",
                    ),
                ),
                referenceDescription = "A square custom View that renders a filled circle centered in its bounds. The circle color is configurable via a custom XML attribute, and a public method triggers a smooth radius animation that grows the circle to fill the view.",
            ),
            hints = listOf(
                "Declare attrs.xml with <declare-styleable> and retrieve with context.obtainStyledAttributes",
                "Use ValueAnimator.ofFloat and addUpdateListener to drive the animation",
                "In onMeasure, pick the smaller of widthMeasureSpec and heightMeasureSpec for the square",
            ),
            relatedTopics = listOf("Canvas", "Paint", "Custom View", "onDraw", "ValueAnimator"),
        ),

        Challenge(
            id = "cat1_views_advanced",
            categoryId = "cat1",
            title = "Custom ViewGroup",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                A custom ViewGroup controls how its children are measured and positioned. You override `onMeasure(widthMeasureSpec, heightMeasureSpec)` to determine the group's own size after measuring children, and `onLayout(changed, left, top, right, bottom)` to place each child at absolute coordinates relative to the group.

                MeasureSpec encodes both a mode and a size in a single int. The three modes are EXACTLY (fixed size or match_parent), AT_MOST (wrap_content), and UNSPECIFIED (scroll containers). Use `MeasureSpec.getMode` and `MeasureSpec.getSize` to decode them, and `MeasureSpec.makeMeasureSpec` to create specs for children.

                ```kotlin
                override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
                    var totalHeight = paddingTop + paddingBottom
                    val width = MeasureSpec.getSize(widthMeasureSpec)
                    children.forEach { child ->
                        if (child.visibility == GONE) return@forEach
                        measureChild(child, widthMeasureSpec, heightMeasureSpec)
                        totalHeight += child.measuredHeight + (child.layoutParams as MarginLayoutParams).topMargin
                    }
                    setMeasuredDimension(width, resolveSize(totalHeight, heightMeasureSpec))
                }

                override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
                    var top = paddingTop
                    children.forEach { child ->
                        if (child.visibility == GONE) return@forEach
                        val lp = child.layoutParams as MarginLayoutParams
                        child.layout(paddingStart, top + lp.topMargin,
                            paddingStart + child.measuredWidth,
                            top + lp.topMargin + child.measuredHeight)
                        top += lp.topMargin + child.measuredHeight
                    }
                }
                ```

                Override `generateLayoutParams` and `checkLayoutParams` to support custom LayoutParams. If children need margins, return `MarginLayoutParams` from `generateDefaultLayoutParams`. Avoid calling `requestLayout` inside `onLayout` — it triggers an infinite layout pass.
            """.trimIndent(),
            requirements = listOf(
                "Implement a ViewGroup that stacks children vertically with configurable spacing",
                "Support GONE visibility — excluded children must not occupy space",
                "Support margin layout params on each child",
                "Measure the group's height as wrap_content when no explicit height is set",
                "Write a unit test asserting correct child positioning for two children",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat1ViewsAdvancedTest",
                codeStub = """
                    class VerticalStackLayout @JvmOverloads constructor(
                        context: Context,
                        attrs: AttributeSet? = null,
                    ) : ViewGroup(context, attrs) {

                        var spacing: Int = 0

                        override fun generateLayoutParams(attrs: AttributeSet?): LayoutParams =
                            MarginLayoutParams(context, attrs)

                        override fun generateDefaultLayoutParams(): LayoutParams =
                            MarginLayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)

                        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
                            // TODO: Measure each visible child with measureChildWithMargins.
                            // TODO: Sum child heights plus margins and spacing.
                            // TODO: Call setMeasuredDimension with resolveSize for height.
                        }

                        override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
                            // TODO: Place each visible child sequentially, respecting top/bottom margins.
                        }
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "ViewGroup subclass",
                        pattern = "class\\s+\\w+\\s*[^:]*:\\s*ViewGroup\\s*\\(",
                        hint = "Subclass ViewGroup and use the @JvmOverloads constructor.",
                    ),
                    CodeValidationRule(
                        name = "onMeasure override",
                        pattern = "override\\s+fun\\s+onMeasure\\s*\\(",
                        hint = "Override onMeasure to accumulate child heights and call setMeasuredDimension.",
                    ),
                    CodeValidationRule(
                        name = "onLayout override",
                        pattern = "override\\s+fun\\s+onLayout\\s*\\(",
                        hint = "Override onLayout to position each visible child sequentially.",
                    ),
                    CodeValidationRule(
                        name = "GONE visibility check",
                        pattern = "visibility\\s*==\\s*GONE|GONE\\s*->",
                        hint = "Skip children with visibility == GONE so they do not consume space.",
                    ),
                    CodeValidationRule(
                        name = "MarginLayoutParams support",
                        pattern = "MarginLayoutParams",
                        hint = "Return MarginLayoutParams from generateLayoutParams and generateDefaultLayoutParams.",
                    ),
                    CodeValidationRule(
                        name = "measureChildWithMargins usage",
                        pattern = "measureChildWithMargins\\s*\\(",
                        hint = "Use measureChildWithMargins instead of measureChild to respect margin values.",
                    ),
                ),
            ),
            hints = listOf(
                "Use measureChildWithMargins instead of measureChild to respect margins",
                "resolveSize reconciles your computed size with the parent's MeasureSpec",
                "Cast layoutParams to ViewGroup.MarginLayoutParams to access topMargin/bottomMargin",
            ),
            relatedTopics = listOf("ViewGroup", "onLayout", "onMeasure", "MeasureSpec", "Custom Layouts"),
        ),

        Challenge(
            id = "cat1_views_expert",
            categoryId = "cat1",
            title = "Hardware Accelerated Rendering",
            difficulty = Difficulty.EXPERT,
            theoryContent = """
                Android's rendering pipeline has two execution paths: software and hardware. In software rendering, the CPU walks the view hierarchy and executes Canvas draw calls directly into a Bitmap. In hardware rendering (enabled by default since API 14), the GPU processes display lists — serialized sequences of drawing commands compiled for each View — via the RenderThread.

                The RenderThread is a dedicated thread that runs independently of the main thread. It consumes recorded display lists and submits them to the GPU. This means smooth animations can continue even when the main thread is briefly busy, as long as the display list does not change. Calling `invalidate()` schedules a redraw only for the affected View; `requestLayout()` triggers a full measure-layout-draw pass.

                Hardware layers (`View.LAYER_TYPE_HARDWARE`) cache a View's rendered output as a GPU texture. This is useful for animated views to avoid re-recording display lists on every frame. However, they consume GPU memory and must be explicitly removed when no longer needed.

                ```kotlin
                view.setLayerType(View.LAYER_TYPE_HARDWARE, null)
                ObjectAnimator.ofFloat(view, "alpha", 0f, 1f).apply {
                    addListener(object : AnimatorListenerAdapter() {
                        override fun onAnimationEnd(animation: Animator) {
                            view.setLayerType(View.LAYER_TYPE_NONE, null)
                        }
                    })
                    start()
                }
                ```

                Overdraw occurs when pixels are drawn more than once per frame. Use the GPU Overdraw debug tool in Developer Options to visualize it — blue (1x) is acceptable, red (4x+) signals a problem. Reducing background layers and using clipRect inside onDraw are common mitigations. Operations like drawBitmapMesh, certain paint effects (PorterDuff modes), and custom hardware canvas operations can fall back to software rendering even with hardware acceleration enabled.
            """.trimIndent(),
            requirements = listOf(
                "Enable and disable hardware layer on a View around an alpha animation",
                "Demonstrate overdraw detection by explaining the GPU Overdraw color scale",
                "Distinguish between invalidate() and requestLayout() with concrete scenarios",
                "Identify which Canvas operations force a software rendering fallback",
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.Quiz(
                        questions = listOf(
                            QuizQuestion(
                                question = "Which thread executes display list commands submitted to the GPU?",
                                options = listOf(
                                    "Main thread (UI thread)",
                                    "RenderThread",
                                    "AsyncTask thread",
                                    "Binder thread",
                                ),
                                correctIndex = 1,
                                explanation = "The RenderThread is a dedicated background thread that processes display lists and submits draw commands to the GPU, decoupling rendering from main-thread work.",
                            ),
                            QuizQuestion(
                                question = "When should you call requestLayout() instead of invalidate()?",
                                options = listOf(
                                    "When only the visual appearance changes (e.g., color)",
                                    "When the view's size or position needs to change",
                                    "When you want to animate a property smoothly",
                                    "When updating text content only",
                                ),
                                correctIndex = 1,
                                explanation = "invalidate() schedules a redraw without a layout pass. requestLayout() triggers the full measure-layout-draw cycle, which is required when dimensions or position change.",
                            ),
                            QuizQuestion(
                                question = "What is the correct way to use LAYER_TYPE_HARDWARE for an animation?",
                                options = listOf(
                                    "Set it permanently in View's constructor for best performance",
                                    "Set it before the animation starts and remove it in onAnimationEnd",
                                    "It is applied automatically by the system; no manual call needed",
                                    "Set it only when the device has more than 2GB RAM",
                                ),
                                correctIndex = 1,
                                explanation = "Hardware layers should be enabled just before an animation and removed immediately after. Keeping them active wastes GPU memory and can cause stale rendering artifacts.",
                            ),
                        ),
                    ),
                    ValidationType.Checklist(
                        items = listOf(
                            ChecklistItem(
                                description = "Use GPU Overdraw tool in Developer Options to identify red overdraw regions",
                                hint = "Go to Developer Options > Debug GPU Overdraw > Show overdraw areas",
                            ),
                            ChecklistItem(
                                description = "Enable hardware acceleration on a specific View before an animation",
                                hint = "Call view.setLayerType(View.LAYER_TYPE_HARDWARE, null) before animator.start()",
                            ),
                            ChecklistItem(
                                description = "Remove the hardware layer after the animation ends",
                                hint = "Use AnimatorListenerAdapter.onAnimationEnd to call setLayerType(LAYER_TYPE_NONE, null)",
                            ),
                            ChecklistItem(
                                description = "Profile rendering with GPU rendering bars in Developer Options",
                                hint = "Enable Profile GPU Rendering > On screen as bars to see frame timing breakdown",
                            ),
                        ),
                    ),
                ),
            ),
            hints = listOf(
                "Hardware layers cache the view as a GPU texture — ideal for opacity/transform animations",
                "Blue overdraw (1x) is fine; red overdraw (4x) needs investigation",
                "PorterDuff.Mode.XOR and some Shader types force software rendering fallback",
            ),
            relatedTopics = listOf("RenderThread", "Display Lists", "Hardware Acceleration", "Overdraw", "GPU Profiler"),
        ),

        // endregion

        // region 1.2 RecyclerView Mastery

        Challenge(
            id = "cat1_rv_junior",
            categoryId = "cat1",
            title = "RecyclerView with ListAdapter",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                RecyclerView is the standard component for displaying large scrollable lists in Android. Its architecture separates concerns: the LayoutManager handles positioning, the ItemAnimator handles change animations, and the Adapter bridges the data source to the views.

                The ViewHolder pattern caches references to child views to avoid repeated calls to `findViewById`, which would traverse the view tree on every bind. A RecyclerView.ViewHolder subclass holds the binding references and is reused when views scroll off screen.

                ListAdapter extends RecyclerView.Adapter and uses DiffUtil under the hood via a background thread. You provide a DiffUtil.ItemCallback that defines equality rules, and the adapter computes the minimal set of changes (inserts, removes, moves) to animate automatically.

                ```kotlin
                class UserAdapter : ListAdapter<User, UserAdapter.ViewHolder>(UserDiff) {

                    class ViewHolder(val binding: ItemUserBinding) :
                        RecyclerView.ViewHolder(binding.root)

                    object UserDiff : DiffUtil.ItemCallback<User>() {
                        override fun areItemsTheSame(old: User, new: User) = old.id == new.id
                        override fun areContentsTheSame(old: User, new: User) = old == new
                    }

                    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
                        ViewHolder(ItemUserBinding.inflate(LayoutInflater.from(parent.context), parent, false))

                    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
                        val user = getItem(position)
                        holder.binding.nameText.text = user.name
                    }
                }
                ```

                Submit updated lists via `adapter.submitList(newList)`. ListAdapter computes the diff asynchronously and dispatches only the changed item animations. Always submit a new list instance — mutating the current list bypasses DiffUtil and produces incorrect animations.
            """.trimIndent(),
            requirements = listOf(
                "Create a User data class with id (Int) and name (String) fields",
                "Implement a ListAdapter with a DiffUtil.ItemCallback that compares by id",
                "Bind user name and a formatted label to item views in onBindViewHolder",
                "Wire the adapter to a RecyclerView with LinearLayoutManager",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat1RvJuniorTest",
                codeStub = """
                    data class User(val id: Int, val name: String)

                    class UserAdapter : ListAdapter<User, UserAdapter.ViewHolder>(UserDiff) {

                        class ViewHolder(val binding: ItemUserBinding) :
                            RecyclerView.ViewHolder(binding.root)

                        object UserDiff : DiffUtil.ItemCallback<User>() {
                            override fun areItemsTheSame(oldItem: User, newItem: User): Boolean {
                                // TODO: Compare by id
                                return false
                            }

                            override fun areContentsTheSame(oldItem: User, newItem: User): Boolean {
                                // TODO: Compare full equality
                                return false
                            }
                        }

                        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
                            // TODO: Inflate ItemUserBinding and return ViewHolder
                            TODO()
                        }

                        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
                            val user = getItem(position)
                            // TODO: Bind user.name and a formatted label to holder.binding
                        }
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "User data class with id and name",
                        pattern = "data\\s+class\\s+User\\s*\\(.*val\\s+id\\s*:\\s*Int.*val\\s+name\\s*:\\s*String",
                        hint = "Define a User data class with an Int id and String name field.",
                    ),
                    CodeValidationRule(
                        name = "ListAdapter subclass",
                        pattern = "class\\s+\\w+\\s*:\\s*ListAdapter\\s*<",
                        hint = "Extend ListAdapter with the User type and a DiffUtil.ItemCallback.",
                    ),
                    CodeValidationRule(
                        name = "areItemsTheSame comparing by id",
                        pattern = "areItemsTheSame[\\s\\S]*?oldItem\\.id\\s*==\\s*newItem\\.id",
                        hint = "areItemsTheSame must compare items by their id property.",
                    ),
                    CodeValidationRule(
                        name = "areContentsTheSame using equality",
                        pattern = "areContentsTheSame[\\s\\S]*?oldItem\\s*==\\s*newItem",
                        hint = "areContentsTheSame should compare the entire User for full equality.",
                    ),
                    CodeValidationRule(
                        name = "ViewHolder with ViewBinding",
                        pattern = "class\\s+ViewHolder\\s*\\(.*Binding\\)",
                        hint = "The ViewHolder should hold a ViewBinding reference to avoid repeated findViewById calls.",
                    ),
                ),
            ),
            hints = listOf(
                "areItemsTheSame checks identity (same database row); areContentsTheSame checks equality",
                "Never modify the list passed to submitList — create a new list for each update",
                "Use ViewBinding in ViewHolder to avoid repeated findViewById calls",
            ),
            relatedTopics = listOf("RecyclerView", "ListAdapter", "DiffUtil", "ViewHolder", "LayoutManager"),
        ),

        Challenge(
            id = "cat1_rv_intermediate",
            categoryId = "cat1",
            title = "Multiple View Types",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                RecyclerView supports heterogeneous lists by mapping each item to an integer view type via `getItemViewType(position)`. The adapter then inflates different layouts and creates different ViewHolder subclasses for each type.

                Modeling list items as a sealed class keeps the type logic in one place and makes exhaustive when expressions possible:

                ```kotlin
                sealed class FeedItem {
                    data class Header(val title: String) : FeedItem()
                    data class Content(val id: Int, val body: String) : FeedItem()
                    data object Divider : FeedItem()
                }
                ```

                In the adapter, map the sealed class to a stable view type integer and inflate accordingly:

                ```kotlin
                override fun getItemViewType(position: Int) = when (items[position]) {
                    is FeedItem.Header -> VIEW_TYPE_HEADER
                    is FeedItem.Content -> VIEW_TYPE_CONTENT
                    is FeedItem.Divider -> VIEW_TYPE_DIVIDER
                }

                override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder =
                    when (viewType) {
                        VIEW_TYPE_HEADER -> HeaderViewHolder(...)
                        VIEW_TYPE_CONTENT -> ContentViewHolder(...)
                        else -> DividerViewHolder(...)
                    }
                ```

                Using ListAdapter with multiple view types requires a DiffUtil.ItemCallback that handles the sealed hierarchy — `areItemsTheSame` should check type and identity, while `areContentsTheSame` should only return true for identical items of the same type.
            """.trimIndent(),
            requirements = listOf(
                "Define a sealed class FeedItem with Header, Content, and Divider subtypes",
                "Implement getItemViewType returning distinct constants for each subtype",
                "Create separate ViewHolder classes for each view type",
                "Ensure DiffUtil correctly differentiates items of different types",
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.UnitTest(
                        testClassName = "Cat1RvIntermediateTest",
                        codeStub = """
                            sealed class FeedItem {
                                data class Header(val title: String) : FeedItem()
                                data class Content(val id: Int, val body: String) : FeedItem()
                                data object Divider : FeedItem()
                            }

                            class FeedAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

                                companion object {
                                    const val VIEW_TYPE_HEADER = 0
                                    const val VIEW_TYPE_CONTENT = 1
                                    const val VIEW_TYPE_DIVIDER = 2
                                }

                                private val items: MutableList<FeedItem> = mutableListOf()

                                override fun getItemViewType(position: Int): Int {
                                    // TODO: Return the correct constant based on item type
                                    return VIEW_TYPE_CONTENT
                                }

                                override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                                    // TODO: Inflate the correct layout and return the matching ViewHolder
                                    TODO()
                                }

                                override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                                    // TODO: Cast holder and bind the data for the matching item type
                                }

                                override fun getItemCount(): Int = items.size
                            }
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "Sealed class FeedItem with three subtypes",
                                pattern = "sealed\\s+class\\s+FeedItem[\\s\\S]*?data\\s+class\\s+Header[\\s\\S]*?data\\s+class\\s+Content[\\s\\S]*?data\\s+object\\s+Divider",
                                hint = "Define FeedItem as a sealed class with Header, Content, and Divider subtypes.",
                            ),
                            CodeValidationRule(
                                name = "getItemViewType implemented",
                                pattern = "override\\s+fun\\s+getItemViewType\\s*\\(",
                                hint = "Override getItemViewType and return a distinct constant for each FeedItem subtype.",
                            ),
                            CodeValidationRule(
                                name = "View type constants defined",
                                pattern = "VIEW_TYPE_HEADER|VIEW_TYPE_CONTENT|VIEW_TYPE_DIVIDER",
                                hint = "Define integer constants for each view type in a companion object.",
                            ),
                            CodeValidationRule(
                                name = "Separate ViewHolder classes",
                                pattern = "class\\s+HeaderViewHolder|class\\s+ContentViewHolder|class\\s+DividerViewHolder",
                                hint = "Create a distinct ViewHolder subclass for each view type.",
                            ),
                        ),
                    ),
                    ValidationType.VisualComparison(
                        expectedComposableName = "Cat1RvIntermediateExpected",
                        codeStub = """
                            // TODO: Build a RecyclerView screen that renders a mixed feed with:
                            // - Section headers (bold title text)
                            // - Content items (body text with an ID label)
                            // - Thin divider lines between sections
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "RecyclerView present in layout",
                                pattern = "RecyclerView|androidx\\.recyclerview\\.widget\\.RecyclerView",
                                hint = "Add a RecyclerView to the layout and wire up the FeedAdapter.",
                            ),
                            CodeValidationRule(
                                name = "LinearLayoutManager attached",
                                pattern = "LinearLayoutManager",
                                hint = "Set a LinearLayoutManager on the RecyclerView.",
                            ),
                        ),
                        referenceDescription = "A vertical list with alternating section headers (large bold text), content items (smaller body text with an ID label), and thin horizontal dividers separating each section.",
                    ),
                ),
            ),
            hints = listOf(
                "Use companion object constants (e.g., VIEW_TYPE_HEADER = 0) for view type integers",
                "In areItemsTheSame, check that both old and new are the same sealed subtype before comparing IDs",
                "A Divider item has no unique identity — compare by position or treat all dividers as equal",
            ),
            relatedTopics = listOf("RecyclerView", "Multiple ViewTypes", "Sealed Classes", "DiffUtil"),
        ),

        Challenge(
            id = "cat1_rv_advanced",
            categoryId = "cat1",
            title = "Drag, Drop & Swipe",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                ItemTouchHelper is the standard mechanism for adding drag-and-drop reordering and swipe-to-dismiss gestures to RecyclerView. Attach it to the RecyclerView and provide a Callback that defines which directions are enabled and how the adapter is notified.

                For drag, enable `UP | DOWN` drag flags. For swipe, enable `START | END` swipe flags. The callback fires `onMove` for drag events and `onSwiped` for swipe events — you must update the backing data and call the corresponding adapter notify methods.

                ```kotlin
                val callback = object : ItemTouchHelper.SimpleCallback(
                    ItemTouchHelper.UP or ItemTouchHelper.DOWN,
                    ItemTouchHelper.START or ItemTouchHelper.END,
                ) {
                    override fun onMove(rv: RecyclerView, dragged: RecyclerView.ViewHolder,
                                        target: RecyclerView.ViewHolder): Boolean {
                        val from = dragged.adapterPosition
                        val to = target.adapterPosition
                        Collections.swap(items, from, to)
                        adapter.notifyItemMoved(from, to)
                        return true
                    }

                    override fun onSwiped(holder: RecyclerView.ViewHolder, direction: Int) {
                        val pos = holder.adapterPosition
                        val removed = items.removeAt(pos)
                        adapter.notifyItemRemoved(pos)
                        // offer undo via Snackbar
                    }
                }
                ItemTouchHelper(callback).attachToRecyclerView(recyclerView)
                ```

                To support an undo action after swipe, store the removed item and re-insert it if the user taps the Snackbar action before it dismisses. Always update the data source before calling adapter notify methods to keep the adapter and data in sync.
            """.trimIndent(),
            requirements = listOf(
                "Attach ItemTouchHelper supporting vertical drag reorder and horizontal swipe dismiss",
                "Update the backing list in onMove and onSwiped before notifying the adapter",
                "Provide an undo Snackbar that re-inserts the swiped item at its original position",
                "Restrict drag to specific view types only (e.g., disallow drag on headers)",
            ),
            validationType = ValidationType.Checklist(
                items = listOf(
                    ChecklistItem(
                        description = "Implement drag reorder: dragging an item updates list order in real time",
                        hint = "Call Collections.swap and notifyItemMoved inside onMove",
                    ),
                    ChecklistItem(
                        description = "Implement swipe dismiss: swiped items are removed from the list",
                        hint = "Remove the item from the backing list and call notifyItemRemoved in onSwiped",
                    ),
                    ChecklistItem(
                        description = "Show a Snackbar with an Undo action after swipe dismiss",
                        hint = "Store the removed item and position, then re-insert on Snackbar action click",
                    ),
                    ChecklistItem(
                        description = "Override getSwipeDirs and getDragDirs to block gestures on header items",
                        hint = "Return 0 from getSwipeDirs when holder is a HeaderViewHolder instance",
                    ),
                ),
            ),
            hints = listOf(
                "Use notifyItemMoved instead of notifyDataSetChanged for smooth drag animation",
                "adapterPosition can be NO_ID (-1) after an item is removed — guard against this in onSwiped",
                "Store removed items in a stack to support multiple sequential undos",
            ),
            relatedTopics = listOf("ItemTouchHelper", "RecyclerView", "Drag and Drop", "Swipe to Dismiss"),
        ),

        Challenge(
            id = "cat1_rv_expert",
            categoryId = "cat1",
            title = "RecyclerView Performance",
            difficulty = Difficulty.EXPERT,
            theoryContent = """
                RecyclerView has several performance tuning APIs that are often overlooked. `setHasFixedSize(true)` tells the RecyclerView that its own size does not change when the adapter content changes, skipping a relayout of the RecyclerView itself. This is a safe optimization for most cases.

                RecycledViewPool allows multiple RecyclerViews to share recycled ViewHolders of the same type. This is particularly useful for nested RecyclerViews where inner lists display the same item types. Set a sufficient pool size to match expected scroll patterns.

                ```kotlin
                val sharedPool = RecyclerView.RecycledViewPool()
                sharedPool.setMaxRecycledViews(VIEW_TYPE_CONTENT, 20)
                innerRecyclerView.setRecycledViewPool(sharedPool)
                ```

                Pre-fetching via `GapWorker` is enabled by default in RecyclerView. It uses idle time on the UI thread to bind the next few items before they scroll into view. You can increase prefetch count via `LinearLayoutManager.setInitialPrefetchItemCount` for nested RecyclerViews.

                Stable IDs improve animation accuracy when using notifyDataSetChanged. By calling `setHasStableIds(true)` and overriding `getItemId()` to return a unique long for each item, DiffUtil and the animator can match old and new items correctly. Combined with ListAdapter, this is rarely needed — submit a new list and let DiffUtil handle it. Always prefer ListAdapter over manual notify calls.
            """.trimIndent(),
            requirements = listOf(
                "Apply setHasFixedSize(true) appropriately and explain when it would cause bugs",
                "Configure a shared RecycledViewPool for a nested RecyclerView scenario",
                "Set initial prefetch count on a nested LayoutManager",
                "Enable stable IDs and implement getItemId with unique values",
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.Quiz(
                        questions = listOf(
                            QuizQuestion(
                                question = "When is setHasFixedSize(true) unsafe to use?",
                                options = listOf(
                                    "When items have variable height",
                                    "When the RecyclerView's own size can change due to adapter content changes",
                                    "When using a GridLayoutManager",
                                    "When stable IDs are enabled",
                                ),
                                correctIndex = 1,
                                explanation = "setHasFixedSize(true) skips relayout of the RecyclerView itself. If adding or removing items causes the RecyclerView to resize (e.g., it uses wrap_content), this optimization will produce incorrect results.",
                            ),
                            QuizQuestion(
                                question = "What is the primary purpose of RecycledViewPool in nested RecyclerViews?",
                                options = listOf(
                                    "To persist ViewHolder state across configuration changes",
                                    "To share recycled ViewHolder instances between multiple RecyclerViews",
                                    "To prefetch items before they scroll into view",
                                    "To increase the maximum scroll velocity",
                                ),
                                correctIndex = 1,
                                explanation = "RecycledViewPool allows multiple RecyclerViews to share a common pool of recycled ViewHolders. In nested list scenarios, this reduces ViewHolder creation overhead significantly.",
                            ),
                            QuizQuestion(
                                question = "Which API increases the number of items prefetched by a nested RecyclerView's LayoutManager?",
                                options = listOf(
                                    "recyclerView.setItemViewCacheSize()",
                                    "layoutManager.setInitialPrefetchItemCount()",
                                    "adapter.setHasStableIds(true)",
                                    "recyclerView.setHasFixedSize(true)",
                                ),
                                correctIndex = 1,
                                explanation = "setInitialPrefetchItemCount tells the GapWorker how many items the nested LayoutManager is likely to display, allowing it to prefetch the right number of items during idle time.",
                            ),
                        ),
                    ),
                    ValidationType.Checklist(
                        items = listOf(
                            ChecklistItem(
                                description = "Call setHasFixedSize(true) on a RecyclerView with a fixed layout_height",
                                hint = "Safe when the RecyclerView itself does not wrap_content based on item count",
                            ),
                            ChecklistItem(
                                description = "Create a shared RecycledViewPool and attach it to nested RecyclerViews",
                                hint = "Instantiate RecycledViewPool once and call setRecycledViewPool on each inner RV",
                            ),
                            ChecklistItem(
                                description = "Set initial prefetch item count matching the visible item count in the inner list",
                                hint = "linearLayoutManager.initialPrefetchItemCount = expectedVisibleItems",
                            ),
                            ChecklistItem(
                                description = "Profile scroll performance with Systrace or Android Studio Profiler to verify frame drops are eliminated",
                                hint = "Look for Choreographer#doFrame exceeding 16ms in the CPU trace",
                            ),
                        ),
                    ),
                ),
            ),
            hints = listOf(
                "setHasFixedSize does not mean items have fixed sizes — it means the RecyclerView's own bounds are fixed",
                "For nested horizontal RecyclerViews, set initialPrefetchItemCount to the number of visible horizontal items",
                "ListAdapter + DiffUtil is almost always preferable over manual notifyDataSetChanged",
            ),
            relatedTopics = listOf("RecyclerView", "RecycledViewPool", "GapWorker", "Prefetch", "Performance"),
        ),

        // endregion

        // region 1.3 WebView

        Challenge(
            id = "cat1_webview_junior",
            categoryId = "cat1",
            title = "Loading Content in WebView",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                WebView embeds a web browsing engine inside an Android Activity or Fragment. It is backed by Chromium on modern Android versions. To use it, add the view to your layout and configure it via WebSettings before loading content.

                The two most common content loading methods are `loadUrl` for remote URLs and `loadData`/`loadDataWithBaseURL` for locally generated HTML. Always set a base URL when loading local HTML with relative resources — `loadData` without a base URL cannot resolve relative paths.

                ```kotlin
                val webView: WebView = binding.webView
                webView.settings.apply {
                    javaScriptEnabled = false   // disable unless required
                    domStorageEnabled = true
                    cacheMode = WebSettings.LOAD_DEFAULT
                }

                // Load a URL
                webView.loadUrl("https://example.com")

                // Load local HTML
                val html = "<html><body><h1>Hello</h1></body></html>"
                webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
                ```

                Register a WebViewClient to intercept page navigation events. Override `shouldOverrideUrlLoading` to decide whether the WebView or an external browser handles a URL. Without a WebViewClient, clicking links opens the system browser rather than staying in the WebView.

                Handle the back button by checking `webView.canGoBack()` before calling `webView.goBack()` to give the user in-WebView navigation history.
            """.trimIndent(),
            requirements = listOf(
                "Configure WebSettings with appropriate security defaults (JavaScript disabled by default)",
                "Load a remote URL using loadUrl inside a WebViewClient",
                "Load local HTML content using loadDataWithBaseURL",
                "Override onBackPressed to navigate WebView history before finishing the Activity",
            ),
            validationType = ValidationType.Checklist(
                items = listOf(
                    ChecklistItem(
                        description = "Create a WebView and configure WebSettings with javaScriptEnabled = false",
                        hint = "Access settings via webView.settings; set javaScriptEnabled only if the content requires it",
                    ),
                    ChecklistItem(
                        description = "Set a WebViewClient to intercept page loads and prevent external browser launches",
                        hint = "webView.webViewClient = WebViewClient(); override shouldOverrideUrlLoading to return false",
                    ),
                    ChecklistItem(
                        description = "Load a URL with webView.loadUrl() and handle loading state with WebViewClient.onPageFinished",
                        hint = "Show a ProgressBar until onPageFinished fires, then hide it",
                    ),
                    ChecklistItem(
                        description = "Handle the back button to go back in WebView history before closing the screen",
                        hint = "Check webView.canGoBack() in onBackPressedDispatcher callback",
                    ),
                ),
            ),
            hints = listOf(
                "Never enable javaScriptEnabled unless the content explicitly requires it",
                "Use WebViewAssetLoader instead of file:// URIs to load local assets securely",
                "Add android:usesCleartextTraffic=\"false\" in the manifest to block accidental HTTP loads",
            ),
            relatedTopics = listOf("WebView", "WebSettings", "WebViewClient", "loadUrl", "Back Navigation"),
        ),

        Challenge(
            id = "cat1_webview_intermediate",
            categoryId = "cat1",
            title = "JavaScript Bridge",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                A JavaScript bridge allows web content inside a WebView to call Kotlin methods and vice versa. On the Kotlin side, you expose an object annotated with `@JavascriptInterface` and register it via `addJavascriptInterface`. On the JavaScript side, the object is accessed by the name you provided.

                ```kotlin
                class WebAppInterface(private val context: Context) {
                    @JavascriptInterface
                    fun showToast(message: String) {
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }

                    @JavascriptInterface
                    fun getDeviceModel(): String = android.os.Build.MODEL
                }

                webView.settings.javaScriptEnabled = true
                webView.addJavascriptInterface(WebAppInterface(this), "Android")
                ```

                In the HTML/JS side, call the interface directly:

                ```javascript
                window.Android.showToast("Hello from JS");
                const model = window.Android.getDeviceModel();
                ```

                To call JavaScript from Kotlin, use `evaluateJavascript` for API 19+ — it returns the result asynchronously in a callback. Avoid the older `loadUrl("javascript:...")` approach as it is fire-and-forget without a return value.

                ```kotlin
                webView.evaluateJavascript("(function(){ return document.title; })();") { result ->
                    Log.d("WebView", "Page title: ${'$'}result")
                }
                ```

                Security note: only add `@JavascriptInterface` to methods you intend to expose. Any object registered via `addJavascriptInterface` is fully accessible to the page JavaScript, which is a serious attack surface if loading untrusted content.
            """.trimIndent(),
            requirements = listOf(
                "Create a JavascriptInterface class with at least two @JavascriptInterface annotated methods",
                "Register the interface and enable JavaScript in WebSettings",
                "Call a JavaScript function from Kotlin using evaluateJavascript",
                "Return a value from the bridge back to JavaScript and process it",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat1WebviewIntermediateTest",
                codeStub = """
                    class WebAppInterface(private val context: Context) {

                        // TODO: Annotate with @JavascriptInterface and implement showToast
                        fun showToast(message: String) {
                        }

                        // TODO: Annotate with @JavascriptInterface and return the device model string
                        fun getDeviceModel(): String = ""
                    }

                    class WebBridgeActivity : AppCompatActivity() {

                        private lateinit var webView: WebView

                        override fun onCreate(savedInstanceState: Bundle?) {
                            super.onCreate(savedInstanceState)
                            setContentView(R.layout.activity_web_bridge)
                            webView = findViewById(R.id.webView)

                            // TODO: Enable JavaScript in WebSettings
                            // TODO: Register WebAppInterface under the name "Android"
                            // TODO: Load the target URL
                        }

                        fun queryPageTitle() {
                            // TODO: Use evaluateJavascript to fetch document.title and log the result
                        }
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "JavascriptInterface annotation present",
                        pattern = "@JavascriptInterface",
                        hint = "Annotate every method you want to expose to JavaScript with @JavascriptInterface.",
                    ),
                    CodeValidationRule(
                        name = "JavaScript enabled in WebSettings",
                        pattern = "javaScriptEnabled\\s*=\\s*true",
                        hint = "Set webView.settings.javaScriptEnabled = true before registering the interface.",
                    ),
                    CodeValidationRule(
                        name = "addJavascriptInterface called",
                        pattern = "addJavascriptInterface\\s*\\(",
                        hint = "Register the interface with webView.addJavascriptInterface(obj, \"Android\").",
                    ),
                    CodeValidationRule(
                        name = "evaluateJavascript used",
                        pattern = "evaluateJavascript\\s*\\(",
                        hint = "Use webView.evaluateJavascript() to call JavaScript from Kotlin and receive the result.",
                    ),
                    CodeValidationRule(
                        name = "At least two bridge methods",
                        pattern = "@JavascriptInterface[\\s\\S]*?@JavascriptInterface",
                        hint = "Expose at least two @JavascriptInterface methods: one for actions and one that returns a value.",
                    ),
                ),
            ),
            hints = listOf(
                "@JavascriptInterface methods are called on a background thread — use runOnUiThread for UI operations",
                "evaluateJavascript result is a JSON-encoded string; parse it accordingly",
                "Remove the interface with removeJavascriptInterface when the WebView is no longer needed",
            ),
            relatedTopics = listOf("WebView", "JavascriptInterface", "evaluateJavascript", "JS Bridge", "Security"),
        ),

        Challenge(
            id = "cat1_webview_advanced",
            categoryId = "cat1",
            title = "Cookie & Cache Management",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                CookieManager manages the cookies stored for WebView sessions. It is a process-wide singleton. Use `setCookie(url, value)` to inject cookies before loading a URL — useful for passing authentication tokens to a web page. Use `getCookie(url)` to read cookies the page has set.

                ```kotlin
                val cookieManager = CookieManager.getInstance()
                cookieManager.setAcceptCookie(true)
                cookieManager.setCookie("https://example.com", "session_id=abc123; Path=/; Secure")
                cookieManager.flush()   // persist to storage
                webView.loadUrl("https://example.com/dashboard")
                ```

                WebView caching is controlled by `WebSettings.cacheMode`. LOAD_DEFAULT uses the HTTP cache headers. LOAD_CACHE_ELSE_NETWORK serves from cache when available, falling back to network. LOAD_NO_CACHE bypasses the cache entirely. LOAD_CACHE_ONLY serves only from cache.

                To intercept requests and serve custom responses, override `shouldInterceptRequest` in a WebViewClient:

                ```kotlin
                override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                    if (request.url.path?.endsWith(".json") == true) {
                        val data = loadLocalJson(request.url.lastPathSegment)
                        return WebResourceResponse("application/json", "UTF-8",
                            data.byteInputStream())
                    }
                    return null   // let the WebView handle it normally
                }
                ```

                Return null from `shouldInterceptRequest` to pass the request through to the network. Returning a `WebResourceResponse` replaces the network response entirely, which is useful for offline caching or mocking API responses in tests.
            """.trimIndent(),
            requirements = listOf(
                "Inject an authentication cookie before loading a URL",
                "Configure cacheMode for offline fallback behavior",
                "Intercept specific URL patterns in shouldInterceptRequest and return local responses",
                "Clear all cookies programmatically and verify they are removed",
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.Quiz(
                        questions = listOf(
                            QuizQuestion(
                                question = "Which cacheMode value serves content from the cache when available and falls back to network?",
                                options = listOf(
                                    "LOAD_DEFAULT",
                                    "LOAD_CACHE_ELSE_NETWORK",
                                    "LOAD_CACHE_ONLY",
                                    "LOAD_NO_CACHE",
                                ),
                                correctIndex = 1,
                                explanation = "LOAD_CACHE_ELSE_NETWORK always checks the cache first and only goes to the network if the cache has no entry. LOAD_DEFAULT respects HTTP cache headers (Cache-Control, Expires).",
                            ),
                            QuizQuestion(
                                question = "What does returning null from shouldInterceptRequest do?",
                                options = listOf(
                                    "Blocks the request silently",
                                    "Allows the WebView to handle the request normally via the network",
                                    "Returns an empty 200 response",
                                    "Throws a SecurityException",
                                ),
                                correctIndex = 1,
                                explanation = "Returning null signals to the WebView that you are not intercepting this request, so it proceeds with the normal network fetch.",
                            ),
                            QuizQuestion(
                                question = "After calling CookieManager.setCookie, what must you call to persist the cookie to storage?",
                                options = listOf(
                                    "cookieManager.sync()",
                                    "cookieManager.flush()",
                                    "cookieManager.commit()",
                                    "cookieManager.save()",
                                ),
                                correctIndex = 1,
                                explanation = "CookieManager.flush() writes pending cookies to persistent storage. Without it, cookies may be lost if the app is terminated before the next automatic flush.",
                            ),
                        ),
                    ),
                    ValidationType.UnitTest(
                        testClassName = "Cat1WebviewAdvancedTest",
                        codeStub = """
                            class WebCacheActivity : AppCompatActivity() {

                                private lateinit var webView: WebView

                                override fun onCreate(savedInstanceState: Bundle?) {
                                    super.onCreate(savedInstanceState)
                                    webView = WebView(this)
                                    setContentView(webView)

                                    // TODO: Inject an auth cookie via CookieManager before loading the URL
                                    // TODO: Set cacheMode for offline fallback (LOAD_CACHE_ELSE_NETWORK)
                                    // TODO: Assign a WebViewClient that intercepts .json URL patterns
                                    webView.loadUrl("https://example.com/dashboard")
                                }

                                fun clearAllCookies() {
                                    // TODO: Remove all cookies and flush the CookieManager
                                }
                            }

                            class InterceptingWebViewClient : WebViewClient() {
                                override fun shouldInterceptRequest(
                                    view: WebView,
                                    request: WebResourceRequest,
                                ): WebResourceResponse? {
                                    // TODO: Return a local WebResourceResponse for .json paths,
                                    //        null for everything else
                                    return null
                                }
                            }
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "CookieManager.setCookie called",
                                pattern = "CookieManager\\.getInstance\\s*\\(\\s*\\)[\\s\\S]*?\\.setCookie\\s*\\(",
                                hint = "Get the CookieManager instance and call setCookie before loading the URL.",
                            ),
                            CodeValidationRule(
                                name = "CookieManager.flush called",
                                pattern = "\\.flush\\s*\\(\\s*\\)",
                                hint = "Call cookieManager.flush() after setting cookies to persist them before page load.",
                            ),
                            CodeValidationRule(
                                name = "cacheMode set to LOAD_CACHE_ELSE_NETWORK",
                                pattern = "cacheMode\\s*=\\s*WebSettings\\.LOAD_CACHE_ELSE_NETWORK",
                                hint = "Set webView.settings.cacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK for offline fallback.",
                            ),
                            CodeValidationRule(
                                name = "shouldInterceptRequest overridden",
                                pattern = "override\\s+fun\\s+shouldInterceptRequest\\s*\\(",
                                hint = "Override shouldInterceptRequest in your WebViewClient to intercept specific URL patterns.",
                            ),
                            CodeValidationRule(
                                name = "WebResourceResponse returned for intercepted paths",
                                pattern = "WebResourceResponse\\s*\\(",
                                hint = "Return a WebResourceResponse with the local data when the URL matches your pattern.",
                            ),
                        ),
                    ),
                ),
            ),
            hints = listOf(
                "Call CookieManager.flush() after setting cookies to ensure they are persisted before the page loads",
                "shouldInterceptRequest runs on a background thread — do not touch the UI from inside it",
                "WebResourceResponse accepts an InputStream, so you can serve assets from the APK",
            ),
            relatedTopics = listOf("CookieManager", "WebSettings", "shouldInterceptRequest", "WebResourceResponse", "Cache"),
        ),

        Challenge(
            id = "cat1_webview_expert",
            categoryId = "cat1",
            title = "WebView Security",
            difficulty = Difficulty.EXPERT,
            theoryContent = """
                WebView surfaces are a significant attack vector if not configured correctly. The most common vulnerabilities are cross-site scripting (XSS) via injected JavaScript interfaces, insecure file access, and improper SSL error handling.

                JavaScript interfaces registered with `addJavascriptInterface` are accessible to all JavaScript running on the page, including third-party scripts and injected malicious code. Only load trusted content with JavaScript enabled. If you must support third-party content, consider sandboxing it in a separate process.

                File access must be explicitly restricted. By default, WebView can access `file://` URIs within the app's data directory. Disable this with:

                ```kotlin
                webView.settings.apply {
                    allowFileAccess = false
                    allowContentAccess = false
                    allowFileAccessFromFileURLs = false
                    allowUniversalAccessFromFileURLs = false
                }
                ```

                SSL errors must never be silently ignored. Overriding `onReceivedSslError` and calling `handler.proceed()` unconditionally defeats HTTPS and exposes users to MITM attacks. The correct approach is to call `handler.cancel()` and display an error message.

                ```kotlin
                override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: SslError) {
                    handler.cancel()  // never call handler.proceed() in production
                    showSslErrorMessage(error)
                }
                ```

                Use `WebViewAssetLoader` to serve local assets over a virtual https:// domain rather than file:// URIs, which avoids same-origin policy issues and removes the file:// attack surface. Always apply network security config to restrict cleartext traffic.
            """.trimIndent(),
            requirements = listOf(
                "Disable all file access settings when loading remote content",
                "Override onReceivedSslError to cancel and surface the error to the user",
                "Restrict JavaScript bridge exposure to only methods required by the feature",
                "Use WebViewAssetLoader to serve local assets over a virtual HTTPS domain",
            ),
            validationType = ValidationType.Quiz(
                questions = listOf(
                    QuizQuestion(
                        question = "What is the correct action when onReceivedSslError is called?",
                        options = listOf(
                            "Call handler.proceed() to allow the connection",
                            "Call handler.cancel() and notify the user of the error",
                            "Ignore the callback; the system handles it automatically",
                            "Reload the page with HTTP instead of HTTPS",
                        ),
                        correctIndex = 1,
                        explanation = "handler.proceed() bypasses SSL validation entirely. The correct approach is handler.cancel() to abort the connection and inform the user, preserving HTTPS security guarantees.",
                    ),
                    QuizQuestion(
                        question = "Which WebSettings property, when true, allows JavaScript in a file:// page to access any origin?",
                        options = listOf(
                            "allowFileAccess",
                            "allowUniversalAccessFromFileURLs",
                            "domStorageEnabled",
                            "allowContentAccess",
                        ),
                        correctIndex = 1,
                        explanation = "allowUniversalAccessFromFileURLs permits JavaScript loaded via file:// to make cross-origin requests, effectively disabling the same-origin policy. It must be false in production.",
                    ),
                    QuizQuestion(
                        question = "What does WebViewAssetLoader provide that loading via file:// URIs does not?",
                        options = listOf(
                            "Faster asset loading from disk",
                            "Assets served over a virtual HTTPS origin, respecting same-origin policy",
                            "Automatic cache invalidation for changed assets",
                            "Support for WebP images",
                        ),
                        correctIndex = 1,
                        explanation = "WebViewAssetLoader intercepts requests to a configurable https:// domain and maps them to APK assets or resources, avoiding the security issues of file:// URI access.",
                    ),
                    QuizQuestion(
                        question = "Which approach is safe for passing an auth token to web content in a WebView?",
                        options = listOf(
                            "Append the token as a query parameter in the URL",
                            "Inject it as an HTTP header or set it as a cookie before loading",
                            "Expose it via a JavascriptInterface getter method",
                            "Embed it directly in the HTML loaded via loadData",
                        ),
                        correctIndex = 1,
                        explanation = "Setting a cookie via CookieManager or adding an Authorization header avoids exposing the token in the URL (which appears in logs and referrer headers) or in JavaScript-accessible strings.",
                    ),
                    QuizQuestion(
                        question = "When loading third-party web content, which setting should always be disabled?",
                        options = listOf(
                            "domStorageEnabled",
                            "javaScriptEnabled when combined with addJavascriptInterface",
                            "cacheMode = LOAD_DEFAULT",
                            "setBuiltInZoomControls(true)",
                        ),
                        correctIndex = 1,
                        explanation = "Enabling JavaScript while a JavascriptInterface is registered on a page loading third-party content allows any script on that page to call your Kotlin methods, which is a critical security vulnerability.",
                    ),
                ),
            ),
            hints = listOf(
                "Google Play policy prohibits shipping apps that call handler.proceed() in onReceivedSslError",
                "Use Android Network Security Configuration to block cleartext HTTP at the OS level",
                "Remove JavascriptInterface registrations when they are no longer needed",
            ),
            relatedTopics = listOf("WebView Security", "SSL Errors", "XSS", "JavascriptInterface", "WebViewAssetLoader"),
        ),

        // endregion

        // region 1.4 Accessibility

        Challenge(
            id = "cat1_a11y_junior",
            categoryId = "cat1",
            title = "Content Descriptions",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                Accessibility services like TalkBack use `contentDescription` to describe non-text elements to users with visual impairments. For ImageViews, Buttons with icons, and custom drawn views, a meaningful content description is mandatory.

                ```xml
                <ImageButton
                    android:id="@+id/likeButton"
                    android:src="@drawable/ic_heart"
                    android:contentDescription="@string/like_this_post" />
                ```

                When a view has a text label visible on screen, additional content descriptions are redundant and add noise. Set `android:importantForAccessibility="no"` on purely decorative images so TalkBack skips them entirely.

                Focusable compound views — such as a card containing a title and subtitle — should expose a single meaningful description rather than each child being read separately. Group them using `android:focusable="true"` on the container with a combined description, and set `android:importantForAccessibility="noHideDescendants"` on the container to suppress individual child announcements.

                ```kotlin
                binding.cardContainer.apply {
                    isFocusable = true
                    contentDescription = "${'$'}{product.name}, ${'$'}{product.price}"
                    ViewCompat.setImportantForAccessibility(this,
                        ViewCompat.IMPORTANT_FOR_ACCESSIBILITY_YES)
                }
                ```

                Test with TalkBack enabled (Settings > Accessibility > TalkBack) and swipe through your UI to verify every interactive element has a clear, contextual description that conveys purpose, not just appearance.
            """.trimIndent(),
            requirements = listOf(
                "Add contentDescription to all ImageButtons and icon-only Buttons",
                "Mark decorative images with importantForAccessibility=\"no\"",
                "Group a compound card view with a single combined content description",
                "Verify TalkBack reads elements in the correct logical order",
            ),
            validationType = ValidationType.Checklist(
                items = listOf(
                    ChecklistItem(
                        description = "Every icon-only button has a non-empty contentDescription string resource",
                        hint = "Check with Accessibility Scanner or manually enable TalkBack and focus on each button",
                        isAutoVerifiable = false,
                    ),
                    ChecklistItem(
                        description = "Decorative dividers and background images have importantForAccessibility set to no",
                        hint = "Set android:importantForAccessibility=\"no\" in XML or ViewCompat.setImportantForAccessibility(v, NO)",
                        isAutoVerifiable = false,
                    ),
                    ChecklistItem(
                        description = "Compound card view reads as a single item in TalkBack with a meaningful description",
                        hint = "Set focusable=true and contentDescription on the container, importantForAccessibility=noHideDescendants",
                        isAutoVerifiable = false,
                    ),
                    ChecklistItem(
                        description = "No content description duplicates the visible text label on the same element",
                        hint = "When android:text is present, contentDescription is redundant — remove it",
                        isAutoVerifiable = false,
                    ),
                ),
            ),
            hints = listOf(
                "Install Accessibility Scanner from the Play Store for automated content description checks",
                "contentDescription strings should describe purpose (\"Close dialog\") not appearance (\"X icon\")",
                "Use string resources for content descriptions to support localization",
            ),
            relatedTopics = listOf("Accessibility", "TalkBack", "contentDescription", "importantForAccessibility"),
        ),

        Challenge(
            id = "cat1_a11y_intermediate",
            categoryId = "cat1",
            title = "Custom Accessibility Actions",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                AccessibilityNodeInfo represents a single node in the accessibility tree and carries the information TalkBack presents to users. When the built-in actions (click, long click, scroll) do not cover your UI's interactions, you can add custom actions that appear in TalkBack's local context menu.

                Custom actions are added via `ViewCompat.addAccessibilityAction` (AndroidX) or directly on the AccessibilityNodeInfoCompat. Each action has a human-readable label and an action ID. The ID is used to identify which action was triggered in `performAccessibilityAction`.

                ```kotlin
                ViewCompat.addAccessibilityAction(swipeableCard, "Dismiss") { view, arguments ->
                    dismissCard(view)
                    true   // return true if the action was handled
                }

                ViewCompat.addAccessibilityAction(swipeableCard, "Archive") { view, _ ->
                    archiveCard(view)
                    true
                }
                ```

                Traversal order controls the sequence in which TalkBack moves focus. By default it follows the visual left-to-right, top-to-bottom order. Override it with `ViewCompat.setAccessibilityTraversalBefore` and `setAccessibilityTraversalAfter` to match the logical reading order when the visual layout diverges from it.

                Live regions announce content changes to the user automatically without requiring focus. Set `ViewCompat.setAccessibilityLiveRegion(view, ACCESSIBILITY_LIVE_REGION_POLITE)` for non-critical updates (e.g., a status message) and `ASSERTIVE` for urgent changes that interrupt the current speech.
            """.trimIndent(),
            requirements = listOf(
                "Add two custom accessibility actions to a swipeable card view",
                "Override accessibility traversal order to match logical reading sequence",
                "Set a polite live region on a status TextView that updates periodically",
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.Checklist(
                        items = listOf(
                            ChecklistItem(
                                description = "Custom actions appear in TalkBack's local context menu for the target view",
                                hint = "Use ViewCompat.addAccessibilityAction; swipe up-then-right in TalkBack to open local context menu",
                            ),
                            ChecklistItem(
                                description = "Traversal order is explicitly set so the screen is read in the correct logical sequence",
                                hint = "Use ViewCompat.setAccessibilityTraversalBefore(viewA, viewB.id) where B should be read before A",
                            ),
                            ChecklistItem(
                                description = "Live region TextView announces updates without the user moving focus to it",
                                hint = "Set ACCESSIBILITY_LIVE_REGION_POLITE; update text programmatically to trigger announcement",
                            ),
                        ),
                    ),
                    ValidationType.Quiz(
                        questions = listOf(
                            QuizQuestion(
                                question = "What return value should performAccessibilityAction return when it handles the action?",
                                options = listOf("false", "true", "0", "the action ID"),
                                correctIndex = 1,
                                explanation = "Returning true signals to the accessibility framework that the action was consumed. Returning false indicates it was not handled, and the framework may try the next handler.",
                            ),
                            QuizQuestion(
                                question = "Which live region mode interrupts the current TalkBack speech immediately?",
                                options = listOf(
                                    "ACCESSIBILITY_LIVE_REGION_POLITE",
                                    "ACCESSIBILITY_LIVE_REGION_ASSERTIVE",
                                    "ACCESSIBILITY_LIVE_REGION_NONE",
                                    "ACCESSIBILITY_LIVE_REGION_INTERRUPT",
                                ),
                                correctIndex = 1,
                                explanation = "ASSERTIVE mode interrupts any ongoing speech to announce the change. POLITE queues the announcement after the current speech finishes. Use ASSERTIVE only for genuinely urgent changes.",
                            ),
                            QuizQuestion(
                                question = "How do you expose a custom action that appears in TalkBack's local context menu using AndroidX?",
                                options = listOf(
                                    "Override onTouchEvent and handle the gesture manually",
                                    "Call ViewCompat.addAccessibilityAction(view, label, action)",
                                    "Add an OnClickListener with a matching content description",
                                    "Register a BroadcastReceiver for AccessibilityManager events",
                                ),
                                correctIndex = 1,
                                explanation = "ViewCompat.addAccessibilityAction is the AndroidX API that registers custom actions on an AccessibilityNodeInfo. TalkBack exposes these in its local context menu when the view is focused.",
                            ),
                        ),
                    ),
                ),
            ),
            hints = listOf(
                "Custom actions via ViewCompat.addAccessibilityAction require AndroidX core-ktx",
                "Test custom actions by enabling TalkBack and using the two-finger swipe gesture to open the local context menu",
                "setAccessibilityTraversalAfter(viewA, viewB.id) means viewA is read directly after viewB",
            ),
            relatedTopics = listOf("Accessibility", "AccessibilityNodeInfo", "Custom Actions", "Live Regions", "Traversal Order"),
        ),

        Challenge(
            id = "cat1_a11y_advanced",
            categoryId = "cat1",
            title = "AccessibilityDelegate",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                An AccessibilityDelegate intercepts accessibility event generation and node population for a view without subclassing it. This is the preferred pattern for adding accessibility behavior to views you don't own or for reusing accessibility logic across multiple views.

                `ViewCompat.setAccessibilityDelegate` accepts an `AccessibilityDelegateCompat` instance. Override `onInitializeAccessibilityNodeInfo` to modify the node's properties before it is sent to accessibility services.

                ```kotlin
                ViewCompat.setAccessibilityDelegate(toggleButton, object : AccessibilityDelegateCompat() {
                    override fun onInitializeAccessibilityNodeInfo(
                        host: View,
                        info: AccessibilityNodeInfoCompat,
                    ) {
                        super.onInitializeAccessibilityNodeInfo(host, info)
                        info.roleDescription = "Toggle"
                        info.isCheckable = true
                        info.isChecked = isActive
                        info.addAction(
                            AccessibilityNodeInfoCompat.AccessibilityActionCompat(
                                AccessibilityNodeInfoCompat.ACTION_CLICK,
                                if (isActive) "Deactivate" else "Activate",
                            )
                        )
                    }
                })
                ```

                To announce a text change without moving focus, use `ViewCompat.announceForAccessibility(view, text)`. This is less intrusive than a live region because it fires only when explicitly called, not on every text change.

                Role descriptions set via `info.roleDescription` override the default role (e.g., "Button", "Switch") that TalkBack announces. Use them sparingly and only when the built-in role description is genuinely misleading for your custom component.
            """.trimIndent(),
            requirements = listOf(
                "Set an AccessibilityDelegateCompat on a custom toggle button to report checked state",
                "Override onInitializeAccessibilityNodeInfo to set isCheckable and isChecked dynamically",
                "Use announceForAccessibility to announce a status change when a form is submitted",
                "Write unit tests verifying the AccessibilityNodeInfo properties",
            ),
            validationType = ValidationType.UnitTest(
                testClassName = "Cat1A11yAdvancedTest",
                codeStub = """
                    class ToggleButton @JvmOverloads constructor(
                        context: Context,
                        attrs: AttributeSet? = null,
                    ) : View(context, attrs) {

                        var isActive: Boolean = false
                            set(value) {
                                field = value
                                // TODO: Invalidate and refresh the accessibility delegate
                            }

                        init {
                            // TODO: Set an AccessibilityDelegateCompat that reports:
                            //   - roleDescription = "Toggle"
                            //   - isCheckable = true
                            //   - isChecked = isActive
                            //   - dynamic action label ("Activate" or "Deactivate")
                        }

                        fun submitForm() {
                            // TODO: Call announceForAccessibility with a success message
                        }
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "AccessibilityDelegateCompat set",
                        pattern = "ViewCompat\\.setAccessibilityDelegate\\s*\\(",
                        hint = "Use ViewCompat.setAccessibilityDelegate to attach the delegate without subclassing.",
                    ),
                    CodeValidationRule(
                        name = "onInitializeAccessibilityNodeInfo overridden",
                        pattern = "override\\s+fun\\s+onInitializeAccessibilityNodeInfo\\s*\\(",
                        hint = "Override onInitializeAccessibilityNodeInfo and always call super first.",
                    ),
                    CodeValidationRule(
                        name = "isCheckable and isChecked set on node info",
                        pattern = "info\\.isCheckable\\s*=\\s*true[\\s\\S]*?info\\.isChecked",
                        hint = "Set info.isCheckable = true and info.isChecked = isActive on the AccessibilityNodeInfoCompat.",
                    ),
                    CodeValidationRule(
                        name = "roleDescription set",
                        pattern = "info\\.roleDescription\\s*=",
                        hint = "Set info.roleDescription to override the default role announced by TalkBack.",
                    ),
                    CodeValidationRule(
                        name = "announceForAccessibility called",
                        pattern = "ViewCompat\\.announceForAccessibility\\s*\\(",
                        hint = "Call ViewCompat.announceForAccessibility(view, message) to announce form submission.",
                    ),
                ),
            ),
            hints = listOf(
                "Always call super.onInitializeAccessibilityNodeInfo before adding your modifications",
                "AccessibilityNodeInfoCompat.isChecked must match the actual visual state — keep them in sync",
                "announceForAccessibility is fire-and-forget; it does not change focus",
            ),
            relatedTopics = listOf("AccessibilityDelegate", "AccessibilityNodeInfo", "TalkBack", "announceForAccessibility"),
        ),

        Challenge(
            id = "cat1_a11y_expert",
            categoryId = "cat1",
            title = "Full Accessibility Audit",
            difficulty = Difficulty.EXPERT,
            theoryContent = """
                A complete accessibility audit covers conformance to WCAG 2.1 Level AA criteria adapted for mobile. The key areas are perceivability (content descriptions, color contrast), operability (touch targets, keyboard/switch navigation), understandability (focus order, form labels), and robustness (works with TalkBack, Switch Access, and Voice Access).

                Color contrast ratios must be at least 4.5:1 for normal text and 3:1 for large text (18sp regular or 14sp bold). Use the Accessibility Scanner or the Material Design color contrast tool to validate. Never convey meaning through color alone — always pair it with a text or icon indicator.

                Touch targets must be at least 48x48dp per Google's guidelines (WCAG recommends 44x44 CSS px). Use `ViewCompat.setMinimumTouchTargetSize` or wrap small views in a touch delegate to expand their interactive area without changing their visual appearance.

                ```kotlin
                val delegate = TouchDelegate(expandedBounds, smallButton)
                smallButton.parent?.let { (it as View).touchDelegate = delegate }
                ```

                Switch Access and Voice Access users navigate via focus. Ensure every interactive element is reachable via sequential focus traversal. Views with `android:focusable="false"` or `android:importantForAccessibility="no"` are completely skipped — verify this is intentional. Test by navigating your entire screen with the Tab key in an emulator using a hardware keyboard.
            """.trimIndent(),
            requirements = listOf(
                "Run Accessibility Scanner on every screen and address all errors and warnings",
                "Verify all text meets WCAG AA contrast ratio requirements",
                "Ensure all touch targets are at least 48x48dp",
                "Navigate the screen using Switch Access to verify all interactive elements are reachable",
                "Confirm focus order matches the logical reading sequence throughout all screens",
                "Test with both TalkBack and Voice Access enabled",
            ),
            validationType = ValidationType.Checklist(
                items = listOf(
                    ChecklistItem(
                        description = "All text elements pass WCAG AA color contrast (4.5:1 normal text, 3:1 large text)",
                        hint = "Use the Accessibility Scanner app or check hex colors with a contrast ratio calculator",
                        isAutoVerifiable = false,
                    ),
                    ChecklistItem(
                        description = "All interactive views have a minimum touch target of 48x48dp",
                        hint = "Set android:minHeight and android:minWidth or use TouchDelegate to expand small targets",
                        isAutoVerifiable = false,
                    ),
                    ChecklistItem(
                        description = "Focus traversal order is logical and matches the reading order on every screen",
                        hint = "Use setAccessibilityTraversalBefore/After for views that appear out of natural order",
                        isAutoVerifiable = false,
                    ),
                    ChecklistItem(
                        description = "No interactive element is unreachable via Switch Access sequential focus navigation",
                        hint = "Enable Switch Access in Developer Options and navigate through all screens with Tab",
                        isAutoVerifiable = false,
                    ),
                    ChecklistItem(
                        description = "All form fields have visible labels that are programmatically associated with the input",
                        hint = "Use android:labelFor or setLabelFor to associate a TextView label with an EditText",
                        isAutoVerifiable = false,
                    ),
                    ChecklistItem(
                        description = "Error messages in forms are announced by TalkBack when validation fails",
                        hint = "Set ViewCompat.setAccessibilityLiveRegion(errorText, POLITE) or call announceForAccessibility",
                        isAutoVerifiable = false,
                    ),
                ),
            ),
            hints = listOf(
                "Accessibility Scanner is available as a free app from Google on the Play Store",
                "Voice Access can be used to navigate your app entirely by voice — test all major flows",
                "Use the Auditor in Android Studio's Layout Validation to catch issues at design time",
            ),
            relatedTopics = listOf("WCAG", "Accessibility Audit", "TalkBack", "Switch Access", "Voice Access", "Color Contrast"),
        ),

        // endregion

        // region 1.5 Material Design Components

        Challenge(
            id = "cat1_material_junior",
            categoryId = "cat1",
            title = "Material 3 Components Layout",
            difficulty = Difficulty.JUNIOR,
            theoryContent = """
                Material 3 (Material You) is the latest generation of Google's design system. In Jetpack Compose it is provided by the `androidx.compose.material3` library. The primary scaffold composable is `Scaffold`, which slots the TopAppBar, BottomNavigationBar, FAB, and content into a coordinated layout.

                ```kotlin
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Home") },
                            navigationIcon = {
                                IconButton(onClick = onNavigateUp) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                                }
                            },
                        )
                    },
                    floatingActionButton = {
                        FloatingActionButton(onClick = onAddItem) {
                            Icon(Icons.Default.Add, contentDescription = "Add")
                        }
                    },
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = currentRoute == "home",
                                onClick = { navigateTo("home") },
                                icon = { Icon(Icons.Default.Home, contentDescription = null) },
                                label = { Text("Home") },
                            )
                        }
                    },
                ) { innerPadding ->
                    ContentScreen(modifier = Modifier.padding(innerPadding))
                }
                ```

                Cards in Material 3 come in three variants: filled, outlined, and elevated. Use `ElevatedCard` for prominent content, `OutlinedCard` for low-emphasis surfaces, and `Card` (filled) for the default. Always pass the `innerPadding` from Scaffold's content lambda to your screen's root composable — failing to do so causes content to render behind system UI bars.
            """.trimIndent(),
            requirements = listOf(
                "Build a screen using Scaffold with TopAppBar, FAB, and NavigationBar",
                "Add at least two NavigationBarItems that update the selected state",
                "Display a list of ElevatedCards inside the Scaffold content area",
                "Correctly apply innerPadding to avoid content rendering behind system bars",
            ),
            validationType = ValidationType.VisualComparison(
                expectedComposableName = "Cat1MaterialJuniorExpected",
                codeStub = """
                    @Composable
                    fun MaterialLayoutScreen(
                        modifier: Modifier = Modifier,
                    ) {
                        var selectedRoute by remember { mutableStateOf("home") }

                        Scaffold(
                            topBar = {
                                // TODO: Add a TopAppBar with a title and a back navigation icon
                            },
                            floatingActionButton = {
                                // TODO: Add a FloatingActionButton with an Add icon
                            },
                            bottomBar = {
                                // TODO: Add a NavigationBar with at least two NavigationBarItems
                                //       that update selectedRoute on click
                            },
                            modifier = modifier,
                        ) { innerPadding ->
                            // TODO: Display a LazyColumn of ElevatedCards inside the content area.
                            //       Apply Modifier.padding(innerPadding) to avoid rendering behind system bars.
                        }
                    }
                """.trimIndent(),
                validationRules = listOf(
                    CodeValidationRule(
                        name = "Scaffold composable used",
                        pattern = "Scaffold\\s*\\(",
                        hint = "Use the Scaffold composable as the root layout to coordinate TopAppBar, FAB, and NavigationBar.",
                    ),
                    CodeValidationRule(
                        name = "TopAppBar slot filled",
                        pattern = "TopAppBar\\s*\\(",
                        hint = "Fill the topBar slot with a TopAppBar composable.",
                    ),
                    CodeValidationRule(
                        name = "FloatingActionButton present",
                        pattern = "FloatingActionButton\\s*\\(",
                        hint = "Add a FloatingActionButton in the floatingActionButton slot.",
                    ),
                    CodeValidationRule(
                        name = "NavigationBar with at least two items",
                        pattern = "NavigationBar[\\s\\S]*?NavigationBarItem[\\s\\S]*?NavigationBarItem",
                        hint = "Add a NavigationBar with at least two NavigationBarItems that track the selected route.",
                    ),
                    CodeValidationRule(
                        name = "innerPadding applied to content",
                        pattern = "Modifier\\.padding\\s*\\(\\s*innerPadding\\s*\\)|padding\\s*\\(\\s*innerPadding\\s*\\)",
                        hint = "Pass Modifier.padding(innerPadding) to the content composable to respect system bars.",
                    ),
                    CodeValidationRule(
                        name = "ElevatedCard used in content area",
                        pattern = "ElevatedCard\\s*\\(",
                        hint = "Display ElevatedCards inside the Scaffold content lambda.",
                    ),
                ),
                referenceDescription = "A Material 3 Scaffold screen with a TopAppBar at the top containing a title and back arrow, a FloatingActionButton in the bottom-right corner, a bottom NavigationBar with two selectable items, and a vertical list of ElevatedCards filling the main content area.",
            ),
            hints = listOf(
                "Pass innerPadding as Modifier.padding(innerPadding) to the content composable inside Scaffold",
                "Use remember { mutableStateOf(\"home\") } to track the selected NavigationBar item",
                "ElevatedCard defaults to the surface container color with a drop shadow",
            ),
            relatedTopics = listOf("Material 3", "Scaffold", "TopAppBar", "NavigationBar", "ElevatedCard"),
        ),

        Challenge(
            id = "cat1_material_intermediate",
            categoryId = "cat1",
            title = "Custom Material Theme",
            difficulty = Difficulty.INTERMEDIATE,
            theoryContent = """
                Material 3 theming is defined by three subsystems: color scheme, typography, and shape. In Compose, you provide these to `MaterialTheme` at the root of your composition tree. All Material components read from the ambient theme automatically.

                Color schemes are generated from a seed color using the Material Design color algorithm. You can use the Material Theme Builder tool at m3.material.io to generate a full light and dark color scheme. The generated code maps to `ColorScheme` properties: primary, onPrimary, primaryContainer, secondary, surface, background, error, and their counterparts.

                ```kotlin
                private val LightColorScheme = lightColorScheme(
                    primary = Color(0xFF1565C0),
                    onPrimary = Color(0xFFFFFFFF),
                    primaryContainer = Color(0xFFD6E4FF),
                    secondary = Color(0xFF535F70),
                    surface = Color(0xFFFAFCFF),
                )

                @Composable
                fun SkillForgeTheme(
                    darkTheme: Boolean = isSystemInDarkTheme(),
                    content: @Composable () -> Unit,
                ) {
                    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
                    MaterialTheme(
                        colorScheme = colorScheme,
                        typography = SkillForgeTypography,
                        shapes = SkillForgeShapes,
                        content = content,
                    )
                }
                ```

                Typography uses the `Typography` class with named text styles: displayLarge through labelSmall. Override only the styles you use — the rest default to Material baselines. Shapes are defined as `Shapes` with corner sizes for extraSmall, small, medium, large, and extraLarge categories.
            """.trimIndent(),
            requirements = listOf(
                "Define a custom ColorScheme for both light and dark themes using seed color generation",
                "Create a custom Typography with at least three overridden text styles",
                "Define a custom Shapes configuration with non-default corner radii",
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.VisualComparison(
                        expectedComposableName = "Cat1MaterialIntermediateExpected",
                        codeStub = """
                            private val LightColorScheme = lightColorScheme(
                                primary = Color(0xFF1565C0),
                                onPrimary = Color(0xFFFFFFFF),
                                primaryContainer = Color(0xFFD6E4FF),
                                secondary = Color(0xFF535F70),
                                surface = Color(0xFFFAFCFF),
                                // TODO: Define remaining required color roles
                            )

                            private val DarkColorScheme = darkColorScheme(
                                // TODO: Mirror the light scheme with dark-appropriate values
                            )

                            val SkillForgeTypography = Typography(
                                // TODO: Override at least three text styles (e.g. headlineLarge, bodyMedium, labelLarge)
                            )

                            val SkillForgeShapes = Shapes(
                                // TODO: Define non-default corner radii for small, medium, and large categories
                            )

                            @Composable
                            fun SkillForgeTheme(
                                darkTheme: Boolean = isSystemInDarkTheme(),
                                content: @Composable () -> Unit,
                            ) {
                                val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
                                MaterialTheme(
                                    colorScheme = colorScheme,
                                    typography = SkillForgeTypography,
                                    shapes = SkillForgeShapes,
                                    content = content,
                                )
                            }
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "lightColorScheme and darkColorScheme defined",
                                pattern = "lightColorScheme\\s*\\([\\s\\S]*?\\)[\\s\\S]*?darkColorScheme\\s*\\(",
                                hint = "Define both a LightColorScheme using lightColorScheme() and a DarkColorScheme using darkColorScheme().",
                            ),
                            CodeValidationRule(
                                name = "Custom Typography with overrides",
                                pattern = "Typography\\s*\\([\\s\\S]*?=\\s*TextStyle",
                                hint = "Create a Typography instance and override at least three named text styles.",
                            ),
                            CodeValidationRule(
                                name = "Custom Shapes defined",
                                pattern = "Shapes\\s*\\(",
                                hint = "Create a Shapes instance with non-default corner size values.",
                            ),
                            CodeValidationRule(
                                name = "MaterialTheme wraps content",
                                pattern = "MaterialTheme\\s*\\([\\s\\S]*?colorScheme[\\s\\S]*?typography[\\s\\S]*?shapes",
                                hint = "Pass the custom colorScheme, typography, and shapes to MaterialTheme.",
                            ),
                            CodeValidationRule(
                                name = "isSystemInDarkTheme used",
                                pattern = "isSystemInDarkTheme\\s*\\(",
                                hint = "Use isSystemInDarkTheme() to automatically switch between light and dark schemes.",
                            ),
                        ),
                        referenceDescription = "A themed app screen demonstrating the custom Material 3 design system with the brand primary color applied to buttons and top bars, custom rounded shapes on cards, and correctly switching between light and dark color palettes based on system preference.",
                    ),
                    ValidationType.Checklist(
                        items = listOf(
                            ChecklistItem(
                                description = "MaterialTheme is provided at the root composable with the custom color scheme, typography, and shapes",
                                hint = "Wrap your NavHost or root Screen in your theme composable",
                            ),
                            ChecklistItem(
                                description = "Dark theme automatically switches when the system is in dark mode",
                                hint = "Use isSystemInDarkTheme() to select between LightColorScheme and DarkColorScheme",
                            ),
                            ChecklistItem(
                                description = "At least one custom component reads a non-default theme attribute (e.g., custom corner shape)",
                                hint = "Use MaterialTheme.shapes.medium to apply your theme's shape to a Card",
                            ),
                        ),
                    ),
                ),
            ),
            hints = listOf(
                "Use MaterialTheme.colorScheme.primary inside composables — never hardcode colors in components",
                "Typography styles must be accessed via MaterialTheme.typography.headlineLarge etc.",
                "Generate light and dark schemes from the same seed using lightColorScheme/darkColorScheme with matching hue tokens",
            ),
            relatedTopics = listOf("Material 3", "ColorScheme", "Typography", "Shapes", "Dark Theme"),
        ),

        Challenge(
            id = "cat1_material_advanced",
            categoryId = "cat1",
            title = "Material Motion Transitions",
            difficulty = Difficulty.ADVANCED,
            theoryContent = """
                Material Motion defines four transition patterns: Container Transform, Shared Axis, Fade Through, and Fade. Each encodes a specific spatial or hierarchical relationship between two screens or elements.

                Container Transform morphs a source container (e.g., a card) into a destination container (e.g., a detail screen), maintaining visual continuity. In the View system it is implemented with `MaterialContainerTransform`. In Compose with Navigation, use the `sharedElement` modifier from the SharedTransitionLayout API (stable from Compose 1.7).

                ```kotlin
                @Composable
                fun SharedTransitionScope.ListItem(
                    item: Item,
                    animatedVisibilityScope: AnimatedVisibilityScope,
                    onClick: () -> Unit,
                ) {
                    Card(onClick = onClick) {
                        AsyncImage(
                            model = item.imageUrl,
                            modifier = Modifier.sharedElement(
                                state = rememberSharedContentState(key = "image-${'$'}{item.id}"),
                                animatedVisibilityScope = animatedVisibilityScope,
                            ),
                        )
                    }
                }
                ```

                Fade Through is used for navigation between unrelated destinations — both screens fade out and in through a brief moment where neither is fully visible. Apply it by setting the `enterTransition` and `exitTransition` on NavHost routes using the `fadeThrough` helpers from `accompanist-navigation-animation` or the built-in `EnterTransition` API.

                Shared Axis indicates hierarchy or a logical sequence. The X axis transitions between siblings (e.g., onboarding pages), the Y axis for parent-child (e.g., expand a section), and the Z axis for spatial depth changes (e.g., opening a focused view).
            """.trimIndent(),
            requirements = listOf(
                "Implement a Shared Element transition between a list card and a detail screen using SharedTransitionLayout",
                "Apply Fade Through transition when switching between bottom navigation destinations",
                "Implement a Shared Axis (X) transition for a multi-step onboarding flow",
            ),
            validationType = ValidationType.Combined(
                types = listOf(
                    ValidationType.VisualComparison(
                        expectedComposableName = "Cat1MaterialAdvancedExpected",
                        codeStub = """
                            @Composable
                            fun SharedTransitionScope.ItemListScreen(
                                items: List<Item>,
                                animatedVisibilityScope: AnimatedVisibilityScope,
                                onItemClick: (Item) -> Unit,
                                modifier: Modifier = Modifier,
                            ) {
                                LazyColumn(modifier = modifier) {
                                    items(items) { item ->
                                        Card(onClick = { onItemClick(item) }) {
                                            AsyncImage(
                                                model = item.imageUrl,
                                                contentDescription = item.title,
                                                modifier = Modifier.sharedElement(
                                                    // TODO: Provide rememberSharedContentState with a unique key per item
                                                    state = rememberSharedContentState(key = "image-${'$'}{item.id}"),
                                                    animatedVisibilityScope = animatedVisibilityScope,
                                                ),
                                            )
                                        }
                                    }
                                }
                            }

                            @Composable
                            fun SharedTransitionScope.ItemDetailScreen(
                                item: Item,
                                animatedVisibilityScope: AnimatedVisibilityScope,
                                modifier: Modifier = Modifier,
                            ) {
                                Column(modifier = modifier) {
                                    AsyncImage(
                                        model = item.imageUrl,
                                        contentDescription = item.title,
                                        modifier = Modifier.sharedElement(
                                            // TODO: Use the same key as in ItemListScreen
                                            state = rememberSharedContentState(key = "image-${'$'}{item.id}"),
                                            animatedVisibilityScope = animatedVisibilityScope,
                                        ),
                                    )
                                    Text(item.title, style = MaterialTheme.typography.headlineMedium)
                                }
                            }

                            // TODO: Wrap both composables in a SharedTransitionLayout inside a NavHost
                            // TODO: Apply Fade Through transition to bottom navigation destinations
                            // TODO: Apply Shared Axis X transition for multi-step onboarding
                        """.trimIndent(),
                        validationRules = listOf(
                            CodeValidationRule(
                                name = "SharedTransitionLayout wraps NavHost",
                                pattern = "SharedTransitionLayout\\s*\\(",
                                hint = "Wrap the NavHost with SharedTransitionLayout so both list and detail screens share the same scope.",
                            ),
                            CodeValidationRule(
                                name = "sharedElement modifier applied",
                                pattern = "\\.sharedElement\\s*\\(",
                                hint = "Apply the sharedElement modifier to matching elements in both list and detail screens.",
                            ),
                            CodeValidationRule(
                                name = "rememberSharedContentState with consistent key",
                                pattern = "rememberSharedContentState\\s*\\(\\s*key\\s*=",
                                hint = "Use rememberSharedContentState(key = \"image-${'$'}{item.id}\") in both screens with the same key.",
                            ),
                            CodeValidationRule(
                                name = "Fade Through or enter/exit transitions set",
                                pattern = "enterTransition|exitTransition|fadeThrough|fadeIn|fadeOut",
                                hint = "Configure enterTransition and exitTransition on NavHost routes for Fade Through behavior.",
                            ),
                            CodeValidationRule(
                                name = "animatedVisibilityScope used",
                                pattern = "animatedVisibilityScope",
                                hint = "Pass the animatedVisibilityScope from the NavGraph's AnimatedContent to each composable.",
                            ),
                        ),
                        referenceDescription = "A list screen showing image cards that transition into a detail screen via a shared element animation on the image. Bottom navigation destinations cross-fade using the Fade Through pattern. An onboarding flow uses a horizontal slide (Shared Axis X) between steps.",
                    ),
                    ValidationType.Quiz(
                        questions = listOf(
                            QuizQuestion(
                                question = "Which Material Motion pattern is most appropriate for navigating between items at the same level of hierarchy?",
                                options = listOf(
                                    "Container Transform",
                                    "Shared Axis X",
                                    "Fade Through",
                                    "Shared Axis Z",
                                ),
                                correctIndex = 1,
                                explanation = "Shared Axis X conveys lateral movement between peers at the same hierarchy level (e.g., swiping through onboarding steps). Fade Through is for unrelated destinations; Container Transform is for element-to-screen expansions.",
                            ),
                            QuizQuestion(
                                question = "What is the key design intent of the Container Transform pattern?",
                                options = listOf(
                                    "To fade two unrelated screens through a shared blank state",
                                    "To persistently connect a source container to its expanded destination",
                                    "To indicate progress along a linear sequence",
                                    "To convey depth changes between overlapping surfaces",
                                ),
                                correctIndex = 1,
                                explanation = "Container Transform maintains visual continuity by morphing the source element (e.g., a list card) into the destination screen. The user can clearly see where the new content came from.",
                            ),
                            QuizQuestion(
                                question = "In Compose's SharedTransitionLayout API, what uniquely identifies shared elements between two composables?",
                                options = listOf(
                                    "The composable function name",
                                    "A key passed to rememberSharedContentState",
                                    "The View ID from the parent layout",
                                    "The transition name set in the NavBackStackEntry",
                                ),
                                correctIndex = 1,
                                explanation = "rememberSharedContentState(key = \"...\") creates a state holder tied to a unique key. Elements in both the source and destination composables with the same key are matched and animated together.",
                            ),
                        ),
                    ),
                ),
            ),
            hints = listOf(
                "SharedTransitionLayout must wrap both the list and detail composables within the same NavHost scope",
                "Use animatedVisibilityScope from the NavGraph's AnimatedContent to drive the shared element animation timing",
                "Fade Through is the default behavior for bottom navigation in Material 3 guidelines",
            ),
            relatedTopics = listOf("Material Motion", "Container Transform", "Shared Element", "Fade Through", "Shared Axis"),
        ),

        Challenge(
            id = "cat1_material_expert",
            categoryId = "cat1",
            title = "Custom Design System",
            difficulty = Difficulty.EXPERT,
            theoryContent = """
                Extending Material 3 to build a custom design system involves defining design tokens and creating composable primitives that enforce them. Design tokens are named constants for color, spacing, typography, and elevation that map semantic intent (e.g., "action primary") to concrete values.

                The recommended pattern is a CompositionLocal that carries the extended token set through the composition tree alongside MaterialTheme:

                ```kotlin
                data class SkillForgeExtendedColors(
                    val successContainer: Color,
                    val onSuccessContainer: Color,
                    val warningContainer: Color,
                    val onWarningContainer: Color,
                )

                val LocalSkillForgeExtendedColors = staticCompositionLocalOf {
                    SkillForgeExtendedColors(
                        successContainer = Color.Unspecified,
                        onSuccessContainer = Color.Unspecified,
                        warningContainer = Color.Unspecified,
                        onWarningContainer = Color.Unspecified,
                    )
                }

                val MaterialTheme.extendedColors: SkillForgeExtendedColors
                    @Composable get() = LocalSkillForgeExtendedColors.current
                ```

                Component primitives in the design system should wrap Material 3 components rather than implementing from scratch. Wrapping lets you apply the design system defaults (color, shape, typography) while still delegating layout and interaction behavior to the battle-tested Material implementation.

                ```kotlin
                @Composable
                fun SkillForgePrimaryButton(
                    text: String,
                    onClick: () -> Unit,
                    modifier: Modifier = Modifier,
                    enabled: Boolean = true,
                ) {
                    Button(
                        onClick = onClick,
                        modifier = modifier,
                        enabled = enabled,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                        ),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(text, style = MaterialTheme.typography.labelLarge)
                    }
                }
                ```

                Document your design tokens in a dedicated `tokens` package and enforce their usage with a custom lint rule that warns when hardcoded color literals appear in composable functions.
            """.trimIndent(),
            requirements = listOf(
                "Define a design token data class for extended colors (success, warning, info) with light and dark variants",
                "Expose the tokens via a CompositionLocal and a MaterialTheme extension property",
                "Create at least three primitive components (Button, StatusBadge, SectionHeader) using the token system",
                "Write a custom Compose preview showcasing all components in light and dark mode",
                "Document the token API so that other team members can extend it without breaking changes",
            ),
            validationType = ValidationType.Checklist(
                items = listOf(
                    ChecklistItem(
                        description = "Extended color tokens are provided via CompositionLocalProvider at the theme root",
                        hint = "Wrap the MaterialTheme call with CompositionLocalProvider(LocalExtendedColors provides extendedColors)",
                    ),
                    ChecklistItem(
                        description = "MaterialTheme extension property provides access to the extended tokens in any composable",
                        hint = "val MaterialTheme.extendedColors: SkillForgeExtendedColors @Composable get() = Local...current",
                    ),
                    ChecklistItem(
                        description = "All primitive components use the token system — no hardcoded color or size values",
                        hint = "Check every Color() call inside component files; replace with MaterialTheme.colorScheme.* or extendedColors.*",
                    ),
                    ChecklistItem(
                        description = "Components have @Preview annotations showing both light and dark theme variants",
                        hint = "Use @Preview(uiMode = Configuration.UI_MODE_NIGHT_YES) for dark mode previews",
                    ),
                    ChecklistItem(
                        description = "The token data class is structured to allow new tokens to be added without breaking existing consumers",
                        hint = "Add default values to new token fields so existing consumers do not require recompilation",
                    ),
                ),
            ),
            hints = listOf(
                "staticCompositionLocalOf is preferred for tokens that rarely change; compositionLocalOf recomposes all consumers on change",
                "Keep the token data class immutable (data class with val fields) to enable correct equality checks",
                "Enforce token usage with a Detekt rule that flags Color() constructors inside @Composable functions",
            ),
            relatedTopics = listOf("Design System", "Design Tokens", "CompositionLocal", "Material 3 Extension", "Component Library"),
        ),

        // endregion
    ),
)
