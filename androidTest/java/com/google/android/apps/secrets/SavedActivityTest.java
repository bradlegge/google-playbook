package com.google.android.apps.secrets;

import android.content.Intent;
import android.support.test.InstrumentationRegistry;
import android.support.test.espresso.intent.rule.IntentsTestRule;
import android.support.test.runner.AndroidJUnit4;

import com.google.android.apps.secrets.data.BusEvent;
import com.google.android.apps.secrets.data.model.Content;
import com.google.android.apps.secrets.data.model.ContentData;
import com.google.android.apps.secrets.data.model.External;
import com.google.android.apps.secrets.data.model.Video;
import com.google.android.apps.secrets.data.model.article.Article;
import com.google.android.apps.secrets.test.common.TestComponentRule;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.ui.saved.SavedActivity;
import com.google.android.apps.secrets.util.ActionsTestHelper;
import com.google.android.apps.secrets.util.ContentTestHelper;
import com.google.android.apps.secrets.util.DisplayMetricsUtil;
import com.google.android.apps.secrets.util.ErrorTestUtil;
import com.google.android.apps.secrets.util.FeedbackTestUtil;
import com.google.android.apps.secrets.util.ShareTestUtil;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.RuleChain;
import org.junit.rules.TestRule;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import rx.Completable;
import rx.Observable;
import rx.Single;

import static android.support.test.espresso.Espresso.onView;
import static android.support.test.espresso.assertion.ViewAssertions.matches;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.withId;
import static android.support.test.espresso.matcher.ViewMatchers.withText;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(AndroidJUnit4.class)
public class SavedActivityTest {

    public final TestComponentRule component =
            new TestComponentRule(InstrumentationRegistry.getTargetContext());
    public final IntentsTestRule<SavedActivity> main =
            new IntentsTestRule<SavedActivity>(SavedActivity.class, false, false) {
                @Override
                protected Intent getActivityIntent() {
                    return SavedActivity.getStartIntent(InstrumentationRegistry.getContext());
                }
            };

    // TestComponentRule needs to go first to make sure the Dagger ApplicationTestComponent is set
    // in the Application before any Activity is launched.
    @Rule
    public TestRule chain = RuleChain.outerRule(component).around(main);

    // FIXME : alistairsykes 28/02/2017 : Tests break when testing in multiwindow with small screen
    public final boolean mIsTabletLayout =
            DisplayMetricsUtil.isWindowSw(InstrumentationRegistry.getTargetContext(),
                    DisplayMetricsUtil.DP_SW_TABLET_LAYOUT);
    public final ActionsTestHelper mActionsTestHelper = new ActionsTestHelper(
            mIsTabletLayout, component.getTestComponent().eventBus());
    public final ContentTestHelper mContentTestHelper = new ContentTestHelper(mIsTabletLayout);

    @Before
    public void setUp() {
        // Default required stubs, each single test can override these.
        when(component.getMockDataManager().shouldShowSignInScreen())
                .thenReturn(Single.just(false));
        when(component.getMockDataManager().getSignedInUser())
                .thenReturn(Single.just(TestDataFactory.makeUser("ribot")));
        when(component.getMockDataManager().loadUserSettings())
                .thenReturn(Observable.just(TestDataFactory.makeUserSettings()));
    }

    @Test
    public void savedContentArticleViewsDisplay() {
        Article article = TestDataFactory.makeArticle();
        ContentData data = new ContentData(Collections.<Content>singletonList(article));
        stubDataManagerGetSavedContentOffline(Single.just(data));
        main.launchActivity(null);

        mContentTestHelper.checkArticleItemViewsDisplay(article);
    }

    @Test
    public void checkNewTextIsShownOnArticleItem() {
        Article article = TestDataFactory.makeArticle();
        article.isNew = true;
        ContentData data = new ContentData(Collections.<Content>singletonList(article));
        stubDataManagerGetSavedContentOffline(Single.just(data));

        main.launchActivity(null);

        mContentTestHelper.checkNewTextIsShownOnContentItem();
    }

    @Test
    public void checkNewTextIsNotShownOnReadArticleItem() {
        Article article = TestDataFactory.makeArticle();
        article.read = true;
        article.isNew = true;
        ContentData data = new ContentData(Collections.<Content>singletonList(article));
        stubDataManagerGetSavedContentOffline(Single.just(data));

        main.launchActivity(null);

        mContentTestHelper.checkNewTextIsNotShownOnContentItem();
    }

