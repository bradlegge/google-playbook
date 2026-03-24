package com.google.android.apps.secrets.util;

import android.support.test.espresso.contrib.RecyclerViewActions;

import com.google.android.apps.secrets.R;
import com.google.android.apps.secrets.data.model.Content;

import java.util.List;

import static android.support.test.espresso.Espresso.onView;
import static android.support.test.espresso.action.ViewActions.click;
import static android.support.test.espresso.assertion.ViewAssertions.matches;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.withId;
import static android.support.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.not;

public class OfflineTestUtil {

    public static void checkOfflineViewsDisplay(boolean userSignedIn) {
        onView(withId(R.id.image_offline))
                .check(matches(isDisplayed()));
        onView(withText(R.string.offline_title))
                .check(matches(isDisplayed()));
        int messageRes = userSignedIn ? R.string.offline_message_signed_in :
                R.string.offline_message_signed_out;
        onView(withText(messageRes))
                .check(matches(isDisplayed()));
        onView(withText(R.string.offline_reload))
                .check(matches(isDisplayed()));
        onView(allOf(withText(R.string.offline_saved), withId(R.id.button_offline_saved)))
                .check(matches(userSignedIn ? isDisplayed() : not(isDisplayed())));
    }

    public static void checkClickingSavedShowsSavedContent(List<Content> content) {
        onView(allOf(withId(R.id.button_offline_saved), isDisplayed()))
                .perform(click());

        for (int i = 0; i < content.size(); i++) {
            onView(withId(R.id.recycler_saved_content))
                    .perform(RecyclerViewActions.scrollToPosition(i));
            onView(withText(content.get(i).name))
                    .check(matches(isDisplayed()));
        }
    }

}
