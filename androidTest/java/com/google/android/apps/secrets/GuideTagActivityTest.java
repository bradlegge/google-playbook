package com.google.android.apps.secrets;

import android.content.Intent;
import android.support.test.InstrumentationRegistry;
import android.support.test.espresso.intent.rule.IntentsTestRule;
import android.support.test.runner.AndroidJUnit4;

import com.google.android.apps.secrets.data.model.Objective;
import com.google.android.apps.secrets.data.model.SortBy;
import com.google.android.apps.secrets.data.model.Tag;
import com.google.android.apps.secrets.data.model.article.Article;
import com.google.android.apps.secrets.test.common.TestComponentRule;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.ui.article.ArticleActivity;
import com.google.android.apps.secrets.ui.common.SortDialog;
import com.google.android.apps.secrets.ui.tag.GuideTagActivity;
import com.google.android.apps.secrets.util.ErrorTestUtil;
import com.google.android.apps.secrets.util.FeedbackTestUtil;
import com.google.android.apps.secrets.util.OfflineTestUtil;
import com.google.android.apps.secrets.util.SortTestUtil;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.RuleChain;
import org.junit.rules.TestRule;
import org.junit.runner.RunWith;
import org.mockito.Mockito;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import rx.Completable;
import rx.Single;

import static android.support.test.espresso.Espresso.onView;
import static android.support.test.espresso.action.ViewActions.click;
import static android.support.test.espresso.assertion.ViewAssertions.matches;
import static android.support.test.espresso.intent.Intents.intended;
import static android.support.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static android.support.test.espresso.intent.matcher.IntentMatchers.hasExtra;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.withId;
import static android.support.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(AndroidJUnit4.class)
public class GuideTagActivityTest {

    public final TestComponentRule component =
            new TestComponentRule(InstrumentationRegistry.getTargetContext());
    public final IntentsTestRule<GuideTagActivity> main =
            new IntentsTestRule<>(GuideTagActivity.class, false, false);

    // TestComponentRule needs to go first to make sure the Dagger ApplicationTestComponent is set
    // in the Application before any Activity is launched.
    @Rule
    public TestRule chain = RuleChain.outerRule(component).around(main);

    @Before
    public void setUp() {
        // Default stub methods to empty, some tests will override this stub.
        stubConnectivityHelperIsNetworkConnected(true);
        stubDataManagerGetArticlesByTag(Single.just(Collections.<Article>emptyList()));
        stubDataManagerGetLanguage(Single.just("en"));
        stubDataManagerIsUserSignedIn(true);
    }

