package com.google.android.apps.secrets.ui.tag;

import com.google.android.apps.secrets.data.DataManager;
import com.google.android.apps.secrets.data.model.SortBy;
import com.google.android.apps.secrets.data.model.article.Article;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.RxSchedulersOverrideRule;
import com.google.android.apps.secrets.util.ConnectivityHelper;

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

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class GuideTagPresenterTest {

    @Mock GuideTagMvpView mMockGuideTagMvpView;
    @Mock DataManager mMockDataManager;
    @Mock ConnectivityHelper mMockConnectivityHelper;
    private GuideTagPresenter mGuideTagPresenter;

    @Rule
    public final RxSchedulersOverrideRule mOverrideSchedulersRule = new RxSchedulersOverrideRule();

    @Before
    public void setUp() {
        mGuideTagPresenter = new GuideTagPresenter(mMockDataManager,
                mMockConnectivityHelper);
        mGuideTagPresenter.attachView(mMockGuideTagMvpView);
    }

    @After
    public void tearDown() {
        mGuideTagPresenter.detachView();
    }

    @Test
    public void getNativeContentByTagSuccessful() {
        List<Article> articles = TestDataFactory.makeArticleList(3);
        stubDataManagerGetArticlesByTag(Single.just(articles));
        stubDataManagerGetLanguage(Single.just("en"));
        String tagId = TestDataFactory.randomUuid();

        mGuideTagPresenter.getNativeContentByTag(tagId, false, null);

        verify(mMockGuideTagMvpView).showProgress(true);
        verify(mMockGuideTagMvpView).setSortButtonVisibility(true);
        verify(mMockGuideTagMvpView).showContent(articles, false);
        verify(mMockGuideTagMvpView).showProgress(false);

        verify(mMockGuideTagMvpView, never()).showError();
        verify(mMockGuideTagMvpView, never()).showEmptyContent();
    }

    @Test
    public void getNativeContentByTagFailure() {
        stubDataManagerGetArticlesByTag(Single.<List<Article>>error(new RuntimeException()));
        String tagId = TestDataFactory.randomUuid();

        mGuideTagPresenter.getNativeContentByTag(tagId, false, null);

        verify(mMockGuideTagMvpView).showProgress(true);
        verify(mMockGuideTagMvpView).showError();
        verify(mMockGuideTagMvpView).showProgress(false);

        verify(mMockGuideTagMvpView, never())
                .showContent(ArgumentMatchers.<Article>anyList(), anyBoolean());
        verify(mMockGuideTagMvpView, never()).showEmptyContent();
    }

    @Test
    public void getNativeContentByTagShowsEmptyScreen() {
        List<Article> articles = TestDataFactory.makeArticleList(0);
        stubDataManagerGetArticlesByTag(Single.just(articles));
        stubDataManagerGetLanguage(Single.just("en"));
        String tagId = TestDataFactory.randomUuid();

        mGuideTagPresenter.getNativeContentByTag(tagId, false, null);

        verify(mMockGuideTagMvpView).showProgress(true);
        verify(mMockGuideTagMvpView).showEmptyContent();
        verify(mMockGuideTagMvpView).showProgress(false);

        verify(mMockGuideTagMvpView, never()).showError();
        verify(mMockGuideTagMvpView, never())
                .showContent(ArgumentMatchers.<Article>anyList(), anyBoolean());
    }

    @Test
    public void getNativeContentByTagShowsOfflineView() {
        stubDataManagerGetArticlesByTag(Single.<List<Article>>error(new IOException()));
        when(mMockConnectivityHelper.isNetworkConnected()).thenReturn(false);
        String tagId = TestDataFactory.randomUuid();

        mGuideTagPresenter.getNativeContentByTag(tagId, false, null);

        verify(mMockGuideTagMvpView).showProgress(true);
        verify(mMockGuideTagMvpView).showOfflineView();
        verify(mMockGuideTagMvpView).showProgress(false);

        verify(mMockGuideTagMvpView, never()).showError();
        verify(mMockGuideTagMvpView, never())
                .showContent(ArgumentMatchers.<Article>anyList(), anyBoolean());
        verify(mMockGuideTagMvpView, never()).showEmptyContent();
    }

    @Test
    public void onSortButtonClickedShowsSortDialogWithSignInFlag() {
        stubDataManagerIsUserSignedIn(true);

        mGuideTagPresenter.onSortButtonClicked();

        verify(mMockGuideTagMvpView).showSortDialog(true, null);
    }

    @Test
    public void onSortButtonClickedShowsSortDialogWithSignedOutFlag() {
        stubDataManagerIsUserSignedIn(false);

        mGuideTagPresenter.onSortButtonClicked();

        verify(mMockGuideTagMvpView).showSortDialog(false, null);
    }

    @Test
    public void onSortButtonClickedShowsSortDialogWithPreviouslySelectedSortOption() {
        stubDataManagerIsUserSignedIn(false);
        stubDataManagerGetArticlesByTag(Single.just(Collections.<Article>emptyList()));

        mGuideTagPresenter.getNativeContentByTag(TestDataFactory.randomUuid(), false, SortBy.TYPE);
        mGuideTagPresenter.onSortButtonClicked();

        verify(mMockGuideTagMvpView).showSortDialog(false, SortBy.TYPE);
    }

    @Test
    public void getNativeContentByTagShowsSortActionBarItem() {
        List<Article> articles = TestDataFactory.makeArticleList(3);
        stubDataManagerGetArticlesByTag(Single.just(articles));
        stubDataManagerGetLanguage(Single.just("en"));
        String tagId = TestDataFactory.randomUuid();

        mGuideTagPresenter.getNativeContentByTag(tagId, false, null);

        verify(mMockGuideTagMvpView).setSortButtonVisibility(true);
    }

    @Test
    public void getNativeContentByTagErrorHidesSortActionBarItem() {
        stubDataManagerGetArticlesByTag(Single.<List<Article>>error(new RuntimeException()));
        String tagId = TestDataFactory.randomUuid();

        mGuideTagPresenter.getNativeContentByTag(tagId, false, null);

        verify(mMockGuideTagMvpView).setSortButtonVisibility(false);
    }

    @Test
    public void getNativeContentByTagUsesCachedResult() {
        List<Article> articles = TestDataFactory.makeArticleList(3);
        stubDataManagerGetArticlesByTag(Single.just(articles));
        stubDataManagerGetLanguage(Single.just("en"));
        String tagId = TestDataFactory.randomUuid();

        mGuideTagPresenter.getNativeContentByTag(tagId, false, null);
        // This call should return the previous result and don't call the DataManager again.
        mGuideTagPresenter.getNativeContentByTag(tagId, true, null);

        verify(mMockDataManager, times(1))
                .getArticlesByTag(eq(tagId), anyString(), Mockito.nullable(SortBy.class));
        verify(mMockGuideTagMvpView, times(2)).showContent(articles, false);
    }

    @Test
    public void isUserSignedInSuccessfulWhenSignedIn() {
        stubDataManagerIsUserSignedIn(true);

        mGuideTagPresenter.isUserSignedIn();

        verify(mMockGuideTagMvpView).showSignedInState();
        verify(mMockGuideTagMvpView, never()).showSignedOutState();
    }

    @Test
    public void isUserSignedInSuccessfulWhenSignedOut() {
        stubDataManagerIsUserSignedIn(false);

        mGuideTagPresenter.isUserSignedIn();

        verify(mMockGuideTagMvpView).showSignedOutState();
        verify(mMockGuideTagMvpView, never()).showSignedInState();
    }

    private void stubDataManagerGetArticlesByTag(Single<List<Article>> single) {
        when(mMockDataManager.getArticlesByTag(anyString(),
                anyString(),
                Mockito.nullable(SortBy.class)))
                .thenReturn(single);
    }

    private void stubDataManagerIsUserSignedIn(boolean isSignedIn) {
        when(mMockDataManager.isUserSignedIn())
                .thenReturn(Single.just(isSignedIn));
    }

    private void stubDataManagerGetLanguage(Single<String> single) {
        when(mMockDataManager.getLanguage())
                .thenReturn(single);
    }
}
