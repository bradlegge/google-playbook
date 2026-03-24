package com.google.android.apps.secrets.ui.guide;

import com.google.android.apps.secrets.data.DataManager;
import com.google.android.apps.secrets.data.model.TopGuide;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.RxSchedulersOverrideRule;
import com.google.android.apps.secrets.util.ConnectivityHelper;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.List;

import rx.Single;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class GuidePresenterTest {

    @Mock GuideMvpView mMockGuideMvpView;
    @Mock DataManager mMockDataManager;
    @Mock ConnectivityHelper mMockConnectivityHelper;
    private GuidePresenter mGuidePresenter;

    @Rule
    public final RxSchedulersOverrideRule mOverrideSchedulersRule = new RxSchedulersOverrideRule();

    @Before
    public void setUp() {
        mGuidePresenter = new GuidePresenter(mMockDataManager, mMockConnectivityHelper);
        mGuidePresenter.attachView(mMockGuideMvpView);
    }

    @After
    public void detachView() {
        mGuidePresenter.detachView();
    }

    @Test
    public void getTopGuidesSuccessful() {
        List<TopGuide> topGuides = TestDataFactory.makeTopGuides(3);
        stubDataManagerGetTopGuides(Single.just(topGuides));
        stubDataManagerGetLanguage(Single.just("en"));
        mGuidePresenter.getTopGuides(false);
        verify(mMockGuideMvpView).showProgress(true);
        verify(mMockGuideMvpView).showFeaturedContentCards(topGuides, false);
        verify(mMockGuideMvpView).showProgress(false);
    }

    @Test
    public void getTopGuidesFailure() {
        stubDataManagerGetTopGuides(Single.<List<TopGuide>>error(new RuntimeException()));
        mGuidePresenter.getTopGuides(false);

        verify(mMockGuideMvpView).showProgress(true);
        verify(mMockGuideMvpView).showError();
        verify(mMockGuideMvpView).showProgress(false);
    }

    @Test
    public void getTopGuidesShowsOfflineView() {
        stubDataManagerGetTopGuides(Single.<List<TopGuide>>error(new IOException()));
        when(mMockConnectivityHelper.isNetworkConnected()).thenReturn(false);
        mGuidePresenter.getTopGuides(false);

        verify(mMockGuideMvpView).showOfflineView();
        verify(mMockGuideMvpView, never()).showError();
    }

    @Test
    public void getTopGuidesUsesCachedResult() {
        List<TopGuide> topGuides = TestDataFactory.makeTopGuides(3);
        stubDataManagerGetTopGuides(Single.just(topGuides));
        stubDataManagerGetLanguage(Single.just("en"));

        mGuidePresenter.getTopGuides(false);
        // This call should return the previous result and don't call the DataManager again.
        mGuidePresenter.getTopGuides(true);

        verify(mMockDataManager, times(1)).getTopGuides(anyString(), anyInt());
        verify(mMockGuideMvpView, times(2)).showFeaturedContentCards(topGuides, false);
    }

    private void stubDataManagerGetTopGuides(Single<List<TopGuide>> single) {
        when(mMockDataManager.getTopGuides(anyString(), anyInt()))
                .thenReturn(single);
    }

    private void stubDataManagerGetLanguage(Single<String> single) {
        when(mMockDataManager.getLanguage())
                .thenReturn(single);
    }

}
