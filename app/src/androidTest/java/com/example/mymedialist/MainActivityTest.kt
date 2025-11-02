package com.example.mymedialist

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.swipeUp
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isSelected
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class MainActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun mainActivity_displaysCorrectly() {
        // Check if main components are displayed
        onView(withId(R.id.search_view))
            .check(matches(isDisplayed()))

        onView(withId(R.id.btn_all))
            .check(matches(isDisplayed()))

        onView(withId(R.id.btn_plan_to_watch))
            .check(matches(isDisplayed()))

        onView(withId(R.id.btn_completed))
            .check(matches(isDisplayed()))

        onView(withId(R.id.recycler_view))
            .check(matches(isDisplayed()))

        onView(withId(R.id.add_btn))
            .check(matches(isDisplayed()))
    }

    @Test
    fun clickAddButton_opensAddMovieFragment() {
        // Click the add button
        onView(withId(R.id.add_btn))
            .perform(click())

        // Wait a bit for fragment transaction
        Thread.sleep(500)

        // Check if fragment container is visible
        onView(withId(R.id.fragment_container))
            .check(matches(isDisplayed()))

        // Check if add/edit form elements are visible
        onView(withId(R.id.et_title))
            .check(matches(isDisplayed()))
    }

    @Test
    fun filterButtons_changeSelection() {
        // Click "Plan to Watch" button
        onView(withId(R.id.btn_plan_to_watch))
            .perform(click())

        onView(withId(R.id.btn_plan_to_watch))
            .check(matches(isSelected()))

        // Click "Completed" button
        onView(withId(R.id.btn_completed))
            .perform(click())

        onView(withId(R.id.btn_completed))
            .check(matches(isSelected()))

        // Click "All" button
        onView(withId(R.id.btn_all))
            .perform(click())

        onView(withId(R.id.btn_all))
            .check(matches(isSelected()))
    }

    @Test
    fun recyclerView_isScrollable() {
        // Check if recycler view can be scrolled
        onView(withId(R.id.recycler_view))
            .perform(swipeUp())
    }

    @Test
    fun backButton_hidesFragment() {
        // Open add movie fragment
        onView(withId(R.id.add_btn))
            .perform(click())

        Thread.sleep(500)

        // Press back
        androidx.test.espresso.Espresso.pressBack()

        Thread.sleep(500)

        // Check if main content is visible again
        onView(withId(R.id.main_content))
            .check(matches(isDisplayed()))
    }
}