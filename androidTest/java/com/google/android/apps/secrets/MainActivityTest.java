package com.google.android.apps.secrets;

import android.content.Intent;
import android.content.res.Resources;
import android.support.annotation.StringRes;
import android.support.test.InstrumentationRegistry;
import android.support.test.espresso.ViewInteraction;
import android.support.test.espresso.intent.rule.IntentsTestRule;
import android.support.test.runner.AndroidJUnit4;

import com.google.android.apps.secrets.data.UserNotSignedInException;
import com.google.android.apps.secrets.data.model.Content;
import com.google.android.apps.secrets.data.model.ContentData;
import com.google.android.apps.secrets.data.model.DefaultTab;
import com.google.android.apps.secrets.data.model.Objective;
import com.google.android.apps.secrets.data.model.PushNotifsPreferences;
import com.google.android.apps.secrets.data.model.SignInResults;
import com.google.android.apps.secrets.data.model.Tag;
import com.google.android.apps.secrets.data.model.User;
import com.google.android.apps.secrets.data.model.UserHomeSettings;
import com.google.android.apps.secrets.data.model.UserSettings;
import com.google.android.apps.secrets.data.model.article.Article;
import com.google.android.apps.secrets.test.common.TestComponentRule;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.ui.main.MainActivity;
import com.google.android.apps.secrets.util.GoogleSignInTestUtil;
import com.google.android.apps.secrets.util.LanguageUtil;
import com.google.android.apps.secrets.util.MenuUtil;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.RuleChain;
import org.junit.rules.TestRule;
import org.junit.runner.RunWith;

import java.util.Collections;
import java.util.List;

import rx.Completable;
import rx.Observable;
import rx.Single;

import static android.support.test.espresso.Espresso.onView;
import static android.support.test.espresso.Espresso.openActionBarOverflowOrOptionsMenu;
import static android.support.test.espresso.action.ViewActions.click;
import static android.support.test.espresso.assertion.ViewAssertions.matches;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.withId;
import static android.support.test.espresso.matcher.ViewMatchers.withText;
import static com.google.android.apps.secrets.ui.home.HomePresenter.DEFAULT_HOME_CONTENT_LIMIT_NO;
import static org.hamcrest.Matchers.allOf;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(AndroidJUnit4.class)
public class MainActivityTest {

    public final TestComponentRule component =
            new TestComponentRule(InstrumentationRegistry.getTargetContext());
    public final IntentsTestRule<MainActivity> main =
            new IntentsTestRule<MainActivity>(MainActivity.class, false, false) {
                @Override
                protected Intent getActivityIntent() {
                    return MainActivity.getStartIntent(InstrumentationRegistry.getContext(),
                            DefaultTab.HOME.tabIndex, true, false);
                }
            };

    // TestComponentRule needs to go first to make sure the Dagger ApplicationTestComponent is set
    // in the Application before any Activity is launched.
    @Rule
    public TestRule chain = RuleChain.outerRule(component).around(main);

    @Before
    public void setUp() {
        // Default required stubs, each single test can override these.
        when(component.getMockDataManager().shouldStartFcmRegistration())
                .thenReturn(Single.just(false));
        when(component.getMockDataManager().markSignInScreenShown())
                .thenReturn(Observable.<Void>empty());
        when(component.getMockDataManager().markV2OnboardingShown())
                .thenReturn(Observable.<Void>empty());
        stubDataManagerShouldShowSignInScreen(false);
        stubDataManagerIsUserSignedIn(false);
        stubDataManagerGetExploreObjectives(Single.just(TestDataFactory.makeObjectives(3)));
        UserHomeSettings emptySettings = TestDataFactory.makeEmptyHomeUserSettings();
        when(component.getMockDataManager().getHomeScreenSettings(
                LanguageUtil.getDeviceLanguage(), DEFAULT_HOME_CONTENT_LIMIT_NO))
                .thenReturn(Single.just(emptySettings));
        when(component.getMockDataManager().getHomePreferences())
                .thenReturn(Single.just(UserSettings.makeDefaultHomePreferences()));
        when(component.getMockDataManager().checkForUserTagsAndSaveLocally())
                .thenReturn(Single.just(TestDataFactory.makeTagList(3)));
    }

