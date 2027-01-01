package com.app.airvaultandroid

import android.text.method.Touch
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.hasErrorText
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.app.airvaultandroid.activities.LoginActivity
import com.app.airvaultandroid.activities.RegistrationActivity
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import com.app.airvaultandroid.activities.ForgotPasswordActivity
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AuthValidationTest {

    private fun type(id: Int, text: String) {
        onView(withId(id)).perform(scrollTo(), replaceText(text), closeSoftKeyboard())
    }

    private fun tap(id: Int) {
        onView(withId(id)).perform(scrollTo(), click())
    }

    private fun assertError(id: Int, message: String) {
        onView(withId(id)).check(matches(hasErrorText(message)))
    }

    @Test
    fun loginRequiresValidEmailAndPassword() {
        ActivityScenario.launch(LoginActivity::class.java).use {
            type(R.id.etEmail, "")
            tap(R.id.btnLogin)
            assertError(R.id.etEmail, "Email is required")

            type(R.id.etEmail, "wrong")
            tap(R.id.btnLogin)
            assertError(R.id.etEmail, "Enter a valid email")

            type(R.id.etEmail, "user@example.com")
            tap(R.id.btnLogin)
            assertError(R.id.etPassword, "Password is required")
        }
    }

    @Test
    fun registrationRejectsMismatchedPasswords() {
        ActivityScenario.launch(RegistrationActivity::class.java).use {
            type(R.id.etName, "Test User")
            type(R.id.etEmail, "user@example.com")
            type(R.id.etPassword, "secret123")
            type(R.id.etConfirmPassword, "secret456")
            tap(R.id.btnRegister)
            assertError(R.id.etConfirmPassword, "Passwords do not match")
        }
    }

    @Test
    fun forgotPasswordRejectsInvalidEmail() {
        ActivityScenario.launch(ForgotPasswordActivity::class.java).use {
            type(R.id.etEmail, "wrong")
            tap(R.id.btnReset)
            assertError(R.id.etEmail, "Enter a valid email address")
        }
    }

    @Test
    fun registerLinkOpensRegistration() {
        ActivityScenario.launch(LoginActivity::class.java).use {
            tap(R.id.tvRegister)
            onView(withId(R.id.etName)).check(matches(isDisplayed()))
        }
    }
}