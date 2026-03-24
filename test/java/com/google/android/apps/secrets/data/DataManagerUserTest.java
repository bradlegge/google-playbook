package com.google.android.apps.secrets.data;

import com.google.android.apps.secrets.data.local.DatabaseHelper;
import com.google.android.apps.secrets.data.local.PreferencesHelper;
import com.google.android.apps.secrets.data.model.Country;
import com.google.android.apps.secrets.data.model.DefaultTab;
import com.google.android.apps.secrets.data.model.Device;
import com.google.android.apps.secrets.data.model.Language;
import com.google.android.apps.secrets.data.model.SignInResults;
import com.google.android.apps.secrets.data.model.TextSize;
import com.google.android.apps.secrets.data.model.User;
import com.google.android.apps.secrets.data.model.UserSettings;
import com.google.android.apps.secrets.data.model.card.FeaturedCard;
import com.google.android.apps.secrets.data.model.card.HintFeaturedCard;
import com.google.android.apps.secrets.data.remote.SecretsService;
import com.google.android.apps.secrets.data.remote.SecretsService.RegisterDeviceRequest;
import com.google.android.apps.secrets.fcm.FcmHelper;
import com.google.android.apps.secrets.fcm.NotificationChannelHelper;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.RxSchedulersOverrideRule;
import com.google.android.apps.secrets.util.RxEventBus;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import okhttp3.MediaType;
import okhttp3.ResponseBody;
import retrofit2.Response;
import rx.Completable;
import rx.Observable;
import rx.Single;
import rx.observers.TestSubscriber;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for DataManager methods related to users (singing in, load profile, register device, etc.)
 *
 *
 * Running with MockitoJUnitRunner.Silent.class so it doesn't detect unused stubs.
 * There are some tests in this class which have unused stubs, but if the code changes then we
 * still want to catch if these cases have been broken.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class DataManagerUserTest {

    @Mock SecretsService mMockSecretsService;
    @Mock DatabaseHelper mMockDatabaseHelper;
    @Mock PreferencesHelper mMockPreferencesHelper;
    @Mock RxEventBus mMockEventBus;
    @Mock FcmHelper mMockFcmHelper;
    @Mock OfflineImagesHelper mMockOfflineImagesHelper;
    @Mock NotificationChannelHelper mMockNotificationChannelHelper;

    DataManager mDataManager;

    @Rule
    // Must be added to every test class that targets app code that uses RxJava
    public final RxSchedulersOverrideRule mOverrideSchedulersRule = new RxSchedulersOverrideRule();

    @Before
    public void setUp() {
        mDataManager = new DataManager(
                mMockSecretsService,
                mMockDatabaseHelper,
                mMockPreferencesHelper,
                mMockEventBus,
                mMockFcmHelper,
                mMockOfflineImagesHelper,
                mMockNotificationChannelHelper);
    }

    @Test
    public void signInWithGoogleCompletesAndEmitsUser() {
        String idToken = TestDataFactory.randomUuid();
        UserSettings settings = TestDataFactory.makeUserSettings();
        String accessToken = TestDataFactory.randomUuid();
        Response<SecretsService.SignInResponse> response =
                Response.success(new SecretsService.SignInResponse(accessToken, settings));
        stubSecretsServiceSignIn(Single.just(response));

        TestSubscriber<SignInResults> testSubscriber = new TestSubscriber<>();
        mDataManager.signInWithGoogle(idToken, TestDataFactory.makeUser("ivan"))
                .subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertValue(new SignInResults(settings, false));
    }

    @Test
    public void signInWithGoogleSavesUserAndSettingsInPreferences() {
        String idToken = TestDataFactory.randomUuid();
        UserSettings settings = TestDataFactory.makeUserSettings();
        User user = TestDataFactory.makeUser("ivan");
        String accessToken = TestDataFactory.randomUuid();
        stubSecretsServiceSignIn(Single.just(
                Response.success(new SecretsService.SignInResponse(accessToken, settings))));

        TestSubscriber<SignInResults> testSubscriber = new TestSubscriber<>();
        mDataManager.signInWithGoogle(idToken, user)
                .subscribe(testSubscriber);

        verify(mMockPreferencesHelper).putSignedInUser(user);
        verify(mMockPreferencesHelper).putUserSettings(settings);
        verify(mMockPreferencesHelper).putAccessToken(accessToken);
    }

    @Test
    public void signInWithGooglePostsEventWhenSuccessful() {
        String idToken = TestDataFactory.randomUuid();
        UserSettings settings = TestDataFactory.makeUserSettings();
        String accessToken = TestDataFactory.randomUuid();
        stubSecretsServiceSignIn(Single.just(
                Response.success(new SecretsService.SignInResponse(accessToken, settings))));

        mDataManager.signInWithGoogle(idToken, TestDataFactory.makeUser("ivan")).subscribe();

        verify(mMockEventBus).post(any(BusEvent.UserSignedIn.class));
    }

    @Test
    public void signInWithGoogleErrorsOnFailure() {
        String idToken = TestDataFactory.randomUuid();
        Response<SecretsService.SignInResponse> response =
                Response.error(400, ResponseBody.create(MediaType.parse("text/plain"), "Error"));
        stubSecretsServiceSignIn(Single.just(response));

        TestSubscriber<SignInResults> testSubscriber = new TestSubscriber<>();
        mDataManager.signInWithGoogle(idToken, TestDataFactory.makeUser("ivan"))
                .subscribe(testSubscriber);
        testSubscriber.assertError(RuntimeException.class);
    }

    @Test
    public void isUserSignedInReturnsTrue() {
        String accessToken = TestDataFactory.randomUuid();
        stubPreferencesHelperGetAccessToken(accessToken);

        TestSubscriber<Boolean> testSubscriber = new TestSubscriber<>();
        mDataManager.isUserSignedIn().subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertValue(true);
    }

    @Test
    public void isUserSignedInReturnsFalse() {
        stubPreferencesHelperGetAccessToken(null);

        TestSubscriber<Boolean> testSubscriber = new TestSubscriber<>();
        mDataManager.isUserSignedIn().subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertValue(false);
    }

    @Test
    public void getServerAuthorizationReturnsAuthString() {
        String token = TestDataFactory.randomUuid();
        stubPreferencesHelperGetAccessToken(token);

        TestSubscriber<String> testSubscriber = new TestSubscriber<>();
        mDataManager.getServerAuthorization().subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertValue(String.format("Token %s", token));
    }

    @Test
    public void getServerAuthorizationFailsWithUserNotSignedInException() {
        stubPreferencesHelperGetAccessToken(null);

        TestSubscriber<String> testSubscriber = new TestSubscriber<>();
        mDataManager.getServerAuthorization().subscribe(testSubscriber);
        testSubscriber.assertNoValues();
        testSubscriber.assertError(UserNotSignedInException.class);
    }

    @Test
    public void getSignedInUserReturnsUser() {
        User user = TestDataFactory.makeUser("manuel");
        stubPreferencesHelperGetSignedInUser(user);
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());

        TestSubscriber<User> testSubscriber = new TestSubscriber<>();
        mDataManager.getSignedInUser().subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertValue(user);
    }

    @Test
    public void getSignedInUserErrorsIfUserNotSaved() {
        stubPreferencesHelperGetSignedInUser(null);
        stubPreferencesHelperGetAccessToken(null);

        TestSubscriber<User> testSubscriber = new TestSubscriber<>();
        mDataManager.getSignedInUser().subscribe(testSubscriber);
        testSubscriber.assertError(UserNotSignedInException.class);
        testSubscriber.assertNoValues();
    }

    @Test
    public void syncUserSettingsReturnsUserSettings() {
        UserSettings settings = TestDataFactory.makeUserSettings();
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretsServiceGetUserSettings(Single.just(settings));

        TestSubscriber<UserSettings> testSubscriber = new TestSubscriber<>();
        mDataManager.syncUserSettings().subscribe(testSubscriber);
        testSubscriber.assertValue(settings);
        testSubscriber.assertCompleted();
    }

    @Test
    public void syncUserSettingsSavesSettingsInPreferences() {
        UserSettings settings = TestDataFactory.makeUserSettings();
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretsServiceGetUserSettings(Single.just(settings));

        mDataManager.syncUserSettings().subscribe();

        verify(mMockPreferencesHelper).putUserSettings(settings);
    }

    @Test
    public void loadUserSettingsReturnsFromCacheAndApi() {
        UserSettings cachedSettings = TestDataFactory.makeUserSettings();
        cachedSettings.language = "es";
        UserSettings apiSettings = TestDataFactory.makeUserSettings();
        apiSettings.language = "jp";
        stubPreferencesHelperGetUserSettings(cachedSettings);
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretsServiceGetUserSettings(Single.just(apiSettings));

        TestSubscriber<UserSettings> testSubscribe = new TestSubscriber<>();
        mDataManager.loadUserSettings().subscribe(testSubscribe);
        testSubscribe.assertCompleted();
        testSubscribe.assertValues(cachedSettings, apiSettings);
    }

    @Test
    public void loadUserSettingsReturnsFromCacheButApiFails() {
        UserSettings cachedSettings = TestDataFactory.makeUserSettings();
        stubPreferencesHelperGetUserSettings(cachedSettings);
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretsServiceGetUserSettings(Single.<UserSettings>error(new RuntimeException()));

        TestSubscriber<UserSettings> testSubscribe = new TestSubscriber<>();
        mDataManager.loadUserSettings().subscribe(testSubscribe);
        testSubscribe.assertCompleted();
        testSubscribe.assertValues(cachedSettings);
    }

    @Test
    public void loadUserSettingsFailsWithUserNotSignedInException() {
        stubPreferencesHelperGetSignedInUser(null);
        stubPreferencesHelperGetAccessToken(null);
        stubSecretsServiceGetUserSettings(Single.just(TestDataFactory.makeUserSettings()));

        TestSubscriber<UserSettings> testSubscribe = new TestSubscriber<>();
        mDataManager.loadUserSettings().subscribe(testSubscribe);
        testSubscribe.assertNoValues();
        testSubscribe.assertError(UserNotSignedInException.class);
    }

    @Test
    public void loadUserSettingsDoesNotReturnFromApiIfSameAsCache() {
        UserSettings settings = TestDataFactory.makeUserSettings();
        stubPreferencesHelperGetUserSettings(settings);
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretsServiceGetUserSettings(Single.just(settings));

        TestSubscriber<UserSettings> testSubscribe = new TestSubscriber<>();
        mDataManager.loadUserSettings().subscribe(testSubscribe);
        testSubscribe.assertCompleted();
        testSubscribe.assertValues(settings);
    }

    @Test
    public void updateUserLanguageReturnsUser() {
        UserSettings settings = TestDataFactory.makeUserSettings();
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        settings.language = "fr";
        stubSecretsServiceUpdateUserLanguage(Single.just(settings));

        TestSubscriber<User> testSubscriber = new TestSubscriber<>();
        mDataManager.updateUserLanguage(settings.language).subscribe(testSubscriber);
        testSubscriber.assertCompleted();
    }

    @Test
    public void updateUserLanguageFailsWithUserNotSignedInException() {
        UserSettings settings = TestDataFactory.makeUserSettings();
        stubPreferencesHelperGetAccessToken(null);
        stubSecretsServiceUpdateUserLanguage(Single.just(settings));

        TestSubscriber<User> testSubscribe = new TestSubscriber<>();
        mDataManager.updateUserLanguage(settings.language).subscribe(testSubscribe);
        testSubscribe.assertNoValues();
        testSubscribe.assertError(UserNotSignedInException.class);
    }

    @Test
    public void updateUserLanguageSavesNewSettingsInPreferences() {
        UserSettings settings = TestDataFactory.makeUserSettings();
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        settings.language = "fr";
        stubSecretsServiceUpdateUserLanguage(Single.just(settings));

        mDataManager.updateUserLanguage(settings.language).subscribe();
        verify(mMockPreferencesHelper).putUserSettings(settings);
    }

    @Test
    public void registerDeviceCompletesAndReturnsDevice() {
        Device mockDevice = TestDataFactory.makeDevice();
        stubFcmHelperGetRegistrationToken(Single.just(mockDevice.deviceToken));
        stubSecretsServiceRegisterDevice(Single.just(mockDevice));

        TestSubscriber<Device> testSubscriber = new TestSubscriber<>();
        mDataManager.registerDevice().subscribe(testSubscriber);
        testSubscriber.assertValue(mockDevice);
        testSubscriber.assertCompleted();
    }

    @Test
    public void registerDeviceSendsTokenToApi() {
        Device mockDevice = TestDataFactory.makeDevice();
        stubFcmHelperGetRegistrationToken(Single.just(mockDevice.deviceToken));
        stubSecretsServiceRegisterDevice(Single.just(mockDevice));

        mDataManager.registerDevice().subscribe();
        verify(mMockSecretsService).registerDevice(anyString(), any(RegisterDeviceRequest.class));
    }

    @Test
    public void registerDeviceSavesRegistrationTokenAsSentInPreferences() {
        Device mockDevice = TestDataFactory.makeDevice();
        stubFcmHelperGetRegistrationToken(Single.just(mockDevice.deviceToken));
        stubSecretsServiceRegisterDevice(Single.just(mockDevice));

        mDataManager.registerDevice().subscribe();
        verify(mMockPreferencesHelper).putIsFcmRegistrationTokenSentToServer(true);
    }

    @Test
    public void registerDeviceFailsAndThrowsException() {
        Device mockDevice = TestDataFactory.makeDevice();
        stubFcmHelperGetRegistrationToken(Single.<String>error(new RuntimeException()));
        stubSecretsServiceRegisterDevice(Single.just(mockDevice));

        TestSubscriber<Device> testSubscriber = new TestSubscriber<>();
        mDataManager.registerDevice().subscribe(testSubscriber);
        testSubscriber.assertError(RuntimeException.class);
        testSubscriber.assertNoValues();
    }

    @Test
    public void registerDeviceFailsAndDoesntSendTokenToApi() {
        Device mockDevice = TestDataFactory.makeDevice();
        stubFcmHelperGetRegistrationToken(Single.<String>error(new RuntimeException()));
        stubSecretsServiceRegisterDevice(Single.just(mockDevice));

        TestSubscriber<Device> testSubscriber = new TestSubscriber<>();
        mDataManager.registerDevice().subscribe(testSubscriber);

        verify(mMockSecretsService, never())
                .registerDevice(anyString(), any(RegisterDeviceRequest.class));
        verify(mMockPreferencesHelper).putIsFcmRegistrationTokenSentToServer(false);
    }

    @Test
    public void shouldStartFcmRegistrationReturnsTrue() {
        when(mMockPreferencesHelper.getAccessToken()).thenReturn(TestDataFactory.randomUuid());
        when(mMockPreferencesHelper.isFcmRegistrationTokenSentToServer()).thenReturn(false);

        TestSubscriber<Boolean> testSubscriber = new TestSubscriber<>();
        mDataManager.shouldStartFcmRegistration().subscribe(testSubscriber);
        testSubscriber.assertValue(true);
        testSubscriber.assertCompleted();
    }

    @Test
    public void shouldStartFcmRegistrationWhenRegistrationTokenMarkedAsSent() {
        when(mMockPreferencesHelper.getAccessToken()).thenReturn(TestDataFactory.randomUuid());
        when(mMockPreferencesHelper.isFcmRegistrationTokenSentToServer()).thenReturn(true);

        TestSubscriber<Boolean> testSubscriber = new TestSubscriber<>();
        mDataManager.shouldStartFcmRegistration().subscribe(testSubscriber);
        testSubscriber.assertValue(false);
        testSubscriber.assertCompleted();
    }

    @Test
    public void shouldStartFcmRegistrationWithNoAccessTokenAndRegistrationTokenMarkedAsNotSent() {
        when(mMockPreferencesHelper.getAccessToken()).thenReturn(null);
        when(mMockPreferencesHelper.isFcmRegistrationTokenSentToServer()).thenReturn(false);

        TestSubscriber<Boolean> testSubscriber = new TestSubscriber<>();
        mDataManager.shouldStartFcmRegistration().subscribe(testSubscriber);
        testSubscriber.assertValue(false);
        testSubscriber.assertCompleted();
    }

    @Test
    public void shouldStartFcmRegistrationWithNullAccessTokenAndRegistrationTokenMarkedAsSent() {
        when(mMockPreferencesHelper.getAccessToken()).thenReturn(null);
        when(mMockPreferencesHelper.isFcmRegistrationTokenSentToServer()).thenReturn(true);

        TestSubscriber<Boolean> testSubscriber = new TestSubscriber<>();
        mDataManager.shouldStartFcmRegistration().subscribe(testSubscriber);
        testSubscriber.assertValue(false);
        testSubscriber.assertCompleted();
    }

    @Test
    public void clearSignedInUserDataCompletes() {
        when(mMockDatabaseHelper.clearTables()).thenReturn(Completable.complete());

        TestSubscriber<Void> testSubscriber = new TestSubscriber<>();
        mDataManager.clearSignedInUserData().subscribe(testSubscriber);
        testSubscriber.assertCompleted();
    }

    @Test
    public void clearSignedInUserDataDeletesPreferences() {
        when(mMockDatabaseHelper.clearTables()).thenReturn(Completable.complete());

        mDataManager.clearSignedInUserData().subscribe();
        verify(mMockPreferencesHelper).clearUserData();
    }

    @Test
    public void clearSignedInUserDataClearsDatabase() {
        when(mMockDatabaseHelper.clearTables()).thenReturn(Completable.complete());

        mDataManager.clearSignedInUserData().subscribe();
        verify(mMockDatabaseHelper).clearTables();
    }

    @Test
    public void shouldShowSignInScreenReturnsFalseWhenSignedInAndNotShownBeforeButSeenV2Before() {
        shouldShowSignInScreenTestBody(TestDataFactory.randomUuid(), false, true, false);
    }

    @Test
    public void shouldShowSignInScreenReturnsTrueWhenSignedOutAndNotShownBeforeAndNotSeenV2() {
        shouldShowSignInScreenTestBody(null, false, false, true);
    }

    @Test
    public void shouldShowSignInScreenReturnsTrueWhenSignedInAndSeenBeforeButNotSeenV2Before() {
        shouldShowSignInScreenTestBody(TestDataFactory.randomUuid(), true, false, true);
    }

    @Test
    public void shouldShowSignInScreenReturnsTrueWhenSignedOutAndSeenBeforeButNotSeenV2Before() {
        shouldShowSignInScreenTestBody(null, true, false, true);
    }

    @Test
    public void shouldShowSignInScreenReturnsFalseWhenSignedOutAndShownBefore() {
        shouldShowSignInScreenTestBody(null, true, true, false);
    }

    private void shouldShowSignInScreenTestBody(String preconditionAccessToken,
                                                boolean preconditionSignInScreenShown,
                                                boolean preconditionV2Shown,
                                                boolean expectedResult) {
        when(mMockPreferencesHelper.getAccessToken()).thenReturn(preconditionAccessToken);
        when(mMockPreferencesHelper.isSignInScreenShown())
                .thenReturn(preconditionSignInScreenShown);
        when(mMockPreferencesHelper.isV2OnboardingShown()).thenReturn(preconditionV2Shown);

        TestSubscriber<Boolean> testSubscriber = new TestSubscriber<>();
        mDataManager.shouldShowSignInScreen().subscribe(testSubscriber);

        testSubscriber.assertCompleted();
        testSubscriber.assertValue(expectedResult);
    }

    @Test
    public void markSignInScreenShownCompletes() {
        TestSubscriber<Void> testSubscriber = new TestSubscriber<>();
        mDataManager.markSignInScreenShown().subscribe(testSubscriber);
        testSubscriber.assertCompleted();
    }

    @Test
    public void markSignInScreenShownChangesFlagInPreferences() {
        mDataManager.markSignInScreenShown().subscribe();
        verify(mMockPreferencesHelper).putSignInScreenShown(true);
    }

    @Test
    public void markV2OnboardingShownCompletes() {
        TestSubscriber<Void> testSubscriber = new TestSubscriber<>();
        mDataManager.markV2OnboardingShown().subscribe(testSubscriber);
        testSubscriber.assertCompleted();
    }

    @Test
    public void markV2OnboardingShownChangesFlagInPreferences() {
        mDataManager.markV2OnboardingShown().subscribe();
        verify(mMockPreferencesHelper).putV2OnboardingShown(true);
    }

    @Test
    public void getLanguagesCompletes() {
        stubPreferencesHelperGetAccessToken(null);
        List<Language> languages = TestDataFactory.makeLanguages(3);
        stubSecretsServiceGetLanguages(Single.just(languages));

        TestSubscriber<List<Language>> testSubscriber = new TestSubscriber<>();
        mDataManager.getAvailableLanguages().subscribe(testSubscriber);

        testSubscriber.assertCompleted();
        testSubscriber.assertValue(languages);
    }

    @Test
    public void getLanguageReturnsPreferencesLanguageIfSignedOut() {
        stubPreferencesHelperGetAccessToken(null);
        stubPreferencesHelperGetSignedInUser(null);
        String language = "en";
        stubPreferencesHelperGetLanguage(language);

        TestSubscriber<String> testSubscriber = new TestSubscriber<>();
        mDataManager.getLanguage().subscribe(testSubscriber);

        testSubscriber.assertCompleted();
        testSubscriber.assertValue(language);
    }

    @Test
    public void getLanguageReturnsUserLanguageIfSignedIn() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        UserSettings settings = TestDataFactory.makeUserSettings();
        stubPreferencesHelperGetUserSettings(settings);

        TestSubscriber<String> testSubscriber = new TestSubscriber<>();
        mDataManager.getLanguage().subscribe(testSubscriber);

        testSubscriber.assertCompleted();
        testSubscriber.assertValue(settings.language);
    }

    @Test
    public void saveLanguageCompletes() {
        stubPreferencesHelperGetAccessToken(null);
        UserSettings settings = TestDataFactory.makeUserSettings();
        String languageCode = "fr";
        stubPreferencesHelperGetUserSettings(settings);
        stubPreferencesHelperGetLanguage(settings.language);

        TestSubscriber<String> testSubscriber = new TestSubscriber<>();
        mDataManager.saveLanguage(languageCode).subscribe(testSubscriber);

        testSubscriber.assertCompleted();
    }

    @Test
    public void saveLanguageUpdatesUserLanguageIfSignedIn() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        UserSettings settings = TestDataFactory.makeUserSettings();
        String languageCode = "fr";
        stubPreferencesHelperGetUserSettings(settings);
        stubSecretsServiceUpdateUserLanguage(Single.just(settings));
        stubPreferencesHelperGetLanguage(settings.language);
        mDataManager.saveLanguage(languageCode).subscribe();

        verify(mMockSecretsService).updateUserLanguage(
                anyString(), any(SecretsService.UpdateUserLanguageRequest.class));
        verify(mMockPreferencesHelper, never()).putLanguage(anyString());
    }

    @Test
    public void saveLanguageUpdatesPreferencesIfSignedOut() {
        stubPreferencesHelperGetAccessToken(null);
        stubPreferencesHelperGetSignedInUser(null);
        UserSettings settings = TestDataFactory.makeUserSettings();
        String languageCode = "fr";
        stubPreferencesHelperGetUserSettings(settings);
        stubPreferencesHelperGetLanguage(settings.language);

        mDataManager.saveLanguage(languageCode).subscribe();

        verify(mMockPreferencesHelper).putLanguage(languageCode);
        verify(mMockSecretsService, never()).updateUserLanguage(
                anyString(), any(SecretsService.UpdateUserLanguageRequest.class));
    }

    @Test
    public void getArticleTextSizeCompletes() {
        TestSubscriber<TextSize> testSubscriber = new TestSubscriber<>();
        mDataManager.getArticleTextSize().subscribe(testSubscriber);

        testSubscriber.assertCompleted();
    }

    @Test
    public void saveArticleTextSizeCompletes() {
        TestSubscriber<TextSize> testSubscriber = new TestSubscriber<>();
        mDataManager.saveArticleTextSize(TextSize.LARGE).subscribe(testSubscriber);

        testSubscriber.assertCompleted();
    }

    @Test
    public void getCountriesCompletes() {
        TestSubscriber<List<Country>> testSubscriber = new TestSubscriber<>();
        mDataManager.getAvailableCountries().subscribe(testSubscriber);

        testSubscriber.assertCompleted();
    }

    @Test
    public void getCountryReturnsNullIfSignedOut() {
        stubPreferencesHelperGetAccessToken(null);
        stubPreferencesHelperGetSignedInUser(null);

        TestSubscriber<String> testSubscriber = new TestSubscriber<>();
        mDataManager.getCountry().subscribe(testSubscriber);

        testSubscriber.assertCompleted();
        testSubscriber.assertValue(null);
    }

    @Test
    public void getCountryReturnsUserCountryIfSignedIn() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        UserSettings settings = TestDataFactory.makeUserSettings();
        stubPreferencesHelperGetUserSettings(settings);

        TestSubscriber<String> testSubscriber = new TestSubscriber<>();
        mDataManager.getCountry().subscribe(testSubscriber);

        testSubscriber.assertCompleted();
        testSubscriber.assertValue(settings.country);
    }

    @Test
    public void saveCountryCompletes() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        UserSettings settings = TestDataFactory.makeUserSettings();
        String countryCode = "FR";
        stubSecretsServiceUpdateUserCountry(Single.just(settings));

        TestSubscriber<String> testSubscriber = new TestSubscriber<>();
        mDataManager.saveCountry(countryCode).subscribe(testSubscriber);

        testSubscriber.assertCompleted();
    }

    @Test
    public void saveCountryUpdatesUserCountryIfSignedIn() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        UserSettings settings = TestDataFactory.makeUserSettings();
        String countryCode = "FR";
        stubSecretsServiceUpdateUserCountry(Single.just(settings));

        mDataManager.saveCountry(countryCode).subscribe();

        verify(mMockSecretsService).updateUserCountry(
                anyString(), any(SecretsService.UpdateUserCountryRequest.class));
        verify(mMockPreferencesHelper, never()).putLanguage(anyString());
    }

    @Test
    public void saveCountryErrorsIfSignedOut() {
        stubPreferencesHelperGetAccessToken(null);
        stubPreferencesHelperGetSignedInUser(null);

        TestSubscriber<String> testSubscriber = new TestSubscriber<>();
        mDataManager.saveCountry("FR").subscribe(testSubscriber);

        testSubscriber.assertNoValues();
        testSubscriber.assertError(UserNotSignedInException.class);
    }

    @Test
    public void getDefaultTabCompletes() {
        TestSubscriber<DefaultTab> testSubscriber = new TestSubscriber<>();
        mDataManager.getDefaultTab().subscribe(testSubscriber);

        testSubscriber.assertCompleted();
    }

    @Test
    public void getDefaultTabReturnsHomeTabIfSignedOut() {
        stubPreferencesHelperGetAccessToken(null);
        stubPreferencesHelperGetSignedInUser(null);

        TestSubscriber<DefaultTab> testSubscriber = new TestSubscriber<>();
        mDataManager.getDefaultTab().subscribe(testSubscriber);

        testSubscriber.assertCompleted();
        testSubscriber.assertValue(DefaultTab.HOME);
    }

    @Test
    public void getDefaultTabReturnsUserDefaultTabIfSignedIn() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        UserSettings settings = TestDataFactory.makeUserSettings();
        stubPreferencesHelperGetUserSettings(settings);

        TestSubscriber<DefaultTab> testSubscriber = new TestSubscriber<>();
        mDataManager.getDefaultTab().subscribe(testSubscriber);

        testSubscriber.assertCompleted();
        testSubscriber.assertValue(DefaultTab.fromIndex(settings.defaultTab));
    }

    @Test
    public void saveDefaultTabCompletes() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        UserSettings settings = TestDataFactory.makeUserSettings();
        DefaultTab defaultTab = DefaultTab.POSTS;
        stubSecretsServiceUpdateUserDefaultTab(Single.just(settings));

        TestSubscriber<DefaultTab> testSubscriber = new TestSubscriber<>();
        mDataManager.saveDefaultTab(defaultTab).subscribe(testSubscriber);

        testSubscriber.assertCompleted();
    }

    @Test
    public void saveDefaultTabUpdatesUserDefaultTabIfSignedIn() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        UserSettings settings = TestDataFactory.makeUserSettings();
        DefaultTab defaultTab = DefaultTab.POSTS;
        stubSecretsServiceUpdateUserDefaultTab(Single.just(settings));

        mDataManager.saveDefaultTab(defaultTab).subscribe();

        verify(mMockSecretsService).updateUserDefaultTab(
                anyString(), any(SecretsService.UpdateUserDefaultTabRequest.class));
        verify(mMockPreferencesHelper, never()).putLanguage(anyString());
    }

    @Test
    public void saveDefaultTabErrorsIfSignedOut() {
        stubPreferencesHelperGetAccessToken(null);
        stubPreferencesHelperGetSignedInUser(null);

        TestSubscriber<Integer> testSubscriber = new TestSubscriber<>();
        mDataManager.saveDefaultTab(DefaultTab.GUIDE).subscribe(testSubscriber);

        testSubscriber.assertNoValues();
        testSubscriber.assertError(UserNotSignedInException.class);
    }

    // TODO : alistairsykes 09/05/2017 : Add tests for savePushNotifsPreferences()

    @Test
    public void deleteUserAccountCompletes() {
        when(mMockDatabaseHelper.clearTables()).thenReturn(Completable.complete());
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretsServiceDeleteUserAccount();

        TestSubscriber testSubscriber = new TestSubscriber();
        mDataManager.deleteUserAccount().subscribe(testSubscriber);

        testSubscriber.assertCompleted();
    }

    @Test
    public void deleteUserAccountCallsApiAndClearsData() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretsServiceDeleteUserAccount();
        when(mMockDatabaseHelper.clearTables()).thenReturn(Completable.complete());

        mDataManager.deleteUserAccount().subscribe();

        verify(mMockSecretsService).deleteUserAccount(anyString());
        verify(mMockPreferencesHelper).clearUserData();
        verify(mMockDatabaseHelper).clearTables();
    }

    @Test
    public void dismissFeaturedCardCompletes() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretsServiceDismissFeaturedCard(Observable.<Void>empty());

        TestSubscriber testSubscriber = new TestSubscriber();
        mDataManager.dismissFeaturedCard(TestDataFactory.makeRateAppFeaturedCard())
                .subscribe(testSubscriber);

        testSubscriber.assertCompleted();
    }

    @Test
    public void dismissFeaturedCardDismissesNonHintCard() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretsServiceDismissFeaturedCard(Observable.<Void>empty());

        FeaturedCard featuredCard = TestDataFactory.makeRateAppFeaturedCard();
        mDataManager.dismissFeaturedCard(featuredCard)
                .subscribe();

        verify(mMockSecretsService).dismissFeaturedCard(anyString(), eq(featuredCard.id));
        verify(mMockPreferencesHelper, never()).putHintCardDismissed(anyString());
    }

    @Test
    public void dismissFeaturedCardDismissesHintCard() {
        stubSecretsServiceDismissFeaturedCard(Observable.<Void>empty());

        HintFeaturedCard.Type type = HintFeaturedCard.Type.TYPE_SORT;
        mDataManager.dismissFeaturedCard(new HintFeaturedCard(type))
                .subscribe();

        verify(mMockPreferencesHelper).putHintCardDismissed(type.id);
        verify(mMockSecretsService, never()).dismissFeaturedCard(anyString(), anyString());
    }

    @Test
    public void dismissFeaturedCardFailsWhenUserIsNotSignedIn() {
        stubPreferencesHelperGetAccessToken(null);
        stubSecretsServiceDismissFeaturedCard(
                Observable.<Void>error(new UserNotSignedInException()));

        TestSubscriber testSubscriber = new TestSubscriber();
        mDataManager.dismissFeaturedCard(TestDataFactory.makeRateAppFeaturedCard())
                .subscribe(testSubscriber);

        testSubscriber.assertNoValues();
        testSubscriber.assertError(UserNotSignedInException.class);
    }

    /****** Helper methods *******/

    private void stubSecretsServiceSignIn(Single<Response<SecretsService.SignInResponse>> single) {
        when(mMockSecretsService.signIn(any(SecretsService.SignInRequest.class)))
                .thenReturn(single);
    }

    private void stubSecretsServiceRegisterDevice(Single<Device> single) {
        when(mMockSecretsService.registerDevice(anyString(), any(RegisterDeviceRequest.class)))
                .thenReturn(single);
    }

    private void stubSecretsServiceGetUserSettings(Single<UserSettings> single) {
        when(mMockSecretsService.getUserSettings(anyString()))
                .thenReturn(single);
    }

    private void stubSecretsServiceUpdateUserLanguage(Single<UserSettings> single) {
        when(mMockSecretsService.updateUserLanguage(
                anyString(), any(SecretsService.UpdateUserLanguageRequest.class)))
                .thenReturn(single);
    }

    private void stubSecretsServiceUpdateUserCountry(Single<UserSettings> single) {
        when(mMockSecretsService.updateUserCountry(
                anyString(), any(SecretsService.UpdateUserCountryRequest.class)))
                .thenReturn(single);
    }

    private void stubSecretsServiceUpdateUserDefaultTab(Single<UserSettings> single) {
        when(mMockSecretsService.updateUserDefaultTab(
                anyString(), any(SecretsService.UpdateUserDefaultTabRequest.class)))
                .thenReturn(single);
    }

    private void stubSecretsServiceUpdateUserPushNotifications(Single<UserSettings> single) {
        when(mMockSecretsService.updateUserPushNotification(
                anyString(), any(SecretsService.UpdateUserNotificationsRequest.class)))
                .thenReturn(single);
    }

    private void stubPreferencesHelperGetAccessToken(String accessToken) {
        when(mMockPreferencesHelper.getAccessToken())
                .thenReturn(accessToken);
    }

    private void stubPreferencesHelperGetSignedInUser(User user) {
        when(mMockPreferencesHelper.getSignedInUser())
                .thenReturn(user);
    }

    private void stubPreferencesHelperGetUserSettings(UserSettings settings) {
        when(mMockPreferencesHelper.getUserSettings())
                .thenReturn(settings);
    }

    private void stubFcmHelperGetRegistrationToken(Single<String> single) {
        when(mMockFcmHelper.getRegistrationToken())
                .thenReturn(single);
    }

    private void stubSecretsServiceGetLanguages(Single<List<Language>> single) {
        when(mMockSecretsService.getAvailableLanguages(anyString(), anyString()))
                .thenReturn(single);
    }

    private void stubPreferencesHelperGetLanguage(String single) {
        when(mMockPreferencesHelper.getLanguage(Mockito.nullable(String.class)))
                .thenReturn(single);
    }

    private void stubSecretsServiceDeleteUserAccount() {
        when(mMockSecretsService.deleteUserAccount(anyString()))
                .thenReturn(Observable.<Void>empty());
    }

    private void stubSecretsServiceDismissFeaturedCard(Observable<Void> observable) {
        when(mMockSecretsService.dismissFeaturedCard(anyString(), anyString()))
                .thenReturn(observable);
    }

}