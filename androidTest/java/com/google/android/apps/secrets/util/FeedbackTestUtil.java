package com.google.android.apps.secrets.util;

import android.content.Intent;

import com.google.android.apps.secrets.BuildConfig;
import com.google.android.apps.secrets.R;

import static android.support.test.espresso.Espresso.onView;
import static android.support.test.espresso.action.ViewActions.click;
import static android.support.test.espresso.intent.Intents.intended;
import static android.support.test.espresso.intent.matcher.IntentMatchers.hasAction;
import static android.support.test.espresso.intent.matcher.IntentMatchers.hasData;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.equalTo;

public class FeedbackTestUtil {
    /**
     * Activity must be launched before calling this method. Activity must be launched using a
     * IntentsTestRule.
     */
    public static void checkContactButtonStartsCorrectIntent() {
        IntentTestHelper.stubActionViewIntent();

        onView(allOf(withText(R.string.error_contact), isDisplayed()))
                .perform(click());

        intended(allOf(hasAction(equalTo(Intent.ACTION_VIEW)),
                hasData(BuildConfig.FEEDBACK_URL)));
    }

}