    @Test
    public void opensSignInScreenShowsFirstTime() {
        List<? extends Tag> tags = TestDataFactory.makeSelectableTagList(5);
        stubDataManagerGetTags(Single.<List<? extends Tag>>just(tags));
        stubDataManagerGetSignedInUser(Single.<User>error(new UserNotSignedInException()));
        stubDataManagerLoadUserSettings(
                Observable.<UserSettings>error(new UserNotSignedInException()));
        stubDataManagerShouldShowSignInScreen(true);
        stubDataManagerSaveFirstTimeNotificatonSettings(
                Single.just(TestDataFactory.makePushNotifsPreferences()));
        main.launchActivity(null);

        onView(withId(R.id.container_welcome_view))
                .check(matches(isDisplayed()));

        verify(component.getMockDataManager()).markSignInScreenShown();
        verify(component.getMockDataManager()).markV2OnboardingShown();
    }

    @Test
    public void checkOverflowMenu() {
        stubDataManagerGetSignedInUser(Single.just(TestDataFactory.makeUser("ribot")));
        stubDataManagerLoadUserSettings(Observable.just(TestDataFactory.makeUserSettings()));
        stubDataManagerClearSignedInUserData(Completable.error(new RuntimeException()));
        main.launchActivity(null);

        // Open the overflow menu OR open the options menu,
        // depending on if the device has a hardware or software overflow menu button.
        openActionBarOverflowOrOptionsMenu(InstrumentationRegistry.getTargetContext());

        onOverflowMenuItem(R.string.overflow_action_saved)
                .check(matches(isDisplayed()));
        onOverflowMenuItem(R.string.overflow_action_settings)
                .check(matches(isDisplayed()));
        onOverflowMenuItem(R.string.overflow_action_notifications)
                .check(matches(isDisplayed()));
        onOverflowMenuItem(R.string.overflow_action_rate_us)
                .check(matches(isDisplayed()));
        onOverflowMenuItem(R.string.overflow_action_share_app)
                .check(matches(isDisplayed()));
        onOverflowMenuItem(R.string.overflow_action_follow_us)
                .check(matches(isDisplayed()));
    }

    @Test
    public void clickingSavedOverflowIfSignedOutOpensSignInDialog() {
        stubDataManagerGetSignedInUser(Single.<User>error(new UserNotSignedInException()));
        stubDataManagerLoadUserSettings(
                Observable.<UserSettings>error(new UserNotSignedInException()));
        stubConnectivityHelperIsNetworkConnected(true);

        main.launchActivity(null);

        openActionBarOverflowOrOptionsMenu(InstrumentationRegistry.getTargetContext());

        onOverflowMenuItem(R.string.overflow_action_saved).perform(click());

        onView(withText(R.string.dialog_sign_in_positive_button))
                .check(matches(isDisplayed()));
        onView(withText(R.string.dialog_sign_in_negative_button))
                .check(matches(isDisplayed()));
    }

    @Test
    public void clickingSavedOverflowSignInFromSavedContentDialogGoToSavedContentScreen()
            throws Exception {
        stubDataManagerGetSignedInUser(Single.<User>error(new UserNotSignedInException()));
        stubDataManagerLoadUserSettings(
                Observable.<UserSettings>error(new UserNotSignedInException()));
        stubConnectivityHelperIsNetworkConnected(true);
        Article article = TestDataFactory.makeArticle();
        ContentData data = new ContentData(Collections.<Content>singletonList(article));
        stubDataManagerGetSavedContentOffline(Single.just(data));

        main.launchActivity(null);

        User user = TestDataFactory.makeUser("ivan");
        UserSettings settings = TestDataFactory.makeUserSettings();
        settings.personalized = true; //so we don't expect the personalisation screen to open
        GoogleSignInTestUtil.stubGoogleSignInIntent(user);
        stubDataManagerSignInWithGoogle(GoogleSignInTestUtil.makeSingleForSignInStub(
                component.getTestComponent().eventBus(), user, settings));

        openActionBarOverflowOrOptionsMenu(InstrumentationRegistry.getTargetContext());

        onOverflowMenuItem(R.string.overflow_action_saved).perform(click());

        onView(withText(R.string.dialog_sign_in_positive_button))
                .perform(click());
        onView(allOf(withText(R.string.title_saved), isDisplayed()))
                .check(matches(isDisplayed()));
    }

