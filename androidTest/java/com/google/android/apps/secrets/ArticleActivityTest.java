package com.google.android.apps.secrets;

import android.content.Intent;
import android.support.test.InstrumentationRegistry;
import android.support.test.espresso.intent.rule.IntentsTestRule;
import android.support.test.runner.AndroidJUnit4;

import com.google.android.apps.secrets.data.model.TextSize;
import com.google.android.apps.secrets.data.model.article.Article;
import com.google.android.apps.secrets.test.common.TestComponentRule;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.ui.article.ArticleActivity;
import com.google.android.apps.secrets.util.FeedbackTestUtil;
import com.google.android.apps.secrets.util.OfflineTestUtil;
import com.google.android.apps.secrets.util.ShareTestUtil;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.RuleChain;
import org.junit.rules.TestRule;
import org.junit.runner.RunWith;

import java.io.IOException;

import rx.Single;

import static android.support.test.espresso.Espresso.onView;
import static android.support.test.espresso.action.ViewActions.click;
import static android.support.test.espresso.action.ViewActions.swipeUp;
import static android.support.test.espresso.assertion.ViewAssertions.doesNotExist;
import static android.support.test.espresso.assertion.ViewAssertions.matches;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.withId;
import static android.support.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(AndroidJUnit4.class)
public class ArticleActivityTest {

    public final TestComponentRule component =
            new TestComponentRule(InstrumentationRegistry.getTargetContext());
    public final IntentsTestRule<ArticleActivity> main =
            new IntentsTestRule<>(ArticleActivity.class, false, false);

    private static final Intent ARTICLE_ID_ACTIVITY_INTENT = ArticleActivity.getStartIntent(
            InstrumentationRegistry.getContext(), TestDataFactory.randomUuid());

    // TestComponentRule needs to go first to make sure the Dagger ApplicationTestComponent is set
    // in the Application before any Activity is launched.
    @Rule
    public TestRule chain = RuleChain.outerRule(component).around(main);

    @Before
    public void setUp() {
        stubConnectivityHelperIsNetworkConnected(true);
        when(component.getMockDataManager().isUserSignedIn())
                .thenReturn(Single.just(false));
        when(component.getMockDataManager().getArticleTextSize())
                .thenReturn(Single.just(TextSize.NORMAL));
    }

    @Test
    public void errorViewDisplaysWhenLoadingContentFails() {
        stubDataManagerGetArticleOffline(Single.<Article>error(new RuntimeException()));
        main.launchActivity(ARTICLE_ID_ACTIVITY_INTENT);

        collapseHeader();

        onView(allOf(withText(R.string.error_title), isDisplayed()))
                .check(matches(isDisplayed()));
        onView(allOf(withText(R.string.error_message), isDisplayed()))
                .check(matches(isDisplayed()));
    }

    @Test
    public void clickingErrorReloadButtonReloadsContent() {
        stubDataManagerGetArticleOffline(Single.<Article>error(new RuntimeException()));
        main.launchActivity(ARTICLE_ID_ACTIVITY_INTENT);

        collapseHeader();

        Article article = TestDataFactory.makeArticle();
        article.read = true;
        stubDataManagerGetArticleOffline(Single.just(article));

        onView(allOf(withText(R.string.error_reload), isDisplayed()))
                .perform(click());
        onView(withText(article.name))
                .check(matches(isDisplayed()));
    }

    @Test
    public void clickingErrorContactButtonStartsIntent() {
        stubDataManagerGetArticleOffline(Single.<Article>error(new RuntimeException()));
        main.launchActivity(ARTICLE_ID_ACTIVITY_INTENT);

        collapseHeader();

        FeedbackTestUtil.checkContactButtonStartsCorrectIntent();
    }

    @Test
    public void clickingShareOpensShareChooserIntent() {
        Article article = TestDataFactory.makeArticle();
        article.read = true;
        stubDataManagerGetArticleOffline(Single.just(article));
        main.launchActivity(ARTICLE_ID_ACTIVITY_INTENT);

        ShareTestUtil.stubShareChooserIntent();

        onView(withId(R.id.action_share))
                .perform(click());

        ShareTestUtil.checkShareChooserIntentStarted();
    }

