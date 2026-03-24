/**package com.google.android.apps.secrets.screengrab;

import android.content.Intent;
import android.support.test.InstrumentationRegistry;
import android.support.test.rule.ActivityTestRule;

import com.google.android.apps.secrets.ui.main.MainActivity;

import org.junit.Assume;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import tools.fastlane.screengrab.Screengrab;
import tools.fastlane.screengrab.locale.LocaleTestRule;
import tools.fastlane.screengrab.locale.LocaleUtil;

@RunWith(JUnit4.class)
public class ExploreMainActivityScreengrabTest {

    @ClassRule
    public static final LocaleTestRule localeTestRule = new LocaleTestRule();

    @Rule
    public ActivityTestRule<MainActivity> activityRule
            = new ActivityTestRule<MainActivity>(MainActivity.class, false, false) {
                @Override
                protected Intent getActivityIntent() {
                    return MainActivity.getStartIntent(InstrumentationRegistry.getContext(),
                            MainActivity.SECTION_EXPLORE, true);
                }
            };

    @Test
    public void testTakeScreenshot() throws InterruptedException {
        Assume.assumeNotNull(LocaleUtil.getTestLocale());
        activityRule.launchActivity(null);

        // Wait for the icons to have loaded
        Thread.sleep(1000);

        Screengrab.screenshot("02_explore");
    }
}
**/