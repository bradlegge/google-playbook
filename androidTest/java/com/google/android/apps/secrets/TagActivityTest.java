package com.google.android.apps.secrets;


import android.content.Intent;
import android.support.test.InstrumentationRegistry;
import android.support.test.espresso.ViewAssertion;
import android.support.test.espresso.intent.rule.IntentsTestRule;
import android.support.test.runner.AndroidJUnit4;

import com.google.android.apps.secrets.data.model.External;
import com.google.android.apps.secrets.data.model.Objective;
import com.google.android.apps.secrets.data.model.SortBy;
import com.google.android.apps.secrets.data.model.Tag;
import com.google.android.apps.secrets.data.model.Video;
import com.google.android.apps.secrets.data.model.article.Article;
import com.google.android.apps.secrets.test.common.TestComponentRule;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.ui.common.SortDialog;
import com.google.android.apps.secrets.ui.tag.TagActivity;
import com.google.android.apps.secrets.util.ContentTestHelper;
import com.google.android.apps.secrets.util.DisplayMetricsUtil;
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
import static android.support.test.espresso.action.ViewActions.swipeUp;
import static android.support.test.espresso.assertion.ViewAssertions.doesNotExist;
import static android.support.test.espresso.assertion.ViewAssertions.matches;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.withId;
import static android.support.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.equalToIgnoringCase;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(AndroidJUnit4.class)
public class TagActivityTest {

    public final TestComponentRule component =
            new TestComponentRule(InstrumentationRegistry.getTargetContext());
    public final IntentsTestRule<TagActivity> main =
            new IntentsTestRule<>(TagActivity.class, false, false);

    // TestComponentRule needs to go first to make sure the Dagger ApplicationTestComponent is set
    // in the Application before any Activity is launched.
    @Rule
    public TestRule chain = RuleChain.outerRule(component).around(main);

    // FIXME : alistairsykes 28/02/2017 : Tests break when testing in multiwindow with small screen
    public final boolean mIsTabletLayout =
            DisplayMetricsUtil.isWindowSw(InstrumentationRegistry.getTargetContext(),
                    DisplayMetricsUtil.DP_SW_TABLET_LAYOUT);
    public final ContentTestHelper mContentTestHelper = new ContentTestHelper(mIsTabletLayout);

    @Before
    public void setUp() {
        // Default stub methods to empty, some tests will override this stub.
        stubConnectivityHelperIsNetworkConnected(true);
        stubDataManagerGetArticlesByTag(Single.just(Collections.<Article>emptyList()));
        stubDataManagerGetExternalsByTag(Single.just(Collections.<External>emptyList()));
        stubDataManagerGetVideosByTag(Single.just(Collections.<Video>emptyList()));
        stubDataManagerGetLanguage(Single.just("en"));

        when(component.getMockDataManager().isUserSignedIn())
                .thenReturn(Single.just(false));
    }

    @Test
    public void appBarViewsDisplayWhenStartedWithObjective() {
        Objective objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.ARTICLE_TAB_INDEX);
        main.launchActivity(intent);