    @Test
    public void clickingArticleOpensArticleActivity() {
        Article article = TestDataFactory.makeArticle();
        ContentData data = new ContentData(Collections.<Content>singletonList(article));
        stubDataManagerIsUserSignedIn(false);
        stubDataManagerGetSavedContentOffline(Single.just(data));
        stubDataManagerSetReadState();
        //Also stub get article for this specific test because it opens the Article activity.
        when(component.getMockDataManager().getArticleOffline(anyString(), anyString()))
                .thenReturn(Single.just(article));

        main.launchActivity(null);

        mContentTestHelper.checkClickingArticleOpensArticleActivity(article);
    }

    @Test
    public void savedExternalItemViewsDisplay() {
        External external = TestDataFactory.makeExternal();
        ContentData data = new ContentData(Collections.<Content>singletonList(external));
        stubDataManagerGetSavedContentOffline(Single.just(data));

        main.launchActivity(null);

        mContentTestHelper.checkExternalArticleItemViewsDisplay(external);
    }

    @Test
    public void checkNewTextIsShownOnExternalItem() {
        External external = TestDataFactory.makeExternal();
        external.isNew = true;
        ContentData data = new ContentData(Collections.<Content>singletonList(external));
        stubDataManagerGetSavedContentOffline(Single.just(data));

        main.launchActivity(null);

        mContentTestHelper.checkNewTextIsShownOnContentItem();
    }

    @Test
    public void checkNewTextIsNotShownOnReadExternalItem() {
        External external = TestDataFactory.makeExternal();
        external.read = true;
        external.isNew = true;
        ContentData data = new ContentData(Collections.<Content>singletonList(external));
        stubDataManagerGetSavedContentOffline(Single.just(data));

        main.launchActivity(null);

        mContentTestHelper.checkNewTextIsNotShownOnContentItem();
    }

    @Test
    public void clickingExternalLaunchesActionViewIntent() {
        External external = TestDataFactory.makeExternal();
        ContentData data = new ContentData(Collections.<Content>singletonList(external));
        stubDataManagerGetSavedContentOffline(Single.just(data));
        stubDataManagerSetReadState();

        main.launchActivity(null);

        mContentTestHelper.checkClickingExternalLaunchesActionViewIntent(external);
    }

    @Test
    public void savedVideoItemViewsDisplay() {
        Video video = TestDataFactory.makeVideo();
        ContentData data = new ContentData(Collections.<Content>singletonList(video));
        stubDataManagerGetSavedContentOffline(Single.just(data));

        main.launchActivity(null);

        mContentTestHelper.checkVideoItemViewDisplays(video);
    }

    @Test
    public void checkNewTextIsShownOnVideoItem() {
        Video video = TestDataFactory.makeVideo();
        video.isNew = true;
        ContentData data = new ContentData(Collections.<Content>singletonList(video));
        stubDataManagerGetSavedContentOffline(Single.just(data));

        main.launchActivity(null);

        mContentTestHelper.checkNewTextIsShownOnContentItem();
    }

    @Test
    public void checkNewTextIsNotShownOnReadVideoItem() {
        Video video = TestDataFactory.makeVideo();
        video.read = true;
        video.isNew = true;
        ContentData data = new ContentData(Collections.<Content>singletonList(video));
        stubDataManagerGetSavedContentOffline(Single.just(data));

        main.launchActivity(null);

        mContentTestHelper.checkNewTextIsNotShownOnContentItem();
    }

    @Test
    public void clickingVideoLaunchesActionViewIntentWithYouTubeUri() {
        // This video has a youtubeId so the intent should try to open the youtube app
        // directly by using the "vnd.youtube:<youtube_id>" URI.
        Video video = TestDataFactory.makeVideo();
        ContentData data = new ContentData(Collections.<Content>singletonList(video));
        stubDataManagerGetSavedContentOffline(Single.just(data));
        stubDataManagerSetReadState();

        main.launchActivity(null);

        mContentTestHelper.checkClickingVideoLaunchesActionViewIntentWithYouTubeUri(video);
    }

    @Test
    public void clickingVideoLaunchesActionViewIntentWithVideoUrl() {
        // Use a video without youtubeId so the intent should try to open the video URL
        Video video = TestDataFactory.makeVideo();
        video.youtubeId = null;
        ContentData data = new ContentData(Collections.<Content>singletonList(video));
        stubDataManagerGetSavedContentOffline(Single.just(data));
        stubDataManagerSetReadState();

        main.launchActivity(null);

        mContentTestHelper.checkClickingVideoLaunchesActionViewIntentWithVideoUrl(video);
    }

