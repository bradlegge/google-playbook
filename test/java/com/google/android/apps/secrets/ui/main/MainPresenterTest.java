package com.google.android.apps.secrets.ui.main;

import com.google.android.apps.secrets.data.BusEvent;
import com.google.android.apps.secrets.data.DataManager;
import com.google.android.apps.secrets.data.UserNotSignedInException;
import com.google.android.apps.secrets.data.model.DefaultTab;
import com.google.android.apps.secrets.data.model.FeelingLuckyContent;
import com.google.android.apps.secrets.data.model.PushNotifsPreferences;
import com.google.android.apps.secrets.data.model.Tag;
import com.google.android.apps.secrets.data.model.User;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.RxSchedulersOverrideRule;
import com.google.android.apps.secrets.util.AnalyticsManager;
import com.google.android.apps.secrets.util.RxEventBus;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import rx.Completable;
import rx.Observable;
import rx.Single;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MainPresenterTest {

    @Mock MainMvpView mMockMainMvpView;
    @Mock DataManager mMockDataManager;
    @Mock AnalyticsManager mAnalyticsManager;
    private RxEventBus mEventBus;
    private MainPresenter mMainPresenter;

    @Rule
    public final RxSchedulersOverrideRule mOverrideSchedulersRule = new RxSchedulersOverrideRule();

    @Before
    public void setUp() {
        mEventBus = new RxEventBus();
        mMainPresenter = new MainPresenter(mMockDataManager, mEventBus, mAnalyticsManager);
        mMainPresenter.attachView(mMockMainMvpView);
    }

    @After
    public void detachView() {
        mMainPresenter.detachView();
    }

    @Test
    public void startFcmRegistrationIfNeededWhenTrue() {
        when(mMockDataManager.shouldStartFcmRegistration()).thenReturn(Single.just(true));
        mMainPresenter.startFcmRegistrationIfNeeded();
        verify(mMockMainMvpView).registerDevice();
    }

    @Test
    public void startFcmRegistrationIfNeededWhenFalse() {
        when(mMockDataManager.shouldStartFcmRegistration()).thenReturn(Single.just(false));
        mMainPresenter.startFcmRegistrationIfNeeded();
        verify(mMockMainMvpView, never()).registerDevice();
    }

    @Test
    public void signOutSuccessful() {
        when(mMockDataManager.clearSignedInUserData()).thenReturn(Completable.complete());
        mMainPresenter.signOut();
        verify(mMockMainMvpView).showSignedOutState();
        verify(mMockMainMvpView, never()).showSignOutError();
    }

    @Test
    public void signOutError() {
        when(mMockDataManager.clearSignedInUserData())
                .thenReturn(Completable.error(new RuntimeException()));
        mMainPresenter.signOut();
        verify(mMockMainMvpView).showSignOutError();
        verify(mMockMainMvpView, never()).showSignedOutState();
    }

    @Test
    public void signOutClearsUserData() {
        when(mMockDataManager.clearSignedInUserData()).thenReturn(Completable.complete());
        mMainPresenter.signOut();
        verify(mMockDataManager).clearSignedInUserData();
    }

    @Test
    public void receivingSignedInEventCallsShowSignedInState() {
        when(mMockDataManager.shouldStartFcmRegistration()).thenReturn(Single.just(false));
        stubDataManagerCheckForUserTagsAndSaveLocally(Single.just(TestDataFactory.makeTagList(3)));
        User user = TestDataFactory.makeUser("olly");
        mEventBus.post(new BusEvent.UserSignedIn(user, TestDataFactory.makeUserSettings()));
        verify(mMockMainMvpView).showSignedInState(user);
    }

    @Test
    public void receivingSignedInEventCallsRegisterDevice() {
        when(mMockDataManager.shouldStartFcmRegistration()).thenReturn(Single.just(true));
        stubDataManagerCheckForUserTagsAndSaveLocally(Single.just(TestDataFactory.makeTagList(3)));
        User user = TestDataFactory.makeUser("olly");
        mEventBus.post(new BusEvent.UserSignedIn(user, TestDataFactory.makeUserSettings()));
        verify(mMockMainMvpView).registerDevice();
    }

    @Test
    public void receivingSignedInEventCallsCheckForSavedUserTags() {
        when(mMockDataManager.shouldStartFcmRegistration()).thenReturn(Single.just(true));
        stubDataManagerCheckForUserTagsAndSaveLocally(Single.just(TestDataFactory.makeTagList(3)));
        User user = TestDataFactory.makeUser("olly");
        mEventBus.post(new BusEvent.UserSignedIn(user, TestDataFactory.makeUserSettings()));
        verify(mMockDataManager).checkForUserTagsAndSaveLocally();
    }

    @Test
    public void checkIfSignInScreenShouldBeShownWhenTrue() {
        when(mMockDataManager.shouldShowSignInScreen()).thenReturn(Single.just(true));
        stubDataManagerSavePushSettings(
                Single.just(new PushNotifsPreferences(true, true, true, true, true)));
        mMainPresenter.checkIfSignInScreenShouldBeShown();
        verify(mMockMainMvpView).showSignInScreen();
    }

    @Test
    public void checkIfSignInScreenShouldBeShownWhenFalse() {
        when(mMockDataManager.shouldShowSignInScreen()).thenReturn(Single.just(false));
        mMainPresenter.checkIfSignInScreenShouldBeShown();
        verify(mMockMainMvpView, never()).showSignInScreen();
    }

    @Test
    public void markSignInScreenShownCallsDataManager() {
        when(mMockDataManager.markSignInScreenShown()).thenReturn(Observable.<Void>empty());
        when(mMockDataManager.markV2OnboardingShown()).thenReturn(Observable.<Void>empty());
        mMainPresenter.markSignInScreenShown();
        verify(mMockDataManager).markSignInScreenShown();
        verify(mMockDataManager).markV2OnboardingShown();
    }

    @Test
    public void loadUserIfSignedInCallsShowSignedInState() {
        User user = TestDataFactory.makeUser("ivan");
        when(mMockDataManager.getSignedInUser()).thenReturn(Single.just(user));
        mMainPresenter.loadUserIfSignedIn();
        verify(mMockMainMvpView).showSignedInState(user);
        verify(mMockMainMvpView, never()).showSignedOutState();
    }

    @Test
    public void loadUserIfSignedInCallsShowSignedOutState() {
        User user = TestDataFactory.makeUser("ivan");
        when(mMockDataManager.getSignedInUser())
                .thenReturn(Single.<User>error(new UserNotSignedInException()));
        mMainPresenter.loadUserIfSignedIn();
        verify(mMockMainMvpView).showSignedOutState();
        verify(mMockMainMvpView, never()).showSignedInState(user);
    }

    @Test
    public void getUserDefaultTabCallsSetDefaultTab() {
        when(mMockDataManager.getDefaultTab()).thenReturn(Single.just(DefaultTab.GUIDE));
        mMainPresenter.getUserDefaultTab();
        verify(mMockMainMvpView).setDefaultTab(DefaultTab.GUIDE);
    }

    @Test
    public void syncSavedContentTriggersSyncIfSignedIn() {
        when(mMockDataManager.isUserSignedIn()).thenReturn(Single.just(true));
        mMainPresenter.syncSavedContent();
        verify(mMockMainMvpView).scheduleSyncSavedContentService(false);
    }

    @Test
    public void syncSavedContentDoesNotTriggerSyncIfSignedOut() {
        when(mMockDataManager.isUserSignedIn()).thenReturn(Single.just(false));
        mMainPresenter.syncSavedContent();
        verify(mMockMainMvpView, never()).scheduleSyncSavedContentService(anyBoolean());
    }

    @Test
    public void receivingSignedInEventTriggerSavedContentSync() {
        when(mMockDataManager.shouldStartFcmRegistration()).thenReturn(Single.just(false));
        stubDataManagerCheckForUserTagsAndSaveLocally(Single.just(TestDataFactory.makeTagList(3)));
        User user = TestDataFactory.makeUser("matt");

        mEventBus.post(new BusEvent.UserSignedIn(user, TestDataFactory.makeUserSettings()));
        verify(mMockMainMvpView).scheduleSyncSavedContentService(true);
    }

    @Test
    public void shareAppTriggersViewShareApp() {
        mMainPresenter.shareApp();
        verify(mMockMainMvpView).shareApp();
    }

    @Test
    public void getFeelingLuckyContentOpensFeelingLuckyContent() {
        FeelingLuckyContent content = TestDataFactory.makeFeelingLuckyContent();
        stubDataManagerGetFeelingLuckyContent(Single.just(content));

        mMainPresenter.getFeelingLuckyContent();

        verify(mMockMainMvpView).openFeelingLuckyContent(content);
        verify(mMockMainMvpView, never()).showFeelingLuckyContentError();
    }

    @Test
    public void getFeelingLuckyContentShowsErrorOnFailure() {
        stubDataManagerGetFeelingLuckyContent(
                Single.<FeelingLuckyContent>error(new RuntimeException()));

        mMainPresenter.getFeelingLuckyContent();

        verify(mMockMainMvpView).showFeelingLuckyContentError();
        verify(mMockMainMvpView, never()).openFeelingLuckyContent(any(FeelingLuckyContent.class));
    }

    private void stubDataManagerSavePushSettings(Single<PushNotifsPreferences> single) {
        when(mMockDataManager.savePushNotifsPreferences(anyBoolean(), anyBoolean(), anyBoolean(),
                anyBoolean(), anyBoolean(), anyBoolean()))
                .thenReturn(single);
    }

    private void stubDataManagerCheckForUserTagsAndSaveLocally(Single<List<Tag>> single) {
        when(mMockDataManager.checkForUserTagsAndSaveLocally())
                .thenReturn(single);
    }

    private void stubDataManagerGetFeelingLuckyContent(Single<FeelingLuckyContent> content) {
        when(mMockDataManager.getFeelingLuckyContent(anyString()))
                .thenReturn(content);
    }
}
