package com.google.android.apps.secrets.data;

import com.google.android.apps.secrets.data.local.DatabaseHelper;
import com.google.android.apps.secrets.data.local.PreferencesHelper;
import com.google.android.apps.secrets.data.model.SelectableTag;
import com.google.android.apps.secrets.data.model.Tag;
import com.google.android.apps.secrets.data.remote.SecretsService;
import com.google.android.apps.secrets.fcm.FcmHelper;
import com.google.android.apps.secrets.fcm.NotificationChannelHelper;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.RxSchedulersOverrideRule;
import com.google.android.apps.secrets.util.RxEventBus;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import rx.Single;
import rx.observers.TestSubscriber;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for DataManager methods related to retrieving/updating tags
 */
@RunWith(MockitoJUnitRunner.class)
public class DataManagerTagsTest {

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
    public void getAllTagsCompletesWhenSignedIn() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        List<SelectableTag> tagList = TestDataFactory.makeSelectableTagList(10);
        stubSecretsServiceGetAllTagsAuthorized(Single.just(tagList));

        TestSubscriber<List<? extends Tag>> testSubscriber = new TestSubscriber<>();
        mDataManager.getAllTags("en").subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertValue(tagList);
    }

    @Test
    public void getAllTagsCompletesWhenSignedOut() {
        stubPreferencesHelperGetAccessToken(null);
        List<Tag> tagList = TestDataFactory.makeTagList(10);
        stubSecretsServiceGetAllTags(Single.just(tagList));
        String language = "en";
        stubPreferencesHelperGetLanguage(language);

        TestSubscriber<List<? extends Tag>> testSubscriber = new TestSubscriber<>();
        mDataManager.getAllTags(language).subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertValue(tagList);
    }

    @Test
    public void getAllTagsSendsAuthorizationIfSignedIn() {
        String token = TestDataFactory.randomUuid();
        stubPreferencesHelperGetAccessToken(token);
        List<SelectableTag> tagList = new ArrayList<>();
        stubSecretsServiceGetAllTagsAuthorized(Single.just(tagList));

        mDataManager.getAllTags("en").subscribe();

        verify(mMockSecretsService)
                .getAllTagsAuthorized(SecretsService.Util.buildAuthorization(token));
        verify(mMockSecretsService, never()).getAllTags(anyString());
    }

    @Test
    public void getAllTagsSendsLanguageIfNotSignedIn() {
        stubPreferencesHelperGetAccessToken(null);
        List<Tag> tagList = new ArrayList<>();
        stubSecretsServiceGetAllTags(Single.just(tagList));
        String language = "en";
        stubPreferencesHelperGetLanguage(language);

        mDataManager.getAllTags(language).subscribe();

        verify(mMockSecretsService).getAllTags(language);
        verify(mMockSecretsService, never()).getAllTagsAuthorized(anyString());
    }

    @Test
    public void updateUserTagsCompletesAndEmitsTagList() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        List<Tag> tagList = TestDataFactory.makeTagList(20);
        List<String> selectedTagIds = new ArrayList<>();
        for (Tag tag : tagList) {
            selectedTagIds.add(tag.id);
        }

        stubSecretsServiceUpdateUsersTags(Single.just(tagList));

        TestSubscriber<List<Tag>> testSubscriber = new TestSubscriber<>();
        mDataManager.updateUserTags(selectedTagIds).subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertValue(tagList);
    }

    @Test
    public void updateTagsSendsAuthorizationAndTagIds() {
        String token = TestDataFactory.randomUuid();
        stubPreferencesHelperGetAccessToken(token);
        List<Tag> tagList = TestDataFactory.makeTagList(5);
        stubSecretsServiceUpdateUsersTags(Single.just(tagList));

        List<String> tagIds = new ArrayList<>();
        for (Tag tag : tagList) {
            tagIds.add(tag.id);
        }

        mDataManager.updateUserTags(tagIds).subscribe();

        verify(mMockSecretsService)
                .updateUserTags(SecretsService.Util.buildAuthorization(token), tagIds);
    }

    @Test
    public void updateUserTagsSavesTagsInPreferences() {
        List<Tag> tags = TestDataFactory.makeTagList(3);
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretsServiceUpdateUsersTags(Single.just(tags));

        List<String> tagIds = new ArrayList<>();
        for (Tag tag : tags) {
            tagIds.add(tag.id);
        }

        mDataManager.updateUserTags(tagIds).subscribe();

        verify(mMockPreferencesHelper).putAddedToHomeTopics(tags);
    }

    @Test
    public void getTagCompletesAndEmitsTag() {
        stubPreferencesHelperGetAccessToken(null);
        checkGetTagCompletesAndEmitsTag();
    }

    @Test
    public void getTagWhenSignedInCompletesAndEmitsTag() {
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        checkGetTagCompletesAndEmitsTag();
    }

    @Test
    public void checkForUserTagsAndSaveLocallyCompletesAndSavesWhenTopicsAreNull() {
        stubPreferencesHelperGetAddedToHomeTopics(null);
        List<Tag> tagList = TestDataFactory.makeTagList(3);
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretsServiceGetUserTags(Single.just(tagList));

        TestSubscriber<List<Tag>> testSubscriber = new TestSubscriber<>();
        mDataManager.checkForUserTagsAndSaveLocally().subscribe(testSubscriber);
        testSubscriber.assertCompleted();

        verify(mMockPreferencesHelper).putAddedToHomeTopics(tagList);
    }

    @Test
    public void checkForUserTagsAndSaveLocallyCompletesAndDoesNotSaveTopicsWhenTopicsAreSaved() {
        List<Tag> tagList = TestDataFactory.makeTagList(3);
        stubPreferencesHelperGetAddedToHomeTopics(tagList);
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretsServiceGetUserTags(Single.just(tagList));

        TestSubscriber<List<Tag>> testSubscriber = new TestSubscriber<>();
        mDataManager.checkForUserTagsAndSaveLocally().subscribe(testSubscriber);

        verify(mMockPreferencesHelper, never()).putAddedToHomeTopics(tagList);
    }

    @Test
    public void checkForUserTagsAndSaveLocallyCompletesAndDoesNotSaveTopicsWhenTopicsDontExist() {
        List<Tag> tagList = TestDataFactory.makeTagList(0);
        stubPreferencesHelperGetAddedToHomeTopics(null);
        stubPreferencesHelperGetAccessToken(TestDataFactory.randomUuid());
        stubSecretsServiceGetUserTags(Single.just(tagList));

        TestSubscriber<List<Tag>> testSubscriber = new TestSubscriber<>();
        mDataManager.checkForUserTagsAndSaveLocally().subscribe(testSubscriber);

        verify(mMockPreferencesHelper, never()).putAddedToHomeTopics(tagList);
    }

    @Test
    public void checkForUserTagsAndSaveLocallyFailsWithUserNotSignedInException() {
        List<Tag> tagList = TestDataFactory.makeTagList(3);
        stubPreferencesHelperGetAccessToken(null);
        stubSecretsServiceGetUserTags(Single.just(tagList));

        TestSubscriber<List<Tag>> testSubscriber = new TestSubscriber<>();
        mDataManager.checkForUserTagsAndSaveLocally().subscribe(testSubscriber);
        testSubscriber.assertNoValues();
        testSubscriber.assertError(UserNotSignedInException.class);

        verify(mMockPreferencesHelper, never()).putAddedToHomeTopics(tagList);
    }

    @Test
    public void checkForUserAddedToHomeTopicsCompletesAndEmitsTagsWhenTopicsExist() {
        List<Tag> tags = TestDataFactory.makeTagList(3);
        stubPreferencesHelperGetAddedToHomeTopics(tags);

        TestSubscriber<List<? extends Tag>> testSubscriber = new TestSubscriber<>();
        mDataManager.getUserAddedToHomeTopics().subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertValue(tags);
    }

    @Test
    public void getUserAddedToHomeTopicsCompletesWhenTopicsAreNull() {
        stubPreferencesHelperGetAddedToHomeTopics(null);

        TestSubscriber<List<? extends Tag>> testSubscriber = new TestSubscriber<>();
        mDataManager.getUserAddedToHomeTopics().subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertValue(null);
    }

    //Common test body
    private void checkGetTagCompletesAndEmitsTag() {
        String language = "en";
        Tag tag = TestDataFactory.makeTag();
        stubSecretsServiceGetTag(Single.just(tag));

        TestSubscriber<Tag> testSubscriber = new TestSubscriber<>();
        mDataManager.getTag(tag.id, language).subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertValue(tag);
    }

    @Test
    public void getTagSendsLanguageIfUserNotSignedIn() {
        String language = "en";
        Tag tag = TestDataFactory.makeTag();
        stubPreferencesHelperGetAccessToken(null);
        stubPreferencesHelperGetLanguage(language);
        stubSecretsServiceGetTag(Single.just(tag));

        mDataManager.getTag(tag.id, language).subscribe();
        verify(mMockSecretsService).getTag(tag.id, language);
    }

    @Test
    public void getTagSendsAuthorizationIfUserSignedIn() {
        String language = "en";
        String token = TestDataFactory.randomUuid();
        Tag tag = TestDataFactory.makeTag();
        stubPreferencesHelperGetAccessToken(token);
        stubSecretsServiceGetTag(Single.just(tag));

        mDataManager.getTag(tag.id, language).subscribe();
        verify(mMockSecretsService)
                .getTagAuthorized(SecretsService.Util.buildAuthorization(token), tag.id);
    }

    /****** Helper methods *******/

    private void stubSecretsServiceGetTag(Single<Tag> single) {
        when(mMockSecretsService.getTag(anyString(), Mockito.nullable(String.class)))
                .thenReturn(single);
        when(mMockSecretsService.getTagAuthorized(anyString(), Mockito.nullable(String.class)))
                .thenReturn(single);
    }

    private void stubPreferencesHelperGetAccessToken(String accessToken) {
        when(mMockPreferencesHelper.getAccessToken())
                .thenReturn(accessToken);
    }

    private void stubPreferencesHelperGetLanguage(String language) {
        when(mMockPreferencesHelper.getLanguage(anyString()))
                .thenReturn(language);
    }

    private void stubSecretsServiceGetAllTagsAuthorized(Single<List<SelectableTag>> single) {
        when(mMockSecretsService.getAllTagsAuthorized(anyString()))
                .thenReturn(single);
    }

    private void stubSecretsServiceGetAllTags(Single<List<Tag>> single) {
        when(mMockSecretsService.getAllTags(anyString()))
                .thenReturn(single);
    }

    private void stubSecretsServiceUpdateUsersTags(Single<List<Tag>> single) {
        when(mMockSecretsService.updateUserTags(anyString(), ArgumentMatchers.<String>anyList()))
                .thenReturn(single);
    }

    private void stubPreferencesHelperGetAddedToHomeTopics(List<Tag> topics) {
        when(mMockPreferencesHelper.getAddedToHomeTopics())
                .thenReturn(topics);
    }

    private void stubSecretsServiceGetUserTags(Single<List<Tag>> single) {
        when(mMockSecretsService.getUserTags(anyString()))
                .thenReturn(single);
    }

}