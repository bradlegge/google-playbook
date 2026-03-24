package com.google.android.apps.secrets.ui.tag;

import com.google.android.apps.secrets.data.DataManager;
import com.google.android.apps.secrets.data.model.Tag;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.RxSchedulersOverrideRule;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import rx.Single;

import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class TagPresenterTest {

    @Mock DataManager mMockDataManager;
    @Mock TagMvpView mMockTagMvpView;
    private TagPresenter mTagPresenter;

    @Rule
    public final RxSchedulersOverrideRule mOverrideSchedulersRule = new RxSchedulersOverrideRule();

    @Before
    public void setUp() {
        mTagPresenter = new TagPresenter(mMockDataManager);
        mTagPresenter.attachView(mMockTagMvpView);
    }

    @After
    public void tearDown() {
        mTagPresenter.detachView();
    }

    @Test
    public void getTagSuccessful() {
        Tag tag = TestDataFactory.makeTag();
        when(mMockDataManager.getTag(anyString(), anyString()))
                .thenReturn(Single.just(tag));

        mTagPresenter.getTag(tag.id);

        verify(mMockTagMvpView).showTag(tag);
    }

    @Test
    public void getTagFails() {
        Tag tag = TestDataFactory.makeTag();
        when(mMockDataManager.getTag(anyString(), anyString()))
                .thenReturn(Single.<Tag>error(new RuntimeException()));

        mTagPresenter.getTag(tag.id);

        verify(mMockTagMvpView, never()).showTag(tag);
    }

}