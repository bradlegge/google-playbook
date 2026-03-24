package com.google.android.apps.secrets;

import android.support.test.InstrumentationRegistry;
import android.support.test.espresso.ViewInteraction;
import android.support.test.rule.ActivityTestRule;
import android.support.test.runner.AndroidJUnit4;

import com.google.android.apps.secrets.data.model.PushNotifsPreferences;
import com.google.android.apps.secrets.test.common.TestComponentRule;
import com.google.android.apps.secrets.ui.notifications.NotificationsActivity;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.RuleChain;
import org.junit.rules.TestRule;
import org.junit.runner.RunWith;

import rx.Single;

import static android.support.test.espresso.Espresso.onView;
import static android.support.test.espresso.action.ViewActions.click;
import static android.support.test.espresso.action.ViewActions.scrollTo;
import static android.support.test.espresso.assertion.ViewAssertions.matches;
import static android.support.test.espresso.matcher.ViewMatchers.isChecked;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.isNotChecked;
import static android.support.test.espresso.matcher.ViewMatchers.withId;
import static android.support.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.core.AllOf.allOf;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.when;

@RunWith(AndroidJUnit4.class)
public class NotificationsActivityTest {

    public final TestComponentRule component =
            new TestComponentRule(InstrumentationRegistry.getTargetContext());
    public final ActivityTestRule<NotificationsActivity> main =
            new ActivityTestRule<>(NotificationsActivity.class, false, false);

    // TestComponentRule needs to go first to make sure the Dagger ApplicationTestComponent is set
    // in the Application before any Activity is launched.
    @Rule
    public TestRule chain = RuleChain.outerRule(component).around(main);

    @Before
    public void setUp() {
        // Default required stubs, each single test can override these.
        stubConnectivityHelperIsNetworkConnected(true);
    }

    @Test
    public void viewsShowCorrectly() {
        stubDataManagerWithPushSettings(
                Single.just(new PushNotifsPreferences(true, true, true, true, true)));

        main.launchActivity(null);

        ViewInteraction switchAll = onView(
                withId(R.id.switch_all));
        ViewInteraction switchAnnouncements = onView(
                withId(R.id.switch_announcements));
        ViewInteraction switchLatestBestPractices = onView(
                withId(R.id.switch_latest_best_practices));
        ViewInteraction switchLatestPosts = onView(
                withId(R.id.switch_latest_posts));
        ViewInteraction switchLatestVideos = onView(
                withId(R.id.switch_latest_videos));
        ViewInteraction switchAddedToHome = onView(
                withId(R.id.switch_added_to_home));

        switchAll.perform(scrollTo()).check(matches(allOf(isDisplayed(),
                withText(R.string.label_notification_all), isChecked())));
        switchAnnouncements.perform(scrollTo()).check(matches(allOf(isDisplayed(),
                withText(R.string.label_notification_announcements), isChecked())));
        switchLatestBestPractices.perform(scrollTo()).check(matches(allOf(isDisplayed(),
                withText(R.string.label_notification_latest_best_practices), isChecked())));
        switchLatestPosts.perform(scrollTo()).check(matches(allOf(isDisplayed(),
                withText(R.string.label_notification_latest_posts), isChecked())));
        switchLatestVideos.perform(scrollTo()).check(matches(allOf(isDisplayed(),
                withText(R.string.label_notification_latest_videos), isChecked())));
        switchAddedToHome.perform(scrollTo()).check(matches(allOf(isDisplayed(),
                withText(R.string.label_notification_added_to_home), isChecked())));
    }

    @Test
    public void switchAllOffTogglesEverySwitchOff() {
        stubDataManagerWithPushSettings(
                Single.just(new PushNotifsPreferences(true, true, true, true, true)));
        stubDataManagerSavePushSettings(
                Single.just(new PushNotifsPreferences(false, false, false, false, false)));

        main.launchActivity(null);

        ViewInteraction switchAll = onView(
                withId(R.id.switch_all));
        ViewInteraction switchAnnouncements = onView(
                withId(R.id.switch_announcements));
        ViewInteraction switchLatestBestPractices = onView(
                withId(R.id.switch_latest_best_practices));
        ViewInteraction switchLatestPosts = onView(
                withId(R.id.switch_latest_posts));
        ViewInteraction switchLatestVideos = onView(
                withId(R.id.switch_latest_videos));
        ViewInteraction switchAddedToHome = onView(
                withId(R.id.switch_added_to_home));

        switchAll.perform(scrollTo()).check(matches(isChecked()));
        switchAll.perform(scrollTo(), click());
        switchAll.perform(scrollTo()).check(matches(isNotChecked()));
        switchAnnouncements.perform(scrollTo()).check(matches(isNotChecked()));
        switchLatestBestPractices.perform(scrollTo()).check(matches(isNotChecked()));
        switchLatestPosts.perform(scrollTo()).check(matches(isNotChecked()));
        switchLatestVideos.perform(scrollTo()).check(matches(isNotChecked()));
        switchAddedToHome.perform(scrollTo()).check(matches(isNotChecked()));
    }

