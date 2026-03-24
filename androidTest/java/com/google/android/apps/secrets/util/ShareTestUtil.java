package com.google.android.apps.secrets.util;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;
import android.support.test.InstrumentationRegistry;

import com.google.android.apps.secrets.R;

import static android.support.test.espresso.intent.Intents.intended;
import static android.support.test.espresso.intent.Intents.intending;
import static android.support.test.espresso.intent.matcher.IntentMatchers.hasAction;
import static android.support.test.espresso.intent.matcher.IntentMatchers.hasExtra;
import static android.support.test.espresso.intent.matcher.IntentMatchers.hasExtraWithKey;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.equalTo;

/**
 * Util class to handle mocking and testing the ShareChooser
 */
public class ShareTestUtil {

    public static void stubShareChooserIntent() {
        intending(hasAction(Intent.ACTION_CHOOSER))
                .respondWith(new Instrumentation.ActivityResult(Activity.RESULT_OK, new Intent()));
    }

    public static void checkShareChooserIntentStarted() {
        String chooserTitle = InstrumentationRegistry.getTargetContext()
                .getString(R.string.share_chooser_title);
        checkShareChooserIntentStarted(chooserTitle);
    }

    public static void checkShareChooserIntentStarted(String chooserTitle) {
        intended(allOf(
                hasAction(equalTo(Intent.ACTION_CHOOSER)),
                hasExtraWithKey(Intent.EXTRA_INTENT),
                hasExtra(Intent.EXTRA_TITLE, chooserTitle)
        ));
    }

}
