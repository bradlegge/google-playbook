package com.google.android.apps.secrets.ui.settings;

import com.google.android.apps.secrets.data.DataManager;
import com.google.android.apps.secrets.data.model.Country;
import com.google.android.apps.secrets.data.model.DefaultTab;
import com.google.android.apps.secrets.data.model.HomePreference;
import com.google.android.apps.secrets.data.model.Language;
import com.google.android.apps.secrets.data.model.SignInResults;
import com.google.android.apps.secrets.data.model.Tag;
import com.google.android.apps.secrets.data.model.TextSize;
import com.google.android.apps.secrets.data.model.User;
import com.google.android.apps.secrets.data.model.UserSettings;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.RxSchedulersOverrideRule;
import com.google.android.apps.secrets.util.RxEventBus;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import rx.Completable;
import rx.Single;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class SettingsPresenterTest {

    @Mock SettingsMvpView mMockSettingsMvpView;
    @Mock DataManager mMockDataManager;
    RxEventBus mEventBus;
    private SettingsPresenter mSettingsPresenter;

    @Rule
    public final RxSchedulersOverrideRule mOverrideSchedulersRule = new RxSchedulersOverrideRule();

    private UserSettings mUserSettings;

    @Before
    public void setUp() {
        mEventBus = new RxEventBus();
        mSettingsPresenter = new SettingsPresenter(mMockDataManager, mEventBus);
        mSettingsPresenter.attachView(mMockSettingsMvpView);
        mUserSettings = TestDataFactory.makeUserSettings();
        stubDataManagerGetLanguage(Single.just(mUserSettings.language));
        stubDataManagerGetCountry(Single.just(mUserSettings.country));
    }

    @After
    public void detachView() {
        mSettingsPresenter.detachView();
    }

    @Test
    public void checkUserSignedInShowsSignedInState() {
        stubDataManagerIsUserSignedIn(Single.just(true));

        mSettingsPresenter.checkIfUserIsSignedIn();

        verify(mMockSettingsMvpView).setSignInButton(true);
        verify(mMockSettingsMvpView).showCountrySettingView(true);
        verify(mMockSettingsMvpView).showDefaultTabSettingView(true);
        verify(mMockSettingsMvpView).enableHomeScreenPreferences(true);
        verify(mMockSettingsMvpView).enableTagsSelection(true);
    }

    @Test
    public void checkUserSignedInShowsSignedOutState() {
        stubDataManagerIsUserSignedIn(Single.just(false));

        mSettingsPresenter.checkIfUserIsSignedIn();

        verify(mMockSettingsMvpView).setSignInButton(false);
        verify(mMockSettingsMvpView).showCountrySettingView(false);
        verify(mMockSettingsMvpView).showDefaultTabSettingView(false);
        verify(mMockSettingsMvpView).enableHomeScreenPreferences(false);
        verify(mMockSettingsMvpView).enableTagsSelection(false);
    }

    @Test
    public void getLanguagesSuccessful() {
        List<Language> languages = TestDataFactory.makeLanguages(5);
        stubDataManagerGetAvailableLanguages(Single.just(languages));

        mSettingsPresenter.getLanguages();

        verify(mMockSettingsMvpView).showLanguagesProgress(true);
        verify(mMockSettingsMvpView).showLanguages(languages, mUserSettings.language, false);
        verify(mMockSettingsMvpView).showLanguagesProgress(false);
    }

    @Test
    public void getLanguagesFails() {
        stubDataManagerGetAvailableLanguages(Single.<List<Language>>error(new RuntimeException()));

        mSettingsPresenter.getLanguages();

        verify(mMockSettingsMvpView).showLanguagesProgress(true);
        verify(mMockSettingsMvpView).showLanguagesError();
        verify(mMockSettingsMvpView).showLanguagesProgress(false);
    }

    @Test
    public void getCountriesSuccessful() {
        List<Country> countries = TestDataFactory.makeCountries(5);
        stubDataManagerGetAvailableCountries(Single.just(countries));

        mSettingsPresenter.getCountries();

        verify(mMockSettingsMvpView).showCountriesProgress(true);
        verify(mMockSettingsMvpView).showCountries(countries, mUserSettings.country, false);
        verify(mMockSettingsMvpView).showCountriesProgress(false);
    }

    @Test
    public void getCountriesFails() {
        stubDataManagerGetAvailableCountries(Single.<List<Country>>error(new RuntimeException()));

        mSettingsPresenter.getCountries();

        verify(mMockSettingsMvpView).showCountriesProgress(true);
        verify(mMockSettingsMvpView).showCountriesError();
        verify(mMockSettingsMvpView).showCountriesProgress(false);
    }

    @Test
    public void getTextSizesSuccessful() {
        TextSize textSize = TextSize.LARGE;
        stubDataManagerGetTextSize(Single.just(textSize));

        mSettingsPresenter.getTextSizes();

        verify(mMockSettingsMvpView).showTextSizesProgress(true);
        verify(mMockSettingsMvpView).showTextSizes(textSize, false);
        verify(mMockSettingsMvpView).showTextSizesProgress(false);

        verify(mMockSettingsMvpView, never()).showTextSizesError();
    }

    @Test
    public void getTextSizesFails() {
        stubDataManagerGetTextSize(Single.<TextSize>error(new RuntimeException()));

        mSettingsPresenter.getTextSizes();

        verify(mMockSettingsMvpView).showTextSizesProgress(true);
        verify(mMockSettingsMvpView).showTextSizesError();
        verify(mMockSettingsMvpView).showTextSizesProgress(false);

        verify(mMockSettingsMvpView, never()).showTextSizes(any(TextSize.class), anyBoolean());
    }

    @Test
    public void getUserDefaultTabSuccessful() {
        DefaultTab defaultTab = DefaultTab.POSTS;
        stubDataManagerGetDefaultTab(Single.just(defaultTab));

        mSettingsPresenter.getDefaultTab();

        verify(mMockSettingsMvpView).showDefaultTabsProgress(true);
        verify(mMockSettingsMvpView).showDefaultTabs(defaultTab, false);
        verify(mMockSettingsMvpView).showDefaultTabsProgress(false);

        verify(mMockSettingsMvpView, never()).showDefaultTabsError();
    }

    @Test
    public void getUserDefaultTabFails() {
        stubDataManagerGetDefaultTab(Single.<DefaultTab>error(new RuntimeException()));

        mSettingsPresenter.getDefaultTab();

        verify(mMockSettingsMvpView).showDefaultTabsProgress(true);
        verify(mMockSettingsMvpView).showDefaultTabsError();
        verify(mMockSettingsMvpView).showDefaultTabsProgress(false);

        verify(mMockSettingsMvpView, never()).showDefaultTabs(any(DefaultTab.class), anyBoolean());
    }

    @Test
    public void getHomePreferencesSuccess() {
        List<HomePreference> homePreferences = TestDataFactory.makeHomePreferences();
        stubDataManagerGetHomePreferences(Single.just(homePreferences));

        mSettingsPresenter.getHomePreferences();

        verify(mMockSettingsMvpView).showHomePreferencesProgress(true);
        verify(mMockSettingsMvpView).showHomePreferences(homePreferences, false);
        verify(mMockSettingsMvpView).showHomePreferencesProgress(false);
    }

    @Test
    public void getHomePreferencesFail() {
        stubDataManagerGetHomePreferences(
                Single.<List<HomePreference>>error(new RuntimeException()));

        mSettingsPresenter.getHomePreferences();

        verify(mMockSettingsMvpView).showHomePreferencesProgress(true);
        verify(mMockSettingsMvpView).showHomePreferencesError();
        verify(mMockSettingsMvpView).showHomePreferencesProgress(false);
    }

    @Test
    public void getTagsSuccess() {
        List<? extends Tag> tags = TestDataFactory.makeSelectableTagList(10);
        stubDataManagerGetAllTags(Single.<List<? extends Tag>>just(tags));

        mSettingsPresenter.getTags();

        verify(mMockSettingsMvpView).showTagsProgress();
        verify(mMockSettingsMvpView).showTags(tags, false);
        verify(mMockSettingsMvpView).enableTagsSelection(true);
    }

    @Test
    public void getTagsFail() {
        stubDataManagerGetAllTags(Single.<List<? extends Tag>>error(new RuntimeException()));

        mSettingsPresenter.getTags();

        verify(mMockSettingsMvpView).showTagsProgress();
        verify(mMockSettingsMvpView).showGetTagsError();
    }

    @Test
    public void saveLanguageSuccessful() {
        List<Tag> tags = TestDataFactory.makeTagList(3);
        stubDataManagerSaveLanguage();
        stubDataManagerGetAllTags(Single.<List<? extends Tag>>just(tags));
        List<Language> languages = TestDataFactory.makeLanguages(3);
        String selectedLanguage = tags.get(0).language;
        String previousLangauge = tags.get(1).language;

        mSettingsPresenter.saveLanguage(languages, selectedLanguage, previousLangauge);

        verify(mMockSettingsMvpView).showLanguagesProgress(true);
        verify(mMockSettingsMvpView).scheduleSyncSavedContentService();
        verify(mMockSettingsMvpView).showLanguagesProgress(false);
        verify(mMockSettingsMvpView).showLanguages(languages, selectedLanguage, true);
        verify(mMockDataManager).getAllTags("en-GB");

        verify(mMockSettingsMvpView, never()).showLanguages(languages, previousLangauge, false);
    }

    @Test
    public void saveLanguageFails() {
        when(mMockDataManager.saveLanguage(anyString()))
                .thenReturn(Completable.error(new RuntimeException()));
        List<Language> languages = TestDataFactory.makeLanguages(3);
        String selectedLanguage = "en";
        String previousLangauge = "fr";

        mSettingsPresenter.saveLanguage(languages, selectedLanguage, previousLangauge);

        verify(mMockSettingsMvpView).showLanguagesProgress(true);
        verify(mMockSettingsMvpView).showSavingSnackbar(false, true);
        verify(mMockSettingsMvpView).showLanguagesProgress(false);
        verify(mMockSettingsMvpView).showLanguages(languages, previousLangauge, false);

        verify(mMockSettingsMvpView, never()).showLanguages(languages, selectedLanguage, true);
    }

    @Test
    public void saveCountrySuccessful() {
        stubDataManagerSaveCountry();
        List<Country> countries = TestDataFactory.makeCountries(3);
        String selectedCountry = "France";
        String previousCountry = "Germany";

        mSettingsPresenter.saveCountry(countries, selectedCountry, previousCountry);

        verify(mMockSettingsMvpView).showCountriesProgress(true);
        verify(mMockDataManager).saveCountry(selectedCountry);
        verify(mMockSettingsMvpView).showCountriesProgress(false);
        verify(mMockSettingsMvpView).showCountries(countries, selectedCountry, true);

        verify(mMockSettingsMvpView, never()).showSavingSnackbar(anyBoolean(), anyBoolean());
        verify(mMockSettingsMvpView, never()).showCountries(countries, previousCountry, false);
    }

    @Test
    public void saveCountryFails() {
        when(mMockDataManager.saveCountry(anyString()))
                .thenReturn(Completable.error(new RuntimeException()));
        List<Country> countries = TestDataFactory.makeCountries(3);
        String selectedCountry = "France";
        String previousCountry = "Germany";

        mSettingsPresenter.saveCountry(countries, selectedCountry, previousCountry);

        verify(mMockSettingsMvpView).showCountriesProgress(true);
        verify(mMockSettingsMvpView).showSavingSnackbar(false, true);
        verify(mMockSettingsMvpView).showCountriesProgress(false);
        verify(mMockSettingsMvpView).showCountries(countries, previousCountry, false);

        verify(mMockSettingsMvpView, never()).showCountries(countries, selectedCountry, true);
    }

    @Test
    public void saveTextSizeSuccessful() {
        stubDataManagerSaveArticleTextSize();
        TextSize selectedTextSize = TextSize.LARGE;
        TextSize previousTextSize = TextSize.SMALL;

        mSettingsPresenter.saveTextSize(selectedTextSize, previousTextSize);

        verify(mMockSettingsMvpView).showTextSizesProgress(true);
        verify(mMockDataManager).saveArticleTextSize(selectedTextSize);
        verify(mMockSettingsMvpView).showTextSizesProgress(false);
        verify(mMockSettingsMvpView).showTextSizes(selectedTextSize, true);

        verify(mMockSettingsMvpView, never()).showSavingSnackbar(anyBoolean(), anyBoolean());
        verify(mMockSettingsMvpView, never()).showTextSizes(previousTextSize, false);
    }

    @Test
    public void saveTextSizeFails() {
        when(mMockDataManager.saveArticleTextSize(any(TextSize.class)))
                .thenReturn(Completable.error(new RuntimeException()));
        TextSize selectedTextSize = TextSize.LARGE;
        TextSize previousTextSize = TextSize.SMALL;

        mSettingsPresenter.saveTextSize(selectedTextSize, previousTextSize);

        verify(mMockSettingsMvpView).showTextSizesProgress(true);
        verify(mMockDataManager).saveArticleTextSize(selectedTextSize);
        verify(mMockSettingsMvpView).showSavingSnackbar(false, true);
        verify(mMockSettingsMvpView).showTextSizesProgress(false);
        verify(mMockSettingsMvpView).showTextSizes(previousTextSize, false);

        verify(mMockSettingsMvpView, never()).showTextSizes(selectedTextSize, true);
    }

    @Test
    public void saveDefaultTabSuccessful() {
        stubDataManagerSaveDefaultTab();
        DefaultTab selectedDefaultTab = DefaultTab.POSTS;
        DefaultTab previousDefaultTab = DefaultTab.GUIDE;

        mSettingsPresenter.saveDefaultTab(selectedDefaultTab, previousDefaultTab);

        verify(mMockSettingsMvpView).showDefaultTabsProgress(true);
        verify(mMockDataManager).saveDefaultTab(selectedDefaultTab);
        verify(mMockSettingsMvpView).showDefaultTabsProgress(false);
        verify(mMockSettingsMvpView).showDefaultTabs(selectedDefaultTab, true);

        verify(mMockSettingsMvpView, never()).showSavingSnackbar(anyBoolean(), anyBoolean());
        verify(mMockSettingsMvpView, never()).showDefaultTabs(previousDefaultTab, false);
    }

    @Test
    public void saveDefaultTabFails() {
        when(mMockDataManager.saveDefaultTab(any(DefaultTab.class)))
                .thenReturn(Completable.error(new RuntimeException()));

        DefaultTab selectedDefaultTab = DefaultTab.POSTS;
        DefaultTab previousDefaultTab = DefaultTab.GUIDE;

        mSettingsPresenter.saveDefaultTab(selectedDefaultTab, previousDefaultTab);

        verify(mMockSettingsMvpView).showDefaultTabsProgress(true);
        verify(mMockDataManager).saveDefaultTab(selectedDefaultTab);
        verify(mMockSettingsMvpView).showSavingSnackbar(false, true);
        verify(mMockSettingsMvpView).showDefaultTabsProgress(false);
        verify(mMockSettingsMvpView).showDefaultTabs(previousDefaultTab, false);

        verify(mMockSettingsMvpView, never()).showDefaultTabs(selectedDefaultTab, true);
    }

    @Test
    public void saveHomePrefsSuccessful() {
        List<HomePreference> selectedPrefs = TestDataFactory.makeHomePreferences();
        selectedPrefs.get(0).enabled = true;
        List<HomePreference> initialPrefs = TestDataFactory.makeHomePreferences();
        initialPrefs.get(0).enabled = false;
        UserSettings settings = new UserSettings();
        settings.homePreferences = selectedPrefs;
        when(mMockDataManager.updateUserHomePreferences(selectedPrefs))
                .thenReturn(Single.just(settings));

        mSettingsPresenter.saveHomePreferences(selectedPrefs, initialPrefs);

        verify(mMockSettingsMvpView).showSavingSnackbar(true, false);
        verify(mMockSettingsMvpView).setHomeScreenPreferencesClickable(false);
        verify(mMockSettingsMvpView).setHomeScreenPreferencesClickable(true);
        verify(mMockSettingsMvpView).showHomePreferences(selectedPrefs, true);
        verify(mMockSettingsMvpView).showSavingSnackbar(false, false);

        verify(mMockSettingsMvpView, never()).showSavingSnackbar(true, true);
        verify(mMockSettingsMvpView, never()).showHomePreferences(initialPrefs, false);
    }

    @Test
    public void saveHomePrefsFails() {
        List<HomePreference> selectedPrefs = TestDataFactory.makeHomePreferences();
        selectedPrefs.get(0).enabled = true;
        List<HomePreference> initialPrefs = TestDataFactory.makeHomePreferences();
        initialPrefs.get(0).enabled = false;
        stubDataManagerUpdateHomePreferences(Single.<UserSettings>error(new RuntimeException()));

        mSettingsPresenter.saveHomePreferences(selectedPrefs, initialPrefs);

        verify(mMockSettingsMvpView).showSavingSnackbar(false, false);
        verify(mMockSettingsMvpView).setHomeScreenPreferencesClickable(false);
        verify(mMockSettingsMvpView).setHomeScreenPreferencesClickable(true);
        verify(mMockSettingsMvpView).showSavingSnackbar(false, true);
        verify(mMockSettingsMvpView).showHomePreferences(initialPrefs, false);

        verify(mMockSettingsMvpView, never()).showSavingSnackbar(true, false);
        verify(mMockSettingsMvpView, never()).showHomePreferences(selectedPrefs, true);
    }

    @Test
    public void saveUserTagsSuccessful() {
        List<Tag> selectedTags = TestDataFactory.makeTagList(3);
        stubDataManagerUpdateUserTags(Single.just(selectedTags));

        mSettingsPresenter.saveUserTags(
                selectedTags, TestDataFactory.makeTagList(2), TestDataFactory.makeTagList(6));

        verify(mMockSettingsMvpView).showSavingSnackbar(true, false);
        verify(mMockSettingsMvpView).setUserTagsClickable(false);
        verify(mMockSettingsMvpView).setUserTagsClickable(true);
        verify(mMockSettingsMvpView).showTags(ArgumentMatchers.<Tag>anyList(), anyBoolean());
        verify(mMockSettingsMvpView).showSavingSnackbar(false, false);

        verify(mMockSettingsMvpView, never()).showSavingSnackbar(false, true);
    }

    @Test
    public void saveUserTagsFails() {
        List<Tag> selectedTags = TestDataFactory.makeTagList(3);
        stubDataManagerUpdateUserTags(Single.<List<Tag>>error(new RuntimeException()));

        mSettingsPresenter.saveUserTags(
                selectedTags, TestDataFactory.makeTagList(2), TestDataFactory.makeTagList(6));

        verify(mMockSettingsMvpView).showSavingSnackbar(false, false);
        verify(mMockSettingsMvpView).setUserTagsClickable(false);
        verify(mMockSettingsMvpView).setUserTagsClickable(true);
        verify(mMockSettingsMvpView).showSavingSnackbar(false, true);
        verify(mMockSettingsMvpView).showTags(ArgumentMatchers.<Tag>anyList(), anyBoolean());

        verify(mMockSettingsMvpView, never()).showSavingSnackbar(true, false);
    }

    @Test
    public void saveLanguageStartsSyncSavedContentService() {
        stubDataManagerSaveLanguage();
        stubDataManagerGetAllTags(Single.<List<? extends Tag>>just(TestDataFactory.makeTagList(3)));
        List<Language> languages = TestDataFactory.makeLanguages(3);

        mSettingsPresenter.saveLanguage(languages, "en", "fr");

        verify(mMockSettingsMvpView).scheduleSyncSavedContentService();
    }

    @Test
    public void signInWithGoogleSuccessful() {
        UserSettings settings = TestDataFactory.makeUserSettings();
        User user = TestDataFactory.makeUser("matt");
        stubDataManagerSignInWithGoogle(Single.just(new SignInResults(settings, true)));

        mSettingsPresenter.signInWithGoogle(TestDataFactory.randomUuid(), user);

        verify(mMockSettingsMvpView).showSignInProgress(true);
        verify(mMockSettingsMvpView).showSignInProgress(false);
        verify(mMockSettingsMvpView).onSignInSuccessful(user);
        verify(mMockSettingsMvpView).setSignInButton(true);
        verify(mMockSettingsMvpView).showCountrySettingView(true);
        verify(mMockSettingsMvpView).showDefaultTabSettingView(true);
        verify(mMockSettingsMvpView).enableTagsSelection(true);
        verify(mMockSettingsMvpView, never()).showSignInError();
    }

    @Test
    public void signInWithGoogleFails() {
        stubDataManagerSignInWithGoogle(Single.<SignInResults>error(new RuntimeException()));

        mSettingsPresenter.signInWithGoogle(TestDataFactory.randomUuid(),
                TestDataFactory.makeUser("matt"));

        verify(mMockSettingsMvpView).showSignInProgress(true);
        verify(mMockSettingsMvpView).showSignInProgress(false);
        verify(mMockSettingsMvpView).showSignInError();
        verify(mMockSettingsMvpView).setSignInButton(false);
        verify(mMockSettingsMvpView).showCountrySettingView(false);
        verify(mMockSettingsMvpView).showDefaultTabSettingView(false);
        verify(mMockSettingsMvpView).enableTagsSelection(false);
        verify(mMockSettingsMvpView, never()).onSignInSuccessful(any(User.class));
    }

    @Test
    public void signOutSuccessful() {
        when(mMockDataManager.clearSignedInUserData()).thenReturn(Completable.complete());
        mSettingsPresenter.signOut();
        verify(mMockSettingsMvpView).setSignInButton(false);
        verify(mMockSettingsMvpView).showCountrySettingView(false);
        verify(mMockSettingsMvpView).showDefaultTabSettingView(false);
        verify(mMockSettingsMvpView).enableTagsSelection(false);
        verify(mMockSettingsMvpView, never()).showSignOutError();
    }

    @Test
    public void signOutError() {
        when(mMockDataManager.clearSignedInUserData())
                .thenReturn(Completable.error(new RuntimeException()));
        mSettingsPresenter.signOut();
        verify(mMockSettingsMvpView).showSignOutError();
        verify(mMockSettingsMvpView, never()).setSignInButton(false);
        verify(mMockSettingsMvpView, never()).showCountrySettingView(false);
        verify(mMockSettingsMvpView, never()).showDefaultTabSettingView(false);
        verify(mMockSettingsMvpView, never()).enableTagsSelection(false);
    }

    @Test
    public void signOutClearsUserData() {
        when(mMockDataManager.clearSignedInUserData()).thenReturn(Completable.complete());
        mSettingsPresenter.signOut();
        verify(mMockDataManager).clearSignedInUserData();
    }

    private void stubDataManagerIsUserSignedIn(Single<Boolean> single) {
        when(mMockDataManager.isUserSignedIn()).thenReturn(single);
    }

    private void stubDataManagerGetAvailableLanguages(Single<List<Language>> single) {
        when(mMockDataManager.getAvailableLanguages()).thenReturn(single);
    }

    private void stubDataManagerGetAvailableCountries(Single<List<Country>> single) {
        when(mMockDataManager.getAvailableCountries()).thenReturn(single);
    }

    private void stubDataManagerGetLanguage(Single<String> single) {
        when(mMockDataManager.getLanguage()).thenReturn(single);
    }

    private void stubDataManagerGetCountry(Single<String> single) {
        when(mMockDataManager.getCountry()).thenReturn(single);
    }

    private void stubDataManagerGetTextSize(Single<TextSize> single) {
        when(mMockDataManager.getArticleTextSize()).thenReturn(single);
    }

    private void stubDataManagerGetDefaultTab(Single<DefaultTab> single) {
        when(mMockDataManager.getDefaultTab()).thenReturn(single);
    }

    private void stubDataManagerGetHomePreferences(Single<List<HomePreference>> single) {
        when(mMockDataManager.getHomePreferences()).thenReturn(single);
    }

    private void stubDataManagerGetAllTags(Single<List<? extends Tag>> single) {
        when(mMockDataManager.getAllTags(anyString())).thenReturn(single);
    }

    private void stubDataManagerSaveLanguage() {
        when(mMockDataManager.saveLanguage(anyString())).thenReturn(Completable.complete());
    }

    private void stubDataManagerSaveCountry() {
        when(mMockDataManager.saveCountry(anyString())).thenReturn(Completable.complete());
    }

    private void stubDataManagerSaveArticleTextSize() {
        when(mMockDataManager.saveArticleTextSize(any(TextSize.class)))
                .thenReturn(Completable.complete());
    }

    private void stubDataManagerSaveDefaultTab() {
        when(mMockDataManager.saveDefaultTab(any(DefaultTab.class)))
                .thenReturn(Completable.complete());
    }

    private void stubDataManagerUpdateHomePreferences(Single<UserSettings> single) {
        when(mMockDataManager.updateUserHomePreferences(
                ArgumentMatchers.<HomePreference>anyList()))
                .thenReturn(single);
    }

    private void stubDataManagerUpdateUserTags(Single<List<Tag>> single) {
        when(mMockDataManager.updateUserTags(ArgumentMatchers.<String>anyList()))
                .thenReturn(single);
    }

    private void stubDataManagerSignInWithGoogle(Single<SignInResults> single) {
        when(mMockDataManager.signInWithGoogle(anyString(), any(User.class)))
                .thenReturn(single);
    }
}