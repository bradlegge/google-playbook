package com.google.android.apps.secrets.util;

import com.google.android.apps.secrets.R;
import com.google.android.apps.secrets.ui.common.SortDialog;
import com.google.android.apps.secrets.ui.common.SortDialog.SortOption;

import static android.support.test.espresso.Espresso.onView;
import static android.support.test.espresso.action.ViewActions.click;
import static android.support.test.espresso.assertion.ViewAssertions.doesNotExist;
import static android.support.test.espresso.assertion.ViewAssertions.matches;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.withId;
import static android.support.test.espresso.matcher.ViewMatchers.withText;

public class SortTestUtil {

    public static void checkSortDialogDisplaysWithOptions(SortOption... expectedSortOptions) {
        onView(withId(R.id.action_sort))
                .perform(click());
        onView(withText(R.string.title_sort_by))
                .check(matches(isDisplayed()));

        for (SortDialog.SortOption sortOption : expectedSortOptions) {
            onView(withText(sortOption.title))
                    .check(matches(isDisplayed()));
        }
    }

    public static void checkClickingSortOptionsShowsSortedContent(String expectedText) {
        onView(withId(R.id.action_sort))
                .perform(click());
        onView(withText(SortOption.DATE.title))
                .perform(click());
        onView(withText(expectedText))
                .check(matches(isDisplayed()));
    }

    public static void checkSortOptionsAreNotDisplayed() {
        onView(withId(R.id.action_sort))
                .check(doesNotExist());
    }

}