        checkAppBarViewsDisplay(objective);
    }

    @Test
    public void appBarViewsDisplayWhenStartedWithObjectiveId() {
        Objective objective = TestDataFactory.makeObjective("explore");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective.id, TagActivity.ARTICLE_TAB_INDEX);
        stubDataManagerGetTag(Single.just((Tag) objective));
        stubDataManagerGetArticlesByTag(Single.just(Collections.<Article>emptyList()));
        stubDataManagerGetExternalsByTag(Single.just(Collections.<External>emptyList()));
        main.launchActivity(intent);

        checkAppBarViewsDisplay(objective);
    }

    @Test
    public void appBarViewsDisplayWhenStartedWithTag() {
        Tag tag = TestDataFactory.makeTag("tech");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                tag, TagActivity.ARTICLE_TAB_INDEX);
        main.launchActivity(intent);

        checkAppBarViewsDisplay(tag);
    }

    @Test
    public void appBarViewsDisplayWhenStartedWithTagId() {
        Tag tag = TestDataFactory.makeTag("new");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                tag.id, TagActivity.ARTICLE_TAB_INDEX);
        stubDataManagerGetTag(Single.just(tag));
        main.launchActivity(intent);

        checkAppBarViewsDisplay(tag);
    }

    @Test
    public void articleItemViewsDisplay() {
        Article article = TestDataFactory.makeArticle();
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));

        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.ARTICLE_TAB_INDEX);
        main.launchActivity(intent);

        collapseAppBar();
        mContentTestHelper.checkArticleItemViewsDisplay(article);
    }

    @Test
    public void checkNewTextIsShownOnArticleItem() {
        Article article = TestDataFactory.makeArticle();
        article.isNew = true;
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));

        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.ARTICLE_TAB_INDEX);
        main.launchActivity(intent);

        collapseAppBar();
        mContentTestHelper.checkNewTextIsShownOnContentItem();
    }

    @Test
    public void checkNewTextIsNotShownOnReadArticleItem() {
        Article article = TestDataFactory.makeArticle();
        article.read = true;
        article.isNew = true;
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));

        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.ARTICLE_TAB_INDEX);
        main.launchActivity(intent);

        collapseAppBar();
        mContentTestHelper.checkNewTextIsNotShownOnContentItem();
    }

    @Test
    public void clickingArticleOpensArticleActivity() {
        when(component.getMockDataManager().isUserSignedIn())
                .thenReturn(Single.just(false));
        stubDataManagerSetReadState();
        Article article = TestDataFactory.makeArticle();
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));
        //Also stub get article for this specific test because it opens the Article activity.
        when(component.getMockDataManager().getArticleOffline(anyString(), anyString()))
                .thenReturn(Single.just(article));

        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.ARTICLE_TAB_INDEX);
        main.launchActivity(intent);

        collapseAppBar();
        mContentTestHelper.checkClickingArticleOpensArticleActivity(article);
    }

    @Test
    public void externalItemViewsDisplay() {
        External external = TestDataFactory.makeExternal();
        stubDataManagerGetExternalsByTag(Single.just(Collections.singletonList(external)));

        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.EXTERNAL_TAB_INDEX);
        main.launchActivity(intent);

        collapseAppBar();
        mContentTestHelper.checkExternalArticleItemViewsDisplay(external);
    }

    @Test
    public void checkNewTextIsShownOnExternalItem() {
        External external = TestDataFactory.makeExternal();
        external.isNew = true;
        stubDataManagerGetExternalsByTag(Single.just(Collections.singletonList(external)));

        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.EXTERNAL_TAB_INDEX);
        main.launchActivity(intent);

        collapseAppBar();
        mContentTestHelper.checkNewTextIsShownOnContentItem();
    }

    @Test
    public void checkNewTextIsNotShownOnReadExternalItem() {
        External external = TestDataFactory.makeExternal();
        external.read = true;
        external.isNew = true;
        stubDataManagerGetExternalsByTag(Single.just(Collections.singletonList(external)));

        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.EXTERNAL_TAB_INDEX);
        main.launchActivity(intent);

        collapseAppBar();
        mContentTestHelper.checkNewTextIsNotShownOnContentItem();
    }

    @Test
    public void clickingExternalLaunchesActionViewIntent() {
        External external = TestDataFactory.makeExternal();
        stubDataManagerGetExternalsByTag(Single.just(Collections.singletonList(external)));
        stubDataManagerSetReadState();

        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.EXTERNAL_TAB_INDEX);
        main.launchActivity(intent);

        collapseAppBar();
        mContentTestHelper.checkClickingExternalLaunchesActionViewIntent(external);
    }

    @Test
    public void videoItemViewsDisplay() {
        Video video = TestDataFactory.makeVideo();
        stubDataManagerGetVideosByTag(Single.just(Collections.singletonList(video)));

        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.VIDEO_TAB_INDEX);
        main.launchActivity(intent);

        collapseAppBar();
        mContentTestHelper.checkVideoItemViewDisplays(video);
    }

    @Test
    public void checkNewTextIsShownOnVideoItem() {
        Video video = TestDataFactory.makeVideo();
        video.isNew = true;
        stubDataManagerGetVideosByTag(Single.just(Collections.singletonList(video)));

        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.VIDEO_TAB_INDEX);
        main.launchActivity(intent);

        collapseAppBar();
        mContentTestHelper.checkNewTextIsShownOnContentItem();
    }

    @Test
    public void checkNewTextIsNotShownOnReadVideoItem() {
        Video video = TestDataFactory.makeVideo();
        video.read = true;
        video.isNew = true;
        stubDataManagerGetVideosByTag(Single.just(Collections.singletonList(video)));
        stubDataManagerGetExternalsByTag(Single.just(Collections.<External>emptyList()));

        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.VIDEO_TAB_INDEX);
        main.launchActivity(intent);

        collapseAppBar();
        mContentTestHelper.checkNewTextIsNotShownOnContentItem();
    }

    @Test
    public void clickingVideoLaunchesActionViewIntentWithYouTubeUri() {
        stubDataManagerSetReadState();
        // This video has a youtubeId so the intent should try to open the youtube app
        // directly by using the "vnd.youtube:<youtube_id>" URI.
        Video video = TestDataFactory.makeVideo();
        stubDataManagerGetVideosByTag(Single.just(Collections.singletonList(video)));
        stubDataManagerSetReadState();

        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.VIDEO_TAB_INDEX);
        main.launchActivity(intent);

        collapseAppBar();
        mContentTestHelper.checkClickingVideoLaunchesActionViewIntentWithYouTubeUri(video);
    }

    @Test
    public void clickingVideoLaunchesActionViewIntentWithVideoUrl() {
        stubDataManagerSetReadState();
        // Use a video without youtubeId so the intent should try to open the video URL
        Video video = TestDataFactory.makeVideo();
        video.youtubeId = null;
        stubDataManagerGetVideosByTag(Single.just(Collections.singletonList(video)));
        stubDataManagerSetReadState();

        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.VIDEO_TAB_INDEX);
        main.launchActivity(intent);

        collapseAppBar();
        mContentTestHelper.checkClickingVideoLaunchesActionViewIntentWithVideoUrl(video);
    }

    @Test
    public void emptyViewDisplaysWhenNoContentPresent() {
        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.ARTICLE_TAB_INDEX);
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
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.ARTICLE_TAB_INDEX);
        main.launchActivity(intent);

        collapseAppBar();
        ErrorTestUtil.checkErrorViewsDisplay();
    }

    @Test
    public void clickingErrorReloadButtonReloadsContent() {
        stubDataManagerGetArticlesByTag(Single.<List<Article>>error(new RuntimeException()));

        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.ARTICLE_TAB_INDEX);
        main.launchActivity(intent);

        Article article = TestDataFactory.makeArticle();
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));

        collapseAppBar();
        ErrorTestUtil.checkClickingReloadShowsContentWithText(article.name);
    }

    @Test
    public void clickingErrorContactButtonStartsIntent() {
        stubDataManagerGetArticlesByTag(Single.<List<Article>>error(new RuntimeException()));
        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.ARTICLE_TAB_INDEX);
        main.launchActivity(intent);

        collapseAppBar();

        FeedbackTestUtil.checkContactButtonStartsCorrectIntent();
    }

    @Test
    public void checkOfflineViewDisplaysWhenNoNetworkConnected() {
        when(component.getMockDataManager().isUserSignedIn())
                .thenReturn(Single.just(true));
        stubDataManagerGetArticlesByTag(Single.<List<Article>>error(new IOException()));
        stubConnectivityHelperIsNetworkConnected(false);
        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.ARTICLE_TAB_INDEX);
        main.launchActivity(intent);

        collapseAppBar();
        OfflineTestUtil.checkOfflineViewsDisplay(true);
    }

    /**
     *  ******* Tests commented out until saved screen is optimised for tablets *************
     *
    @Test
    public void clickingSavedWhenOfflineNavigatesToSavedContent() {
        stubConnectivityHelperIsNetworkConnected(false);
        when(component.getMockDataManager().isUserSignedIn())
                .thenReturn(Single.just(true));
        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.ARTICLE_TAB_INDEX);
        List<Content> content = TestDataFactory.makeRandomContentList(2);
        when(component.getMockDataManager().getSavedContentOffline())
                .thenReturn(Single.just(new ContentData(content)));

        stubDataManagerGetArticlesByTag(Single.<List<Article>>error(new IOException()));

        main.launchActivity(intent);
        collapseAppBar();

        stubConnectivityHelperIsNetworkConnected(true);

        OfflineTestUtil.checkClickingSavedShowsSavedContent(content);
    } */

    @Test
    public void clickingReloadWhenOfflineReloadsContent() {
        stubConnectivityHelperIsNetworkConnected(false);
        stubDataManagerGetArticlesByTag(Single.<List<Article>>error(new IOException()));

        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.ARTICLE_TAB_INDEX);
        main.launchActivity(intent);
        collapseAppBar();

        stubConnectivityHelperIsNetworkConnected(true);
        Article article = TestDataFactory.makeArticle();
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));
        onView(allOf(withId(R.id.button_offline_reload), isDisplayed()))
                .perform(click());

        mContentTestHelper.checkArticleItemViewsDisplay(article);
    }

    @Test
    public void clickingSortDialogDisplaysSortDialogSignedOut() {
        Article article = TestDataFactory.makeArticle();
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));
        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.ARTICLE_TAB_INDEX);
        main.launchActivity(intent);

        SortTestUtil.checkSortDialogDisplaysWithOptions(SortDialog.SortOption.DATE,
                SortDialog.SortOption.POPULAR);
    }

    @Test
    public void clickingSortDialogDisplaysSortDialogSignedIn() {
        when(component.getMockDataManager().isUserSignedIn())
                .thenReturn(Single.just(true));
        Article article = TestDataFactory.makeArticle();
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));
        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.ARTICLE_TAB_INDEX);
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
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.ARTICLE_TAB_INDEX);
        main.launchActivity(intent);

        Article sortedArticle = TestDataFactory.makeArticle("Article Two");
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(sortedArticle)));

        SortTestUtil.checkClickingSortOptionsShowsSortedContent(sortedArticle.name);
    }

    @Test
    public void clickingSearchNavigatesToSearch() {
        Article article = TestDataFactory.makeArticle("Article One");
        stubDataManagerGetArticlesByTag(Single.just(Collections.singletonList(article)));
        Tag objective = TestDataFactory.makeObjective("design");
        Intent intent = TagActivity.getStartIntent(InstrumentationRegistry.getTargetContext(),
                objective, TagActivity.ARTICLE_TAB_INDEX);
        main.launchActivity(intent);

        onView(withId(R.id.action_search))
                .perform(click());

        onView(withId(R.id.edit_text_search))
                .check(matches(isDisplayed()));
    }

    /**
     * Test TODO:
     * - Scrolling the three different lists with multiple items.
     */

    private void checkAppBarViewsDisplay(Tag tag) {
        boolean isObjective = tag instanceof Objective;

        /*
         * Workaround: we should always check that the title is being displayed, however Espresso
         * seems to not like the CollapsingToolbarLayout (used only on tablets) and it says that the
         * title is not visible. So for now, if it's a tablet we check the title is present but not
         * displayed.
         */

        String title = (isObjective) ? ((Objective) tag).getShortTitleUppercase() : tag.title;
        onView(withText(equalToIgnoringCase(title)))
                .check(matches(mIsTabletLayout &&
                        isObjective ? not(isDisplayed()) : isDisplayed()));

        onView(withText(R.string.tab_title_articles))
                .check(matches(isDisplayed()));
        onView(withText(R.string.tab_title_externals))
                .check(matches(isDisplayed()));
        onView(withText(R.string.tab_title_videos))
                .check(matches(isDisplayed()));

        ViewAssertion headerAssertion;
        if (mIsTabletLayout && isObjective) {
            //Tablet layout and objective, the header views should always display
            headerAssertion = matches(isDisplayed());
        } else if (mIsTabletLayout) {
            //Tablet layout but not objective, the header views are hidden
            headerAssertion = matches(not(isDisplayed()));
        } else {
            //Phone layout, the header are not presents at all
            headerAssertion = doesNotExist();
        }

        onView(withId(R.id.layout_header))
                .check(headerAssertion);
        onView(withId(R.id.image_header_avatar))
                .check(headerAssertion);
    }

    private void stubDataManagerGetVideosByTag(Single<List<Video>> single) {
        when(component.getMockDataManager()
                .getVideosByTag(anyString(), anyString(), anyInt(), Mockito.nullable(SortBy.class)))
                .thenReturn(single);
    }

    private void stubDataManagerGetExternalsByTag(Single<List<External>> single) {
        when(component.getMockDataManager()
                .getExternalsByTag(anyString(), anyString(), anyInt(),
                        Mockito.nullable(SortBy.class)))
                .thenReturn(single);
    }

    private void stubDataManagerGetArticlesByTag(Single<List<Article>> single) {
        when(component.getMockDataManager()
                .getArticlesByTag(anyString(), anyString(), Mockito.nullable(SortBy.class)))
                .thenReturn(single);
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

    private void stubConnectivityHelperIsNetworkConnected(boolean connected) {
        when(component.getMockConnectivityHelper().isNetworkConnected())
                .thenReturn(connected);
    }

    private void collapseAppBar() {
        onView(withId(R.id.app_bar))
                .perform(swipeUp());
    }

}