    @Test
    public void appBarViewsShowSignedIn() {
        Objective objective = TestDataFactory.makeObjective("design");
        Intent intent = GuideTagActivity.getStartIntent(
                InstrumentationRegistry.getTargetContext(), objective);
        stubDataManagerGetTag(Single.<Tag>just(objective));
        main.launchActivity(intent);

        onView(withText(objective.getShortTitle()))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_guide_tag_description))
                .check(matches(isDisplayed()))
                .check(matches(withText(objective.description)));
        onView(withId(R.id.progress_reading))
                .check(matches(isDisplayed()));
    }

    @Test
    public void appBarViewsShowSignedOut() {
        stubDataManagerIsUserSignedIn(false);
        Objective objective = TestDataFactory.makeObjective("design");
        objective.progress = null;
        Intent intent = GuideTagActivity.getStartIntent(
                InstrumentationRegistry.getTargetContext(), objective);
        stubDataManagerGetTag(Single.<Tag>just(objective));
        main.launchActivity(intent);

        onView(withText(objective.getShortTitle()))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_guide_tag_description))
                .check(matches(isDisplayed()))
                .check(matches(withText(objective.description)));
        onView(withId(R.id.progress_reading))
                .check(matches(not(isDisplayed())));
    }

    @Test
    public void articleItemViewsDisplay() {
        Objective objective = TestDataFactory.makeObjective("design");
        Article article = TestDataFactory.makeArticle();
        article.isNew = true;
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));
        Intent intent = GuideTagActivity.getStartIntent(
                InstrumentationRegistry.getTargetContext(), objective);
        stubDataManagerGetTag(Single.<Tag>just(objective));
        main.launchActivity(intent);

        checkArticleItemShows(article);
    }

    @Test
    public void checkNewTextIsShownOnArticleItem() {
        Article article = TestDataFactory.makeArticle();
        article.isNew = true;
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));

        Tag objective = TestDataFactory.makeObjective("design");
        stubDataManagerGetTag(Single.just(objective));
        Intent intent = GuideTagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective);
        main.launchActivity(intent);

        onView(withId(R.id.text_new))
                .check(matches(isDisplayed()))
                .check(matches(withText(R.string.label_new)));
    }

    @Test
    public void checkNewTextIsNotShownOnReadArticleItem() {
        Article article = TestDataFactory.makeArticle();
        article.read = true;
        article.isNew = true;
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));

        Tag objective = TestDataFactory.makeObjective("design");
        stubDataManagerGetTag(Single.just(objective));
        Intent intent = GuideTagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective);
        main.launchActivity(intent);

        onView(withId(R.id.text_new))
                .check(matches(not(isDisplayed())));
    }

    @Test
    public void checkUpdatedTextIsShownOnArticleItem() {
        Article article = TestDataFactory.makeArticle();
        article.isUpdated = true;
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));

        Tag objective = TestDataFactory.makeObjective("design");
        stubDataManagerGetTag(Single.just(objective));
        Intent intent = GuideTagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective);
        main.launchActivity(intent);

        onView(withId(R.id.text_new))
                .check(matches(isDisplayed()))
                .check(matches(withText(R.string.label_updated)));
    }

    @Test
    public void clickingArticleOpensArticleActivity() {
        stubDataManagerSetReadState();
        Article article = TestDataFactory.makeArticle();
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));
        //Also stub get article for this specific test because it opens the Article activity.
        when(component.getMockDataManager().getArticleOffline(anyString(), anyString()))
                .thenReturn(Single.just(article));

        Tag objective = TestDataFactory.makeObjective("design");
        stubDataManagerGetTag(Single.just(objective));
        Intent intent = GuideTagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective);
        main.launchActivity(intent);

        onView(withText(article.name))
                .perform(click());

        intended(allOf(hasComponent(ArticleActivity.class.getName()),
                hasExtra(ArticleActivity.EXTRA_ARTICLE, article)));
    }

    @Test
    public void clickingSearchNavigatesToSearch() {
        Article article = TestDataFactory.makeArticle("Article One");
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));
        Tag objective = TestDataFactory.makeObjective("design");
        stubDataManagerGetTag(Single.just(objective));
        Intent intent = GuideTagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective);
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));
        main.launchActivity(intent);

        onView(withId(R.id.action_search))
                .perform(click());

        onView(withId(R.id.edit_text_search))
                .check(matches(isDisplayed()));
    }

    @Test
    public void clickingSortDialogDisplaysSortDialogSignedOut() {
        stubDataManagerIsUserSignedIn(false);
        Article article = TestDataFactory.makeArticle();
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));
        Tag objective = TestDataFactory.makeObjective("design");
        stubDataManagerGetTag(Single.just(objective));
        Intent intent = GuideTagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective);
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));
        main.launchActivity(intent);

        SortTestUtil.checkSortDialogDisplaysWithOptions(SortDialog.SortOption.DATE,
                SortDialog.SortOption.POPULAR);
    }

    @Test
    public void clickingSortDialogDisplaysSortDialogSignedIn() {
        Article article = TestDataFactory.makeArticle();
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));
        Tag objective = TestDataFactory.makeObjective("design");
        stubDataManagerGetTag(Single.just(objective));
        Intent intent = GuideTagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective);
        main.launchActivity(intent);

        SortTestUtil.checkSortDialogDisplaysWithOptions(SortDialog.SortOption.DATE,
                SortDialog.SortOption.POPULAR,
                SortDialog.SortOption.UNREAD
        );
    }

    @Test
    public void clickingSortOptionReloadsContent() {
        Article article = TestDataFactory.makeArticle("Article One");
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));
        Tag objective = TestDataFactory.makeObjective("design");
        stubDataManagerGetTag(Single.just(objective));
        Intent intent = GuideTagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective);
        main.launchActivity(intent);

        Article sortedArticle = TestDataFactory.makeArticle("Article Two");
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(sortedArticle)));

        SortTestUtil.checkClickingSortOptionsShowsSortedContent(sortedArticle.name);
    }

    @Test
    public void emptyViewDisplaysWhenNoContentPresent() {
        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = GuideTagActivity.getStartIntent(
                InstrumentationRegistry.getTargetContext(), objective);
        stubDataManagerGetTag(Single.just(objective));
        main.launchActivity(intent);

        onView(allOf(withId(R.id.view_empty_content), isDisplayed()))
                .check(matches(isDisplayed()));
        onView(allOf(withId(R.id.text_empty_tag), isDisplayed()))
                .check(matches(withText(R.string.tag_empty_content)))
                .check(matches(isDisplayed()));
        SortTestUtil.checkSortOptionsAreNotDisplayed();
    }

    @Test
    public void errorViewDisplaysWhenLoadingContentFails() {
        stubDataManagerGetArticlesByTag(Single.<List<Article>>error(new RuntimeException()));

        Tag objective = TestDataFactory.makeObjective("design");
        stubDataManagerGetTag(Single.just(objective));
        Intent intent = GuideTagActivity.getStartIntent(
                InstrumentationRegistry.getTargetContext(), objective);
        main.launchActivity(intent);

        ErrorTestUtil.checkErrorViewsDisplay();
    }

    @Test
    public void clickingErrorReloadButtonReloadsContent() {
        stubDataManagerGetArticlesByTag(Single.<List<Article>>error(new RuntimeException()));

        Tag objective = TestDataFactory.makeObjective("design");
        stubDataManagerGetTag(Single.just(objective));
        Intent intent = GuideTagActivity.getStartIntent(
                InstrumentationRegistry.getTargetContext(), objective);
        main.launchActivity(intent);

        Article article = TestDataFactory.makeArticle();
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));

        ErrorTestUtil.checkClickingReloadShowsContentWithText(article.name);
    }

    @Test
    public void clickingErrorContactButtonStartsIntent() {
        stubDataManagerGetArticlesByTag(Single.<List<Article>>error(new RuntimeException()));
        Tag objective = TestDataFactory.makeObjective("design");
        stubDataManagerGetTag(Single.just(objective));
        Intent intent = GuideTagActivity.getStartIntent(
                InstrumentationRegistry.getTargetContext(), objective);
        main.launchActivity(intent);

        FeedbackTestUtil.checkContactButtonStartsCorrectIntent();
    }

    @Test
    public void checkOfflineViewDisplaysWhenNoNetworkConnected() {
        when(component.getMockDataManager().isUserSignedIn())
                .thenReturn(Single.just(true));
        stubDataManagerGetArticlesByTag(Single.<List<Article>>error(new IOException()));
        stubConnectivityHelperIsNetworkConnected(false);
        Tag objective = TestDataFactory.makeObjective("design");
        stubDataManagerGetTag(Single.just(objective));
        Intent intent = GuideTagActivity.getStartIntent(
                InstrumentationRegistry.getTargetContext(), objective);
        main.launchActivity(intent);

        OfflineTestUtil.checkOfflineViewsDisplay(true);
    }

    @Test
    public void clickingReloadWhenOfflineReloadsContent() {
        stubConnectivityHelperIsNetworkConnected(false);
        stubDataManagerGetArticlesByTag(Single.<List<Article>>error(new IOException()));

        Tag objective = TestDataFactory.makeObjective("design");
        stubDataManagerGetTag(Single.just(objective));
        Intent intent = GuideTagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective);
        main.launchActivity(intent);

        stubConnectivityHelperIsNetworkConnected(true);
        Article article = TestDataFactory.makeArticle();
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));
        onView(allOf(withId(R.id.button_offline_reload), isDisplayed()))
                .perform(click());

        checkArticleItemShows(article);
    }

    /** Helper methods **/

    private void checkArticleItemShows(Article article) {
        onView(withId(R.id.image_icon))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_summary))
                .check(matches(isDisplayed()))
                .check(matches(withText(article.name)));
    }

    private void stubConnectivityHelperIsNetworkConnected(boolean connected) {
        when(component.getMockConnectivityHelper().isNetworkConnected())
                .thenReturn(connected);
    }

    private void stubDataManagerGetArticlesByTag(Single<List<Article>> single) {
        when(component.getMockDataManager().getArticlesByTag(anyString(),
                anyString(),
                Mockito.nullable(SortBy.class)))
                .thenReturn(single);
    }

    private void stubDataManagerIsUserSignedIn(boolean isSignedIn) {
        when(component.getMockDataManager().isUserSignedIn())
                .thenReturn(Single.just(isSignedIn));
    }

    private void stubDataManagerGetTag(Single<Tag> single) {
        when(component.getMockDataManager().getTag(anyString(), anyString()))
                .thenReturn(single);
    }

    private void stubDataManagerSetReadState() {
        when(component.getMockDataManager().setContentRead(anyString(), anyBoolean()))
                .thenReturn(Completable.complete());
    }

    private void stubDataManagerGetLanguage(Single<String> single) {
        when(component.getMockDataManager().getLanguage())
                .thenReturn(single);
    }
}
