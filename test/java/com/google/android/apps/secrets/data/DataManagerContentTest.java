package com.google.android.apps.secrets.data;

import com.google.android.apps.secrets.data.local.DatabaseHelper;
import com.google.android.apps.secrets.data.local.PreferencesHelper;
import com.google.android.apps.secrets.data.model.Content;
import com.google.android.apps.secrets.data.model.ContentData;
import com.google.android.apps.secrets.data.model.External;
import com.google.android.apps.secrets.data.model.FeelingLuckyContent;
import com.google.android.apps.secrets.data.model.Objective;
import com.google.android.apps.secrets.data.model.SortBy;
import com.google.android.apps.secrets.data.model.TopGuide;
import com.google.android.apps.secrets.data.model.Video;
import com.google.android.apps.secrets.data.model.article.Article;
import com.google.android.apps.secrets.data.remote.SecretsService;
import com.google.android.apps.secrets.data.remote.SecretsService.RatingRequest;
import com.google.android.apps.secrets.fcm.FcmHelper;
import com.google.android.apps.secrets.fcm.NotificationChannelHelper;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.RxSchedulersOverrideRule;
import com.google.android.apps.secrets.util.LanguageUtil;
import com.google.android.apps.secrets.util.RxEventBus;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import rx.Completable;
import rx.Observable;
import rx.Single;
import rx.observers.TestSubscriber;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for DataManager methods related to retrieving/updating content (articles, videos, etc.)
 */
@RunWith(MockitoJUnitRunner.class)
public class DataManagerContentTest {

    @Mock SecretsService mMockSecretsService;
    @Mock DatabaseHelper mMockDatabaseHelper;
    @Mock PreferencesHelper mMockPreferencesHelper;
    @Mock RxEventBus mMockEventBus;
    @Mock FcmHelper mMockFcmHelper;
    @Mock OfflineImagesHelper mMockOfflineImagesHelper;
    @Mock NotificationChannelHelper mMockNotificationChannelHelper;
    DataManager mDataManager;

    @Rule
    // Must be added to every test class that targets app code that uses RxJava
    public final RxSchedulersOverrideRule mOverrideSchedulersRule = new RxSchedulersOverrideRule();

    @Before
    public void setUp() {
        mDataManager = new DataManager(
                mMockSecretsService,
                mMockDatabaseHelper,
                mMockPreferencesHelper,
                mMockEventBus,
                mMockFcmHelper,
                mMockOfflineImagesHelper,
                mMockNotificationChannelHelper);
    }

    @Test
    public void getContentCompletesAndEmitsContent() {
        stubPreferencesHelperGetAccessToken(null);
        checkGetContentCompletesAndEmitsArticle();
    }

