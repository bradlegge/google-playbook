package com.google.android.apps.secrets.ui.notifications;

import com.google.android.apps.secrets.data.DataManager;
import com.google.android.apps.secrets.data.model.PushNotifsPreferences;
import com.google.android.apps.secrets.test.util.RxSchedulersOverrideRule;
import com.google.android.apps.secrets.util.ConnectivityHelper;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import rx.Single;

import static junit.framework.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class NotificationsPresenterTest {

    @Mock NotificationsMvpView mMockNotificationsMvpView;
    @Mock DataManager mMockDataManager;
    @Mock ConnectivityHelper mMockConnectivityHelper;

    private NotificationsPresenter mNotificationsPresenter;

    @Rule
    public final RxSchedulersOverrideRule mOverrideSchedulersRule = new RxSchedulersOverrideRule();

    @Before
    public void setUp() {
        stubConnectivityHelperIsNetworkConnected(true);
        mNotificationsPresenter = new NotificationsPresenter(mMockDataManager,
                mMockConnectivityHelper);
        mNotificationsPresenter.attachView(mMockNotificationsMvpView);
    }

    @After
    public void detachView() {
        mNotificationsPresenter.detachView();
    }

    @Test
    public void fetchNotificationSettingsSuccess() {
        PushNotifsPreferences pushNotifsPreferences =
                new PushNotifsPreferences(true, true, true, true, true);
        stubDataManagerWithPushSettings(Single.just(pushNotifsPreferences));

        mNotificationsPresenter.fetchNotificationSettings();

        verify(mMockNotificationsMvpView).showProgress(true);
        assertEquals(pushNotifsPreferences, mNotificationsPresenter
                .mLastKnownPushNotifsPreferences);
        verify(mMockNotificationsMvpView).showNotificationSubscriptions(true, true, true, true,
                true, true);
        verify(mMockNotificationsMvpView).showProgress(false);
    }

    @Test
    public void fetchNotificationSettingsFailureAlreadyOn() {
        mNotificationsPresenter.mLastKnownPushNotifsPreferences =
                new PushNotifsPreferences(true, true, true, true, true);
        stubDataManagerWithPushSettings(
                Single.<PushNotifsPreferences>error(new RuntimeException()));

        mNotificationsPresenter.fetchNotificationSettings();

        verify(mMockNotificationsMvpView).showProgress(true);
        verify(mMockNotificationsMvpView).showNotificationSubscriptions(true, true, true, true,
                true, true);
        verify(mMockNotificationsMvpView).showSaveError();
        verify(mMockNotificationsMvpView).showProgress(false);
    }

    @Test
    public void fetchNotificationSettingsFailureAlreadyOff() {
        mNotificationsPresenter.mLastKnownPushNotifsPreferences =
                new PushNotifsPreferences(false, false, false, false, false);
        stubDataManagerWithPushSettings(
                Single.<PushNotifsPreferences>error(new RuntimeException()));

        mNotificationsPresenter.fetchNotificationSettings();

        verify(mMockNotificationsMvpView).showProgress(true);
        verify(mMockNotificationsMvpView).showNotificationSubscriptions(false, false, false, false,
                false, false);
        verify(mMockNotificationsMvpView).showSaveError();
        verify(mMockNotificationsMvpView).showProgress(false);
    }

    @Test
    public void saveNotificationSettingsSuccess() {
        PushNotifsPreferences pushNotifsPreferences =
                new PushNotifsPreferences(true, true, true, true, true);
        stubDataManagerSavePushSettings(Single.just(pushNotifsPreferences));

        mNotificationsPresenter.saveNotificationSettings(true, true, true, true,
                true, true);

        verify(mMockNotificationsMvpView).showProgress(true);
        assertEquals(pushNotifsPreferences, mNotificationsPresenter
                .mLastKnownPushNotifsPreferences);
        verify(mMockNotificationsMvpView).showProgress(false);
    }

    @Test
    public void saveNotificationSettingsFailureAlreadyOn() {
        mNotificationsPresenter.mLastKnownPushNotifsPreferences =
                new PushNotifsPreferences(true, true, true, true, true);
        stubDataManagerSavePushSettings(
                Single.<PushNotifsPreferences>error(new RuntimeException()));

        mNotificationsPresenter.saveNotificationSettings(false, false, false, false,
                false, false);

        verify(mMockNotificationsMvpView).showProgress(true);
        verify(mMockNotificationsMvpView).showNotificationSubscriptions(true, true, true, true,
                true, true);
        verify(mMockNotificationsMvpView).showSaveError();
        verify(mMockNotificationsMvpView).showProgress(false);
    }

    @Test
    public void saveNotificationSettingsFailureAlreadyOff() {
        mNotificationsPresenter.mLastKnownPushNotifsPreferences =
                new PushNotifsPreferences(false, false, false, false, false);
        stubDataManagerSavePushSettings(
                Single.<PushNotifsPreferences>error(new RuntimeException()));

        mNotificationsPresenter.saveNotificationSettings(true, true, true, true,
                true, true);

        verify(mMockNotificationsMvpView).showProgress(true);
        verify(mMockNotificationsMvpView).showNotificationSubscriptions(false, false, false, false,
                false, false);
        verify(mMockNotificationsMvpView).showSaveError();
        verify(mMockNotificationsMvpView).showProgress(false);
    }

    @Test
    public void offline() {
        stubConnectivityHelperIsNetworkConnected(false);
        mNotificationsPresenter.attachView(mMockNotificationsMvpView);
        verify(mMockNotificationsMvpView).showOfflineView();
    }

    private void stubConnectivityHelperIsNetworkConnected(boolean connected) {
        when(mMockConnectivityHelper.isNetworkConnected())
                .thenReturn(connected);
    }

    private void stubDataManagerWithPushSettings(Single<PushNotifsPreferences> single) {
        when(mMockDataManager.getPushNotifsPreferences())
                .thenReturn(single);
    }

    private void stubDataManagerSavePushSettings(Single<PushNotifsPreferences> single) {
        when(mMockDataManager.savePushNotifsPreferences(anyBoolean(), anyBoolean(), anyBoolean(),
                anyBoolean(), anyBoolean(), anyBoolean()))
                .thenReturn(single);
    }
}
