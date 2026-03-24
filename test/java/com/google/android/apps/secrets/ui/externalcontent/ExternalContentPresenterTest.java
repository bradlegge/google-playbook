package com.google.android.apps.secrets.ui.externalcontent;

import com.google.android.apps.secrets.R;
import com.google.android.apps.secrets.data.DataManager;
import com.google.android.apps.secrets.data.model.Content;
import com.google.android.apps.secrets.data.model.External;
import com.google.android.apps.secrets.data.model.SortBy;
import com.google.android.apps.secrets.data.model.Tag;
import com.google.android.apps.secrets.data.model.Video;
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

import static com.google.android.apps.secrets.ui.externalcontent.ExternalContentPresenter.INITIAL_PAGESIZE;
import static com.google.android.apps.secrets.ui.externalcontent.ExternalContentPresenter.PAGESIZE;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ExternalContentPresenterTest {

    private static final String LATEST_POSTS = "Latest posts";
    private static final String LATEST_VIDEOS = "Latest videos";

    @Mock ExternalContentMvpView mMockExternalContentMvpView;
    @Mock DataManager mMockDataManager;
    @Mock ConnectivityHelper mMockConnectivityHelper;
    private ExternalContentPresenter mExternalContentPresenter;

    @Rule
    public final RxSchedulersOverrideRule mOverrideSchedulersRule = new RxSchedulersOverrideRule();

    @Before
    public void setUp() {
        mExternalContentPresenter = new ExternalContentPresenter(mMockDataManager,
                mMockConnectivityHelper);
        mExternalContentPresenter.attachView(mMockExternalContentMvpView);
    }

    @After
    public void detachView() {
        mExternalContentPresenter.detachView();
    }

    @Test
    public void loadAllExternalContentSuccessful() {
        List<External> externals = TestDataFactory.makeExternalList(5);
        stubDataManagerGetAllExternalContent(Single.just(externals));
        stubExternalContentFragmentFindAllContentTitle(Content.Type.EXTERNAL);

        mExternalContentPresenter.getAllContent(Content.Type.EXTERNAL, false, null);

        verify(mMockExternalContentMvpView).showContentProgress(true);
        verify(mMockExternalContentMvpView).showContent(
                LATEST_POSTS, externals, null, false, false);
        verify(mMockExternalContentMvpView).showContentProgress(false);

        verify(mMockExternalContentMvpView, never()).showContentError(anyInt());
    }

    @Test
    public void loadAllVideoContentSuccessful() {
        List<Video> videos = TestDataFactory.makeVideoList(5);
        stubDataManagerGetAllVideoContent(Single.just(videos));
        stubExternalContentFragmentFindAllContentTitle(Content.Type.VIDEO);

        mExternalContentPresenter.getAllContent(Content.Type.VIDEO, false, null);

        verify(mMockExternalContentMvpView).showContentProgress(true);
        verify(mMockExternalContentMvpView).showContent(LATEST_VIDEOS, videos, null, false, false);
        verify(mMockExternalContentMvpView).showContentProgress(false);

        verify(mMockExternalContentMvpView, never()).showContentError(anyInt());
    }

    @Test
    public void loadAllVideoNoMoreDataAvailableSuccessful() {
        List<Video> videos =
                TestDataFactory.makeVideoList(INITIAL_PAGESIZE);
        stubDataManagerGetAllVideoContent(Single.just(videos));
        stubExternalContentFragmentFindAllContentTitle(Content.Type.VIDEO);

        mExternalContentPresenter.getAllContent(Content.Type.VIDEO, false, null);

        verify(mMockExternalContentMvpView).showContentProgress(true);
        verify(mMockExternalContentMvpView).showContent(LATEST_VIDEOS, videos, null, false, false);
        verify(mMockExternalContentMvpView).showContentProgress(false);

        verify(mMockExternalContentMvpView, never()).showContentError(anyInt());
        verify(mMockExternalContentMvpView, never()).showEmptyContent();
        verify(mMockExternalContentMvpView, never()).showMoreContent(
                ArgumentMatchers.<Content>anyList(), anyBoolean());
        verify(mMockExternalContentMvpView, never()).showMoreContentProgress(anyBoolean());
    }

    @Test
    public void loadAllVideoOneMoreItemAvailableSuccessful() {
        List<Video> videos =
                TestDataFactory.makeVideoList(INITIAL_PAGESIZE + 1);
        stubDataManagerGetAllVideoContent(Single.just(videos));
        stubExternalContentFragmentFindAllContentTitle(Content.Type.VIDEO);

        mExternalContentPresenter.getAllContent(Content.Type.VIDEO, false, null);

        verify(mMockExternalContentMvpView).showContentProgress(true);
        verify(mMockExternalContentMvpView).showContent(LATEST_VIDEOS,
                videos.subList(0, INITIAL_PAGESIZE), null, true, false);
        verify(mMockExternalContentMvpView).showContentProgress(false);

        verify(mMockExternalContentMvpView, never()).showContentError(anyInt());
        verify(mMockExternalContentMvpView, never()).showEmptyContent();
        verify(mMockExternalContentMvpView, never()).showMoreContent(
                ArgumentMatchers.<Content>anyList(), anyBoolean());
        verify(mMockExternalContentMvpView, never()).showMoreContentProgress(anyBoolean());
    }

    @Test
    public void loadAllVideoTwoPagesAvailableSuccessful() {
        List<Video> videos =
                TestDataFactory.makeVideoList(INITIAL_PAGESIZE + PAGESIZE);

        // Initial page
        when(mMockDataManager.getAllVideoContent(
                anyString(), eq(0), eq(INITIAL_PAGESIZE + 1), Mockito.nullable(SortBy.class)))
                .thenReturn(Single.just(videos.subList(0, INITIAL_PAGESIZE + 1)));

        // Second page
        when(mMockDataManager.getAllVideoContent(
                anyString(), eq(INITIAL_PAGESIZE), anyInt(), Mockito.nullable(SortBy.class)))
                .thenReturn(Single.just(videos.subList(INITIAL_PAGESIZE, videos.size())));

        stubExternalContentFragmentFindAllContentTitle(Content.Type.VIDEO);

        mExternalContentPresenter.getAllContent(Content.Type.VIDEO, false, null);

        // Get the first page of data
        verify(mMockExternalContentMvpView).showContentProgress(true);
        verify(mMockExternalContentMvpView).showContent(LATEST_VIDEOS,
                videos.subList(0, INITIAL_PAGESIZE), null, true, false);
        verify(mMockExternalContentMvpView).showContentProgress(false);

        // Get the second page of data
        mExternalContentPresenter.getMoreContent();
        verify(mMockExternalContentMvpView).showMoreContentProgress(true);
        verify(mMockExternalContentMvpView).showMoreContent(
                videos.subList(INITIAL_PAGESIZE, INITIAL_PAGESIZE + PAGESIZE), false);
        verify(mMockExternalContentMvpView).showMoreContentProgress(false);

        verify(mMockExternalContentMvpView, never()).showContentError(anyInt());
        verify(mMockExternalContentMvpView, never()).showEmptyContent();
    }

    @Test
    public void loadAllVideoThreePagesAvailableSuccessful() {
        List<Video> videos =
                TestDataFactory.makeVideoList(INITIAL_PAGESIZE + PAGESIZE + 1);

        // Initial page
        when(mMockDataManager.getAllVideoContent(
                anyString(), eq(0), eq(INITIAL_PAGESIZE + 1),
                Mockito.nullable(SortBy.class))).thenReturn(Single.just(
                        videos.subList(0, INITIAL_PAGESIZE + 1)));

        // Second page
        when(mMockDataManager.getAllVideoContent(
                anyString(), eq(INITIAL_PAGESIZE), eq(PAGESIZE + 1),
                Mockito.nullable(SortBy.class))).thenReturn(Single.just(
                        videos.subList(INITIAL_PAGESIZE, INITIAL_PAGESIZE + PAGESIZE + 1)));

        // Subsequent page
        when(mMockDataManager.getAllVideoContent(
                anyString(), eq(INITIAL_PAGESIZE + PAGESIZE), anyInt(),
                Mockito.nullable(SortBy.class))).thenReturn(Single.just(
                        videos.subList(INITIAL_PAGESIZE + PAGESIZE, videos.size())));

        stubExternalContentFragmentFindAllContentTitle(Content.Type.VIDEO);

        mExternalContentPresenter.getAllContent(Content.Type.VIDEO, false, null);

        // Get the first page of data
        verify(mMockExternalContentMvpView).showContentProgress(true);
        verify(mMockExternalContentMvpView).showContent(LATEST_VIDEOS,
                videos.subList(0, INITIAL_PAGESIZE), null, true, false);
        verify(mMockExternalContentMvpView).showContentProgress(false);

        // Get the second page of data
        mExternalContentPresenter.getMoreContent();
        verify(mMockExternalContentMvpView).showMoreContentProgress(true);
        verify(mMockExternalContentMvpView).showMoreContent(
                videos.subList(INITIAL_PAGESIZE, INITIAL_PAGESIZE + PAGESIZE), true);
        verify(mMockExternalContentMvpView).showMoreContentProgress(false);

        // Get the third page of data
        mExternalContentPresenter.getMoreContent();
        verify(mMockExternalContentMvpView, times(2)).showMoreContentProgress(true);
        verify(mMockExternalContentMvpView).showMoreContent(
                videos.subList(INITIAL_PAGESIZE + PAGESIZE, videos.size()), false);
        verify(mMockExternalContentMvpView, times(2)).showMoreContentProgress(false);

        verify(mMockExternalContentMvpView, never()).showContentError(anyInt());
        verify(mMockExternalContentMvpView, never()).showEmptyContent();
    }

    @Test
    public void loadAllContentFailure() {
        stubDataManagerGetAllExternalContent(Single.<List<External>>error(new RuntimeException()));

        mExternalContentPresenter.getAllContent(Content.Type.EXTERNAL, false, null);

        verify(mMockExternalContentMvpView).showContentProgress(true);
        verify(mMockExternalContentMvpView).showContentError(R.string.error_loading_posts);
        verify(mMockExternalContentMvpView).showContentProgress(false);

        verify(mMockExternalContentMvpView, never()).showContent(anyString(),
                ArgumentMatchers.<Content>anyList(), any(SortBy.class), anyBoolean(), anyBoolean());
    }

    @Test
    public void loadAllContentShowsOfflineView() {
        stubDataManagerGetAllExternalContent(Single.<List<External>>error(new IOException()));
        when(mMockConnectivityHelper.isNetworkConnected()).thenReturn(false);

        mExternalContentPresenter.getAllContent(Content.Type.EXTERNAL, false, null);

        verify(mMockExternalContentMvpView, never()).showContentError(anyInt());
        verify(mMockExternalContentMvpView).showOfflineView();
    }

    @Test
    public void getContentByTopicSuccessful() {
        List<External> externals = TestDataFactory.makeExternalList(3);
        stubDataManagerGetExternalsByTag(Single.just(externals));
        Tag topic = TestDataFactory.makeTag();

        mExternalContentPresenter.getContentByTopic(topic, Content.Type.EXTERNAL, false, null);

        verify(mMockExternalContentMvpView).showContentProgress(true);
        verify(mMockExternalContentMvpView).showContent(topic.title, externals, null, false, false);
        verify(mMockExternalContentMvpView).showContentProgress(false);

        verify(mMockExternalContentMvpView, never()).showContentError(anyInt());
    }

    @Test
    public void getContentByTopicNoMoreDataSuccessful() {
        List<External> externals = TestDataFactory.makeExternalList(INITIAL_PAGESIZE);
        stubDataManagerGetExternalsByTag(Single.just(externals));
        Tag topic = TestDataFactory.makeTag();

        mExternalContentPresenter.getContentByTopic(topic, Content.Type.EXTERNAL, false, null);

        verify(mMockExternalContentMvpView).showContentProgress(true);
        verify(mMockExternalContentMvpView).showContent(topic.title, externals, null, false, false);
        verify(mMockExternalContentMvpView).showContentProgress(false);

        verify(mMockExternalContentMvpView, never()).showContentError(anyInt());
    }

    @Test
    public void getContentByTopicOneMoreItemSuccessful() {
        List<External> externals = TestDataFactory.makeExternalList(INITIAL_PAGESIZE + 1);
        stubDataManagerGetExternalsByTag(Single.just(externals));
        Tag topic = TestDataFactory.makeTag();

        mExternalContentPresenter.getContentByTopic(topic, Content.Type.EXTERNAL, false, null);

        verify(mMockExternalContentMvpView).showContentProgress(true);
        verify(mMockExternalContentMvpView).showContent(topic.title,
                externals.subList(0, INITIAL_PAGESIZE), null, true, false);
        verify(mMockExternalContentMvpView).showContentProgress(false);

        verify(mMockExternalContentMvpView, never()).showContentError(anyInt());
    }

    @Test
    public void getContentByTopicTwoPagesSuccessful() {
        List<External> externals = TestDataFactory.makeExternalList(INITIAL_PAGESIZE + PAGESIZE);
        stubDataManagerGetExternalsByTag(Single.just(externals));
        Tag topic = TestDataFactory.makeTag();

        // Initial page
        when(mMockDataManager.getExternalsByTag(anyString(), anyString(), eq(0),
                eq(INITIAL_PAGESIZE + 1), Mockito.nullable(SortBy.class)))
                .thenReturn(Single.just(externals.subList(0, INITIAL_PAGESIZE + 1)));

        // Second page
        when(mMockDataManager.getExternalsByTag(anyString(), anyString(), eq(INITIAL_PAGESIZE),
                anyInt(), Mockito.nullable(SortBy.class)))
                .thenReturn(Single.just(externals.subList(INITIAL_PAGESIZE, externals.size())));

        // Get the first page of data
        mExternalContentPresenter.getContentByTopic(topic, Content.Type.EXTERNAL, false, null);

        verify(mMockExternalContentMvpView).showContentProgress(true);
        verify(mMockExternalContentMvpView).showContent(topic.title,
                externals.subList(0, INITIAL_PAGESIZE), null, true, false);
        verify(mMockExternalContentMvpView).showContentProgress(false);

        // Get the second page of data
        mExternalContentPresenter.getMoreContent();
        verify(mMockExternalContentMvpView).showMoreContentProgress(true);
        verify(mMockExternalContentMvpView).showMoreContent(
                externals.subList(INITIAL_PAGESIZE, INITIAL_PAGESIZE + PAGESIZE), false);
        verify(mMockExternalContentMvpView).showMoreContentProgress(false);

        verify(mMockExternalContentMvpView, never()).showContentError(anyInt());
    }

    @Test
    public void getContentByTopicThreePagesSuccessful() {
        List<External> externals =
                TestDataFactory.makeExternalList(INITIAL_PAGESIZE + PAGESIZE + 1);
        stubDataManagerGetExternalsByTag(Single.just(externals));
        Tag topic = TestDataFactory.makeTag();

        // Initial page
        when(mMockDataManager.getExternalsByTag(anyString(), anyString(), eq(0),
                eq(INITIAL_PAGESIZE + 1), Mockito.nullable(SortBy.class)))
                .thenReturn(Single.just(externals.subList(0, INITIAL_PAGESIZE + 1)));

        // Second page
        when(mMockDataManager.getExternalsByTag(anyString(), anyString(), eq(INITIAL_PAGESIZE),
                anyInt(), Mockito.nullable(SortBy.class)))
                .thenReturn(Single.just(externals.subList(INITIAL_PAGESIZE, externals.size())));

        // Subsequent page
        when(mMockDataManager.getExternalsByTag(anyString(), anyString(),
                eq(INITIAL_PAGESIZE + PAGESIZE), anyInt(),
                Mockito.nullable(SortBy.class))).thenReturn(Single.just(
                externals.subList(INITIAL_PAGESIZE + PAGESIZE, externals.size())));

        // Get the first page of data
        mExternalContentPresenter.getContentByTopic(topic, Content.Type.EXTERNAL, false, null);

        verify(mMockExternalContentMvpView).showContentProgress(true);
        verify(mMockExternalContentMvpView).showContent(topic.title,
                externals.subList(0, INITIAL_PAGESIZE), null, true, false);
        verify(mMockExternalContentMvpView).showContentProgress(false);

        // Get the second page of data
        mExternalContentPresenter.getMoreContent();
        verify(mMockExternalContentMvpView).showMoreContentProgress(true);
        verify(mMockExternalContentMvpView).showMoreContent(
                externals.subList(INITIAL_PAGESIZE, INITIAL_PAGESIZE + PAGESIZE), true);
        verify(mMockExternalContentMvpView).showMoreContentProgress(false);

        // Get the third page of data
        mExternalContentPresenter.getMoreContent();
        verify(mMockExternalContentMvpView, times(2)).showMoreContentProgress(true);
        verify(mMockExternalContentMvpView).showMoreContent(
                externals.subList(INITIAL_PAGESIZE + PAGESIZE, externals.size()), false);
        verify(mMockExternalContentMvpView, times(2)).showMoreContentProgress(false);

        verify(mMockExternalContentMvpView, never()).showContentError(anyInt());
    }

    @Test
    public void getPostsContentByTopicFailure() {
        stubDataManagerGetExternalsByTag(Single.<List<External>>error(new RuntimeException()));
        Tag topic = TestDataFactory.makeTag();

        mExternalContentPresenter.getContentByTopic(topic, Content.Type.EXTERNAL, false, null);

        verify(mMockExternalContentMvpView).showContentProgress(true);
        verify(mMockExternalContentMvpView).showContentError(R.string.error_loading_posts);
        verify(mMockExternalContentMvpView).showContentProgress(false);

        verify(mMockExternalContentMvpView, never()).showContent(anyString(),
                ArgumentMatchers.<Content>anyList(), any(SortBy.class), anyBoolean(), anyBoolean());
    }

    @Test
    public void getVideosContentByTopicFailure() {
        stubDataManagerGetVideosByTag(Single.<List<Video>>error(new RuntimeException()));
        Tag topic = TestDataFactory.makeTag();

        mExternalContentPresenter.getContentByTopic(topic, Content.Type.VIDEO, false, null);

        verify(mMockExternalContentMvpView).showContentProgress(true);
        verify(mMockExternalContentMvpView).showContentError(R.string.error_loading_videos);
        verify(mMockExternalContentMvpView).showContentProgress(false);

        verify(mMockExternalContentMvpView, never()).showContent(anyString(),
                ArgumentMatchers.<Content>anyList(), any(SortBy.class), anyBoolean(), anyBoolean());
    }

    @Test
    public void getContentByTopicShowsOfflineView() {
        stubDataManagerGetExternalsByTag(Single.<List<External>>error(new IOException()));
        when(mMockConnectivityHelper.isNetworkConnected()).thenReturn(false);

        Tag topic = TestDataFactory.makeTag();
        mExternalContentPresenter.getContentByTopic(topic, Content.Type.EXTERNAL, false, null);

        verify(mMockExternalContentMvpView, never()).showContentError(anyInt());
        verify(mMockExternalContentMvpView).showOfflineView();
    }

    @Test
    public void getContentByTopicGetsExternalsIfTypeIsExternal() {
        stubDataManagerGetExternalsByTag(Single.just(TestDataFactory.makeExternalList(3)));
        Tag topic = TestDataFactory.makeTag();
        SortBy sortBy = SortBy.DATE;

        mExternalContentPresenter.getContentByTopic(topic, Content.Type.EXTERNAL, false, sortBy);

        verify(mMockDataManager).getExternalsByTag(eq(topic.id), anyString(), anyInt(), anyInt(),
                eq(sortBy));
    }

    @Test
    public void getContentByTopicGetsVideosIfTypeIsVideo() {
        stubDataManagerGetVideosByTag(Single.just(TestDataFactory.makeVideoList(3)));
        Tag topic = TestDataFactory.makeTag();
        SortBy sortBy = SortBy.DATE;

        mExternalContentPresenter.getContentByTopic(topic, Content.Type.VIDEO, false, sortBy);

        verify(mMockDataManager).getVideosByTag(eq(topic.id), anyString(), anyInt(), anyInt(),
                eq(sortBy));
    }

    @Test
    public void onSortButtonClickedShowsSortDialogWithSignInFlag() {
        stubDataManagerIsUserSignedIn(true);

        mExternalContentPresenter.onSortButtonClicked(null);

        verify(mMockExternalContentMvpView).showSortDialog(true, null);
    }

    @Test
    public void onSortButtonClickedShowsSortDialogWithSignedOutFlag() {
        stubDataManagerIsUserSignedIn(false);

        mExternalContentPresenter.onSortButtonClicked(null);

        verify(mMockExternalContentMvpView).showSortDialog(false, null);
    }

    @Test
    public void onSortButtonClickedShowsSortDialogWithPreviouslySelectedSortOption() {
        stubDataManagerIsUserSignedIn(false);
        stubDataManagerGetExternalsByTag(Single.just(Collections.<External>emptyList()));

        Tag topic = TestDataFactory.makeTag();

        mExternalContentPresenter.getContentByTopic(topic,
                Content.Type.EXTERNAL, false, SortBy.POPULAR);
        mExternalContentPresenter.onSortButtonClicked(SortBy.POPULAR);

        verify(mMockExternalContentMvpView).showSortDialog(false, SortBy.POPULAR);
    }

    /***** Helper methods *****/

    private void stubDataManagerGetAllExternalContent(Single<List<External>> single) {
        when(mMockDataManager.getAllExternalContent(
                anyString(), anyInt(), anyInt(),
                Mockito.nullable(SortBy.class))).thenReturn(single);
    }

    private void stubDataManagerGetAllVideoContent(Single<List<Video>> single) {
        when(mMockDataManager.getAllVideoContent(
                anyString(), anyInt(), anyInt(),
                Mockito.nullable(SortBy.class))).thenReturn(single);
    }

    private void stubDataManagerGetExternalsByTag(Single<List<External>> single) {
        when(mMockDataManager.getExternalsByTag(anyString(),
                anyString(), anyInt(), anyInt(),
                Mockito.nullable(SortBy.class)))
                .thenReturn(single);
    }

    private void stubDataManagerGetVideosByTag(Single<List<Video>> single) {
        when(mMockDataManager.getVideosByTag(anyString(),
                anyString(), anyInt(), anyInt(),
                Mockito.nullable(SortBy.class)))
                .thenReturn(single);
    }

    private void stubDataManagerIsUserSignedIn(boolean isSignedIn) {
        when(mMockDataManager.isUserSignedIn())
                .thenReturn(Single.just(isSignedIn));
    }

    private void stubExternalContentFragmentFindAllContentTitle(Content.Type type) {
        when(mMockExternalContentMvpView.findAllContentTitle(any(Content.Type.class)))
                .thenReturn(type == Content.Type.EXTERNAL ? LATEST_POSTS : LATEST_VIDEOS);
    }
}
