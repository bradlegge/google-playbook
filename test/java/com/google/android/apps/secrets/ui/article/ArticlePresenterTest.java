package com.google.android.apps.secrets.ui.article;

import android.text.Spanned;

import com.google.android.apps.secrets.data.BusEvent;
import com.google.android.apps.secrets.data.DataManager;
import com.google.android.apps.secrets.data.model.Tag;
import com.google.android.apps.secrets.data.model.TextSize;
import com.google.android.apps.secrets.data.model.article.Actions;
import com.google.android.apps.secrets.data.model.article.Article;
import com.google.android.apps.secrets.data.model.article.ContentBlock;
import com.google.android.apps.secrets.data.model.article.ImageContentBlock;
import com.google.android.apps.secrets.data.model.article.Span;
import com.google.android.apps.secrets.data.model.article.TextContentBlock;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.RxSchedulersOverrideRule;
import com.google.android.apps.secrets.ui.article.span.CharacterSpansApplier;
import com.google.android.apps.secrets.ui.article.span.TextBlocksToSpannedConverter;
import com.google.android.apps.secrets.ui.common.ContentRefreshHelper;
import com.google.android.apps.secrets.util.AnalyticsManager;
import com.google.android.apps.secrets.util.ConnectivityHelper;
import com.google.android.apps.secrets.util.RxEventBus;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;

