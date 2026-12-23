package com.example.lilpokedex

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isSelected
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.Matchers.allOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun startScreen_showsBottomNavigation() {
        onView(withId(R.id.bottom_navigation_view)).check(matches(isDisplayed()))
    }

    @Test
    fun clickComparisonTab_selectsComparisonTab() {
        onView(allOf(withText(R.string.nav_comparison), isDisplayed())).perform(click())
        onView(withId(R.id.comparisonFragment)).check(matches(isSelected()))
    }
}
