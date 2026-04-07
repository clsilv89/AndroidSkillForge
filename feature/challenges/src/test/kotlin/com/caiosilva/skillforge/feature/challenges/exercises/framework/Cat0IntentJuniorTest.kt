package com.caiosilva.skillforge.feature.challenges.exercises.framework

import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Unit tests for: Explicit Intent with Extras (cat0_intent_junior)
 *
 * These tests verify that the learner's implementation correctly:
 * 1. Defines a UserInfo data class with name and age
 * 2. Builds an Intent with the correct extras
 * 3. Extracts UserInfo from an Intent with proper defaults
 *
 * Uses Robolectric to provide Android framework classes (Intent, Context, Bundle)
 * in a JVM-only environment without needing an emulator or device.
 *
 * To run from the command line:
 *   ./gradlew :feature:challenges:testDebugUnitTest --tests "*.Cat0IntentJuniorTest"
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], manifest = Config.NONE)
class Cat0IntentJuniorTest {

    // -- UserInfo data class tests --

    @Test
    fun `UserInfo stores name and age properties`() {
        val userInfo = UserInfo(name = "Alice", age = 30)
        assertThat(userInfo.name).isEqualTo("Alice")
        assertThat(userInfo.age).isEqualTo(30)
    }

    @Test
    fun `UserInfo supports data class copy`() {
        val original = UserInfo(name = "Bob", age = 25)
        val modified = original.copy(age = 26)
        assertThat(modified.name).isEqualTo("Bob")
        assertThat(modified.age).isEqualTo(26)
    }

    @Test
    fun `UserInfo implements equals based on properties`() {
        val a = UserInfo(name = "Carol", age = 40)
        val b = UserInfo(name = "Carol", age = 40)
        assertThat(a).isEqualTo(b)
    }

    // -- buildIntent() tests --

    @Test
    fun `buildIntent sets user_name extra`() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val userInfo = UserInfo(name = "Dave", age = 28)
        val intent = buildIntent(context, userInfo)

        assertThat(intent.getStringExtra("user_name")).isEqualTo("Dave")
    }

    @Test
    fun `buildIntent sets user_age extra`() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val userInfo = UserInfo(name = "Eve", age = 35)
        val intent = buildIntent(context, userInfo)

        assertThat(intent.getIntExtra("user_age", -1)).isEqualTo(35)
    }

    @Test
    fun `buildIntent targets DetailActivity`() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val userInfo = UserInfo(name = "Frank", age = 22)
        val intent = buildIntent(context, userInfo)

        assertThat(intent.component).isNotNull()
        assertThat(intent.component?.className).isEqualTo(DetailActivity::class.java.name)
    }

    @Test
    fun `buildIntent handles empty name and zero age`() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val userInfo = UserInfo(name = "", age = 0)
        val intent = buildIntent(context, userInfo)

        assertThat(intent.getStringExtra("user_name")).isEqualTo("")
        assertThat(intent.getIntExtra("user_age", -1)).isEqualTo(0)
    }

    // -- extractUserInfo() tests --

    @Test
    fun `extractUserInfo reads name and age from extras`() {
        val intent = Intent().apply {
            putExtra("user_name", "Grace")
            putExtra("user_age", 45)
        }

        val result = extractUserInfo(intent)
        assertThat(result.name).isEqualTo("Grace")
        assertThat(result.age).isEqualTo(45)
    }

    @Test
    fun `extractUserInfo returns empty name when extra is missing`() {
        val intent = Intent().apply {
            putExtra("user_age", 20)
        }

        val result = extractUserInfo(intent)
        assertThat(result.name).isEmpty()
    }

    @Test
    fun `extractUserInfo returns zero age when extra is missing`() {
        val intent = Intent().apply {
            putExtra("user_name", "Hank")
        }

        val result = extractUserInfo(intent)
        assertThat(result.age).isEqualTo(0)
    }

    @Test
    fun `extractUserInfo returns all defaults when Intent has no extras`() {
        val intent = Intent()

        val result = extractUserInfo(intent)
        assertThat(result.name).isEmpty()
        assertThat(result.age).isEqualTo(0)
    }

    @Test
    fun `round-trip build then extract preserves UserInfo`() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val original = UserInfo(name = "Ivy", age = 33)
        val intent = buildIntent(context, original)
        val extracted = extractUserInfo(intent)

        assertThat(extracted).isEqualTo(original)
    }
}
