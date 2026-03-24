package com.google.android.apps.secrets.ui.welcome;

import com.google.android.apps.secrets.data.DataManager;
import com.google.android.apps.secrets.data.UserNotSignedInException;
import com.google.android.apps.secrets.data.model.SignInResults;
import com.google.android.apps.secrets.data.model.User;
import com.google.android.apps.secrets.data.model.UserSettings;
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

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class WelcomePresenterTest {

    @Mock WelcomeMvpView mMockWelcomeMvpView;
    @Mock DataManager mMockDataManager;
    private WelcomePresenter<WelcomeMvpView> mWelcomePresenter;

    @Rule
    public final RxSchedulersOverrideRule mOverrideSchedulersRule = new RxSchedulersOverrideRule();

    @Before
    public void setUp() {
        mWelcomePresenter = new WelcomePresenter<>(mMockDataManager);
        mWelcomePresenter.attachView(mMockWelcomeMvpView);
    }

    @After
    public void detachView() {
        mWelcomePresenter.detachView();
    }

    @Test
    public void loadUserIfSignedInExistingUser() {
        User user = TestDataFactory.makeUser("jemma");
        stubDataManagerGetSignedInUser(Single.just(user));

        mWelcomePresenter.loadUserIfSignedIn();

        verify(mMockWelcomeMvpView).showLoadingUserProgress(true);
        verify(mMockWelcomeMvpView).showUserFlow(true, user);
        verify(mMockWelcomeMvpView).showLoadingUserProgress(false);

        verify(mMockWelcomeMvpView, never()).showUserFlow(false, null);
    }

    @Test
    public void loadUserShowsNewUserFlowIfErrorGettingUser() {
        stubDataManagerGetSignedInUser(Single.<User>error(new UserNotSignedInException()));

        mWelcomePresenter.loadUserIfSignedIn();

        verify(mMockWelcomeMvpView).showLoadingUserProgress(true);
        verify(mMockWelcomeMvpView).showUserFlow(false, null);
        verify(mMockWelcomeMvpView).showLoadingUserProgress(false);

        verify(mMockWelcomeMvpView, never()).showUserFlow(anyBoolean(), any(User.class));
    }

    @Test
    public void signInWithGoogleSuccessfulNewUser() {
        UserSettings settings = TestDataFactory.makeUserSettings();
        User user = TestDataFactory.makeUser("matt");
        stubDataManagerSignInWithGoogle(Single.just(new SignInResults(settings, true)));

        mWelcomePresenter.signInWithGoogle(TestDataFactory.randomUuid(), user);

        verify(mMockWelcomeMvpView).showSignInProgress(true);
        verify(mMockWelcomeMvpView).setNextButtonEnabled(false);
        verify(mMockWelcomeMvpView).showSignInProgress(false);
        verify(mMockWelcomeMvpView).onSignInSuccessful(user);
        verify(mMockWelcomeMvpView).setNextButtonEnabled(true);

        verify(mMockWelcomeMvpView, never()).showSignInError();
    }

    @Test
    public void signInWithGoogleFails() {
        stubDataManagerSignInWithGoogle(Single.<SignInResults>error(new RuntimeException()));

        mWelcomePresenter.signInWithGoogle(TestDataFactory.randomUuid(),
                TestDataFactory.makeUser("matt"));

        verify(mMockWelcomeMvpView).showSignInProgress(true);
        verify(mMockWelcomeMvpView).setNextButtonEnabled(false);
        verify(mMockWelcomeMvpView).showSignInProgress(false);
        verify(mMockWelcomeMvpView).showSignInError();
        verify(mMockWelcomeMvpView).setNextButtonEnabled(true);

        verify(mMockWelcomeMvpView, never()).onSignInSuccessful(any(User.class));
    }

    /******** Helper methods *********/

    private void stubDataManagerGetSignedInUser(Single<User> single) {
        when(mMockDataManager.getSignedInUser())
                .thenReturn(single);
    }

    private void stubDataManagerSignInWithGoogle(Single<SignInResults> single) {
        when(mMockDataManager.signInWithGoogle(anyString(), any(User.class)))
                .thenReturn(single);
    }
}