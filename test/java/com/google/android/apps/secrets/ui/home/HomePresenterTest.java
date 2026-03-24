package com.google.android.apps.secrets.ui.home;

import com.google.android.apps.secrets.R;
import com.google.android.apps.secrets.data.BusEvent;
import com.google.android.apps.secrets.data.DataManager;
import com.google.android.apps.secrets.data.model.Content;
import com.google.android.apps.secrets.data.model.ContentData;
import com.google.android.apps.secrets.data.model.HomePreference;
import com.google.android.apps.secrets.data.model.Objective;
import com.google.android.apps.secrets.data.model.UserHomeSettings;
import com.google.android.apps.secrets.data.model.UserSettings;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.RxSchedulersOverrideRule;
import com.google.android.apps.secrets.ui.common.ContentRefreshHelper;
import com.google.android.apps.secrets.util.AndroidComponentHelper;
import com.google.android.apps.secrets.util.ConnectivityHelper;
import com.google.android.apps.secrets.util.LanguageUtil;
import com.google.android.apps.secrets.util.RxEventBus;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import rx.Single;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class HomePresenterTest {

    @Mock HomeMvpView mMockHomeMvpView;
    @Mock DataManager mMockDataManager;
    @Mock ConnectivityHelper mMockConnectivityHelper;
    @Mock AndroidComponentHelper mMockComponentHelper;
    private HomePresenter mHomePresenter;
    private RxEventBus mEventBus;
    private ContentRefreshHelper mContentRefreshHelper;

    @Rule
    public final RxSchedulersOverrideRule mOverrideSchedulersRule = new RxSchedulersOverrideRule();

    @Before
    public void setUp() {
        mEventBus = new RxEventBus();
        mContentRefreshHelper = new ContentRefreshHelper(mEventBus);
        mHomePresenter = new HomePresenter(mMockDataManager, mEventBus, mMockConnectivityHelper,
                mMockComponentHelper, mContentRefreshHelper);
        mHomePresenter.attachView(mMockHomeMvpView);
    }

    @After
    public void detachView() {
        mHomePresenter.detachView();
    }

    @Test
    public void getBestPracticeGuidesSuccessful() {
        List<Objective> objectives = TestDataFactory.makeObjectives(5);
        stubDataManagerGetExploreObjectives(Single.just(objectives));
        mHomePresenter.getBestPracticeGuide(false);

        verify(mMockHomeMvpView).showBestPracticeGuideProgress(true);
        verify(mMockHomeMvpView).showBestPracticeGuide(objectives);
        verify(mMockHomeMvpView).showBestPracticeGuideProgress(false);

        verify(mMockHomeMvpView, never()).showBestPracticeGuide(null);
    }

    @Test
    public void getBestPracticeGuidesEmpty() {
        stubDataManagerGetExploreObjectives(Single.just(Collections.<Objective>emptyList()));
        mHomePresenter.getBestPracticeGuide(false);

        verify(mMockHomeMvpView).showBestPracticeGuideProgress(true);
        verify(mMockHomeMvpView).showBestPracticeGuide(Collections.<Objective>emptyList());
        verify(mMockHomeMvpView).showBestPracticeGuideProgress(false);

        verify(mMockHomeMvpView, never()).showBestPracticeGuide(null);
    }

    @Test
    public void getBestPracticeGuidesShowsOfflineView() {
        stubDataManagerGetExploreObjectives(Single.<List<Objective>>error(new IOException()));
        when(mMockConnectivityHelper.isNetworkConnected()).thenReturn(false);
        mHomePresenter.getBestPracticeGuide(false);

        verify(mMockHomeMvpView, never()).showBestPracticeGuideError(anyInt());
        verify(mMockHomeMvpView, never()).showBestPracticeGuide(null);
        verify(mMockHomeMvpView).showOfflineView();
    }

    @Test
    public void getBestPracticeGuidesFailure() {
        stubDataManagerGetExploreObjectives(Single.<List<Objective>>error(new RuntimeException()));
        mHomePresenter.getBestPracticeGuide(false);

        verify(mMockHomeMvpView).showBestPracticeGuideProgress(true);
        verify(mMockHomeMvpView).showBestPracticeGuideError(R.string.error_loading_content);
        verify(mMockHomeMvpView).showBestPracticeGuideProgress(false);

        verify(mMockHomeMvpView, never())
                .showBestPracticeGuide(ArgumentMatchers.<Objective>anyList());
    }

    @Test
    public void getBestPracticeGuidesUsesCachedResult() {
        List<Objective> objectives = TestDataFactory.makeObjectives(1);
        stubDataManagerGetExploreObjectives(Single.just(objectives));

        mHomePresenter.getBestPracticeGuide(false);
        // This call should return the previous result and not call the DataManager again.
        mHomePresenter.getBestPracticeGuide(true);

        verify(mMockDataManager, times(1)).getExploreObjectives(anyString());
        verify(mMockHomeMvpView, times(2)).showBestPracticeGuide(objectives);

        verify(mMockHomeMvpView, never()).showBestPracticeGuide(null);
    }

    @Test
    public void receivingUserCompletedV2OnboardingEventDisplaysPersonalizingAndRefreshesData() {
        stubDataManagerIsUserSignedIn(false);
        List<Objective> objectives = TestDataFactory.makeObjectives(5);
        stubDataManagerGetExploreObjectives(Single.just(objectives));
        UserHomeSettings userHomeSettings = TestDataFactory.makeEmptyHomeUserSettings();
        stubDataManagerGetHomeScreenSettings(Single.just(userHomeSettings));
        stubDataManagerGetUserHomePreferences(
                Single.just(UserSettings.makeDefaultHomePreferences()));
        mEventBus.post(new BusEvent.UserCompletedV2Onboarding());

        verify(mMockHomeMvpView).showPersonalizing();
        verify(mMockHomeMvpView).showBestPracticeGuideProgress(true);
        verify(mMockHomeMvpView).showBestPracticeGuide(objectives);

        verify(mMockHomeMvpView, never()).showBestPracticeGuide(null);
    }

    @Test
    public void receivingFeelingLuckyContentShownEventHidesProgress() {
        stubDataManagerIsUserSignedIn(false);
        mEventBus.post(new BusEvent.FeelingLuckyContentShown());

        verify(mMockHomeMvpView).hideLoadingLuckyContentProgress();
    }

    @Test
    public void getHomeSectionsSuccessful() {
        UserHomeSettings userHomeSettings = TestDataFactory.makeHomeUserSettings(3, 0, 0);
        stubDataManagerGetHomeScreenSettings(Single.just(userHomeSettings));
        mHomePresenter.getHomeSections(false);

        verify(mMockHomeMvpView).showHomeSectionsProgress(true);
        verify(mMockHomeMvpView).showHomeSections(userHomeSettings);
        verify(mMockHomeMvpView).showHomeSectionsProgress(false);

        verify(mMockHomeMvpView, never()).showHomeSections(null);
        verify(mMockHomeMvpView, never()).showHomeSectionsError(anyInt());
    }

    @Test
    public void getHomeSectionsEmptySuccessful() {
        UserHomeSettings userHomeSettings = TestDataFactory.makeEmptyHomeUserSettings();
        stubDataManagerGetHomeScreenSettings(Single.just(userHomeSettings));
        mHomePresenter.getHomeSections(false);

        verify(mMockHomeMvpView).showHomeSectionsProgress(true);
        verify(mMockHomeMvpView).showHomeSections(userHomeSettings);
        verify(mMockHomeMvpView).showHomeSectionsProgress(false);

        verify(mMockHomeMvpView, never()).showHomeSections(null);
        verify(mMockHomeMvpView, never()).showHomeSectionsError(anyInt());
    }

    @Test
    public void getHomeSectionsFailure() {
        stubDataManagerGetHomeScreenSettings(
                Single.<UserHomeSettings>error(new RuntimeException()));
        mHomePresenter.getHomeSections(false);

        verify(mMockHomeMvpView).showHomeSectionsProgress(true);
        verify(mMockHomeMvpView).showHomeSectionsError(R.string.error_loading_content);
        verify(mMockHomeMvpView).showHomeSectionsProgress(false);

        verify(mMockHomeMvpView, never()).showHomeSections(
                ArgumentMatchers.<UserHomeSettings>any());
    }

    @Test
    public void getSavedContentSuccessfulIfSignedIn() {
        stubDataManagerIsUserSignedIn(true);
        List<Content> content = TestDataFactory.makeRandomContentList(5);
        stubDataManagerGetSavedContentOffline(Single.just(new ContentData(content)));
        mHomePresenter.getSavedContentIfSignedIn(false);

        verify(mMockHomeMvpView).showSavedContentProgress(true);
        verify(mMockHomeMvpView).showSavedContent(content);
        verify(mMockHomeMvpView).showSavedContentProgress(false);

        verify(mMockHomeMvpView, never()).showSavedContent(null);
        verify(mMockHomeMvpView, never()).showSavedContentError(anyInt());
    }

    @Test
    public void getSavedContentDoesNothingIfSignedOut() {
        stubDataManagerIsUserSignedIn(false);
        List<Content> content = TestDataFactory.makeRandomContentList(0);
        stubDataManagerGetSavedContentOffline(Single.just(new ContentData(content)));
        mHomePresenter.getSavedContentIfSignedIn(false);

        verify(mMockHomeMvpView, never()).showSavedContentProgress(anyBoolean());
        verify(mMockHomeMvpView, never()).showSavedContent(ArgumentMatchers.<Content>anyList());
        verify(mMockHomeMvpView, never()).showSavedContentError(anyInt());
    }

    @Test
    public void getSavedContentShowsEmptyStateIfNotSyncing() {
        when(mMockComponentHelper.isServiceRunning(any(Class.class))).thenReturn(false);
        stubDataManagerGetSavedContentOffline(
                Single.just(new ContentData(Collections.<Content>emptyList())));

        // Re-attach view to pickup isServiceRunning is false
        mHomePresenter.detachView();
        mHomePresenter.attachView(mMockHomeMvpView);

        mHomePresenter.getSavedContentForSignedInUsers(false);

        verify(mMockHomeMvpView).showSavedContentProgress(true);
        verify(mMockHomeMvpView).showSavedContent(Collections.<Content>emptyList());
        verify(mMockHomeMvpView).showSavedContentProgress(false);

        verify(mMockHomeMvpView, never()).showSavedContentError(anyInt());
    }

    @Test
    public void getSavedContentShowsSyncingMessageIfResultEmptyAndServiceRunning() {
        when(mMockComponentHelper.isServiceRunning(any(Class.class))).thenReturn(true);
        stubDataManagerGetSavedContentOffline(
                Single.just(new ContentData(Collections.<Content>emptyList())));

        // Re-attach view to pickup isServiceRunning is true
        mHomePresenter.detachView();
        mHomePresenter.attachView(mMockHomeMvpView);

        mHomePresenter.getSavedContentForSignedInUsers(false);

        verify(mMockHomeMvpView).showSavedContentProgress(true);
        verify(mMockHomeMvpView).showSavedContentSyncingMessage(true);

        verify(mMockHomeMvpView, never()).showSavedContentProgress(false);
        verify(mMockHomeMvpView, never()).showSavedContentError(anyInt());
        verify(mMockHomeMvpView, never()).showSavedContent(Collections.<Content>emptyList());
    }

    @Test
    public void getSavedSectionEmptyDisplaysEmptyList() {
        List<Content> content = TestDataFactory.makeRandomContentList(0);
        stubDataManagerGetSavedContentOffline(Single.just(new ContentData(content)));
        mHomePresenter.getSavedContentForSignedInUsers(false);

        verify(mMockHomeMvpView).showSavedContentProgress(true);
        verify(mMockHomeMvpView).showSavedContent(content);
        verify(mMockHomeMvpView).showSavedContentProgress(false);

        verify(mMockHomeMvpView, never()).showSavedContentError(R.string.error_loading_content);
    }

    @Test
    public void getSavedSectionFailure() {
        stubDataManagerGetSavedContentOffline(Single.<ContentData>error(new RuntimeException()));
        mHomePresenter.getSavedContentForSignedInUsers(false);

        verify(mMockHomeMvpView).showSavedContentProgress(true);
        verify(mMockHomeMvpView).showSavedContentError(R.string.error_loading_content);
        verify(mMockHomeMvpView).showSavedContentProgress(false);

    }

    // TODO : Tests when signin/signout events are received (saved content list should change)
    // TODO : Tests for when language changes?
    // TODO : Tests for when user adds new topic to home screen
    // TODO : Tests for changing the limit size

    /***** Helper methods *****/

    private void stubDataManagerGetExploreObjectives(Single<List<Objective>> single) {
        when(mMockDataManager.getExploreObjectives(anyString()))
                .thenReturn(single);
    }

    private void stubDataManagerIsUserSignedIn(boolean isSignedIn) {
        when(mMockDataManager.isUserSignedIn())
                .thenReturn(Single.just(isSignedIn));
    }

    private void stubDataManagerGetHomeScreenSettings(Single<UserHomeSettings> single) {
        when(mMockDataManager.getHomeScreenSettings(LanguageUtil.getDeviceLanguage(),
                mHomePresenter.DEFAULT_HOME_CONTENT_LIMIT_NO))
                .thenReturn(single);
    }

    private void stubDataManagerGetSavedContentOffline(Single<ContentData> single) {
        when(mMockDataManager.getSavedContentOffline())
                .thenReturn(single);
    }

    private void stubDataManagerGetUserHomePreferences (Single<List<HomePreference>> single) {
        when(mMockDataManager.getHomePreferences())
                .thenReturn(single);
    }
}
