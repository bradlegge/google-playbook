package com.google.android.apps.secrets.data.local;

import com.google.android.apps.secrets.BuildConfig;
import com.google.android.apps.secrets.data.model.PushNotifsPreferences;
import com.google.android.apps.secrets.data.model.Tag;
import com.google.android.apps.secrets.data.model.TextSize;
import com.google.android.apps.secrets.data.model.User;
import com.google.android.apps.secrets.data.model.UserSettings;
import com.google.android.apps.secrets.data.model.card.HintFeaturedCard;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.DefaultConfig;
import com.google.android.apps.secrets.test.util.RxSchedulersOverrideRule;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

@RunWith(RobolectricTestRunner.class)
@Config(constants = BuildConfig.class, sdk = DefaultConfig.EMULATE_SDK)
public class PreferencesHelperTest {

    final PreferencesHelper mPreferencesHelper =
            new PreferencesHelper(RuntimeEnvironment.application);

    @Rule
    // Must be added to every test class that targets app code that uses RxJava
    public final RxSchedulersOverrideRule mOverrideSchedulersRule = new RxSchedulersOverrideRule();

    @Before
    public void setUp() {
        mPreferencesHelper.clearAll();
    }

    @Test
    public void clearUserData() {
        mPreferencesHelper.putAccessToken(TestDataFactory.randomUuid());
        mPreferencesHelper.putSignedInUser(TestDataFactory.makeUser("ben"));

        mPreferencesHelper.clearUserData();

        assertNull(mPreferencesHelper.getSignedInUser());
        assertNull(mPreferencesHelper.getAccessToken());
    }

    @Test
    public void putAndGetAccessToken() {
        String token = "anAccessToken";
        mPreferencesHelper.putAccessToken(token);
        assertEquals(token, mPreferencesHelper.getAccessToken());
    }

    @Test
    public void putAndGetSignedInUser() {
        User user = TestDataFactory.makeUser("joe");
        mPreferencesHelper.putSignedInUser(user);
        assertEquals(user, mPreferencesHelper.getSignedInUser());
    }

    @Test
    public void putAndGetUserSettings() {
        UserSettings settings = TestDataFactory.makeUserSettings();
        mPreferencesHelper.putUserSettings(settings);
        assertEquals(settings, mPreferencesHelper.getUserSettings());
    }

    @Test
    public void putAndGetLanguage() {
        String language = "en";
        mPreferencesHelper.putLanguage(language);
        assertEquals(language, mPreferencesHelper.getLanguage("en"));
    }

    @Test
    public void putAndGetArticleTextSize() {
        TextSize textSize = TextSize.LARGE;
        mPreferencesHelper.putArticleTextSize(textSize);
        assertEquals(textSize, mPreferencesHelper.getArticleTextSize(TextSize.NORMAL));
    }

    @Test
    public void putAndGetIsFcmRegistrationTokenSentToServer() {
        mPreferencesHelper.putIsFcmRegistrationTokenSentToServer(true);
        assertEquals(true, mPreferencesHelper.isFcmRegistrationTokenSentToServer());
    }

    @Test
    public void isFcmRegistrationTokenSentToServerDefaultsToFalse() {
        assertEquals(false, mPreferencesHelper.isFcmRegistrationTokenSentToServer());
    }

    @Test
    public void putAndGetSignInScreenShownTrue() {
        mPreferencesHelper.putSignInScreenShown(true);
        assertEquals(true, mPreferencesHelper.isSignInScreenShown());
    }

    @Test
    public void isSignInScreenShownDefaultsToFalse() {
        assertEquals(false, mPreferencesHelper.isSignInScreenShown());
    }

    @Test
    public void putAndGetV2OnboardingShownTrue() {
        mPreferencesHelper.putV2OnboardingShown(true);
        assertEquals(true, mPreferencesHelper.isV2OnboardingShown());
    }

    @Test
    public void isV2OnboardingShownDefaultsToFalse() {
        assertEquals(false, mPreferencesHelper.isV2OnboardingShown());
    }

    @Test
    public void putHintCardDismissed() {
        mPreferencesHelper.putHintCardDismissed(HintFeaturedCard.Type.TYPE_EXPLORE.id);
        assertEquals(true,
                mPreferencesHelper.isHintCardDismissed(HintFeaturedCard.Type.TYPE_EXPLORE.id));
    }

    @Test
    public void isHintCardDismissed() {
        assertEquals(false,
                mPreferencesHelper.isHintCardDismissed(HintFeaturedCard.Type.TYPE_EXPLORE.id));
    }

    @Test
    public void doesGetPushNotifsPreferencesDefaultToFalse() {
        assertEquals(new PushNotifsPreferences(false, false, false, false, false),
                mPreferencesHelper.getPushNotifsPreferences());
    }

    @Test
    public void putAndGetPushNotifsPreferencesCorrectAllTrue() {
        mPreferencesHelper.savePushNotifsPreferences(true, true, true, true, true);
        assertEquals(new PushNotifsPreferences(true, true, true, true, true),
                mPreferencesHelper.getPushNotifsPreferences());
    }

    @Test
    public void putAndGetPushNotifsPreferencesCorrectAllFalse() {
        mPreferencesHelper.savePushNotifsPreferences(false, false, false, false, false);
        assertEquals(new PushNotifsPreferences(false, false, false, false, false),
                mPreferencesHelper.getPushNotifsPreferences());
    }

    @Test
    public void putAndGetPushNotifsPreferencesCorrectMix() {
        mPreferencesHelper.savePushNotifsPreferences(true, false, false, true, false);
        assertEquals(new PushNotifsPreferences(true, false, false, true, false),
                mPreferencesHelper.getPushNotifsPreferences());
    }

    @Test
    public void putAndGetAddedToHomeTopics() {
        List<Tag> topics = TestDataFactory.makeTagList(3);
        mPreferencesHelper.putAddedToHomeTopics(topics);
        assertEquals(topics, mPreferencesHelper.getAddedToHomeTopics());
    }

}
