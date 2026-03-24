package com.google.android.apps.secrets.util;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;

import static android.support.test.espresso.intent.Intents.intending;
import static android.support.test.espresso.intent.matcher.IntentMatchers.hasAction;

public class IntentTestHelper {

    public static void stubActionViewIntent() {
        intending(hasAction(Intent.ACTION_VIEW))
                .respondWith(new Instrumentation.ActivityResult(Activity.RESULT_OK, new Intent()));
    }

}
