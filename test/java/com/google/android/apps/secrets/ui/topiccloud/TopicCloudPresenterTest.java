package com.google.android.apps.secrets.ui.topiccloud;

import com.google.android.apps.secrets.data.DataManager;
import com.google.android.apps.secrets.data.model.SelectableTag;
import com.google.android.apps.secrets.data.model.Tag;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.RxSchedulersOverrideRule;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import rx.Single;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class TopicCloudPresenterTest {

    @Mock DataManager mMockDataManager;
    @Mock TopicCloudMvpView mMockTopicCloudMvpView;
    private TopicCloudPresenter mTopicCloudPresenter;

    @Rule
    public final RxSchedulersOverrideRule mOverrideSchedulersRule = new RxSchedulersOverrideRule();

    @Before
    public void setUp() {
        mTopicCloudPresenter = new TopicCloudPresenter(mMockDataManager);
        mTopicCloudPresenter.attachView(mMockTopicCloudMvpView);
    }

    @After
    public void detachView() {
        mTopicCloudPresenter.detachView();
    }

    @Test
    public void getTopicsSuccessfulWithSelectableTagsReturned() {
        List<SelectableTag> tags = TestDataFactory.makeSelectableTagList(5);
        stubDataManagerGetTags(Single.<List<? extends Tag>>just(tags));

        mTopicCloudPresenter.getTopics();

        verify(mMockTopicCloudMvpView).showTopicsProgress(true);
        verify(mMockTopicCloudMvpView).showTopics(tags);
        verify(mMockTopicCloudMvpView).showTopicsProgress(false);

        verify(mMockTopicCloudMvpView, never()).showGetTopicsError();
    }

    @Test
    public void getTopicsSuccessfulWithNonSelectableTagsReturned() {
        List<Tag> tags = TestDataFactory.makeTagList(5);
        stubDataManagerGetTags(Single.<List<? extends Tag>>just(tags));

        mTopicCloudPresenter.getTopics();

        verify(mMockTopicCloudMvpView).showTopicsProgress(true);
        verify(mMockTopicCloudMvpView).showTopics(ArgumentMatchers.<SelectableTag>anyList());
        verify(mMockTopicCloudMvpView).showTopicsProgress(false);

        verify(mMockTopicCloudMvpView, never()).showGetTopicsError();
    }

    @Test
    public void getTopicsFails() {
        stubDataManagerGetTags(Single.<List<? extends Tag>>error(new RuntimeException()));

        mTopicCloudPresenter.getTopics();

        verify(mMockTopicCloudMvpView).showTopicsProgress(true);
        verify(mMockTopicCloudMvpView).showGetTopicsError();
        verify(mMockTopicCloudMvpView).showTopicsProgress(false);

        verify(mMockTopicCloudMvpView, never())
                .showTopics(ArgumentMatchers.<SelectableTag>anyList());
    }

    private void stubDataManagerGetTags(Single<List<? extends Tag>> single) {
        when(mMockDataManager.getAllTags(anyString())).thenReturn(single);
    }
}
