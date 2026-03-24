/** package com.google.android.apps.secrets.screengrab;

import android.support.test.rule.ActivityTestRule;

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
public class WelcomeActivityScreengrabTest {

    @ClassRule
    public static final LocaleTestRule localeTestRule = new LocaleTestRule();

    @Rule
    public ActivityTestRule<WelcomeActivity> activityRule
            = new ActivityTestRule<>(WelcomeActivity.class, false, false);

    @Test
    public void testTakeScreenshot() {
        Assume.assumeNotNull(LocaleUtil.getTestLocale());
        activityRule.launchActivity(null);
        Screengrab.screenshot("01_welcome");
    }
}
*/