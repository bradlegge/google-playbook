package com.google.android.apps.secrets;

import android.os.Build;
import android.support.test.InstrumentationRegistry;
import android.support.test.espresso.intent.rule.IntentsTestRule;
import android.support.test.runner.AndroidJUnit4;

import com.google.android.apps.secrets.data.UserNotSignedInException;
import com.google.android.apps.secrets.data.model.PushNotifsPreferences;
import com.google.android.apps.secrets.data.model.SignInResults;
import com.google.android.apps.secrets.data.model.User;
import com.google.android.apps.secrets.data.model.UserSettings;
import com.google.android.apps.secrets.test.common.TestComponentRule;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.ui.welcome.WelcomeActivity;
import com.google.android.apps.secrets.util.GoogleSignInTestUtil;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.RuleChain;
import org.junit.rules.TestRule;
import org.junit.runner.RunWith;

import rx.Single;

import static android.support.test.espresso.Espresso.onView;
import static android.support.test.espresso.action.ViewActions.click;
import static android.support.test.espresso.assertion.ViewAssertions.doesNotExist;
import static android.support.test.espresso.assertion.ViewAssertions.matches;
import static android.support.test.espresso.matcher.ViewMatchers.isChecked;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.isEnabled;
import static android.support.test.espresso.matcher.ViewMatchers.withId;
import static android.support.test.espresso.matcher.ViewMatchers.withText;
import static com.google.android.apps.secrets.test.common.TestDataFactory.randomUuid;
import static org.hamcrest.Matchers.not;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(AndroidJUnit4.class)
public class WelcomeActivityTest {

    public final TestComponentRule component =
            new TestComponentRule(InstrumentationRegistry.getTargetContext());
    public final IntentsTestRule<WelcomeActivity> main =
            new IntentsTestRule<WelcomeActivity>(WelcomeActivity.class, false, false);

    private User mUser;

    // TestComponentRule needs to go first to make sure the Dagger ApplicationTestComponent is set
    // in the Application before any Activity is launched.
    @Rule
    public TestRule chain = RuleChain.outerRule(component).around(main);

    @Before
    public void setUp() {
        mUser = TestDataFactory.makeUser("jemma");
        stubDataManagerGetSignedInUser(Single.just(mUser));
    }

    @Test
    public void activityOpensAndAllBaseViewsAreShowing() {
        main.launchActivity(null);

        checkBaseViewsAreShown();
    }

