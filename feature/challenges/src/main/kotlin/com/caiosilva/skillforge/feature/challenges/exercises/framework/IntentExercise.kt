package com.caiosilva.skillforge.feature.challenges.exercises.framework

import android.content.Context
import android.content.Intent

/**
 * Exercise: Explicit Intent with Extras (cat0_intent_junior)
 *
 * This file contains the stub that learners see in the code editor as a starting point.
 * The challenge requires:
 *   1. A data class UserInfo with name (String) and age (Int)
 *   2. A function buildIntent that creates an explicit Intent with UserInfo as extras
 *   3. A function extractUserInfo that reads UserInfo back from an Intent
 *
 * Learners should replace the TODO blocks with their implementation.
 */

// TODO: Create a data class UserInfo with two properties:
//   - name: String
//   - age: Int

// TODO: Create a function buildIntent(context: Context, userInfo: UserInfo): Intent
// The function must:
//   - Create an explicit Intent targeting DetailActivity::class.java
//   - Add userInfo.name as a String extra with key "user_name"
//   - Add userInfo.age as an Int extra with key "user_age"
//   - Return the Intent

// TODO: Create a function extractUserInfo(intent: Intent): UserInfo
// The function must:
//   - Read "user_name" from intent extras, defaulting to "" if missing
//   - Read "user_age" from intent extras, defaulting to 0 if missing
//   - Return a UserInfo with the extracted values