    @Test
    public void shareDoesNotShowWhenArticleFailsToLoad() {
        stubDataManagerGetArticleOffline(Single.<Article>error(new RuntimeException()));
        main.launchActivity(ARTICLE_ID_ACTIVITY_INTENT);

        onView(withId(R.id.action_share))
                .check(doesNotExist());
    }

    @Test
    public void saveShowsWhenUserSignedIn() {
        when(component.getMockDataManager().isUserSignedIn())
                .thenReturn(Single.just(true));
        Article article = TestDataFactory.makeArticle();
        article.read = true;
        stubDataManagerGetArticleOffline(Single.just(article));
        main.launchActivity(ARTICLE_ID_ACTIVITY_INTENT);

        onView(withId(R.id.action_save))
                .check(matches(isDisplayed()));
    }

    @Test
    public void saveDoesNotShowWhenUserNotSignedIn() {
        stubConnectivityHelperIsNetworkConnected(false);
        Article article = TestDataFactory.makeArticle();
        article.read = true;
        stubDataManagerGetArticleOffline(Single.just(article));
        main.launchActivity(ARTICLE_ID_ACTIVITY_INTENT);

        onView(withId(R.id.action_save))
                .check(doesNotExist());
    }

    public void checkOfflineViewDisplaysWhenNoNetworkConnected() {
        when(component.getMockDataManager().isUserSignedIn())
                .thenReturn(Single.just(true));
        stubConnectivityHelperIsNetworkConnected(false);
        main.launchActivity(ARTICLE_ID_ACTIVITY_INTENT);

        collapseHeader();
        OfflineTestUtil.checkOfflineViewsDisplay(true);
    }

    /**
     *  ******* Tests commented out until saved screen is optimised for tablets *************
     *
    @Test
    public void clickingSavedInOfflineViewNavigatesToSavedContent() {
        when(component.getMockDataManager().isUserSignedIn())
                .thenReturn(Single.just(true));
        stubConnectivityHelperIsNetworkConnected(false);
        stubDataManagerGetArticleOffline(Single.<Article>error(new IOException()));

        List<Content> content = TestDataFactory.makeRandomContentList(2);
        when(component.getMockDataManager().getSavedContentOffline())
                .thenReturn(Single.just(new ContentData(content)));
        main.launchActivity(ARTICLE_ID_ACTIVITY_INTENT);
        collapseHeader();

        OfflineTestUtil.checkClickingSavedShowsSavedContent(content);
    } */

    @Test
    public void clickingReloadWhenOfflineReloadsContent() {
        stubConnectivityHelperIsNetworkConnected(false);
        stubDataManagerGetArticleOffline(Single.<Article>error(new IOException()));
        main.launchActivity(ARTICLE_ID_ACTIVITY_INTENT);

        stubConnectivityHelperIsNetworkConnected(true);
        Article article = TestDataFactory.makeArticle();
        article.read = true;
        stubDataManagerGetArticleOffline(Single.just(article));
        collapseHeader();
        onView(withId(R.id.button_offline_reload))
                .perform(click());
        onView(withText(article.name))
                .check(matches(isDisplayed()));
    }

    private void collapseHeader() {
        // This action collapses the header and makes sure the item view is visible.
        // This is a workaround for the scrollTo() not working with NestedScrollView and
        // CoordinatorLayout
        onView(withId(R.id.app_bar))
                .perform(swipeUp());
    }

    private void stubDataManagerGetArticleOffline(Single<Article> single) {
        when(component.getMockDataManager().getArticleOffline(anyString(), anyString()))
                .thenReturn(single);
    }

    private void stubConnectivityHelperIsNetworkConnected(boolean connected) {
        when(component.getMockConnectivityHelper().isNetworkConnected())
                .thenReturn(connected);
    }

}