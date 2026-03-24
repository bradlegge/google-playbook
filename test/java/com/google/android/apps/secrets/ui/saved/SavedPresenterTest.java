package com.google.android.apps.secrets.ui.saved;

import com.google.android.apps.secrets.data.BusEvent;
import com.google.android.apps.secrets.data.DataManager;
import com.google.android.apps.secrets.data.model.Content;
import com.google.android.apps.secrets.data.model.ContentData;
import com.google.android.apps.secrets.data.model.SortBy;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.RxSchedulersOverrideRule;
import com.google.android.apps.secrets.ui.common.ContentRefreshHelper;
import com.google.android.apps.secrets.util.AndroidComponentHelper;
import com.google.android.apps.secrets.util.RxEventBus;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.List;

import rx.Single;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class SavedPresenterTest {

    @Mock DataManager mMockDataManager;
    @Mock SavedMvpView mMockSavedMvpView;
    @Mock AndroidComponentHelper mMockComponentHelper;
    private SavedPresenter mSavedPresenter;
    private ContentRefreshHelper mContentRefreshHelper;
    private RxEventBus mEventBus;

    @Rule
    public final RxSchedulersOverrideRule mOverrideSchedulersRule = new RxSchedulersOverrideRule();

    @Before
    public void setUp() {
        mEventBus = new RxEventBus();
        mContentRefreshHelper = new ContentRefreshHelper(mEventBus);
        mSavedPresenter = new SavedPresenter(mMockDataManager,
                mContentRefreshHelper, mEventBus, mMockComponentHelper);
    }

    @After
    public void tearDown() {
        mSavedPresenter.detachView();
    }

    @Test
    public void getContentShowsContent() {
        List<Content> content = TestDataFactory.makeRandomContentList(5);
        stubDataManagerGetSavedContentOffline(Single.just(new ContentData(content)));
        mSavedPresenter.attachView(mMockSavedMvpView);

        mSavedPresenter.getSavedContent(false, null);

        verify(mMockSavedMvpView).showProgress();
        verify(mMockSavedMvpView).showContent(content);
        verify(mMockSavedMvpView).hideProgress();

        verify(mMockSavedMvpView, never()).showContentError();
        verify(mMockSavedMvpView, never()).showEmptyContent();
    }

    @Test
    public void getContentShowsEmptyStateIfNotSyncing() {
        when(mMockComponentHelper.isServiceRunning(any(Class.class))).thenReturn(false);
        stubDataManagerGetSavedContentOffline(
                Single.just(new ContentData(Collections.<Content>emptyList())));
        mSavedPresenter.attachView(mMockSavedMvpView);

        mSavedPresenter.getSavedContent(false, null);

        verify(mMockSavedMvpView).showProgress();
        verify(mMockSavedMvpView).showEmptyContent();
        verify(mMockSavedMvpView).hideProgress();

        verify(mMockSavedMvpView, never()).showContentError();
        verify(mMockSavedMvpView, never())
                .showContent(ArgumentMatchers.<Content>anyList());
    }

    @Test
    public void getContentShowsSyncingMessageIfResultEmptyAndServiceRunning() {
        when(mMockComponentHelper.isServiceRunning(any(Class.class))).thenReturn(true);
        stubDataManagerGetSavedContentOffline(
                Single.just(new ContentData(Collections.<Content>emptyList())));
        mSavedPresenter.attachView(mMockSavedMvpView);

        mSavedPresenter.getSavedContent(false, null);

        verify(mMockSavedMvpView).showProgress();
        verify(mMockSavedMvpView).showSavedContentSyncingMessage(true);

        verify(mMockSavedMvpView, never()).hideProgress();
        verify(mMockSavedMvpView, never()).showContentError();
        verify(mMockSavedMvpView, never())
                .showContent(ArgumentMatchers.<Content>anyList());
    }

    @Test
    public void getContentShowsContentError() {
        stubDataManagerGetSavedContentOffline(Single.<ContentData>error(new RuntimeException()));
        mSavedPresenter.attachView(mMockSavedMvpView);

        mSavedPresenter.getSavedContent(false, null);

        verify(mMockSavedMvpView).showProgress();
        verify(mMockSavedMvpView).showContentError();
        verify(mMockSavedMvpView).hideProgress();
    }

    @Test
    public void getContentWithTypeSavedLoadsSaved() {
        List<Content> content = TestDataFactory.makeRandomContentList(5);
        stubDataManagerGetSavedContentOffline(Single.just(new ContentData(content)));
        mSavedPresenter.attachView(mMockSavedMvpView);

        mSavedPresenter.getSavedContent(false, null);

        verify(mMockDataManager).getSavedContentOffline();
    }

    @Test
    public void receivingSignedInEventRefreshesContent() {
        mSavedPresenter.attachView(mMockSavedMvpView);
        checkFlaggedContentRefreshesWhenReceivingEvent(new BusEvent.UserSignedIn(
                TestDataFactory.makeUser("jemma"),
                TestDataFactory.makeUserSettings()));
    }

    @Test
    public void receivingSignedOutEventReturnsToHome() {
        List<Content> content = TestDataFactory.makeRandomContentList(5);
        stubDataManagerGetSavedContentOffline(Single.just(new ContentData(content)));
        mSavedPresenter.attachView(mMockSavedMvpView);
        mEventBus.post(new BusEvent.UserSignedOut());

        verify(mMockSavedMvpView).returnToHome();
    }

    @Test
    public void receivingLanguageUpdatedEventRefreshesContent() {
        mSavedPresenter.attachView(mMockSavedMvpView);
        checkFlaggedContentRefreshesWhenReceivingEvent(new BusEvent.LanguageUpdated());
    }

    @Test
    public void receivingSuccessfulSyncFinishedEventRefreshesSaved() {
        mSavedPresenter.attachView(mMockSavedMvpView);
        checkFlaggedContentRefreshesWhenReceivingEvent(new BusEvent.SavedContentSyncFinished());
        verify(mMockSavedMvpView).showSavedContentSyncingMessage(false);
    }

    @Test
    public void receivingFailedSyncFinishedEventShowsError() {
        mSavedPresenter.attachView(mMockSavedMvpView);
        mEventBus.post(new BusEvent.SavedContentSyncFinished(new RuntimeException("error")));

        verify(mMockSavedMvpView).hideProgress();
        verify(mMockSavedMvpView).showSyncSavedContentError();
        verify(mMockSavedMvpView).showSavedContentSyncingMessage(false);
        verify(mMockSavedMvpView, never())
                .showContent(ArgumentMatchers.<Content>anyList());
    }

    @Test
    public void receivingSyncStartedEventShowsSyncingMessage() {
        mSavedPresenter.attachView(mMockSavedMvpView);
        mEventBus.post(new BusEvent.SavedContentSyncStarted());

        verify(mMockSavedMvpView).showProgress();
        verify(mMockSavedMvpView).showSavedContentSyncingMessage(true);
    }

    @Test
    public void getContentShowsSortActionBarItem() {
        List<Content> content = TestDataFactory.makeRandomContentList(5);
        stubDataManagerGetSavedContentOffline(Single.just(new ContentData(content)));
        mSavedPresenter.attachView(mMockSavedMvpView);

        mSavedPresenter.getSavedContent(false, null);

        verify(mMockSavedMvpView).setSortButtonVisibility(true);
    }

    @Test
    public void getContentErrorHidesSortActionBarItem() {
        stubDataManagerGetSavedContentOffline(Single.<ContentData>error(new RuntimeException()));
        mSavedPresenter.attachView(mMockSavedMvpView);

        mSavedPresenter.getSavedContent(false, null);

        verify(mMockSavedMvpView).setSortButtonVisibility(false);
    }

    @Test
    public void getContentUsesCachedResult() {
        List<Content> content = TestDataFactory.makeRandomContentList(1);
        stubDataManagerGetSavedContentOffline(Single.just(new ContentData(content)));
        mSavedPresenter.attachView(mMockSavedMvpView);

        mSavedPresenter.getSavedContent(false, null);
        // This call should return the previous result and don't call the DataManager again.
        mSavedPresenter.getSavedContent(true, null);

        verify(mMockDataManager, times(1)).getSavedContentOffline();
        verify(mMockSavedMvpView, times(2)).showContent(content);
    }

    @Test
    public void onSortButtonClickedShowsSortDialogWithSignInFlag() {
        stubDataManagerIsUserSignedIn(true);
        mSavedPresenter.attachView(mMockSavedMvpView);

        mSavedPresenter.onSortButtonClicked();

        verify(mMockSavedMvpView).showSortDialog(true, null);
    }

    @Test
    public void onSortButtonClickedShowsSortDialogWithSignedOutFlag() {
        stubDataManagerIsUserSignedIn(false);
        mSavedPresenter.attachView(mMockSavedMvpView);

        mSavedPresenter.onSortButtonClicked();

        verify(mMockSavedMvpView).showSortDialog(false, null);
    }

    @Test
    public void onSortButtonClickedShowsSortDialogWithPreviouslySelectedSortOption() {
        stubDataManagerIsUserSignedIn(false);
        List<Content> content = TestDataFactory.makeRandomContentList(2);
        stubDataManagerGetSavedContentOffline(Single.just(new ContentData(content)));
        mSavedPresenter.attachView(mMockSavedMvpView);

        mSavedPresenter.getSavedContent(false, SortBy.TYPE);
        mSavedPresenter.onSortButtonClicked();

        verify(mMockSavedMvpView).showSortDialog(false, SortBy.TYPE);
    }

    private void stubDataManagerIsUserSignedIn(boolean isSignedIn) {
        when(mMockDataManager.isUserSignedIn())
                .thenReturn(Single.just(isSignedIn));
    }

    private void stubDataManagerGetSavedContentOffline(Single<ContentData> single) {
        when(mMockDataManager.getSavedContentOffline())
                .thenReturn(single);
    }

    private void checkFlaggedContentRefreshesWhenReceivingEvent(Object event) {
        List<Content> content = TestDataFactory.makeRandomContentList(5);
        stubDataManagerGetSavedContentOffline(Single.just(new ContentData(content)));
        mEventBus.post(event);

        verify(mMockSavedMvpView).showProgress();
        verify(mMockSavedMvpView).showContent(content);
        verify(mMockSavedMvpView).hideProgress();

        verify(mMockSavedMvpView, never()).showContentError();
        verify(mMockSavedMvpView, never()).showEmptyContent();
    }

}
