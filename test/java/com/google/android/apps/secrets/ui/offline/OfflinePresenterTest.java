package com.google.android.apps.secrets.ui.offline;

import com.google.android.apps.secrets.data.BusEvent;
import com.google.android.apps.secrets.data.DataManager;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.RxSchedulersOverrideRule;
import com.google.android.apps.secrets.util.RxEventBus;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import rx.Single;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class OfflinePresenterTest {

    @Mock OfflineMvpView mMockOfflineMvpView;
    @Mock DataManager mMockDataManager;
    private OfflinePresenter mOfflinePresenter;
    private RxEventBus mEventBus;

    @Rule
    public final RxSchedulersOverrideRule mOverrideSchedulersRule = new RxSchedulersOverrideRule();

    @Before
    public void setUp() {
        mEventBus = new RxEventBus();
        mOfflinePresenter = new OfflinePresenter(mMockDataManager, mEventBus);
    }

    @Test
    public void attachViewWhenSignedOutHidesSavedButton() {
        when(mMockDataManager.isUserSignedIn()).thenReturn(Single.just(false));
        mOfflinePresenter.attachView(mMockOfflineMvpView);
        verify(mMockOfflineMvpView).showSavedButton(false);
    }

    @Test
    public void attachViewWhenSignedInShowsSavedButton() {
        when(mMockDataManager.isUserSignedIn()).thenReturn(Single.just(true));
        mOfflinePresenter.attachView(mMockOfflineMvpView);
        verify(mMockOfflineMvpView).showSavedButton(true);
    }

    @Test
    public void attachViewWhenSignedOutShowsSignedOutMessage() {
        when(mMockDataManager.isUserSignedIn()).thenReturn(Single.just(false));
        mOfflinePresenter.attachView(mMockOfflineMvpView);
        verify(mMockOfflineMvpView).showSignedOutOfflineMessage();
    }

    @Test
    public void attachViewWhenSignedInShowsSignedInMessage() {
        when(mMockDataManager.isUserSignedIn()).thenReturn(Single.just(true));
        mOfflinePresenter.attachView(mMockOfflineMvpView);
        verify(mMockOfflineMvpView).showSignedInOfflineMessage();
    }

    @Test
    public void postUserSignedInEventUpdatesView() {
        // Initial state is signed out
        when(mMockDataManager.isUserSignedIn()).thenReturn(Single.just(false));
        mOfflinePresenter.attachView(mMockOfflineMvpView);
        // Post the signed in event and check the view methods get called
        mEventBus.post(new BusEvent.UserSignedIn(TestDataFactory.makeUser("ivan"),
                TestDataFactory.makeUserSettings()));
        verify(mMockOfflineMvpView).showSignedInOfflineMessage();
        verify(mMockOfflineMvpView).showSavedButton(true);
    }

    @Test
    public void postUserSignedOutEventUpdatesView() {
        // Initial state is signed ind
        when(mMockDataManager.isUserSignedIn()).thenReturn(Single.just(true));
        mOfflinePresenter.attachView(mMockOfflineMvpView);
        // Post the signed out event and check the view methods get called
        mEventBus.post(new BusEvent.UserSignedOut());
        verify(mMockOfflineMvpView).showSignedOutOfflineMessage();
        verify(mMockOfflineMvpView).showSavedButton(false);
    }

}