    @Test
    public void getContentWhenSignedInCompletesAndEmitsContent() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        checkGetContentCompletesAndEmitsArticle();
    }

    //Common test body
    private void checkGetContentCompletesAndEmitsArticle() {
        String language = "en";
        Content content = TestDataFactory.makeArticle();
        stubSecretsServiceGetContent(Single.just(content));
        stubPreferencesHelperGetLanguage(language);

        TestSubscriber<Content> testSubscriber = new TestSubscriber<>();
        mDataManager.getContent(content.id, language).subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertValue(content);
    }

    @Test
    public void getContentSendsLanguageIfUserNotSignedIn() {
        String language = "en";
        Content content = TestDataFactory.makeArticle();
        stubPreferencesHelperGetAccessToken(null);
        stubSecretsServiceGetContent(Single.just(content));
        stubPreferencesHelperGetLanguage(language);

        mDataManager.getContent(content.id, language).subscribe();

        verify(mMockSecretsService).getContent(content.id, language);
        verify(mMockSecretsService, never()).getContentAuthorized(anyString(), anyString());
    }

    @Test
    public void getContentSendsAuthorizationIfUserSignedIn() {
        String language = "en";
        Content content = TestDataFactory.makeArticle();
        String token = TestDataFactory.randomUuid();
        stubPreferencesHelperGetAccessToken(token);
        stubSecretsServiceGetContent(Single.just(content));

        mDataManager.getContent(content.id, language).subscribe();

        verify(mMockSecretsService)
                .getContentAuthorized(SecretsService.Util.buildAuthorization(token), content.id);
        verify(mMockSecretsService, never()).getContent(anyString(), anyString());
    }

    @Test
    public void getFeelingLuckyContentIdCompletesAndEmitsContent() {
        stubPreferencesHelperGetAccessToken(null);
        checkGetFeelingLuckyContentCompletesAndEmitsContentId();
    }

    @Test
    public void getFeelingLuckyContentIdWhenSignedInCompletesAndEmitsContent() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        checkGetFeelingLuckyContentCompletesAndEmitsContentId();
    }

    //Common test body
    private void checkGetFeelingLuckyContentCompletesAndEmitsContentId() {
        String language = "en";

        FeelingLuckyContent content = TestDataFactory.makeFeelingLuckyContent();

        stubSecretsServiceGetFeelingLuckyContent(Single.just(content));
        stubPreferencesHelperGetLanguage(language);

        TestSubscriber<FeelingLuckyContent> testSubscriber = new TestSubscriber<>();
        mDataManager.getFeelingLuckyContent(language).subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertValue(content);
    }

    @Test
    public void getFeelingLuckyContentSendsLanguageIfUserNotSignedIn() {
        String language = "en";
        FeelingLuckyContent content = TestDataFactory.makeFeelingLuckyContent();
        stubPreferencesHelperGetAccessToken(null);
        stubSecretsServiceGetFeelingLuckyContent(Single.just(content));
        stubPreferencesHelperGetLanguage(language);

        mDataManager.getFeelingLuckyContent(language).subscribe();

        verify(mMockSecretsService).getFeelingLuckyContent(language);
        verify(mMockSecretsService, never()).getFeelingLuckyContentAuthorized(anyString());
    }

    @Test
    public void getFeelingLuckyContentSendsAuthorizationIfUserSignedIn() {
        String language = "en";
        FeelingLuckyContent content = TestDataFactory.makeFeelingLuckyContent();
        String token = TestDataFactory.randomUuid();
        stubPreferencesHelperGetAccessToken(token);
        stubSecretsServiceGetFeelingLuckyContent(Single.just(content));

        mDataManager.getFeelingLuckyContent(language).subscribe();

        verify(mMockSecretsService)
                .getFeelingLuckyContentAuthorized(SecretsService.Util.buildAuthorization(token));
        verify(mMockSecretsService, never()).getFeelingLuckyContent(anyString());
    }

    @Test
    public void getArticleCompletesAndEmitsArticle() {
        String language = "en";
        Article article = TestDataFactory.makeArticle();
        stubSecretsServiceGetContent(Single.just((Content) article));
        stubPreferencesHelperGetLanguage(language);

        TestSubscriber<Article> testSubscriber = new TestSubscriber<>();
        mDataManager.getArticle(article.id, language).subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertValue(article);
    }

    @Test
    public void getArticleErrorIfReturnedContentIsNotArticle() {
        String language = "en";
        Content content = TestDataFactory.makeVideo();
        stubSecretsServiceGetContent(Single.just(content));
        stubPreferencesHelperGetLanguage(language);

        TestSubscriber<Article> testSubscriber = new TestSubscriber<>();
        mDataManager.getArticle(content.id, language).subscribe(testSubscriber);
        testSubscriber.assertError(ClassCastException.class);
    }

    @Test
    public void getArticlesByTagCompletesAndEmitsArticles() {
        stubPreferencesHelperGetAccessToken(null);
        checkGetArticlesByTagCompletesAndEmitsArticles();
    }

    @Test
    public void getArticlesByTagWhenSignedInCompletesAndEmitsArticles() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        checkGetArticlesByTagCompletesAndEmitsArticles();
    }

    //Common test body
    private void checkGetArticlesByTagCompletesAndEmitsArticles() {
        String language = "en";
        String tagId = TestDataFactory.randomUuid();
        List<Article> articles = TestDataFactory.makeArticleList(5);
        stubSecretsServiceGetArticlesByTag(Single.just(articles));
        stubPreferencesHelperGetLanguage(language);

        TestSubscriber<List<Article>> testSubscriber = new TestSubscriber<>();
        mDataManager.getArticlesByTag(tagId, language, null).subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertValue(articles);
    }

    @Test
    public void getArticlesByTagSendsLanguageIfUserNotSignedIn() {
        String language = "en";
        String tagId = TestDataFactory.randomUuid();
        stubPreferencesHelperGetAccessToken(null);
        stubSecretsServiceGetArticlesByTag(Single.just(Collections.<Article>emptyList()));
        stubPreferencesHelperGetLanguage(language);
        SortBy sortBy = SortBy.DATE;

        mDataManager.getArticlesByTag(tagId, language, sortBy).subscribe();
        verify(mMockSecretsService).getArticlesByTag(tagId, language, 500, sortBy.value);
        verify(mMockSecretsService, never()).getArticlesByTagAuthorized(
                anyString(), anyString(), anyInt(), anyString());
    }

    @Test
    public void getArticlesByTagSendsAuthorizationIfUserSignedIn() {
        String token = TestDataFactory.randomUuid();
        String language = "en";
        String tagId = TestDataFactory.randomUuid();
        stubPreferencesHelperGetAccessToken(token);
        stubSecretsServiceGetArticlesByTag(Single.just(Collections.<Article>emptyList()));
        SortBy sortBy = SortBy.DATE;

        mDataManager.getArticlesByTag(tagId, language, sortBy).subscribe();
        String auth = SecretsService.Util.buildAuthorization(token);
        verify(mMockSecretsService).getArticlesByTagAuthorized(auth, tagId, 500, sortBy.value);
        verify(mMockSecretsService, never()).getArticlesByTag(
                anyString(), anyString(), anyInt(), anyString());
    }

    @Test
    public void getExternalsByTagCompletesAndEmitsExternals() {
        stubPreferencesHelperGetAccessToken(null);
        checkGetExternalsByTagCompletesAndEmitsExternals();
    }

    @Test
    public void getExternalsByTagWhenSignedInCompletesAndEmitsExternals() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        checkGetExternalsByTagCompletesAndEmitsExternals();
    }

    //Common test body
    private void checkGetExternalsByTagCompletesAndEmitsExternals() {
        String language = "en";
        String tagId = TestDataFactory.randomUuid();
        int limit = 5;
        List<External> externals = TestDataFactory.makeExternalList(limit);
        stubSecretsServiceGetExternalsByTag(Single.just(externals));
        stubPreferencesHelperGetLanguage(language);

        TestSubscriber<List<External>> testSubscriber = new TestSubscriber<>();
        mDataManager.getExternalsByTag(tagId, language, limit, null).subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertValue(externals);
    }

    @Test
    public void getExternalsByTagSendsLanguageIfUserNotSignedIn() {
        String language = "en";
        int limit = 5;
        String tagId = TestDataFactory.randomUuid();
        stubPreferencesHelperGetAccessToken(null);
        stubSecretsServiceGetExternalsByTag(Single.just(Collections.<External>emptyList()));
        stubPreferencesHelperGetLanguage(language);
        SortBy sortBy = SortBy.DATE;

        mDataManager.getExternalsByTag(tagId, language, limit, sortBy).subscribe();
        verify(mMockSecretsService).getExternalsByTag(tagId, language, 0, limit, sortBy.value);
        verify(mMockSecretsService, never()).getExternalsByTagAuthorized(
                anyString(), anyString(), anyInt(), anyInt(), anyString());
    }

    @Test
    public void getExternalsByTagSendsAuthorizationIfUserSignedIn() {
        String token = TestDataFactory.randomUuid();
        String language = "en";
        int limit = 5;
        String tagId = TestDataFactory.randomUuid();
        stubPreferencesHelperGetAccessToken(token);
        stubSecretsServiceGetExternalsByTag(Single.just(Collections.<External>emptyList()));
        SortBy sortBy = SortBy.DATE;

        mDataManager.getExternalsByTag(tagId, language, limit, sortBy).subscribe();
        String auth = SecretsService.Util.buildAuthorization(token);
        verify(mMockSecretsService).getExternalsByTagAuthorized(auth, tagId, 0, limit,
                sortBy.value);
        verify(mMockSecretsService, never()).getExternalsByTag(
                anyString(), anyString(), anyInt(), anyInt(), anyString());
    }

    @Test
    public void getAllExternalContentCompletesAndEmitsExternals() {
        stubPreferencesHelperGetAccessToken(null);
        checkGetAllExternalContentCompletesAndEmitsExternals();
    }

    @Test
    public void getAllExternalsWhenSignedOnCompletesAndEmitsExternals() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        checkGetAllExternalContentCompletesAndEmitsExternals();
    }

    //Common test body
    private void checkGetAllExternalContentCompletesAndEmitsExternals() {
        String language = "en";
        int limit = 5;
        List<External> externals = TestDataFactory.makeExternalList(limit);
        stubSecretsServiceGetAllExternalContent(Single.just(externals));
        stubPreferencesHelperGetLanguage(language);

        TestSubscriber<List<External>> testSubscriber = new TestSubscriber<>();
        mDataManager.getAllExternalContent(language, limit, null).subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertValue(externals);
    }

    @Test
    public void getAllExternalContentSendsLanguageIfUserNotSignedIn() {
        String language = "en";
        int limit = 5;
        stubPreferencesHelperGetAccessToken(null);
        stubSecretsServiceGetAllExternalContent(Single.just(Collections.<External>emptyList()));
        stubPreferencesHelperGetLanguage(language);
        SortBy sortBy = SortBy.DATE;

        mDataManager.getAllExternalContent(language, 5, sortBy).subscribe();
        verify(mMockSecretsService).getAllExternalContent(language, 0, limit, sortBy.value);
        verify(mMockSecretsService, never()).getAllExternalContentAuthorized(
                anyString(), anyInt(), anyInt(), anyString());
    }

    @Test
    public void getAllExternalContentSendsAuthorizationIfUserSignedIn() {
        String token = TestDataFactory.randomUuid();
        String language = "en";
        int limit = 5;
        stubPreferencesHelperGetAccessToken(token);
        stubSecretsServiceGetAllExternalContent(Single.just(Collections.<External>emptyList()));
        SortBy sortBy = SortBy.DATE;

        mDataManager.getAllExternalContent(language, limit, sortBy).subscribe();
        String auth = SecretsService.Util.buildAuthorization(token);
        verify(mMockSecretsService).getAllExternalContentAuthorized(auth, 0, limit, sortBy.value);
        verify(mMockSecretsService, never()).getAllExternalContent(
                anyString(), anyInt(), anyInt(), anyString());
    }

    @Test
    public void getVideosByTagCompletesAndEmitsVideos() {
        stubPreferencesHelperGetAccessToken(null);
        checkGetVideosByTagCompletesAndEmitsVideos();
    }

    @Test
    public void getVideosByTagWhenSignedInCompletesAndEmitsVideos() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        checkGetVideosByTagCompletesAndEmitsVideos();
    }

    //Common test body
    private void checkGetVideosByTagCompletesAndEmitsVideos() {
        String language = "en";
        int limit = 5;
        String tagId = TestDataFactory.randomUuid();
        List<Video> videos = TestDataFactory.makeVideoList(5);
        stubSecretsServiceGetVideosByTag(Single.just(videos));
        stubPreferencesHelperGetLanguage(language);

        TestSubscriber<List<Video>> testSubscriber = new TestSubscriber<>();
        mDataManager.getVideosByTag(tagId, language, limit, null).subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertValue(videos);
    }

    @Test
    public void getVideosByTagSendsLanguageIfUserNotSignedIn() {
        String language = "en";
        int limit = 5;
        String tagId = TestDataFactory.randomUuid();
        stubPreferencesHelperGetAccessToken(null);
        stubSecretsServiceGetVideosByTag(Single.just(Collections.<Video>emptyList()));
        stubPreferencesHelperGetLanguage(language);
        SortBy sortBy = SortBy.DATE;

        mDataManager.getVideosByTag(tagId, language, limit, sortBy).subscribe();
        verify(mMockSecretsService).getVideosByTag(tagId, language, 0, limit, sortBy.value);
        verify(mMockSecretsService, never()).getVideosByTagAuthorized(
                anyString(), anyString(), anyInt(), anyInt(), anyString());
    }

    @Test
    public void getVideosByTagSendsAuthorizationIfUserSignedIn() {
        String token = TestDataFactory.randomUuid();
        String language = "en";
        int limit = 5;
        String tagId = TestDataFactory.randomUuid();
        stubPreferencesHelperGetAccessToken(token);
        stubSecretsServiceGetVideosByTag(Single.just(Collections.<Video>emptyList()));
        SortBy sortBy = SortBy.DATE;

        mDataManager.getVideosByTag(tagId, language, limit, sortBy).subscribe();
        String auth = SecretsService.Util.buildAuthorization(token);
        verify(mMockSecretsService).getVideosByTagAuthorized(auth, tagId, 0, limit, sortBy.value);
        verify(mMockSecretsService, never()).getVideosByTag(anyString(), anyString(), anyInt(),
                anyInt(), anyString());
    }

    @Test
    public void getAllVideoContentCompletesAndEmitsExternals() {
        stubPreferencesHelperGetAccessToken(null);
        checkGetAllVideoContentCompletesAndEmitsExternals();
    }

    @Test
    public void getAllVideoContentWhenSignedOnCompletesAndEmitsExternals() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        checkGetAllVideoContentCompletesAndEmitsExternals();
    }

    //Common test body
    private void checkGetAllVideoContentCompletesAndEmitsExternals() {
        String language = "en";
        int limit = 5;
        List<Video> videos = TestDataFactory.makeVideoList(limit);
        stubSecretsServiceGetAllVideoContent(Single.just(videos));
        stubPreferencesHelperGetLanguage(language);

        TestSubscriber<List<Video>> testSubscriber = new TestSubscriber<>();
        mDataManager.getAllVideoContent(language, limit, null).subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertValue(videos);
    }

    @Test
    public void getAllVideoContentSendsLanguageIfUserNotSignedIn() {
        String language = "en";
        int limit = 5;
        stubPreferencesHelperGetAccessToken(null);
        stubSecretsServiceGetAllVideoContent(Single.just(Collections.<Video>emptyList()));
        stubPreferencesHelperGetLanguage(language);
        SortBy sortBy = SortBy.DATE;

        mDataManager.getAllVideoContent(language, 5, sortBy).subscribe();
        verify(mMockSecretsService).getAllVideoContent(language, 0, limit, sortBy.value);
        verify(mMockSecretsService, never()).getAllVideoContentAuthorized(
                anyString(), anyInt(), anyInt(), anyString());
    }

    @Test
    public void getAllVideoContentSendsAuthorizationIfUserSignedIn() {
        String token = TestDataFactory.randomUuid();
        String language = "en";
        int limit = 5;
        stubPreferencesHelperGetAccessToken(token);
        stubSecretsServiceGetAllVideoContent(Single.just(Collections.<Video>emptyList()));
        SortBy sortBy = SortBy.DATE;

        mDataManager.getAllVideoContent(language, limit, sortBy).subscribe();
        String auth = SecretsService.Util.buildAuthorization(token);
        verify(mMockSecretsService).getAllVideoContentAuthorized(auth, 0, limit, sortBy.value);
        verify(mMockSecretsService, never()).getAllVideoContent(
                anyString(), anyInt(), anyInt(), anyString());
    }

    @Test
    public void getExploreObjectivesSendsAuthorizationIfUserSignedIn() {
        String language = "en";
        String token = TestDataFactory.randomUuid();
        List<Objective> objectives = TestDataFactory.makeObjectives(3);
        stubPreferencesHelperGetAccessToken(token);
        stubSecretsServiceGetObjectives(Single.just(objectives));

        mDataManager.getExploreObjectives(language).subscribe();

        verify(mMockSecretsService)
                .getExploreObjectivesAuthorized(SecretsService.Util.buildAuthorization(token));
        verify(mMockSecretsService, never()).getExploreObjectives(anyString());
    }

    @Test
    public void getExploreObjectivesSendsLanguageIfUserNotSignedIn() {
        String language = "en";
        List<Objective> objectives = TestDataFactory.makeObjectives(3);
        stubSecretsServiceGetObjectives(Single.just(objectives));
        stubPreferencesHelperGetLanguage(language);

        mDataManager.getExploreObjectives(language).subscribe();

        verify(mMockSecretsService).getExploreObjectives(language);
        verify(mMockSecretsService, never()).getExploreObjectivesAuthorized(anyString());
    }

    @Test
    public void getExploreObjectivesCompletesIfSignedIn() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        checkGetExploreObjectivesCompletes();
    }

    @Test
    public void getExploreObjectivesCompletes() {
        stubPreferencesHelperGetAccessToken(null);
        checkGetExploreObjectivesCompletes();
    }

    // Common test body
    private void checkGetExploreObjectivesCompletes() {
        List<Objective> objectives = TestDataFactory.makeObjectives(3);
        stubSecretsServiceGetObjectives(Single.just(objectives));
        String language = "en";
        stubPreferencesHelperGetLanguage(language);

        TestSubscriber<List<Objective>> testSubscriber = new TestSubscriber<>();
        mDataManager.getExploreObjectives(language).subscribe(testSubscriber);

        testSubscriber.assertCompleted();
        testSubscriber.assertValue(objectives);
    }

    @Test
    public void getTopGuidesSendsAuthorizationIfUserSignedIn() {
        String language = "en";
        String token = TestDataFactory.randomUuid();
        int numberOfArticles = 3;
        List<TopGuide> topGuides = TestDataFactory.makeTopGuides(numberOfArticles);
        stubPreferencesHelperGetAccessToken(token);
        stubSecretsServiceGetTopGuides(Single.just(topGuides));

        mDataManager.getTopGuides(language, numberOfArticles).subscribe();

        verify(mMockSecretsService).getTopGuidesAuthorized(
                SecretsService.Util.buildAuthorization(token), numberOfArticles);
        verify(mMockSecretsService, never()).getTopGuides(anyInt(), anyString());
    }

    @Test
    public void getTopGuidesSendsLanguageIfUserNotSignedIn() {
        String language = "en";
        int numberOfArticles = 3;
        List<TopGuide> topGuides = TestDataFactory.makeTopGuides(numberOfArticles);
        stubPreferencesHelperGetLanguage(language);
        stubSecretsServiceGetTopGuides(Single.just(topGuides));

        mDataManager.getTopGuides(language, numberOfArticles).subscribe();

        verify(mMockSecretsService).getTopGuides(numberOfArticles, language);
        verify(mMockSecretsService, never()).getTopGuidesAuthorized(anyString(), anyInt());
    }

    @Test
    public void getTopGuidesCompletesIfSignedIn() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        checkGetTopGuidesCompletes();
    }

    @Test
    public void getTopGuidesCompletes() {
        stubPreferencesHelperGetAccessToken(null);
        checkGetTopGuidesCompletes();
    }

    // Common test body
    private void checkGetTopGuidesCompletes() {
        int numberOfArticles = 3;
        List<TopGuide> topGuides = TestDataFactory.makeTopGuides(numberOfArticles);
        stubSecretsServiceGetTopGuides(Single.just(topGuides));
        String language = "en";
        stubPreferencesHelperGetLanguage(language);

        TestSubscriber<List<TopGuide>> testSubscriber = new TestSubscriber<>();
        mDataManager.getTopGuides(language, numberOfArticles).subscribe(testSubscriber);

        testSubscriber.assertCompleted();
        testSubscriber.assertValue(topGuides);
    }

    @Test
    public void rateContentCompletes() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubDatabaseHelperSetContentRating(Completable.complete());
        stubSecretServiceRateContent(Observable.<Void>empty());

        TestSubscriber<Void> testSubscriber = new TestSubscriber<>();
        mDataManager.rateContent(TestDataFactory.randomUuid(), 4).subscribe(testSubscriber);
        testSubscriber.assertCompleted();
    }

    @Test
    public void rateContentUpdatesRatingInDatabase() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretServiceRateContent(Observable.<Void>empty());
        stubDatabaseHelperSetContentRating(Completable.complete());

        String contentId = TestDataFactory.randomUuid();
        int rating = 4;
        mDataManager.rateContent(contentId, rating).subscribe();
        verify(mMockDatabaseHelper).setContentRating(contentId, rating);
    }

    @Test
    public void rateContentFailsIfUserNotSignedIn() {
        stubPreferencesHelperGetAccessToken(null);
        stubDatabaseHelperSetContentRating(Completable.complete());

        TestSubscriber<Void> testSubscriber = new TestSubscriber<>();
        mDataManager.rateContent(TestDataFactory.randomUuid(), 4).subscribe(testSubscriber);
        testSubscriber.assertError(UserNotSignedInException.class);
    }

    @Test
    public void setContentReadCompletes() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretServiceMarkContentAsRead(Observable.<Void>empty());
        stubDatabaseHelperSetContentRead(Completable.complete());

        TestSubscriber<Void> testSubscriber = new TestSubscriber<>();
        mDataManager.setContentRead(TestDataFactory.randomUuid(), true)
                .subscribe(testSubscriber);
        testSubscriber.assertCompleted();
    }

    @Test
    public void setContentReadUpdatesFlagInDatabase() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretServiceMarkContentAsRead(Observable.<Void>empty());
        stubDatabaseHelperSetContentRead(Completable.complete());

        String contentId = TestDataFactory.randomUuid();
        mDataManager.setContentRead(contentId, true).subscribe();
        verify(mMockDatabaseHelper).setContentRead(contentId, true);
    }

    @Test
    public void setContentReadFailsIfUserNotSignedIn() {
        stubDatabaseHelperSetContentRead(Completable.complete());

        TestSubscriber<Void> testSubscriber = new TestSubscriber<>();
        mDataManager.setContentRead(TestDataFactory.randomUuid(), true)
                .subscribe(testSubscriber);
        testSubscriber.assertError(UserNotSignedInException.class);
    }

    @Test
    public void setContentReadTrueMarksContentAsRead() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretServiceMarkContentAsRead(Observable.<Void>empty());
        stubDatabaseHelperSetContentRead(Completable.complete());

        String contentId = TestDataFactory.randomUuid();
        mDataManager.setContentRead(contentId, true).subscribe();

        verify(mMockSecretsService).markContentAsRead(anyString(), eq(contentId));
    }

    @Test
    public void setContentReadFalseMarksContentAsNotRead() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretServiceMarkContentAsNotRead(Observable.<Void>empty());
        stubDatabaseHelperSetContentRead(Completable.complete());

        String contentId = TestDataFactory.randomUuid();
        mDataManager.setContentRead(contentId, false).subscribe();

        verify(mMockSecretsService).markContentAsNotRead(anyString(), eq(contentId));
    }

    @Test
    public void getSavedContentOfflineCompletes() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        List<Content> contentList = TestDataFactory.makeRandomContentList(5);
        stubDatabaseHelperGetSavedContent(Single.just(contentList));

        TestSubscriber<ContentData> testSubscriber = new TestSubscriber<>();
        mDataManager.getSavedContentOffline().subscribe(testSubscriber);

        testSubscriber.assertCompleted();
        testSubscriber.assertValue(new ContentData(contentList));
    }

    @Test
    public void getSavedContentCompletes() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        ContentData data = new ContentData(TestDataFactory.makeRandomContentList(1));
        stubSecretsServiceGetSavedContent(Single.just(data));

        TestSubscriber<ContentData> testSubscriber = new TestSubscriber<>();
        mDataManager.getSavedContent().subscribe(testSubscriber);

        testSubscriber.assertCompleted();
        testSubscriber.assertValue(data);
    }

    @Test
    public void getSavedContentFailsWhenNotSignedIn() {
        stubPreferencesHelperGetAccessToken(null);

        TestSubscriber<ContentData> testSubscriber = new TestSubscriber<>();
        mDataManager.getSavedContent().subscribe(testSubscriber);
        testSubscriber.assertError(UserNotSignedInException.class);
    }

    @Test
    public void  saveContentInDatabaseCompletes() {
        stubDatabaseHelperSaveArticle(Completable.complete());

        TestSubscriber testSubscriber = new TestSubscriber();
        mDataManager.saveContentInDatabase(TestDataFactory.makeArticle()).subscribe(testSubscriber);
        testSubscriber.assertCompleted();
    }

    @Test
    public void saveContentInDatabaseSavesArticle() {
        Article article = TestDataFactory.makeArticle();
        stubDatabaseHelperSaveArticle(Completable.complete());

        mDataManager.saveContentInDatabase(article).subscribe();

        verify(mMockDatabaseHelper).saveArticle(article);
        verify(mMockDatabaseHelper, never()).saveExternal(any(External.class));
        verify(mMockDatabaseHelper, never()).saveVideo(any(Video.class));
    }

    @Test
    public void saveContentInDatabaseSavesExternal() {
        External external = TestDataFactory.makeExternal();
        stubDatabaseHelperSaveExternal(Completable.complete());

        mDataManager.saveContentInDatabase(external).subscribe();

        verify(mMockDatabaseHelper).saveExternal(external);
        verify(mMockDatabaseHelper, never()).saveArticle(any(Article.class));
        verify(mMockDatabaseHelper, never()).saveVideo(any(Video.class));
    }

    @Test
    public void saveContentInDatabaseSavesVideo() {
        Video video = TestDataFactory.makeVideo();
        stubDatabaseHelperSaveVideo(Completable.complete());

        mDataManager.saveContentInDatabase(video).subscribe();

        verify(mMockDatabaseHelper).saveVideo(video);
        verify(mMockDatabaseHelper, never()).saveArticle(any(Article.class));
        verify(mMockDatabaseHelper, never()).saveExternal(any(External.class));
    }

    @Test
    public void saveContentOfflineCompletes() {
        Content content = TestDataFactory.makeArticle();
        commonStubsForSaveContentOfflineTests(content);
        stubSecretsServiceGetContent(Single.just(content));

        TestSubscriber<Content> testSubscriber = new TestSubscriber<>();
        mDataManager.saveContentOffline(content.id).subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertValue(content);
    }

    @Test
    public void saveContentOfflineFailsIfUserNotSignedIn() {
        Content content = TestDataFactory.makeArticle();
        stubPreferencesHelperGetAccessToken(null);

        TestSubscriber<Content> testSubscriber = new TestSubscriber<>();
        mDataManager.saveContentOffline(content.id).subscribe(testSubscriber);
        testSubscriber.assertError(UserNotSignedInException.class);
    }

    @Test
    public void saveContentOfflineMarkContentAsSaved() {
        Content content = TestDataFactory.makeArticle();
        commonStubsForSaveContentOfflineTests(content);

        mDataManager.saveContentOffline(content.id).subscribe();

        verify(mMockSecretsService).markContentAsSaved(anyString(), eq(content.id));
    }

    @Test
    public void saveContentOfflineSavesContentInDatabase() {
        Content content = TestDataFactory.makeArticle();
        commonStubsForSaveContentOfflineTests(content);

        mDataManager.saveContentOffline(content.id).subscribe();

        verify(mMockDatabaseHelper).saveArticle((Article) content);
    }

    @Test
    public void saveContentOfflineDownloadsImages() {
        Content content = TestDataFactory.makeArticle();
        commonStubsForSaveContentOfflineTests(content);

        mDataManager.saveContentOffline(content.id).subscribe();

        verify(mMockOfflineImagesHelper).downloadImages(content);
    }

    @Test
    public void unsaveOfflineContentCompletes() {
        commonStubsForUnsaveOfflineContent();

        String id = TestDataFactory.randomUuid();
        TestSubscriber testSubscriber = new TestSubscriber();
        mDataManager.unsaveOfflineContent(id).subscribe(testSubscriber);
        testSubscriber.assertCompleted();
    }

    @Test
    public void unsaveOfflineContentFailsIfUserNotSignedIn() {
        commonStubsForUnsaveOfflineContent();
        stubPreferencesHelperGetAccessToken(null);

        String id = TestDataFactory.randomUuid();
        TestSubscriber testSubscriber = new TestSubscriber();
        mDataManager.unsaveOfflineContent(id).subscribe(testSubscriber);
        testSubscriber.assertError(UserNotSignedInException.class);
    }

    @Test
    public void unsaveOfflineContentMarksContentAsNotSaved() {
        commonStubsForUnsaveOfflineContent();

        String id = TestDataFactory.randomUuid();
        mDataManager.unsaveOfflineContent(id).subscribe();

        verify(mMockSecretsService).markContentAsNotSaved(anyString(), eq(id));
    }

    @Test
    public void unsaveOfflineContentMarksContentAsNotSaveInDb() {
        commonStubsForUnsaveOfflineContent();

        String id = TestDataFactory.randomUuid();
        mDataManager.unsaveOfflineContent(id).subscribe();

        verify(mMockDatabaseHelper).markContentAsNotSaved(id);
    }

    @Test
    public void syncSavedContentCompletes() {
        // Simulate api returning a new saved content and local database having on existing saved
        // piece of content that needs deleting.
        Content newContent = TestDataFactory.makeArticle();
        ContentData apiSavedContentData = new ContentData(Collections.singletonList(newContent));
        String contentIdToDelete = TestDataFactory.randomUuid();
        Map<String, String> dbMap = new HashMap<>();
        dbMap.put(contentIdToDelete, TestDataFactory.randomUuid());
        commonStubsForSyncSavedContent(apiSavedContentData, dbMap);

        TestSubscriber<Void> testSubscriber = new TestSubscriber<>();
        mDataManager.syncSavedContent().subscribe(testSubscriber);
        testSubscriber.assertCompleted();
    }

    @Test
    public void syncSavedContentsMarkOldSavedAsNotSaved() {
        // Simulate api returning a new saved content and local database having on existing saved
        // piece of content that needs deleting.
        Content newContent = TestDataFactory.makeArticle();
        ContentData apiSavedContentData = new ContentData(Collections.singletonList(newContent));
        String contentIdToDelete = TestDataFactory.randomUuid();
        Map<String, String> dbMap = new HashMap<>();
        dbMap.put(contentIdToDelete, TestDataFactory.randomUuid());
        commonStubsForSyncSavedContent(apiSavedContentData, dbMap);

        mDataManager.syncSavedContent().subscribe();
        verify(mMockDatabaseHelper)
                .markContentAsNotSaved(Collections.singletonList(contentIdToDelete));
    }

    @Test
    public void syncSavedContentDownloadsPartialArticles() {
        // Simulate api returning a new saved article (with partial data) and local db being empty.
        Content newContent = TestDataFactory.makeMinimumArticle();
        ContentData apiSavedContentData = new ContentData(Collections.singletonList(newContent));
        Map<String, String> dbMap = new HashMap<>();
        commonStubsForSyncSavedContent(apiSavedContentData, dbMap);
        stubSecretsServiceGetContent(Single.just((Content) TestDataFactory.makeArticle()));

        mDataManager.syncSavedContent().subscribe();
        verify(mMockSecretsService).getContentAuthorized(anyString(), eq(newContent.id));
    }

    @Test
    public void syncSavedContentSavesNewContentInDatabase() {
        // Simulate api returning a new saved article and local db being empty.
        Content newContent = TestDataFactory.makeArticle();
        ContentData apiSavedContentData = new ContentData(Collections.singletonList(newContent));
        Map<String, String> dbMap = new HashMap<>();
        commonStubsForSyncSavedContent(apiSavedContentData, dbMap);

        mDataManager.syncSavedContent().subscribe();
        verify(mMockDatabaseHelper).saveArticle((Article) newContent);
    }

    @Test
    public void syncSavedContentDownloadsImagesForNewContent() {
        // Simulate api returning a new saved article and local db being empty.
        Content newContent = TestDataFactory.makeArticle();
        ContentData apiSavedContentData = new ContentData(Collections.singletonList(newContent));
        Map<String, String> dbMap = new HashMap<>();
        commonStubsForSyncSavedContent(apiSavedContentData, dbMap);

        mDataManager.syncSavedContent().subscribe();
        verify(mMockOfflineImagesHelper).downloadImages(newContent);
    }

    @Test
    public void syncSavedContentFailsIfUserNotSignedIn() {
        stubPreferencesHelperGetAccessToken(null);

        TestSubscriber<Void> testSubscriber = new TestSubscriber<>();
        mDataManager.syncSavedContent().subscribe(testSubscriber);
        testSubscriber.assertError(UserNotSignedInException.class);
    }

    @Test
    public void getArticleOfflineReturnsFromDatabaseIfArticleSaved() {
        Article article = TestDataFactory.makeArticle();
        stubDatabaseHelperGetSavedArticle(Observable.just(article));

        mDataManager.getArticleOffline(article.id, "en").subscribe();

        verify(mMockDatabaseHelper).getSavedArticle(article.id);
        verify(mMockSecretsService, never()).getContent(anyString(), anyString());
    }

    @Test
    public void getArticleOfflineWhenArticleNotSavedCallsApi() {
        Article article = TestDataFactory.makeArticle();
        stubDatabaseHelperGetSavedArticle(Observable.<Article>empty());
        stubSecretsServiceGetContent(Single.<Content>just(article));
        String langauge = "en";
        stubPreferencesHelperGetLanguage(langauge);

        mDataManager.getArticleOffline(article.id, langauge).subscribe();

        verify(mMockDatabaseHelper).getSavedArticle(article.id);
        verify(mMockSecretsService).getContent(eq(article.id), anyString());
    }

    @Test
    public void searchContentCompletes() {
        ContentData contentData = new ContentData(TestDataFactory.makeRandomContentList(5));
        stubSecretsServiceSearchContent(Single.just(contentData));
        stubPreferencesHelperGetLanguage(LanguageUtil.getDeviceLanguage());

        TestSubscriber<ContentData> testSubscriber = new TestSubscriber<>();
        mDataManager.searchContent("hi", null).subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertValue(contentData);
    }

    @Test
    public void searchContentSendsLanguageIfNotSignedIn() {
        stubPreferencesHelperGetAccessToken(null);
        stubSecretsServiceSearchContent(Single.just(new ContentData()));
        String lang = "en";
        stubPreferencesHelperGetLanguage(lang);

        String searchQuery = "hi";
        mDataManager.searchContent(searchQuery, SortBy.DATE).subscribe();

        verify(mMockSecretsService).searchContent(searchQuery, lang, SortBy.DATE.value);
        verify(mMockSecretsService, never())
                .searchContentAuthorized(anyString(), anyString(), anyString());
    }

    @Test
    public void searchContentSendsAuthorizationIfSignedIn() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretsServiceSearchContent(Single.just(new ContentData()));

        String searchQuery = "hi";
        mDataManager.searchContent(searchQuery, SortBy.DATE).subscribe();

        verify(mMockSecretsService)
                .searchContentAuthorized(anyString(), eq(searchQuery), eq(SortBy.DATE.value));
        verify(mMockSecretsService, never()).searchContent(anyString(), anyString(), anyString());
    }

    /****** Helper methods *******/

    private void commonStubsForSaveContentOfflineTests(Content content) {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretsServiceMarkContentAsSaved(Single.just(content));
        stubDatabaseHelperSaveArticle(Completable.complete());
        stubOfflineImagesHelperDownloadImages(Completable.complete());
    }

    private void commonStubsForUnsaveOfflineContent() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretsServiceMarkContentAsNotSaved(Observable.<Void>empty());
        stubDatabaseHelperMarkContentAsNotSaved(Completable.complete());
    }

    private void commonStubsForSyncSavedContent(ContentData apiSavedContentData,
                                                Map<String, String> dbMap) {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretsServiceGetSavedContent(Single.just(apiSavedContentData));
        stubDatabaseHelperGetSavedContentHashes(Single.just(dbMap));
        stubDatabaseHelperMarkMultipleContentAsNotSaved(Completable.complete());
        stubDatabaseHelperSaveArticle(Completable.complete());
        stubOfflineImagesHelperDownloadImages(Completable.complete());
    }

    private void stubPreferencesHelperGetAccessToken(String accessToken) {
        when(mMockPreferencesHelper.getAccessToken())
                .thenReturn(accessToken);
    }

    private void stubPreferencesHelperGetLanguage(String language) {
        when(mMockPreferencesHelper.getLanguage(anyString()))
                .thenReturn(language);
    }

    private void stubSecretsServiceGetContent(Single<Content> single) {
        when(mMockSecretsService.getContent(anyString(), anyString()))
                .thenReturn(single);
        when(mMockSecretsService.getContentAuthorized(anyString(), anyString()))
                .thenReturn(single);
    }

    private void stubSecretsServiceGetFeelingLuckyContent(Single<FeelingLuckyContent> single) {
        when(mMockSecretsService.getFeelingLuckyContent(anyString()))
                .thenReturn(single);
        when(mMockSecretsService.getFeelingLuckyContentAuthorized(anyString()))
                .thenReturn(single);
    }

    private void stubSecretsServiceGetArticlesByTag(Single<List<Article>> single) {
        when(mMockSecretsService.getArticlesByTag(anyString(),
                                                  anyString(),
                                                  anyInt(),
                                                  Mockito.nullable(String.class)))
                .thenReturn(single);
        when(mMockSecretsService.getArticlesByTagAuthorized(anyString(),
                                                            anyString(),
                                                            anyInt(),
                                                            Mockito.nullable(String.class)))
                .thenReturn(single);
    }

    private void stubSecretsServiceGetExternalsByTag(Single<List<External>> single) {
        when(mMockSecretsService.getExternalsByTag(anyString(),
                                                   anyString(), anyInt(), anyInt(),
                                                   Mockito.nullable(String.class)))
                .thenReturn(single);
        when(mMockSecretsService.getExternalsByTagAuthorized(anyString(),
                                                             anyString(), anyInt(), anyInt(),
                                                             Mockito.nullable(String.class)))
                .thenReturn(single);
    }

    private void stubSecretsServiceGetAllExternalContent(Single<List<External>> single) {
        when(mMockSecretsService.getAllExternalContent(
                anyString(), anyInt(), anyInt(), Mockito.nullable(String.class)))
                .thenReturn(single);
        when(mMockSecretsService.getAllExternalContentAuthorized(
                anyString(), anyInt(), anyInt(), Mockito.nullable(String.class)))
                .thenReturn(single);
    }

    private void stubSecretsServiceGetVideosByTag(Single<List<Video>> single) {
        when(mMockSecretsService.getVideosByTag(anyString(),
                                                anyString(), anyInt(), anyInt(),
                                                Mockito.nullable(String.class)))
                .thenReturn(single);
        when(mMockSecretsService.getVideosByTagAuthorized(anyString(),
                                                          anyString(), anyInt(), anyInt(),
                                                          Mockito.nullable(String.class)))
                .thenReturn(single);
    }

    private void stubSecretsServiceGetAllVideoContent(Single<List<Video>> single) {
        when(mMockSecretsService.getAllVideoContent(
                anyString(), anyInt(), anyInt(), Mockito.nullable(String.class)))
                .thenReturn(single);
        when(mMockSecretsService.getAllVideoContentAuthorized(
                anyString(), anyInt(), anyInt(), Mockito.nullable(String.class)))
                .thenReturn(single);
    }

    private void stubSecretsServiceGetObjectives(Single<List<Objective>> single) {
        when(mMockSecretsService.getExploreObjectives(anyString()))
                .thenReturn(single);
        when(mMockSecretsService.getExploreObjectivesAuthorized(anyString()))
                .thenReturn(single);
    }

    private void stubSecretsServiceGetTopGuides(Single<List<TopGuide>> single) {
        when(mMockSecretsService.getTopGuides(anyInt(), anyString()))
                .thenReturn(single);
        when(mMockSecretsService.getTopGuidesAuthorized(anyString(), anyInt()))
                .thenReturn(single);
    }

    private void stubSecretsServiceGetSavedContent(Single<ContentData> single) {
        when(mMockSecretsService.getSavedContent(anyString()))
                .thenReturn(single);
    }

    private void stubDatabaseHelperGetSavedContent(Single<List<Content>> observable) {
        when(mMockDatabaseHelper.getSavedContent())
                .thenReturn(observable);
    }

    private void stubDatabaseHelperMarkContentAsNotSaved(Completable completable) {
        when(mMockDatabaseHelper.markContentAsNotSaved(anyString()))
                .thenReturn(completable);
    }

    private void stubDatabaseHelperSetContentRead(Completable completable) {
        when(mMockDatabaseHelper.setContentRead(anyString(), anyBoolean()))
                .thenReturn(completable);
    }

    private void stubDatabaseHelperSetContentRating(Completable completable) {
        when(mMockDatabaseHelper.setContentRating(anyString(), anyFloat()))
                .thenReturn(completable);
    }

    private void stubSecretServiceRateContent(Observable<Void> observable) {
        when(mMockSecretsService.rateContent(anyString(), anyString(), any(RatingRequest.class)))
                .thenReturn(observable);
    }

    private void stubSecretServiceMarkContentAsRead(Observable<Void> observable) {
        when(mMockSecretsService.markContentAsRead(anyString(), anyString()))
                .thenReturn(observable);
    }

    private void stubSecretServiceMarkContentAsNotRead(Observable<Void> observable) {
        when(mMockSecretsService.markContentAsNotRead(anyString(), anyString()))
                .thenReturn(observable);
    }

    private void stubDatabaseHelperSaveArticle(Completable completable) {
        when(mMockDatabaseHelper.saveArticle(any(Article.class)))
                .thenReturn(completable);
    }

    private void stubDatabaseHelperSaveExternal(Completable completable) {
        when(mMockDatabaseHelper.saveExternal(any(External.class)))
                .thenReturn(completable);
    }

    private void stubDatabaseHelperSaveVideo(Completable completable) {
        when(mMockDatabaseHelper.saveVideo(any(Video.class)))
                .thenReturn(completable);
    }

    private void stubDatabaseHelperMarkMultipleContentAsNotSaved(Completable completable) {
        when(mMockDatabaseHelper.markContentAsNotSaved(ArgumentMatchers.<String>anyList()))
                .thenReturn(completable);
    }

    private void stubDatabaseHelperGetSavedContentHashes(Single<Map<String, String>> single) {
        when(mMockDatabaseHelper.getSavedContentHashes())
                .thenReturn(single);
    }

    private void stubOfflineImagesHelperDownloadImages(Completable completable) {
        when(mMockOfflineImagesHelper.downloadImages(any(Content.class)))
                .thenReturn(completable);
    }

    private void stubSecretsServiceMarkContentAsSaved(Single<Content> single) {
        when(mMockSecretsService.markContentAsSaved(anyString(), anyString()))
                .thenReturn(single);
    }

    private void stubSecretsServiceMarkContentAsNotSaved(Observable<Void> observable) {
        when(mMockSecretsService.markContentAsNotSaved(anyString(), anyString()))
                .thenReturn(observable);
    }

    private void stubDatabaseHelperGetSavedArticle(Observable<Article> observable) {
        when(mMockDatabaseHelper.getSavedArticle(anyString()))
                .thenReturn(observable);
    }

    private void stubSecretsServiceSearchContent(Single<ContentData> single) {
        when(mMockSecretsService.searchContent(anyString(),
                                               anyString(),
                                               Mockito.nullable(String.class)))
                .thenReturn(single);
        when(mMockSecretsService.searchContentAuthorized(anyString(),
                                                         anyString(),
                                                         Mockito.nullable(String.class)))
                .thenReturn(single);
    }

}