    @Test
    public void welcomeViewViewsShowExistingUserWithDisplayName() {
        navigateToWelcomeView(false);

        onView(withId(R.id.image_logo))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_title))
                .check(matches(withText(R.string.returner_welcome_changes_title)))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_description))
                .check(matches(withText(main.getActivity().getResources()
                        .getString(R.string.returner_welcome_changes_message, mUser.displayName))))
                .check(matches(isDisplayed()));
        checkBaseViewsAreShown();
    }

    @Test
    public void welcomeViewViewsShowExistingUserNoDisplayName() {
        mUser = new User(randomUuid(),
                "jemma" + "@gmail.com",
                "http://google.com/images/" + "jemma",
                null);
        stubDataManagerGetSignedInUser(Single.just(mUser));
        navigateToWelcomeView(false);

        onView(withId(R.id.image_logo))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_title))
                .check(matches(withText(R.string.returner_welcome_changes_title)))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_description))
                .check(matches(withText(R.string.returner_welcome_changes_message_no_name)))
                .check(matches(isDisplayed()));
        checkBaseViewsAreShown();
    }

    @Test
    public void welcomeViewViewsShowNewUser() {
        navigateToWelcomeView(true);

        onView(withId(R.id.image_logo))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_title))
                .check(matches(withText(R.string.new_welcome_changes_title)))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_description))
                .check(matches(withText(R.string.new_welcome_changes_message)))
                .check(matches(isDisplayed()));
        checkBaseViewsAreShown();
    }

    @Test
    public void welcomeFeaturesViewViewsShow() {
        navigateToWelcomeFeaturesView(true);

        onView(withId(R.id.image_logo))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_home_title))
                .check(matches(withText(R.string.welcome_home_title)))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_home_description))
                .check(matches(withText(R.string.welcome_home_message)))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_guide_title))
                .check(matches(withText(R.string.welcome_guide_title)))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_guide_description))
                .check(matches(withText(R.string.welcome_guide_message)))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_posts_title))
                .check(matches(withText(R.string.welcome_posts_title)))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_posts_description))
                .check(matches(withText(R.string.welcome_posts_message)))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_videos_title))
                .check(matches(withText(R.string.welcome_videos_title)))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_videos_description))
                .check(matches(withText(R.string.welcome_videos_message)))
                .check(matches(isDisplayed()));
        checkBaseViewsAreShown();
    }

    @Test
    public void welcomeNotificationsViewViewsShowExistingUser() throws Exception {
        navigateToWelcomeNotificationsView(false);

        onView(withId(R.id.image_notification))
                .check(matches(isDisplayed()));
        onView(withId(R.id.image_user))
                .check(matches(not(isDisplayed())));
        onView(withId(R.id.text_notification_title))
                .check(matches(not(isDisplayed())));
        onView(withId(R.id.text_notification_message))
                .check(matches(withText(R.string.welcome_notifications)))
                .check(matches(isDisplayed()));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            onView(withId(R.id.text_notifications_enabled))
                    .check(matches(withText(R.string.welcome_notifications_enabled)))
                    .check(matches(isDisplayed()));
        } else {
            onView(withId(R.id.switch_notifications))
                    .check(matches(withText(R.string.welcome_notifications_action)))
                    .check(matches(isChecked()))
                    .check(matches(isDisplayed()));
        }
        onView(withId(R.id.button_customise_notifications))
                .check(matches(withText(R.string.welcome_notifications_customise)))
                .check(matches(isDisplayed()));
        checkBaseViewsAreShown();
    }

    @Test
    public void welcomeNotificationsViewViewsShowNewUser() throws Exception {
        navigateToWelcomeNotificationsView(true);

        onView(withId(R.id.image_notification))
                .check(matches(isDisplayed()));
        onView(withId(R.id.image_user))
                .check(matches((isDisplayed())));
        onView(withId(R.id.text_notification_title))
                .check(matches(withText(main.getActivity().getResources()
                        .getString(R.string.welcome_user, mUser.displayName))))
                .check(matches((isDisplayed())));
        onView(withId(R.id.text_notification_message))
                .check(matches(withText(R.string.welcome_notifications)))
                .check(matches(isDisplayed()));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            onView(withId(R.id.text_notifications_enabled))
                    .check(matches(withText(R.string.welcome_notifications_enabled)))
                    .check(matches(isDisplayed()));
        } else {
            onView(withId(R.id.switch_notifications))
                    .check(matches(withText(R.string.welcome_notifications_action)))
                    .check(matches(isChecked()))
                    .check(matches(isDisplayed()));
        }
        onView(withId(R.id.button_customise_notifications))
                .check(matches(withText(R.string.welcome_notifications_customise)));
        checkBaseViewsAreShown();
    }

    /**
     * The test requires that the intent be mocked because it currently causes the device to get
     * stuck on the settings notification screen and then all the following tests fail.
     *
    @Test
    public void clickingCustomiseNotificationsOpensNotificationScreen() throws Exception {
        navigateToWelcomeNotificationsView(false);
        stubConnectivityHelperIsNetworkConnected(true);
        IntentTestHelper.stubActionViewIntent();

        onView(withId(R.id.button_customise_notifications))
                .check(matches(withText(R.string.welcome_notifications_customise)))
                .perform(click());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            intended(hasAction(equalTo(Settings.ACTION_APP_NOTIFICATION_SETTINGS)));
        } else {
            onView(withId(R.id.switch_all))
                    .check(matches(withText(R.string.label_notification_all)))
                    .check(matches(isDisplayed()));
        }
    } //

    // TODO: this test can be uncommented once the notifications backend has been implemented,
    // providing a method the WelcomeActivity can call to see if the user changed their preferences
    /**
    @Test
    public void disablingAllOnNotificationScreenDeselectsNotificationToggle() throws Exception {
        navigateToWelcomeNotificationsView(false);
        stubConnectivityHelperIsNetworkConnected(true);
        stubDataManagerSavePushSettings(Single.just(TestDataFactory.makePushNotifsPreferences()));

        onView(withId(R.id.switch_notifications))
                .check(matches(isChecked()));

        onView(withId(R.id.button_customise_notifications))
                .check(matches(withText(R.string.welcome_notifications_customise)))
                .perform(click());

        onView(withId(R.id.switch_all))
                .check(matches(withText(R.string.label_notification_all)))
                .check(matches(isDisplayed()))
                .check(matches(isChecked()));
        onView(withId(R.id.switch_all))
                .perform(click());
        onView(withId(R.id.switch_all))
                .check(matches(not(isChecked())));
        Espresso.pressBack();

        stubDataManagerGetPushNotifsPreferences(
                Single.just(new PushNotifsPreferences(false, false, false, false, false)));

        onView(withId(R.id.switch_notifications))
                .check(matches(not(isChecked())));
    } **/

    @Test
    public void signInFails() throws  Exception {
        navigateToWelcomeFeaturesView(true);
        stubDataManagerSignInWithGoogle(Single.<SignInResults>error(new RuntimeException()));
        GoogleSignInTestUtil.stubGoogleSignInIntent(TestDataFactory.makeUser("ivan"));


        onView(withId(R.id.button_next))
                .check(matches(isDisplayed()))
                .perform(click());
        onView(withText(R.string.error_sign_in))
                .check(matches(isDisplayed()));

        onView(withId(R.id.layout_welcome_notifications))
                .check(doesNotExist());
    }

    private void navigateToWelcomeView(boolean newUser) {
        Single<User> single =
                newUser ? Single.<User>error(new UserNotSignedInException()) : Single.just(mUser);
        stubDataManagerGetSignedInUser(single);

        main.launchActivity(null);

        onView(withId(R.id.layout_view_welcome))
                .check(matches(isDisplayed()));
    }

    private void navigateToWelcomeFeaturesView(boolean newUser) {
        Single<User> single =
                newUser ? Single.<User>error(new UserNotSignedInException()) : Single.just(mUser);
        stubDataManagerGetSignedInUser(single);

        main.launchActivity(null);

        onView(withId(R.id.button_next))
                .check(matches(isDisplayed()))
                .perform(click());
        onView(withId(R.id.layout_welcome_features))
                .check(matches(isDisplayed()));
    }

    private void navigateToWelcomeNotificationsView(boolean newUser) throws Exception {
        Single<User> single =
                newUser ? Single.<User>error(new UserNotSignedInException()) : Single.just(mUser);
        stubDataManagerGetSignedInUser(single);
        stubDataManagerGetPushNotifsPreferences(
                Single.just(TestDataFactory.makePushNotifsPreferences()));

        main.launchActivity(null);

        onView(withId(R.id.button_next))
                .check(matches(isDisplayed()))
                .perform(click());
        if (newUser) {
            UserSettings settings = TestDataFactory.makeUserSettings();
            settings.personalized = true;
            stubDataManagerSignInWithGoogle(Single.just(new SignInResults(settings, true)));
            GoogleSignInTestUtil.stubGoogleSignInIntent(mUser);
        }
        onView(withId(R.id.button_next))
                .check(matches(isDisplayed()))
                .perform(click());
        onView(withId(R.id.layout_welcome_notifications))
                .check(matches(isDisplayed()));
    }

    private void checkBaseViewsAreShown() {
        onView(withId(R.id.view_shadow))
                .check(matches(isDisplayed()));
        onView(withId(R.id.button_skip))
                .check(matches(withText(R.string.skip)))
                .check(matches(isDisplayed()))
                .check(matches(isEnabled()));
        onView(withId(R.id.button_next))
                .check(matches(withText(R.string.next)))
                .check(matches(isDisplayed()))
                .check(matches(isEnabled()));
    }

    /*********** Helper methods ***********/

    private void stubDataManagerGetSignedInUser(Single<User> single) {
        when(component.getMockDataManager().getSignedInUser())
                .thenReturn(single);
    }

    private void stubDataManagerSignInWithGoogle(Single<SignInResults> single) {
        when(component.getMockDataManager().signInWithGoogle(anyString(), any(User.class)))
                .thenReturn(single);
    }

    private void stubDataManagerGetPushNotifsPreferences(Single<PushNotifsPreferences> single) {
        when(component.getMockDataManager().getPushNotifsPreferences())
                .thenReturn(single);
    }

}