package com.google.android.apps.secrets.ui.tag;

import com.google.android.apps.secrets.data.BusEvent;
import com.google.android.apps.secrets.data.DataManager;
import com.google.android.apps.secrets.data.model.Content;
import com.google.android.apps.secrets.data.model.SortBy;
import com.google.android.apps.secrets.data.model.article.Article;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.RxSchedulersOverrideRule;
import com.google.android.apps.secrets.ui.common.ContentRefreshHelper;
import com.google.android.apps.secrets.util.ConnectivityHelper;
import com.google.android.apps.secrets.util.RxEventBus;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import rx.Single;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class TagContentPresenterTest {

    @Mock TagContentMvpView mMockTagContentMvpView;
    @Mock DataManager mMockDataManager;
    @Mock ConnectivityHelper mMockConnectivityHelper;
    private TagContentPresenter mTagContentPresenter;
    private RxEventBus mEventBus;

    @Rule
    public final RxSchedulersOverrideRule mOverrideSchedulersRule = new RxSchedulersOverrideRule();

    @Before
    public void setUp() {
        mEventBus = new RxEventBus();
        ContentRefreshHelper contentRefreshHelper = new ContentRefreshHelper(mEventBus);
        mTagContentPresenter = new TagContentPresenter(mMockDataManager, contentRefreshHelper,
                mMockConnectivityHelper);
        mTagContentPresenter.attachView(mMockTagContentMvpView);
    }

    @After
    public void tearDown() {
        mTagContentPresenter.detachView();
    }

    @Test
    public void getContentByTagSuccessful() {
        List<Article> articles = TestDataFactory.makeArticleList(3);
        stubDataManagerGetArticlesByTag(Single.just(articles));
        String tagId = TestDataFactory.randomUuid();

        mTagContentPresenter.getContentByTag(tagId, Content.Type.ARTICLE, false, null);

        verify(mMockTagContentMvpView).showProgress(true);
        verify(mMockTagContentMvpView).showContent(articles);
        verify(mMockTagContentMvpView).showProgress(false);

        verify(mMockTagContentMvpView, never()).showError();
        verify(mMockTagContentMvpView, never()).showEmptyContent();
    }

    @Test
    public void getContentByTagFailure() {
        stubDataManagerGetArticlesByTag(Single.<List<Article>>error(new RuntimeException()));
        String tagId = TestDataFactory.randomUuid();

        mTagContentPresenter.getContentByTag(tagId, Content.Type.ARTICLE, false, null);

        verify(mMockTagContentMvpView).showProgress(true);
        verify(mMockTagContentMvpView).showError();
        verify(mMockTagContentMvpView).showProgress(false);

        verify(mMockTagContentMvpView, never()).showContent(ArgumentMatchers.<Content>anyList());
        verify(mMockTagContentMvpView, never()).showEmptyContent();
    }

    @Test
    public void getContentByTagShowsEmptyScreen() {
        List<Article> articles = TestDataFactory.makeArticleList(0);
        stubDataManagerGetArticlesByTag(Single.just(articles));
        String tagId = TestDataFactory.randomUuid();

        mTagContentPresenter.getContentByTag(tagId, Content.Type.ARTICLE, false, null);

        verify(mMockTagContentMvpView).showProgress(true);
        verify(mMockTagContentMvpView).showEmptyContent();
        verify(mMockTagContentMvpView).showProgress(false);
        verify(mMockTagContentMvpView).setSortButtonVisibility(false);

        verify(mMockTagContentMvpView, never()).showError();
        verify(mMockTagContentMvpView, never()).showContent(articles);
    }

    @Test
    public void getContentByTagShowsOfflineView() {
        stubDataManagerGetArticlesByTag(Single.<List<Article>>error(new IOException()));
        when(mMockConnectivityHelper.isNetworkConnected()).thenReturn(false);

        String tagId = TestDataFactory.randomUuid();
        mTagContentPresenter.getContentByTag(tagId, Content.Type.ARTICLE, false, null);

        verify(mMockTagContentMvpView, never()).showError();
        verify(mMockTagContentMvpView, never()).showEmptyContent();
        verify(mMockTagContentMvpView).showOfflineView();
    }

    @Test
    public void getContentByTagGetsArticlesIfTypeIsArticle() {
        stubDataManagerGetArticlesByTag(Single.just(TestDataFactory.makeArticleList(3)));
        String tagId = TestDataFactory.randomUuid();
        SortBy sortBy = SortBy.DATE;

        mTagContentPresenter.getContentByTag(tagId, Content.Type.ARTICLE, false, sortBy);

        verify(mMockDataManager).getArticlesByTag(eq(tagId), anyString(), eq(sortBy));
    }

    @Test
    public void getContentByTagGetsExternalsIfTypeIsExternal() {
        when(mMockDataManager.getExternalsByTag(anyString(), anyString(), anyInt(),
                any(SortBy.class)))
                .thenReturn(Single.just(TestDataFactory.makeExternalList(3)));
        String tagId = TestDataFactory.randomUuid();
        SortBy sortBy = SortBy.DATE;

        mTagContentPresenter.getContentByTag(tagId, Content.Type.EXTERNAL, false, sortBy);

        verify(mMockDataManager).getExternalsByTag(eq(tagId), anyString(), anyInt(), eq(sortBy));
    }

    @Test
    public void getContentByTagGetsVideosIfTypeIsVideo() {
        when(mMockDataManager.getVideosByTag(anyString(), anyString(), anyInt(), any(SortBy.class)))
                .thenReturn(Single.just(TestDataFactory.makeVideoList(3)));
        String tagId = TestDataFactory.randomUuid();
        SortBy sortBy = SortBy.DATE;

        mTagContentPresenter.getContentByTag(tagId, Content.Type.VIDEO, false, sortBy);

        verify(mMockDataManager).getVideosByTag(eq(tagId), anyString(), anyInt(), eq(sortBy));
    }

    @Test
    public void getUserLanguageLtrSuccessful() {
        stubDataManagerGetLanguage(Single.just("en"));

        mTagContentPresenter.getUserLanguage();

        verify(mMockTagContentMvpView).setAsRtlLayout(false);
    }

    @Test
    public void getUserLanguageRtlSuccessful() {
        stubDataManagerGetLanguage(Single.just("ar"));

        mTagContentPresenter.getUserLanguage();

        verify(mMockTagContentMvpView).setAsRtlLayout(true);
    }

    @Test
    public void receivingSignedInEventRefreshesContent() {
        checkContentRefreshesWhenReceivingEvent(new BusEvent.UserSignedIn(
                TestDataFactory.makeUser("jemma"),
                TestDataFactory.makeUserSettings()));
    }

    @Test
    public void receivingSignedOutEventRefreshesContent() {
        checkContentRefreshesWhenReceivingEvent(new BusEvent.UserSignedOut());
    }

    @Test
    public void receivingLanguageUpdatedEventRefreshesContent() {
        checkContentRefreshesWhenReceivingEvent(new BusEvent.LanguageUpdated());
    }

    @Test
    public void onSortButtonClickedShowsSortDialogWithSignInFlag() {
        stubDataManagerIsUserSignedIn(true);

        mTagContentPresenter.onSortButtonClicked();

        verify(mMockTagContentMvpView).showSortDialog(true, null);
    }

    @Test
    public void onSortButtonClickedShowsSortDialogWithSignedOutFlag() {
        stubDataManagerIsUserSignedIn(false);

        mTagContentPresenter.onSortButtonClicked();

        verify(mMockTagContentMvpView).showSortDialog(false, null);
    }

    @Test
    public void onSortButtonClickedShowsSortDialogWithPreviouslySelectedSortOption() {
        stubDataManagerIsUserSignedIn(false);
        stubDataManagerGetArticlesByTag(Single.just(Collections.<Article>emptyList()));

        mTagContentPresenter.getContentByTag(TestDataFactory.randomUuid(),
                Content.Type.ARTICLE, false, SortBy.TYPE);
        mTagContentPresenter.onSortButtonClicked();

        verify(mMockTagContentMvpView).showSortDialog(false, SortBy.TYPE);
    }

    @Test
    public void getContentByTagShowsSortActionBarItem() {
        List<Article> articles = TestDataFactory.makeArticleList(3);
        stubDataManagerGetArticlesByTag(Single.just(articles));
        String tagId = TestDataFactory.randomUuid();

        mTagContentPresenter.getContentByTag(tagId, Content.Type.ARTICLE, false, null);

        verify(mMockTagContentMvpView).setSortButtonVisibility(true);
    }

    @Test
    public void getContentByTagErrorHidesSortActionBarItem() {
        stubDataManagerGetArticlesByTag(Single.<List<Article>>error(new RuntimeException()));
        String tagId = TestDataFactory.randomUuid();

        mTagContentPresenter.getContentByTag(tagId, Content.Type.ARTICLE, false, null);

        verify(mMockTagContentMvpView).setSortButtonVisibility(false);
    }

    @Test
    public void getContentByTagUsesCachedResult() {
        List<Article> articles = TestDataFactory.makeArticleList(3);
        stubDataManagerGetArticlesByTag(Single.just(articles));
        String tagId = TestDataFactory.randomUuid();

        mTagContentPresenter.getContentByTag(tagId, Content.Type.ARTICLE, false, null);
        // This call should return the previous result and don't call the DataManager again.
        mTagContentPresenter.getContentByTag(tagId, Content.Type.ARTICLE, true, null);

        verify(mMockDataManager, times(1))
                .getArticlesByTag(eq(tagId), anyString(), Mockito.nullable(SortBy.class));
        verify(mMockTagContentMvpView, times(2)).showContent(articles);
    }

    /***** Helper methods *****/

    private void stubDataManagerIsUserSignedIn(boolean isSignedIn) {
        when(mMockDataManager.isUserSignedIn())
                .thenReturn(Single.just(isSignedIn));
    }

    private void stubDataManagerGetArticlesByTag(Single<List<Article>> single) {
        when(mMockDataManager.getArticlesByTag(anyString(),
                                               anyString(),
                                               Mockito.nullable(SortBy.class)))
                .thenReturn(single);
    }

    private void stubDataManagerGetLanguage(Single<String> single) {
        when(mMockDataManager.getLanguage())
                .thenReturn(single);
    }

    private void checkContentRefreshesWhenReceivingEvent(Object event) {
        List<Article> articles = TestDataFactory.makeArticleList(3);
        stubDataManagerGetArticlesByTag(Single.just(articles));
        mTagContentPresenter.mTagId = TestDataFactory.randomUuid();
        mTagContentPresenter.mContentType = Content.Type.ARTICLE;
        mEventBus.post(event);

        verify(mMockTagContentMvpView).showProgress(true);
        verify(mMockTagContentMvpView).showContent(articles);
        verify(mMockTagContentMvpView).showProgress(false);

        verify(mMockTagContentMvpView, never()).showError();
    }

}