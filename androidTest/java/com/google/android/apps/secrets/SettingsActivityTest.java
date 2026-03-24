package com.google.android.apps.secrets;

import android.content.Intent;
import android.support.test.InstrumentationRegistry;
import android.support.test.espresso.intent.rule.IntentsTestRule;
import android.support.test.espresso.matcher.ViewMatchers;
import android.support.test.runner.AndroidJUnit4;
import android.view.View;

import com.google.android.apps.secrets.data.model.Country;
import com.google.android.apps.secrets.data.model.DefaultTab;
import com.google.android.apps.secrets.data.model.HomePreference;
import com.google.android.apps.secrets.data.model.Language;
import com.google.android.apps.secrets.data.model.SelectableTag;
import com.google.android.apps.secrets.data.model.SignInResults;
import com.google.android.apps.secrets.data.model.Tag;
import com.google.android.apps.secrets.data.model.TextSize;
import com.google.android.apps.secrets.data.model.User;
import com.google.android.apps.secrets.data.model.UserSettings;
import com.google.android.apps.secrets.test.common.TestComponentRule;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.ui.settings.SettingsActivity;
import com.google.android.apps.secrets.util.GoogleSignInTestUtil;
import com.google.android.apps.secrets.util.IntentTestHelper;
import com.google.android.apps.secrets.util.OfflineTestUtil;

import org.hamcrest.Matcher;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.RuleChain;
import org.junit.rules.TestRule;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.List;

import rx.Completable;
import rx.Observable;
import rx.Single;

import static android.support.test.espresso.Espresso.onData;
import static android.support.test.espresso.Espresso.onView;
import static android.support.test.espresso.action.ViewActions.click;
import static android.support.test.espresso.action.ViewActions.scrollTo;
import static android.support.test.espresso.assertion.ViewAssertions.matches;
import static android.support.test.espresso.intent.Intents.intended;
import static android.support.test.espresso.intent.matcher.IntentMatchers.hasAction;
import static android.support.test.espresso.intent.matcher.IntentMatchers.hasData;
import static android.support.test.espresso.matcher.ViewMatchers.isChecked;
import static android.support.test.espresso.matcher.ViewMatchers.isClickable;
import static android.support.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.isEnabled;
import static android.support.test.espresso.matcher.ViewMatchers.isNotChecked;
import static android.support.test.espresso.matcher.ViewMatchers.withChild;
import static android.support.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static android.support.test.espresso.matcher.ViewMatchers.withId;
import static android.support.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.CoreMatchers.allOf;
import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(AndroidJUnit4.class)
public class SettingsActivityTest {

    public final TestComponentRule component =
            new TestComponentRule(InstrumentationRegistry.getTargetContext());
    public final IntentsTestRule<SettingsActivity> main =
            new IntentsTestRule<>(SettingsActivity.class, false, false);

    // TestComponentRule needs to go first to make sure the Dagger ApplicationTestComponent is set
    // in the Application before any Activity is launched.
    @Rule
    public TestRule chain = RuleChain.outerRule(component).around(main);

    private List<Language> mLanguages;
    private List<Country> mCountries;
    private List<SelectableTag> mSelectableTags;
    private Language mUserSelectedLanguage;
    private Country mUserSelectedCountry;
    private TextSize mUserSelectedTextSize;
    private DefaultTab mUserSelectedDefaultTab;
    private List<HomePreference> mUserHomePreferences;

    @Before
    public void setUp() {
        mLanguages = TestDataFactory.makeLanguages(5);
        mCountries = TestDataFactory.makeCountries(5);
        mUserSelectedLanguage = mLanguages.get(1);
        mUserSelectedCountry = mCountries.get(1);
        mUserSelectedTextSize = TextSize.LARGE;
        mUserSelectedDefaultTab = DefaultTab.POSTS;
        mSelectableTags = TestDataFactory.makeSelectableTagList(5);
        mUserHomePreferences = TestDataFactory.makeHomePreferences();

        stubDataManagerGetLanguages(Single.just(mLanguages));
        stubDataManagerGetCountries(Single.just(mCountries));
        stubDataManagerGetAllTags(Single.<List<? extends Tag>>just(mSelectableTags));
        stubDataManagerGetLanguage(Single.just(mUserSelectedLanguage.code));
        stubDataManagerGetCountry(Single.just(mUserSelectedCountry.code));
        stubDataManagerGetTextSize(Single.just(mUserSelectedTextSize));
        stubDataManagerGetDefaultTab(Single.just(mUserSelectedDefaultTab));
        stubDataManagerGetHomeScreenSettings(Single.just(mUserHomePreferences));
        stubDataManagerIsUserSignedIn(Single.just(true));
        stubConnectivityHelperIsNetworkConnected(true);
    }