    // TODO : nickholcombe 08/05/2017 : re-instate less flakey versions of tests below
//    @Test
//    public void clickingRateUsOverflowOpensPlayStore() {
//        stubDataManagerGetSignedInUser(Single.just(TestDataFactory.makeUser("ribot")));
//        stubDataManagerLoadUserSettings(Observable.just(TestDataFactory.makeUserSettings()));
//        stubDataManagerClearSignedInUserData(Completable.error(new RuntimeException()));
//        main.launchActivity(null);
//
//        openActionBarOverflowOrOptionsMenu(InstrumentationRegistry.getTargetContext());
//
//        onOverflowMenuItem(R.string.overflow_action_rate_us).perform(click());
//
//        String dataUri = main.getActivity()
//               .getString(R.string.google_play_app_page_uri, main.getActivity().getPackageName());
//        intended(allOf(hasAction(Intent.ACTION_VIEW), hasData(dataUri)));
//    }
//
//    @Test
//    public void clickingShareAppOverflowOpensShareChooserIntent() {
//        stubDataManagerGetSignedInUser(Single.just(TestDataFactory.makeUser("ribot")));
//        stubDataManagerLoadUserSettings(Observable.just(TestDataFactory.makeUserSettings()));
//        stubDataManagerClearSignedInUserData(Completable.error(new RuntimeException()));
//        main.launchActivity(null);
//
//        openActionBarOverflowOrOptionsMenu(InstrumentationRegistry.getTargetContext());
//
//        onOverflowMenuItem(R.string.overflow_action_share_app).perform(click());
//
//      String chooserTitle = main.getActivity().getResources().getString(R.string.share_app_title);
//        ShareTestUtil.checkShareChooserIntentStarted(chooserTitle);
//    }

    /*********** Helper methods ***********/

    private ViewInteraction onOverflowMenuItem(@StringRes int titleId) {
        Resources resources = main.getActivity().getResources();
        String menuTitle = resources.getString(titleId);

        return onOverflowMenuItem(menuTitle);
    }

    private ViewInteraction onOverflowMenuItem(String menuTitle) {
        // Decorated the menu title so it can be found
        String decoratedTitle = MenuUtil.decorateMenuTitle(menuTitle);
        return onView(withText(decoratedTitle));
    }

    private void stubDataManagerLoadUserSettings(Observable<UserSettings> observable) {
        when(component.getMockDataManager().loadUserSettings())
                .thenReturn(observable);
    }

    private void stubDataManagerGetSignedInUser(Single<User> single) {
        when(component.getMockDataManager().getSignedInUser())
                .thenReturn(single);
    }

    private void stubDataManagerSignInWithGoogle(Single<SignInResults> single) {
        when(component.getMockDataManager().signInWithGoogle(anyString(), any(User.class)))
                .thenReturn(single);
    }

    private void stubDataManagerClearSignedInUserData(Completable completable) {
        when(component.getMockDataManager().clearSignedInUserData())
                .thenReturn(completable);
    }

    private void stubDataManagerShouldShowSignInScreen(boolean shouldShow) {
        when(component.getMockDataManager().shouldShowSignInScreen())
                .thenReturn(Single.just(shouldShow));
    }

    private void stubDataManagerGetTags(Single<List<? extends Tag>> single) {
        when(component.getMockDataManager().getAllTags(anyString()))
                .thenReturn(single);
    }

    private void stubDataManagerIsUserSignedIn(boolean signedIn) {
        when(component.getMockDataManager().isUserSignedIn())
                .thenReturn(Single.just(signedIn));
    }

    private void stubDataManagerGetSavedContentOffline(Single<ContentData> single) {
        when(component.getMockDataManager().getSavedContentOffline())
                .thenReturn(single);
    }

    private void stubConnectivityHelperIsNetworkConnected(boolean connected) {
        when(component.getMockConnectivityHelper().isNetworkConnected())
                .thenReturn(connected);
    }

    private void stubDataManagerGetExploreObjectives(Single<List<Objective>> single) {
        when(component.getMockDataManager().getExploreObjectives(anyString()))
                .thenReturn(single);
    }

    private void stubDataManagerSaveFirstTimeNotificatonSettings(
            Single<PushNotifsPreferences> single) {
        when(component.getMockDataManager().savePushNotifsPreferences(
                anyBoolean(), anyBoolean(), anyBoolean(), anyBoolean(), anyBoolean(), anyBoolean()))
                .thenReturn(single);
    }

}