    @Test
    public void emptyStateDisplaysWhenThereIsNoSavedData() {
        ContentData data = new ContentData(Collections.<Content>emptyList());
        stubDataManagerGetSavedContentOffline(Single.just(data));
        main.launchActivity(null);

        onView(withId(R.id.image_empty))
                .check(matches(isDisplayed()));
        onView(withText(R.string.saved_empty_title))
                .check(matches(isDisplayed()));
        onView(withText(R.string.saved_empty_description))
                .check(matches(isDisplayed()));
        onView(withId(R.id.button_action))
                .check(matches(isDisplayed()));
    }

    /** The two below tests require mocking of the home section calls
    @Test
    public void emptyStateNavigatesToHome() {
        ContentData savedData = new ContentData(Collections.<Content>emptyList());
        stubDataManagerGetSavedContentOffline(Single.just(savedData));
        stubDataManagerIsUserSignedIn(true);
        main.launchActivity(null);

        onView(withId(R.id.button_action))
                .perform(click());
        onView(allOf(withText(R.string.title_home), isDisplayed()))
                .check(matches(isDisplayed()));
    }

    @Test
    public void navigatesToHomeWhenReceivesSignOutEvent() {
        ContentData savedData = new ContentData(Collections.<Content>emptyList());

        stubDataManagerGetSavedContentOffline(Single.just(savedData));
        stubDataManagerClearSignedInUserData(Completable.complete());
        stubDataManagerIsUserSignedIn(true);

        main.launchActivity(null);

        onView(allOf(withText(R.string.title_saved), isDisplayed()))
                .check(matches(isDisplayed()));

        component.getTestComponent().eventBus().post(new BusEvent.UserSignedOut());

        onView(allOf(withText(R.string.title_for_you), isDisplayed()))
                .check(matches(isDisplayed()));
    }
     **/

    @Test
    public void errorViewDisplaysWhenLoadingContentFails() {
        stubDataManagerGetSavedContentOffline(Single.<ContentData>error(new RuntimeException()));
        main.launchActivity(null);

        ErrorTestUtil.checkErrorViewsDisplay();
    }

    @Test
    public void clickingErrorReloadButtonReloadsContent() {
        stubDataManagerGetSavedContentOffline(Single.<ContentData>error(new RuntimeException()));
        main.launchActivity(null);

        Article article = TestDataFactory.makeArticle();
        ContentData data = new ContentData(Collections.<Content>singletonList(article));
        stubDataManagerGetSavedContentOffline(Single.just(data));

        ErrorTestUtil.checkClickingReloadShowsContentWithText(article.name);
    }

    @Test
    public void clickingErrorContactButtonStartsIntent() {
        stubDataManagerGetSavedContentOffline(Single.<ContentData>error(new RuntimeException()));
        main.launchActivity(null);

        FeedbackTestUtil.checkContactButtonStartsCorrectIntent();
    }

    /**** Content Actions Tests below ****/

    @Test
    public void articleActionsDisplay() {
        Article article = TestDataFactory.makeArticle();
        article.saved = true;
        stubDataManagerGetSavedDataContent(article);

        main.launchActivity(null);

        mActionsTestHelper.openContentActions(article);
        mActionsTestHelper.checkActionsDisplay(main.getActivity(),
                new int[] {
                        R.string.action_share,
                        R.string.action_save_reverse,
                });
    }

    @Test
    public void externalArticleActionsDisplay() {
        External external = TestDataFactory.makeExternal();
        external.saved = true;
        stubDataManagerGetSavedDataContent(external);

        main.launchActivity(null);

        mActionsTestHelper.openContentActions(external);
        mActionsTestHelper.checkActionsDisplay(main.getActivity(),
                new int[] {
                        R.string.action_share,
                        R.string.action_save_reverse,
                });
    }

    @Test
    public void videoActionsDisplay() {
        Video video = TestDataFactory.makeVideo();
        video.saved = true;
        stubDataManagerGetSavedDataContent(video);

        main.launchActivity(null);

        mActionsTestHelper.openContentActions(video);
        mActionsTestHelper.checkActionsDisplay(main.getActivity(),
                new int[] {
                        R.string.action_share,
                        R.string.action_save_reverse,
                });
    }

    @Test
    public void clickingSaveChangesArticleStateToSavedAndShowsMessage() throws Exception {
        stubConnectivityHelperIsNetworkConnected(true);
        Article article = TestDataFactory.makeArticle();
        article.saved = false;
        stubDataManagerGetSavedDataContent(article);
        stubDataManagerIsUserSignedIn(true);
        stubDataManagerSaveContentOffline(Single.just((Content) article));

        main.launchActivity(null);

        mActionsTestHelper.openContentActions(article);
        mActionsTestHelper
                .checkClickingSaveChangesStateToSavedAndShowsMessage(main.getActivity(), article);
    }