    @Test
    public void allViewsAreShowing() {
        main.launchActivity(null);

        onView(withText(R.string.label_settings))
                .check(matches(isDisplayed()));

        onView(withText(R.string.title_general))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withText(R.string.action_send_feedback))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withText(R.string.action_sign_out))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withText(R.string.action_terms_privacy))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withText(R.string.action_play_console))
                .perform(scrollTo())
                .check(matches(isDisplayed()));

        onView(withText(R.string.title_personalization))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withId(R.id.view_language_setting))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withId(R.id.view_country_setting))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withId(R.id.view_text_size_setting))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withId(R.id.view_default_tab_setting))
                .perform(scrollTo())
                .check(matches(isDisplayed()));

        onView(withText(R.string.message_home_sections))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withText(R.string.label_home_section_best_practice_guide))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withText(R.string.label_home_section_latest_best_practices))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withText(R.string.label_home_section_latest_posts))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withText(R.string.label_home_section_latest_videos))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withText(R.string.label_home_section_saved))
                .perform(scrollTo())
                .check(matches(isDisplayed()));

        onView(withText(R.string.message_home_topics))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withId(R.id.linear_home_topics))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
    }

    @Test
    public void userLanguagePreSelectedOnSpinner() {
        main.launchActivity(null);

        onData(allOf(is(instanceOf(Language.class)), is(mUserSelectedLanguage)))
                .inAdapterView(languageSpinnerMatcher())
                .check(matches(isDisplayed()));
    }

    @Test
    public void userCountryPreSelectedOnSpinner() {
        main.launchActivity(null);

        onData(allOf(is(instanceOf(Country.class)), is(mUserSelectedCountry)))
                .inAdapterView(countrySpinnerMatcher())
                .check(matches(isDisplayed()));
    }

    @Test
    public void userTextSizePreSelectedOnSpinner() {
        main.launchActivity(null);

        onData(allOf(is(instanceOf(TextSize.class)), is(mUserSelectedTextSize)))
                .inAdapterView(textSizeSpinnerMatcher())
                .check(matches(isDisplayed()));
    }

    @Test
    public void userDefaultTabPreSelectedOnSpinner() {
        main.launchActivity(null);

        onData(allOf(is(instanceOf(DefaultTab.class)), is(mUserSelectedDefaultTab)))
                .inAdapterView(defaultTabSpinnerMatcher())
                .check(matches(isDisplayed()));
    }

    @Test
    public void languagesDisplayOnSpinner() {
        main.launchActivity(null);

        onView(languageSpinnerMatcher())
                .perform(scrollTo())
                .perform(click());

        for (Language language : mLanguages) {
            onData(allOf(is(instanceOf(Language.class)), is(language)))
                    .check(matches(isDisplayed()));
        }
    }

    @Test
    public void countriesDisplayOnSpinner() {
        main.launchActivity(null);

        onView(countrySpinnerMatcher())
                .perform(scrollTo())
                .perform(click());

        for (Country country : mCountries) {
            onData(allOf(is(instanceOf(Country.class)), is(country)))
                    .check(matches(isDisplayed()));
        }
    }

    @Test
    public void textSizesDisplayOnSpinner() {
        main.launchActivity(null);

        onView(textSizeSpinnerMatcher())
                .perform(scrollTo())
                .perform(click());

        for (TextSize textSize : TextSize.values()) {
            onData(allOf(is(instanceOf(TextSize.class)), is(textSize)))
                    .check(matches(isDisplayed()));
        }
    }

    @Test
    public void defaultTabsDisplayOnSpinner() {
        main.launchActivity(null);

        onView(defaultTabSpinnerMatcher())
                .perform(scrollTo())
                .perform(click());

        for (DefaultTab defaultTab : DefaultTab.values()) {
            onData(allOf(is(instanceOf(DefaultTab.class)), is(defaultTab)))
                    .check(matches(isDisplayed()));
        }
    }

    @Test
    public void languagesErrorDisplayWhenFailToLoad() {
        stubDataManagerGetLanguages(Single.<List<Language>>error(new RuntimeException()));
        main.launchActivity(null);

        onView(withText(R.string.error_retrieving_languages))
                .check(matches(isDisplayed()));
        onView(languageSpinnerMatcher())
                .check(matches(not(isDisplayed())));
    }

    @Test
    public void countriesErrorDisplayWhenFailToLoad() {
        stubDataManagerGetCountries(Single.<List<Country>>error(new RuntimeException()));
        main.launchActivity(null);

        onView(withText(R.string.error_retrieving_countries))
                .check(matches(isDisplayed()));
        onView(countrySpinnerMatcher())
                .check(matches(not(isDisplayed())));
    }

    @Test
    public void textSizesErrorDisplayWhenFailToLoad() {
        stubDataManagerGetTextSize(Single.<TextSize>error(new RuntimeException()));
        main.launchActivity(null);

        onView(withText(R.string.error_showing_text_size))
                .check(matches(isDisplayed()));
        onView(textSizeSpinnerMatcher())
                .check(matches(not(isDisplayed())));
    }

    @Test
    public void defaultTabsErrorDisplayWhenFailToLoad() {
        stubDataManagerGetDefaultTab(Single.<DefaultTab>error(new RuntimeException()));
        main.launchActivity(null);

        onView(withText(R.string.error_showing_default_tab))
                .check(matches(isDisplayed()));
        onView(defaultTabSpinnerMatcher())
                .check(matches(not(isDisplayed())));
    }

    @Test
    public void tagsDisplayInHomeTopicsList() {
        main.launchActivity(null);

        for (Tag tag : mSelectableTags) {
            onView(withText(tag.title))
                    .perform(scrollTo())
                    .check(matches(isDisplayed()));
        }
    }

    @Test
    public void homeTopicsListEnabledWhenUserSignedIn() {
        main.launchActivity(null);

        onView(withId(R.id.linear_home_topics)).check(matches(isEnabled()));
        onView(withId(R.id.overlay_home_topics))
                .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
    }

    @Test
    public void homeTopicsListDisabledWhenUserNotSignedIn() {
        stubDataManagerIsUserSignedIn(Single.just(false));
        List<Tag> tags = TestDataFactory.makeTagList(10);
        stubDataManagerGetAllTags(Single.<List<? extends Tag>>just(tags));
        main.launchActivity(null);

        onView(withId(R.id.linear_home_topics)).check(matches(not(isEnabled())));
        onView(withId(R.id.overlay_home_topics))
                .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));
    }

    @Test
    public void homePreferencesShowCorrectlySignedIn() {
        mUserHomePreferences = new ArrayList<>();
        mUserHomePreferences.add(new HomePreference("best_practice_guide", 0, true));
        mUserHomePreferences.add(new HomePreference("latest_best_practices", 1, true));
        mUserHomePreferences.add(new HomePreference("latest_posts", 2, false));
        mUserHomePreferences.add(new HomePreference("latest_videos", 3, true));
        mUserHomePreferences.add(new HomePreference("saved_list", 4, false));
        stubDataManagerGetHomeScreenSettings(Single.just(mUserHomePreferences));

        main.launchActivity(null);

        onView(withId(R.id.switch_best_practice_guide))
                .check(matches(isChecked()));
        onView(withId(R.id.switch_latest_best_practices))
                .check(matches(isChecked()));
        onView(withId(R.id.switch_latest_posts))
                .check(matches(isNotChecked()));
        onView(withId(R.id.switch_latest_videos))
                .check(matches(isChecked()));
        onView(withId(R.id.switch_saved_list))
                .check(matches(isNotChecked()));
        onView(withId(R.id.overlay_home_preferences))
                .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
    }

    @Test
    public void homePreferencesShowCorrectlySignedOut() {
        stubDataManagerIsUserSignedIn(Single.just(false));
        mUserHomePreferences = new ArrayList<>();
        mUserHomePreferences.add(new HomePreference("best_practice_guide", 0, true));
        mUserHomePreferences.add(new HomePreference("latest_best_practices", 1, true));
        mUserHomePreferences.add(new HomePreference("latest_posts", 2, false));
        mUserHomePreferences.add(new HomePreference("latest_videos", 3, true));
        mUserHomePreferences.add(new HomePreference("saved_list", 4, false));
        stubDataManagerGetHomeScreenSettings(Single.just(mUserHomePreferences));

        main.launchActivity(null);

        onView(withId(R.id.switch_best_practice_guide))
                .check(matches(isChecked()));
        onView(withId(R.id.switch_latest_best_practices))
                .check(matches(isChecked()));
        onView(withId(R.id.switch_latest_posts))
                .check(matches(isNotChecked()));
        onView(withId(R.id.switch_latest_videos))
                .check(matches(isChecked()));
        onView(withId(R.id.switch_saved_list))
                .check(matches(isNotChecked()));
        onView(withId(R.id.overlay_home_preferences))
                .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));
    }

    @Test
    public void countrySettingHiddenWhenUserNotSignedIn() {
        stubDataManagerIsUserSignedIn(Single.just(false));
        main.launchActivity(null);

        onView(withId(R.id.view_country_setting))
                .check(matches(not(isDisplayed())));
    }

    @Test
    public void defaultTabSettingHiddenWhenUserNotSignedIn() {
        stubDataManagerIsUserSignedIn(Single.just(false));
        main.launchActivity(null);

        onView(withId(R.id.view_default_tab_setting))
                .check(matches(not(isDisplayed())));
    }

    @Test
    public void signOutButtonDisplayedWhenUserSignedIn() {
        main.launchActivity(null);

        onView(withId(R.id.button_sign_in_out))
                .check(matches(allOf(isDisplayed(), withText(R.string.action_sign_out))));
    }

    @Test
    public void signInButtonDisplayedWhenUserNotSignedIn() {
        stubDataManagerIsUserSignedIn(Single.just(false));
        main.launchActivity(null);

        onView(withId(R.id.button_sign_in_out))
                .check(matches(allOf(isDisplayed(), withText(R.string.label_sign_in))));
    }

    @Test
    public void tagsErrorDisplayWhenFailToLoad() {
        stubDataManagerGetAllTags(Single.<List<? extends Tag>>error(new RuntimeException()));
        main.launchActivity(null);

        onView(withText(R.string.error_fetching_home_screen_topics))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
    }

    @Test
    public void signInFromButtonSuccessfulUpdatesViews() throws Exception {
        setupAndCheckViewsBeforeSignIn();

        onView(withId(R.id.button_sign_in_out))
                .perform(scrollTo())
                .perform(click());

        checkViewsSignedIn();
    }

    @Test
    public void signInFromHomeTopicsSuccessfulUpdatesViews() throws Exception {
        setupAndCheckViewsBeforeSignIn();

        onView(withId(R.id.linear_home_topics))
                .perform(scrollTo(), click());

        checkViewsSignedIn();
    }

    /**
     * Sign in test helper methods
     */
    private void setupAndCheckViewsBeforeSignIn() throws Exception {
        User user = TestDataFactory.makeUser("joe");
        UserSettings settings = TestDataFactory.makeUserSettings();
        stubDataManagerIsUserSignedIn(Single.just(false));
        List<Tag> tags = TestDataFactory.makeTagList(5);
        stubDataManagerGetAllTags(Single.<List<? extends Tag>>just(tags));
        main.launchActivity(null);

        GoogleSignInTestUtil.stubGoogleSignInIntent(user);
        stubDataManagerSignInWithGoogle(GoogleSignInTestUtil.makeSingleForSignInStub(
                component.getTestComponent().eventBus(), user, settings));

        checkViewsSignedOut(tags);

        stubDataManagerGetAllTags(Single.<List<? extends Tag>>just(mSelectableTags));
    }

    private void checkViewsSignedOut(List<? extends Tag> tags) {
        onView(withId(R.id.linear_home_topics)).check(matches(not(isEnabled())));
        onView(withId(R.id.overlay_home_topics))
                .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));

        for (Tag tag : tags) {
            onView(withChild(withText(tag.title))).check(matches(not(isClickable())));
        }

        onView(withId(R.id.view_language_setting)).check(matches(isDisplayed()));
        onView(withId(R.id.view_country_setting)).check(matches(not(isDisplayed())));
        onView(withId(R.id.view_default_tab_setting)).check(matches(not(isDisplayed())));
    }

    private void checkViewsSignedIn() {
        onView(withId(R.id.button_sign_in_out))
                .perform(scrollTo())
                .check(matches(withText(R.string.action_sign_out)));

        onView(withId(R.id.linear_home_topics)).check(matches(isEnabled()));
        onView(withId(R.id.overlay_home_topics))
                .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));

        for (SelectableTag tag : mSelectableTags) {
            onView(withChild(withText(tag.title))).check(matches(isClickable()));
        }

        onView(withId(R.id.view_language_setting)).check(matches(isDisplayed()));
        onView(withId(R.id.view_country_setting)).check(matches(isDisplayed()));
        onView(withId(R.id.view_default_tab_setting)).check(matches(isDisplayed()));
    }

    @Test
    public void signInFails() throws Exception {
        stubDataManagerIsUserSignedIn(Single.just(false));
        stubDataManagerGetAllTags(Single.<List<? extends Tag>>just(TestDataFactory.makeTagList(5)));
        main.launchActivity(null);

        stubDataManagerSignInWithGoogle(Single.<SignInResults>error(new RuntimeException()));
        GoogleSignInTestUtil.stubGoogleSignInIntent(TestDataFactory.makeUser("ivan"));

        onView(withId(R.id.button_sign_in_out))
                .perform(scrollTo())
                .perform(click());
        onView(withText(R.string.error_sign_in))
                .check(matches(isDisplayed()));
    }

    @Test
    public void checkOfflineViewDisplaysWhenNoNetworkConnected() {
        stubConnectivityHelperIsNetworkConnected(false);
        main.launchActivity(null);

        onView(withId(R.id.error_container)).perform(scrollTo());

        OfflineTestUtil.checkOfflineViewsDisplay(true);
    }

    /**
     *  ******* Tests commented out until saved screen is optimised for tablets *************
     *
    @Test
    public void clickingSavedWhenOfflineNavigatesToSavedContent() {
        stubConnectivityHelperIsNetworkConnected(false);

        List<Content> content = TestDataFactory.makeRandomContentList(2);
        when(component.getMockDataManager().getSavedContentOffline())
                .thenReturn(Single.just(new ContentData(content)));
        main.launchActivity(null);

        onView(withId(R.id.error_container)).perform(scrollTo());

        OfflineTestUtil.checkClickingSavedShowsSavedContent(content);
    } */

    @Test
    public void clickingReloadWhenOfflineReloadsContent() {
        stubConnectivityHelperIsNetworkConnected(false);
        main.launchActivity(null);

        stubConnectivityHelperIsNetworkConnected(true);
        onView(withId(R.id.button_offline_reload))
                .perform(scrollTo(), click());

        onView(withText(R.string.label_settings))
                .check(matches(isDisplayed()));

        onView(withText(R.string.title_general))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withText(R.string.action_send_feedback))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withText(R.string.action_sign_out))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withText(R.string.action_terms_privacy))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withText(R.string.action_play_console))
                .perform(scrollTo())
                .check(matches(isDisplayed()));

        onView(withText(R.string.title_personalization))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withId(R.id.view_language_setting))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withId(R.id.view_country_setting))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withId(R.id.view_text_size_setting))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withId(R.id.view_default_tab_setting))
                .perform(scrollTo())
                .check(matches(isDisplayed()));

        onView(withText(R.string.message_home_sections))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withText(R.string.label_home_section_best_practice_guide))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withText(R.string.label_home_section_latest_best_practices))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withText(R.string.label_home_section_latest_posts))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withText(R.string.label_home_section_latest_videos))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withText(R.string.label_home_section_saved))
                .perform(scrollTo())
                .check(matches(isDisplayed()));

        onView(withText(R.string.message_home_topics))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withId(R.id.linear_home_topics))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
    }

    @Test
    public void clickingFeedbackButtonStartsIntent() {
        main.launchActivity(null);

        IntentTestHelper.stubActionViewIntent();

        onView(withText(R.string.action_send_feedback))
                .perform(scrollTo(), click());

        intended(allOf(hasAction(equalTo(Intent.ACTION_VIEW)),
                hasData(BuildConfig.FEEDBACK_URL)));
    }

    @Test
    public void clickingTermsAndConditionsGoesToTerms() {
        main.launchActivity(null);

        onView(withText(R.string.action_terms_privacy))
                .perform(click());

        onView(withText(R.string.navigation_terms))
                .check(matches(isDisplayed()));
    }

    @Test
    public void clickingDeveloperConsoleButtonStartsIntent() {
        main.launchActivity(null);

        IntentTestHelper.stubActionViewIntent();

        onView(withText(R.string.action_play_console))
                .perform(click());

        intended(hasAction(equalTo(Intent.ACTION_VIEW)));
    }

    @Test
    public void signOutIsSuccessful() throws Exception {
        stubDataManagerGetSignedInUser(Single.just(TestDataFactory.makeUser("jemma")));
        stubDataManagerLoadUserSettings(Observable.just(TestDataFactory.makeUserSettings()));
        stubDataManagerClearSignedInUserData(Completable.complete());
        stubDataManagerIsUserSignedIn(Single.just(true));
        main.launchActivity(null);

        onView(withText(R.string.action_sign_out))
                .perform(scrollTo(), click());

        checkViewsSignedOut(mSelectableTags);
    }

    @Test
    public void signOutFails() throws Exception {
        stubDataManagerGetSignedInUser(Single.just(TestDataFactory.makeUser("jemma")));
        stubDataManagerLoadUserSettings(Observable.just(TestDataFactory.makeUserSettings()));
        stubDataManagerClearSignedInUserData(Completable.error(new RuntimeException()));
        stubDataManagerIsUserSignedIn(Single.just(true));
        main.launchActivity(null);

        onView(withText(R.string.action_sign_out))
                .perform(scrollTo(), click());
        onView(withText(R.string.error_sign_out))
                .check(matches(isDisplayed()));
    }

    // Note: Test for successfully saving settings can be found withing SettingsSaveTest.java,
    // this is so that we can test that the save function successfully closes the activity.

    private Matcher<View> languageSpinnerMatcher() {
        return allOf(
                withId(R.id.language_setting_spinner),
                isDescendantOfA(withId(R.id.view_language_setting)));
    }

    private Matcher<View> countrySpinnerMatcher() {
        return allOf(
                withId(R.id.country_setting_spinner),
                isDescendantOfA(withId(R.id.view_country_setting)));
    }

    private Matcher<View> textSizeSpinnerMatcher() {
        return allOf(
                withId(R.id.text_size_setting_spinner),
                isDescendantOfA(withId(R.id.view_text_size_setting)));
    }

    private Matcher<View> defaultTabSpinnerMatcher() {
        return allOf(
                withId(R.id.default_tab_setting_spinner),
                isDescendantOfA(withId(R.id.view_default_tab_setting)));
    }

    private void stubDataManagerGetAllTags(Single<List<? extends Tag>> single) {
        when(component.getMockDataManager().getAllTags(anyString()))
                .thenReturn(single);
    }

    private void stubDataManagerGetLanguages(Single<List<Language>> single) {
        when(component.getMockDataManager().getAvailableLanguages())
                .thenReturn(single);
    }

    private void stubDataManagerGetCountries(Single<List<Country>> single) {
        when(component.getMockDataManager().getAvailableCountries())
                .thenReturn(single);
    }

    private void stubDataManagerGetTextSize(Single<TextSize> single) {
        when(component.getMockDataManager().getArticleTextSize())
                .thenReturn(single);
    }

    private void stubDataManagerGetDefaultTab(Single<DefaultTab> single) {
        when(component.getMockDataManager().getDefaultTab())
                .thenReturn(single);
    }

    private void stubDataManagerIsUserSignedIn(Single<Boolean> single) {
        when(component.getMockDataManager().isUserSignedIn())
                .thenReturn(single);
    }

    private void stubDataManagerGetLanguage(Single<String> single) {
        when(component.getMockDataManager().getLanguage())
                .thenReturn(single);
    }

    private void stubDataManagerGetCountry(Single<String> single) {
        when(component.getMockDataManager().getCountry())
                .thenReturn(single);
    }

    private void stubDataManagerGetHomeScreenSettings(Single<List<HomePreference>> single) {
        when(component.getMockDataManager().getHomePreferences())
                .thenReturn(single);
    }

    private void stubDataManagerSignInWithGoogle(Single<SignInResults> single) {
        when(component.getMockDataManager().signInWithGoogle(anyString(), any(User.class)))
                .thenReturn(single);
    }

    private void stubDataManagerGetSignedInUser(Single<User> single) {
        when(component.getMockDataManager().getSignedInUser())
                .thenReturn(single);
    }

    private void stubDataManagerLoadUserSettings(Observable<UserSettings> observable) {
        when(component.getMockDataManager().loadUserSettings())
                .thenReturn(observable);
    }

    private void stubDataManagerClearSignedInUserData(Completable completable) {
        when(component.getMockDataManager().clearSignedInUserData())
                .thenReturn(completable);
    }

    private void stubConnectivityHelperIsNetworkConnected(boolean connected) {
        when(component.getMockConnectivityHelper().isNetworkConnected())
                .thenReturn(connected);
    }

}