package com.caiosilva.skillforge.feature.challenges.exercises.framework

import android.content.Context
import android.content.Intent

/**
 * Reference solution for: Explicit Intent with Extras (cat0_intent_junior)
 *
 * This demonstrates the correct implementation that satisfies all validation rules
 * and would pass the unit tests. Learners should NOT look at this file until they
 * have attempted the exercise on their own.
 *
 * Key concepts covered:
 * - Data classes as lightweight value holders
 * - Explicit Intents with a target component class
 * - Storing typed data in Intent extras via putExtra()
 * - Retrieving typed data from Intent extras with safe defaults
 */

data class UserInfo(
    val name: String,
    val age: Int,
)

/**
 * Creates an explicit Intent targeting DetailActivity, populated with the
 * fields of [userInfo] as extras.
 *
 * We use [Intent.putExtra] with typed keys to store primitive and String values.
 * These are internally stored in a Bundle, which is the standard Android mechanism
 * for passing small amounts of structured data between components.
 *
 * Note: the Bundle transaction limit is roughly 1MB when crossing process boundaries
 * (IPC via Binder). For in-process communication this limit does not apply, but it
 * is still good practice to keep extras small.
 */
fun buildIntent(context: Context, userInfo: UserInfo): Intent {
    return Intent(context, DetailActivity::class.java).apply {
        putExtra("user_name", userInfo.name)
        putExtra("user_age", userInfo.age)
    }
}

/**
 * Extracts a [UserInfo] from the extras of the given [intent].
 *
 * Uses the typed getter methods:
 * - [Intent.getStringExtra] returns null when the key is missing, so we
 *   use the Elvis operator to provide a default empty string.
 * - [Intent.getIntExtra] requires a default value parameter, which is
 *   returned when the key is absent. This is safer than getIntExtra
 *   returning 0 silently -- the caller explicitly chooses the fallback.
 */
fun extractUserInfo(intent: Intent): UserInfo {
    val name = intent.getStringExtra("user_name") ?: ""
    val age = intent.getIntExtra("user_age", 0)
    return UserInfo(name = name, age = age)
}