    @Test
    public void clickingSavedChangesArticleStateToSaveAndShowsMessage() throws Exception {
        stubConnectivityHelperIsNetworkConnected(true);
        Article article = TestDataFactory.makeArticle();
        article.saved = true;
        stubDataManagerGetSavedDataContent(article);
        stubDataManagerIsUserSignedIn(true);
        stubDataManagerUnsaveOfflineContent(Completable.complete());

        main.launchActivity(null);

        mActionsTestHelper.openContentActions(article);
        mActionsTestHelper
                .checkClickingSavedChangesStateToSaveAndShowsMessage(main.getActivity(), article);
    }

    @Test
    public void clickingSavedWhenSignedOutShowsSignInMessage() throws Exception {
        stubConnectivityHelperIsNetworkConnected(true);
        Article article = TestDataFactory.makeArticle();
        article.saved = true;
        stubDataManagerGetSavedDataContent(article);
        stubDataManagerIsUserSignedIn(false);

        main.launchActivity(null);

        mActionsTestHelper.openContentActions(article);
        mActionsTestHelper.clickActionWithText(main.getActivity(), R.string.action_save_reverse);
        mActionsTestHelper.checkMessageShows(R.string.error_action_sign_in_required);
    }

    @Test
    public void clickingShareActionOpensShareChooser() {
        Article article = TestDataFactory.makeArticle();
        stubDataManagerGetSavedDataContent(article);

        main.launchActivity(null);

        ShareTestUtil.stubShareChooserIntent();

        mActionsTestHelper.openContentActions(article);
        mActionsTestHelper.clickActionWithText(main.getActivity(), R.string.action_share);

        ShareTestUtil.checkShareChooserIntentStarted();
    }

    @Test
    public void sendSavedContentServiceErrorEventShowsErrorMessage() throws Exception {
        Article article = TestDataFactory.makeArticle();
        article.saved = true;
        stubDataManagerGetSavedDataContent(article);

        main.launchActivity(null);

        mActionsTestHelper.checkSendingEventShowsErrorMessage(
                new BusEvent.SavedContentServiceError(article.id, true), main.getActivity());
    }

    /**
     *
     * This functionality has been hidden for launch as sorting is not implemented yet.
     *
    @Test
    public void clickingSortOptionReloadsContent() {
        Article article = TestDataFactory.makeArticle("Article One");
        ContentData data = new ContentData(Collections.<Content>singletonList(article));
        stubDataManagerGetSavedContentOffline(Single.just(data));
        stubDataManagerIsUserSignedIn(true);

        main.launchActivity(null);

        Article sortedArticle = TestDataFactory.makeArticle("Article Two");
        sortedArticle.completed = true;
        ContentData sortedData = new ContentData(Collections.<Content>singletonList(sortedArticle));
        stubDataManagerGetSavedContentOffline(Single.just(sortedData));

        SortTestUtil.checkClickingSortOptionsShowsSortedContent(sortedArticle.name);
    }
    */

    /**** Helper methods ****/

    private void stubDataManagerGetSavedDataContent(Content... contents) {
        ArrayList<Content> contentList = new ArrayList<>();
        contentList.addAll(Arrays.asList(contents));
        stubDataManagerGetSavedContentOffline(Single.just(new ContentData(contentList)));
    }

    private void stubDataManagerGetSavedContentOffline(Single<ContentData> single) {
        when(component.getMockDataManager().getSavedContentOffline())
                .thenReturn(single);
    }

    private void stubDataManagerSetReadState() {
        when(component.getMockDataManager().setContentRead(anyString(), anyBoolean()))
                .thenReturn(Completable.complete());
    }

    private void stubDataManagerClearSignedInUserData(Completable completable) {
        when(component.getMockDataManager().clearSignedInUserData())
                .thenReturn(completable);
    }

    private void stubDataManagerIsUserSignedIn(boolean isUserSignedIn) {
        when(component.getMockDataManager().isUserSignedIn())
                .thenReturn(Single.just(isUserSignedIn));
    }

    private void stubConnectivityHelperIsNetworkConnected(boolean connected) {
        when(component.getMockConnectivityHelper().isNetworkConnected())
                .thenReturn(connected);
    }

    private void stubDataManagerSaveContentOffline(Single<Content> single) {
        when(component.getMockDataManager().saveContentOffline(anyString()))
                .thenReturn(single);
    }

    private void stubDataManagerUnsaveOfflineContent(Completable completable) {
        when(component.getMockDataManager().unsaveOfflineContent(anyString()))
                .thenReturn(completable);
    }

}
