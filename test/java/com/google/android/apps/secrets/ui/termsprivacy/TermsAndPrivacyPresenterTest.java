package com.google.android.apps.secrets.ui.termsprivacy;


import com.google.android.apps.secrets.data.DataManager;
import com.google.android.apps.secrets.test.util.RxSchedulersOverrideRule;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import rx.Completable;
import rx.Single;

import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class TermsAndPrivacyPresenterTest {

    @Mock TermsAndPrivacyMvpView mMockTermsAndPrivacyMvpView;
    @Mock DataManager mMockDataManager;
    private TermsAndPrivacyPresenter mTermsAndPrivacyPresenter;

    @Rule
    public final RxSchedulersOverrideRule mOverrideSchedulersRule = new RxSchedulersOverrideRule();

    @Before
    public void setUp() {
        mTermsAndPrivacyPresenter = new TermsAndPrivacyPresenter(mMockDataManager);
    }

    @After
    public void detachView() {
        mTermsAndPrivacyPresenter.detachView();
    }

    @Test
    public void attachShowsDeleteAccountOptionIfSignedIn() {
        stubDataManagerIsUserSignedIn(Single.just(true));
        mTermsAndPrivacyPresenter.attachView(mMockTermsAndPrivacyMvpView);

        verify(mMockTermsAndPrivacyMvpView).showDeleteAccountOption(true);
    }

    @Test
    public void attachHidesDeleteAccountOptionIfNotSignedIn() {
        stubDataManagerIsUserSignedIn(Single.just(false));
        mTermsAndPrivacyPresenter.attachView(mMockTermsAndPrivacyMvpView);

        verify(mMockTermsAndPrivacyMvpView).showDeleteAccountOption(false);
    }

    @Test
    public void deleteUserAccountSucceeds() {
        stubDataManagerIsUserSignedIn(Single.just(true));
        mTermsAndPrivacyPresenter.attachView(mMockTermsAndPrivacyMvpView);
        stubDataManagerDeleteUserAccount(Completable.complete());

        mTermsAndPrivacyPresenter.deleteUserAccount();

        verify(mMockTermsAndPrivacyMvpView).showDeleteAccountSuccess();
        verify(mMockTermsAndPrivacyMvpView).revokeUserGoogleAccessAndFinish();
        verify(mMockTermsAndPrivacyMvpView).showProgress(false);
        verify(mMockTermsAndPrivacyMvpView, never()).showDeleteAccountError();
        verify(mMockTermsAndPrivacyMvpView, never()).enableDeleteText(anyBoolean());
    }

    @Test
    public void deleteUserAccountFails() {
        stubDataManagerIsUserSignedIn(Single.just(true));
        mTermsAndPrivacyPresenter.attachView(mMockTermsAndPrivacyMvpView);
        stubDataManagerDeleteUserAccount(Completable.error(new RuntimeException()));

        mTermsAndPrivacyPresenter.deleteUserAccount();

        verify(mMockTermsAndPrivacyMvpView).showDeleteAccountError();
        verify(mMockTermsAndPrivacyMvpView).enableDeleteText(true);
        verify(mMockTermsAndPrivacyMvpView).showProgress(false);
        verify(mMockTermsAndPrivacyMvpView, never()).showDeleteAccountSuccess();
        verify(mMockTermsAndPrivacyMvpView, never()).revokeUserGoogleAccessAndFinish();
    }

    /***** Helper methods *****/

    private void stubDataManagerIsUserSignedIn(Single<Boolean> single) {
        when(mMockDataManager.isUserSignedIn())
                .thenReturn(single);
    }

    private void stubDataManagerDeleteUserAccount(Completable completable) {
        when(mMockDataManager.deleteUserAccount())
                .thenReturn(completable);
    }

}