    @Test
    public void switchAnnouncementsOnTogglesSwitchAllOn() {
        stubDataManagerWithPushSettings(
                Single.just(new PushNotifsPreferences(false, false, false, false, false)));
        stubDataManagerSavePushSettings(
                Single.just(new PushNotifsPreferences(true, false, false, false, false)));

        main.launchActivity(null);

        ViewInteraction switchAll = onView(
                withId(R.id.switch_all));
        ViewInteraction switchAnnouncements = onView(
                withId(R.id.switch_announcements));

        switchAnnouncements.perform(scrollTo(), click());
        switchAll.perform(scrollTo()).check(matches(isChecked()));
        switchAnnouncements.perform(scrollTo()).check(matches(isChecked()));
    }

    @Test
    public void switchLatestBestPracticesOnTogglesSwitchAllOn() {
        stubDataManagerWithPushSettings(
                Single.just(new PushNotifsPreferences(false, false, false, false, false)));
        stubDataManagerSavePushSettings(
                Single.just(new PushNotifsPreferences(false, true, false, false, false)));

        main.launchActivity(null);

        ViewInteraction switchAll = onView(
                withId(R.id.switch_all));
        ViewInteraction switchLatestBestPractices = onView(
                withId(R.id.switch_latest_best_practices));

        switchLatestBestPractices.perform(scrollTo(), click());
        switchAll.perform(scrollTo()).check(matches(isChecked()));
        switchLatestBestPractices.perform(scrollTo()).check(matches(isChecked()));
    }

    @Test
    public void switchLatestPostsOnTogglesSwitchAllOn() {
        stubDataManagerWithPushSettings(
                Single.just(new PushNotifsPreferences(false, false, false, false, false)));
        stubDataManagerSavePushSettings(
                Single.just(new PushNotifsPreferences(false, false, true, false, false)));

        main.launchActivity(null);

        ViewInteraction switchAll = onView(
                withId(R.id.switch_all));
        ViewInteraction switchLatestPosts = onView(
                withId(R.id.switch_latest_posts));

        switchLatestPosts.perform(scrollTo(), click());
        switchAll.perform(scrollTo()).check(matches(isChecked()));
        switchLatestPosts.perform(scrollTo()).check(matches(isChecked()));
    }

    @Test
    public void switchLatestVideosOnTogglesSwitchAllOn() {
        stubDataManagerWithPushSettings(
                Single.just(new PushNotifsPreferences(false, false, false, false, false)));
        stubDataManagerSavePushSettings(
                Single.just(new PushNotifsPreferences(false, false, false, true, false)));

        main.launchActivity(null);

        ViewInteraction switchAll = onView(
                withId(R.id.switch_all));
        ViewInteraction switchLatestVideos = onView(
                withId(R.id.switch_latest_videos));

        switchLatestVideos.perform(scrollTo(), click());
        switchAll.perform(scrollTo()).check(matches(isChecked()));
        switchLatestVideos.perform(scrollTo()).check(matches(isChecked()));
    }

    @Test
    public void switchAddedToHomeOnTogglesSwitchAllOn() {
        stubDataManagerWithPushSettings(
                Single.just(new PushNotifsPreferences(false, false, false, false, false)));
        stubDataManagerSavePushSettings(
                Single.just(new PushNotifsPreferences(false, false, false, false, true)));

        main.launchActivity(null);

        ViewInteraction switchAll = onView(
                withId(R.id.switch_all));
        ViewInteraction switchAddedToHome = onView(
                withId(R.id.switch_added_to_home));

        switchAddedToHome.perform(scrollTo(), click());
        switchAll.perform(scrollTo()).check(matches(isChecked()));
        switchAddedToHome.perform(scrollTo()).check(matches(isChecked()));
    }

    // TODO : alistairsykes 12/04/2017 : More ui tests for notifications screen

    private void stubConnectivityHelperIsNetworkConnected(boolean connected) {
        when(component.getMockConnectivityHelper().isNetworkConnected())
                .thenReturn(connected);
    }

    private void stubDataManagerWithPushSettings(Single<PushNotifsPreferences> single) {
        when(component.getMockDataManager().getPushNotifsPreferences())
                .thenReturn(single);
    }

    private void stubDataManagerSavePushSettings(Single<PushNotifsPreferences> single) {
        when(component.getMockDataManager().savePushNotifsPreferences(anyBoolean(), anyBoolean(),
                anyBoolean(), anyBoolean(), anyBoolean(), anyBoolean()))
                .thenReturn(single);
    }
}