import rx.Single;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ArticlePresenterTest {

    private ArticlePresenter mArticlePresenter;
    private RxEventBus mEventBus;

    @Mock AnalyticsManager mAnalyticsManager;
    @Mock ArticleMvpView mMockArticleMvpView;
    @Mock DataManager mMockDataManager;
    @Mock TextBlocksToSpannedConverter mMockConverter;
    @Mock CharacterSpansApplier mCharacterSpansApplier;
    @Mock ConnectivityHelper mMockConnectivityHelper;

    @Rule
    public final RxSchedulersOverrideRule mOverrideSchedulersRule = new RxSchedulersOverrideRule();

    @Before
    public void setUp() {
        when(mMockConverter.getCharacterSpansApplier()).thenReturn(mCharacterSpansApplier);
        when(mCharacterSpansApplier.applyToText(anyString(), ArgumentMatchers.<Span>anyList()))
                .thenReturn(mock(Spanned.class));
        when(mMockDataManager.getArticleTextSize()).thenReturn(Single.just(TextSize.NORMAL));
        mEventBus = new RxEventBus();
        ContentRefreshHelper contentRefreshHelper = new ContentRefreshHelper(mEventBus);
        mArticlePresenter = new ArticlePresenter(mMockDataManager, mAnalyticsManager,
                mMockConverter, mEventBus, contentRefreshHelper, mMockConnectivityHelper);
        mArticlePresenter.attachView(mMockArticleMvpView);

        when(mMockConverter
                .convert(ArgumentMatchers.<TextContentBlock>anyList(),
                         any(Locale.class), any(TextSize.class)))
                .thenReturn(mock(Spanned.class));
        stubDataManagerIsUserSignedIn(true);
    }

    @After
    public void detachView() {
        mArticlePresenter.detachView();
    }

    @Test
    public void getArticlesSucceedsAndShowsTextBlockFromArticle() {
        Article article = TestDataFactory.makeArticle();
        article.content = TestDataFactory.makeArticleContent(
                new ContentBlock.Type[]{ ContentBlock.Type.PARAGRAPH });
        stubDataManagerGetArticleOffline(Single.just(article));

        mArticlePresenter.getArticle(article.id, false, false);

        verify(mMockArticleMvpView).showHeroImage(article.hero);
        verify(mMockArticleMvpView).showTitle(article.name);
        verify(mMockArticleMvpView, times(1)).addContentSpannedText(
                any(Spanned.class), any(TextSize.class));
        verify(mMockArticleMvpView, never()).addContentImage(any(ImageContentBlock.class));
    }

    @Test
    public void getArticlesSucceedsAndShowsImageBlockFromArticle() {
        Article article = TestDataFactory.makeArticle();
        article.content = TestDataFactory.makeArticleContent(
                new ContentBlock.Type[]{ ContentBlock.Type.IMAGE });
        stubDataManagerGetArticleOffline(Single.just(article));

        mArticlePresenter.getArticle(article.id, false, false);

        verify(mMockArticleMvpView).showHeroImage(article.hero);
        verify(mMockArticleMvpView).showTitle(article.name);
        verify(mMockArticleMvpView, times(1)).addContentImage(any(ImageContentBlock.class));
        verify(mMockArticleMvpView, never()).addContentSpannedText(
                any(Spanned.class), any(TextSize.class));
    }

    @Test
    public void getArticlesSucceedsAndShowsMultipleBlocksFromArticle() {
        Article article = TestDataFactory.makeArticle();
        ContentBlock.Type[] types = new ContentBlock.Type[] {
                ContentBlock.Type.PARAGRAPH,
                ContentBlock.Type.IMAGE,
                ContentBlock.Type.PARAGRAPH};
        article.content = TestDataFactory.makeArticleContent(types);
        stubDataManagerGetArticleOffline(Single.just(article));

        mArticlePresenter.getArticle(article.id, false, false);

        verify(mMockArticleMvpView).showHeroImage(article.hero);
        verify(mMockArticleMvpView).showTitle(article.name);
        verify(mMockArticleMvpView, times(1)).addContentImage(any(ImageContentBlock.class));
        verify(mMockArticleMvpView, times(2)).addContentSpannedText(
                any(Spanned.class), any(TextSize.class));
    }

    @Test
    public void getArticlesSucceedsAndShowsActions() {
        Article article = TestDataFactory.makeArticle("withActions");
        article.content = TestDataFactory.makeArticleContent(
                new ContentBlock.Type[]{ ContentBlock.Type.PARAGRAPH });
        stubDataManagerGetArticleOffline(Single.just(article));

        mArticlePresenter.getArticle(article.id, false, false);

        verify(mMockArticleMvpView, times(article.actions.items.size()))
                .showActionPlanItem(eq(article.actions.type), any(Spanned.class));
    }

    @Test
    public void getArticlesSucceedsWithNoActions() {
        Article article = TestDataFactory.makeArticle("withActions");
        article.actions = null;
        stubDataManagerGetArticleOffline(Single.just(article));

        mArticlePresenter.getArticle(article.id, false, false);

        verify(mMockArticleMvpView, never())
                .showActionPlanItem(any(Actions.Type.class), any(Spanned.class));
    }

    @Test
    public void getArticleUsesCachedResult() {
        Article article = TestDataFactory.makeArticle();
        stubDataManagerGetArticleOffline(Single.just(article));

        mArticlePresenter.getArticle(article.id, false, false);
        // This call should return the previous result and don't call the DataManager again.
        mArticlePresenter.getArticle(article.id, true, false);

        verify(mMockDataManager, times(1)).getArticleOffline(eq(article.id), anyString());
    }

    @Test
    public void getArticlesFailsAndShowsArticleLoadError() {
        stubDataManagerGetArticleOffline(Single.<Article>error(new RuntimeException()));

        mArticlePresenter.getArticle(TestDataFactory.randomUuid(), false, false);

        verify(mMockArticleMvpView).showArticleLoadError();
    }

    @Test
    public void getArticleShowsOfflineView() {
        stubConnectivityHelperIsNetworkConnected(false);
        stubDataManagerGetArticleOffline(Single.<Article>error(new IOException()));

        mArticlePresenter.getArticle(TestDataFactory.randomUuid(), false, false);

        verify(mMockArticleMvpView).showOfflineView();
    }

    @Test
    public void getArticlesSucceedsAndShowsTags() {
        Article article = TestDataFactory.makeArticle();
        article.content = new ArrayList<>();
        article.tags = TestDataFactory.makeTagList(5);
        stubDataManagerGetArticleOffline(Single.just(article));

        mArticlePresenter.getArticle(article.id, false, false);

        verify(mMockArticleMvpView).showTags(article.tags);
        verify(mMockArticleMvpView, never()).showArticleLoadError();
    }

    @Test
    public void getArticlesSucceedsWithNoTags() {
        Article article = TestDataFactory.makeArticle();
        article.tags = null;
        stubDataManagerGetArticleOffline(Single.just(article));

        mArticlePresenter.getArticle(article.id, false, false);

        verify(mMockArticleMvpView, never()).showTags(ArgumentMatchers.<Tag>anyList());
        verify(mMockArticleMvpView, never()).showArticleLoadError();
    }

    @Test
    public void getArticleSucceedsAndShowsExamples() {
        Article article = TestDataFactory.makeArticle();
        stubDataManagerGetArticleOffline(Single.just(article));

        mArticlePresenter.getArticle(article.id, false, false);

        verify(mMockArticleMvpView).showExamples(article.examples);
    }

    @Test
    public void getArticleSucceedsWithNoExamples() {
        Article article = TestDataFactory.makeArticle();
        article.examples = null;
        stubDataManagerGetArticleOffline(Single.just(article));

        mArticlePresenter.getArticle(article.id, false, false);

        verify(mMockArticleMvpView, never()).showExamples(article.examples);
        verify(mMockArticleMvpView, never()).showArticleLoadError();
        verify(mMockArticleMvpView).showRating(article.rating);
    }

    @Test
    public void getArticleSucceedsAndCallsSetShareButtonVisibility() {
        Article article = TestDataFactory.makeArticle();
        stubDataManagerGetArticleOffline(Single.just(article));

        mArticlePresenter.getArticle(article.id, false, false);

        verify(mMockArticleMvpView).setShareButtonVisibility(true);
    }

    @Test
    public void getArticleFailsAndCallsSetShareButtonVisibility() {
        stubDataManagerGetArticleOffline(Single.<Article>error(new RuntimeException()));

        mArticlePresenter.getArticle(TestDataFactory.randomUuid(), false, false);

        verify(mMockArticleMvpView).setShareButtonVisibility(false);
    }

    @Test
    public void getArticleShowsRatingWhenSignedIn() {
        Article article = TestDataFactory.makeArticle();
        article.content = new ArrayList<>();
        article.rating = 3;
        stubDataManagerGetArticleOffline(Single.just(article));

        mArticlePresenter.getArticle(article.id, false, false);
        verify(mMockArticleMvpView).showRating(article.rating);
    }

    @Test
    public void getArticleDoesntShowRatingWhenNotSignedIn() {
        Article article = TestDataFactory.makeArticle();
        article.content = new ArrayList<>();
        stubDataManagerGetArticleOffline(Single.just(article));
        stubDataManagerIsUserSignedIn(false);

        mArticlePresenter.getArticle(article.id, false, false);
        verify(mMockArticleMvpView, never()).showRating(anyInt());
    }

    @Test
    public void getArticleShowsZeroRatingWhenRatingIsNull() {
        Article article = TestDataFactory.makeArticle();
        article.content = new ArrayList<>();
        article.rating = null;
        stubDataManagerGetArticleOffline(Single.just(article));

        mArticlePresenter.getArticle(article.id, false, false);
        verify(mMockArticleMvpView).showRating(0);
        verify(mMockArticleMvpView, never()).showArticleLoadError();
    }

    @Test
    public void sendContentRatingEventShowsContentRatingError() {
        mArticlePresenter.mArticle = TestDataFactory.makeArticle();
        mEventBus.post(new BusEvent.ContentRatingError());
        verify(mMockArticleMvpView).showRatingError();
        verify(mMockArticleMvpView).showRating(anyInt());
    }

    @Test
    public void getArticleCallsMarkReadIfUnread() {
        Article article = TestDataFactory.makeArticle();
        article.read = false;
        stubDataManagerGetArticleOffline(Single.just(article));

        mArticlePresenter.getArticle(article.id, false, false);

        verify(mMockArticleMvpView).markArticleRead(article.id);
    }

    @Test
    public void getArticleDoesntCallMarkReadIfRead() {
        Article article = TestDataFactory.makeArticle();
        article.read = true;
        stubDataManagerGetArticleOffline(Single.just(article));

        mArticlePresenter.getArticle(article.id, false, false);

        verify(mMockArticleMvpView, never()).markArticleRead(article.id);
    }

    @Test
    public void getArticleWithShareFlagTrueOpensShareLauncher() {
        Article article = TestDataFactory.makeArticle();
        stubDataManagerGetArticleOffline(Single.just(article));
        mArticlePresenter.getArticle(article.id, false, true);

        verify(mMockArticleMvpView).openShareLauncher(article.name + " " + article.shareUrl);
    }

    @Test
    public void shareArticleCallsOpenShareLauncher() {
        mArticlePresenter.mArticle = TestDataFactory.makeArticle();
        mArticlePresenter.shareArticle();

        verify(mMockArticleMvpView).openShareLauncher(
                mArticlePresenter.mArticle.name + " " + mArticlePresenter.mArticle.shareUrl);
    }

    @Test
    public void shareActionsCallsOpenShareLauncher() {
        Article article = TestDataFactory.makeArticle();
        article.actions.items = TestDataFactory.makeActionItemList(2);
        mArticlePresenter.mArticle = article;
        mArticlePresenter.shareActions();

        verify(mMockArticleMvpView).openShareLauncher("- " + article.actions.items.get(0).text
                + "\n- " + article.actions.items.get(1).text);
    }

    @Test
    public void getArticleShowsActionsIfUserSignedIn() {
        Article article = TestDataFactory.makeArticle();
        stubDataManagerGetArticleOffline(Single.just(article));

        mArticlePresenter.getArticle(article.id, false, false);

        verify(mMockArticleMvpView).showArticleActions(article);
        verify(mMockArticleMvpView).setActionBarSaveButtonVisibility(true);
        verify(mMockArticleMvpView).setActionBarSaveButtonState(article.saved);
    }

    @Test
    public void getArticleDoesNotShowActionsIfUserSignedOut() {
        stubDataManagerIsUserSignedIn(false);
        Article article = TestDataFactory.makeArticle();
        stubDataManagerGetArticleOffline(Single.just(article));

        mArticlePresenter.getArticle(article.id, false, false);

        verify(mMockArticleMvpView).setActionBarSaveButtonVisibility(false);
        verify(mMockArticleMvpView).hideArticleActions();

        verify(mMockArticleMvpView, never()).showArticleActions(any(Article.class));
        verify(mMockArticleMvpView, never()).setActionBarSaveButtonState(anyBoolean());
    }

    @Test
    public void receivingSignedInEventRefreshesArticle() {
        checkArticleRefreshesWhenReceivingEvent(new BusEvent.UserSignedIn(
                TestDataFactory.makeUser("jemma"),
                TestDataFactory.makeUserSettings()));
    }

    @Test
    public void receivingSignedOutEventRefreshesArticle() {
        checkArticleRefreshesWhenReceivingEvent(new BusEvent.UserSignedOut());
    }

    @Test
    public void receivingLanguageUpdatedEventRefreshesArticle() {
        checkArticleRefreshesWhenReceivingEvent(new BusEvent.LanguageUpdated());
    }

    @Test
    public void receivingSavedContentServiceErrorEventRevertsState() {
        Article article = TestDataFactory.makeArticle();
        article.saved = false;
        mArticlePresenter.mArticle = article;
        mEventBus.post(new BusEvent
                .SavedContentServiceError(TestDataFactory.randomUuid(), !article.saved));

        verify(mMockArticleMvpView).showContentActionError();
        verify(mMockArticleMvpView).updateContentActionsView(article);
    }

    @Test
    public void setArticleSavedStartsSaveArticleServiceAndUpdatesViews() {
        stubConnectivityHelperIsNetworkConnected(true);
        Article article = TestDataFactory.makeArticle();
        article.saved = false;
        mArticlePresenter.mArticle = article;

        mArticlePresenter.setArticleSaved(true);

        verify(mMockArticleMvpView).startArticleSavedService(article, true);
        verify(mMockArticleMvpView).setActionBarSaveButtonState(true);
        verify(mMockArticleMvpView).updateContentActionsView(article);
    }

    @Test
    public void setArticleSavedWhenNetworkNotConnectedShowsOfflineSnackbar() {
        stubConnectivityHelperIsNetworkConnected(false);
        Article article = TestDataFactory.makeArticle();
        article.saved = false;
        mArticlePresenter.mArticle = article;

        mArticlePresenter.setArticleSaved(true);

        verify(mMockArticleMvpView).showContentActionOfflineSnackbar();
    }

    @Test
    public void onRatingChanged() {
        mArticlePresenter.mArticle = TestDataFactory.makeArticle();
        mArticlePresenter.mArticle.rating = 1;

        int newRating = 3;
        mArticlePresenter.onRatingChanged(newRating);

        assertEquals(newRating, (int) mArticlePresenter.mArticle.rating);
    }

    /***** Helper methods *****/

    private void stubDataManagerGetArticleOffline(Single<Article> single) {
        when(mMockDataManager.getArticleOffline(anyString(), anyString()))
                .thenReturn(single);
    }

    private void stubDataManagerIsUserSignedIn(boolean isSignedIn) {
        when(mMockDataManager.isUserSignedIn())
                .thenReturn(Single.just(isSignedIn));
    }

    private void stubConnectivityHelperIsNetworkConnected(boolean connected) {
        when(mMockConnectivityHelper.isNetworkConnected())
                .thenReturn(connected);
    }

    private void checkArticleRefreshesWhenReceivingEvent(Object event) {
        Article article = TestDataFactory.makeArticle();
        stubDataManagerGetArticleOffline(Single.just(article));
        mArticlePresenter.mArticle = article;
        mEventBus.post(event);

        verify(mMockArticleMvpView).showHeroImage(article.hero);
        verify(mMockArticleMvpView).showTitle(article.name);
        verify(mMockArticleMvpView, never()).showArticleLoadError();
    }

}