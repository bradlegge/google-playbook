package com.google.android.apps.secrets;

import android.content.Intent;
import android.support.test.InstrumentationRegistry;
import android.support.test.espresso.intent.rule.IntentsTestRule;
import android.support.test.runner.AndroidJUnit4;

import com.google.android.apps.secrets.test.common.TestComponentRule;
import com.google.android.apps.secrets.ui.termsprivacy.TermsAndPrivacyActivity;
import com.google.android.apps.secrets.util.IntentTestHelper;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.RuleChain;
import org.junit.rules.TestRule;
import org.junit.runner.RunWith;

import rx.Single;

import static android.support.test.espresso.Espresso.onView;
import static android.support.test.espresso.action.ViewActions.click;
import static android.support.test.espresso.assertion.ViewAssertions.matches;
import static android.support.test.espresso.intent.Intents.intended;
import static android.support.test.espresso.intent.matcher.IntentMatchers.hasAction;
import static android.support.test.espresso.intent.matcher.IntentMatchers.hasData;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.withId;
import static android.support.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;

@RunWith(AndroidJUnit4.class)
public class TermsAndPrivacyActivityTest {

    public final TestComponentRule component =
            new TestComponentRule(InstrumentationRegistry.getTargetContext());
    public final IntentsTestRule<TermsAndPrivacyActivity> main
            = new IntentsTestRule<>(TermsAndPrivacyActivity.class, false, false);

    // TestComponentRule needs to go first to make sure the Dagger ApplicationTestComponent is set
    // in the Application before any Activity is launched.
    @Rule
    public TestRule chain = RuleChain.outerRule(component).around(main);

    @Before
    public void setUp() {
        stubDataManagerIsUserSignedIn(Single.just(true));
    }

    @Test
    public void checkViewsAreShowingWhenSignedIn() {
        main.launchActivity(null);

        onView(withId(R.id.text_terms_conditions))
                .check(matches(withText(R.string.title_terms_of_service)))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_privacy_policy))
                .check(matches(withText(R.string.title_privacy_policy)))
                .check(matches(isDisplayed()));
        onView(withText(R.string.title_licences))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_delete_account))
                .check(matches(withText(R.string.title_delete_account)))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_version_number))
                .check(matches(isDisplayed()));
    }

    @Test
    public void checkViewsAreShowingWhenSignedOut() {
        stubDataManagerIsUserSignedIn(Single.just(false));
        main.launchActivity(null);

        onView(withId(R.id.text_terms_conditions))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_privacy_policy))
                .check(matches(isDisplayed()));
        onView(withText(R.string.title_licences))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_delete_account))
                .check(matches(not(isDisplayed())));
        onView(withId(R.id.text_version_number))
                .check(matches(isDisplayed()));
    }

    @Test
    public void clickingTermsAndConditionsLaunchesActionViewIntent() {
        main.launchActivity(null);
        String uri = main.getActivity().getString(R.string.terms_and_conditions_uri);

        IntentTestHelper.stubActionViewIntent();
        onView(withId(R.id.text_terms_conditions))
                .perform(click());
        intended(allOf(hasAction(Intent.ACTION_VIEW), hasData(uri)));
    }

    @Test
    public void clickingPrivacyPolicyLaunchesActionViewIntent() {
        main.launchActivity(null);
        String uri = main.getActivity().getString(R.string.privacy_policy_uri);

        IntentTestHelper.stubActionViewIntent();
        onView(withId(R.id.text_privacy_policy))
                .perform(click());
        intended(allOf(hasAction(Intent.ACTION_VIEW), hasData(uri)));
    }

    @Test
    public void clickingLicencesOpensLicencesActivity() {
        main.launchActivity(null);

        onView(withText(R.string.title_licences))
                .perform(click());

        onView(withText(R.string.label_licences))
                .check(matches(isDisplayed()));
        onView(withId(R.id.web_view))
                .check(matches(isDisplayed()));
    }

    /***** Helper methods *****/

    private void stubDataManagerIsUserSignedIn(Single<Boolean> single) {
        when(component.getMockDataManager().isUserSignedIn())
                .thenReturn(single);
    }
}
