package com.google.android.apps.secrets.data.local;

import android.database.Cursor;
import android.support.annotation.Nullable;

import com.google.android.apps.secrets.BuildConfig;
import com.google.android.apps.secrets.data.local.mapper.ArticleDbMapper;
import com.google.android.apps.secrets.data.local.mapper.ContentDbMapper;
import com.google.android.apps.secrets.data.local.mapper.ExternalDbMapper;
import com.google.android.apps.secrets.data.local.mapper.TagDbMapper;
import com.google.android.apps.secrets.data.local.mapper.VideoDbMapper;
import com.google.android.apps.secrets.data.model.Content;
import com.google.android.apps.secrets.data.model.External;
import com.google.android.apps.secrets.data.model.Tag;
import com.google.android.apps.secrets.data.model.Video;
import com.google.android.apps.secrets.data.model.article.Article;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.DefaultConfig;
import com.google.android.apps.secrets.test.util.RxSchedulersOverrideRule;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;

import rx.observers.TestSubscriber;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(constants = BuildConfig.class, sdk = DefaultConfig.EMULATE_SDK)
public class DatabaseHelperTest {

    final TagDbMapper mTagDbMapper = new TagDbMapper();
    final ContentDbMapper mContentDbMapper = new ContentDbMapper(mTagDbMapper);
    final ArticleDbMapper mArticleDbMapper = new ArticleDbMapper(mContentDbMapper);
    final VideoDbMapper mVideoDbMapper = new VideoDbMapper(mContentDbMapper);
    final ExternalDbMapper mExternalDbMapper = new ExternalDbMapper(mContentDbMapper);
    final DatabaseHelper mDatabaseHelper = new DatabaseHelper(
            new DbOpenHelper(RuntimeEnvironment.application),
            mTagDbMapper,
            mContentDbMapper,
            mArticleDbMapper,
            mExternalDbMapper,
            mVideoDbMapper
    );

    @Rule
    // Must be added to every test class that targets app code that uses RxJava
    public final RxSchedulersOverrideRule mOverrideSchedulersRule = new RxSchedulersOverrideRule();

    @Test
    public void clearTablesCompletes() {
        mDatabaseHelper.saveArticle(TestDataFactory.makeArticle()).subscribe();
        mDatabaseHelper.saveVideo(TestDataFactory.makeVideo()).subscribe();
        mDatabaseHelper.saveExternal(TestDataFactory.makeExternal()).subscribe();

        TestSubscriber<Void> testSubscriber = new TestSubscriber<>();
        mDatabaseHelper.clearTables().subscribe(testSubscriber);
        testSubscriber.assertCompleted();
    }

    @Test
    public void saveArticleSavesDataAndCompletes() {
        Article article = TestDataFactory.makeArticle();

        TestSubscriber testSubscriber = new TestSubscriber<>();
        mDatabaseHelper.saveArticle(article).subscribe(testSubscriber);
        testSubscriber.assertCompleted();

        checkFullArticleDataSaved(article);
    }

    @Test
    public void saveArticleReplacesPreviousDataOnIdConflicts() {
        Article article = TestDataFactory.makeArticle();
        mDatabaseHelper.saveArticle(article).subscribe();
        String newName = "New name";
        article.name = newName;

        TestSubscriber testSubscriber = new TestSubscriber<>();
        mDatabaseHelper.saveArticle(article).subscribe(testSubscriber);
        testSubscriber.assertCompleted();

        // Check all the rows are still saved in every table. In case the replace breaks something.
        checkFullArticleDataSaved(article);
        // Check the title matches the new one.
        assertEquals(newName, retrieveContentNameFromContentTable(article.id));
    }

    @Test
    public void saveExternalSavesDataAndCompletes() {
        External external = TestDataFactory.makeExternal();

        TestSubscriber testSubscriber = new TestSubscriber<>();
        mDatabaseHelper.saveExternal(external).subscribe(testSubscriber);
        testSubscriber.assertCompleted();

        checkExternalArticleDataSaved(external);
    }
    @Test
    public void saveExternalReplacesPreviousDataOnIdConflicts() {
        External external = TestDataFactory.makeExternal();
        mDatabaseHelper.saveExternal(external).subscribe();
        String newName = "New name";
        external.name = newName;

        TestSubscriber testSubscriber = new TestSubscriber<>();
        mDatabaseHelper.saveExternal(external).subscribe(testSubscriber);
        testSubscriber.assertCompleted();

        // Check all the rows are still saved in every table. In case the replace breaks something.
        checkExternalArticleDataSaved(external);
        // Check the title matches the new one.
        assertEquals(newName, retrieveContentNameFromContentTable(external.id));
    }

    @Test
    public void saveVideoSavesDataAndCompletes() {
        Video video = TestDataFactory.makeVideo();

        TestSubscriber testSubscriber = new TestSubscriber<>();
        mDatabaseHelper.saveVideo(video).subscribe(testSubscriber);
        testSubscriber.assertCompleted();

        checkVideoDataSaved(video);
    }

    @Test
    public void saveVideoReplacesPreviousDataOnIdConflicts() {
        Video video = TestDataFactory.makeVideo();
        mDatabaseHelper.saveVideo(video).subscribe();
        String newName = "New name";
        video.name = newName;

        TestSubscriber testSubscriber = new TestSubscriber<>();
        mDatabaseHelper.saveVideo(video).subscribe(testSubscriber);
        testSubscriber.assertCompleted();

        // Check all the rows are still saved in every table. In case the replace breaks something.
        checkVideoDataSaved(video);
        // Check the title matches the new one.
        assertEquals(newName, retrieveContentNameFromContentTable(video.id));
    }

    @Test
    public void deleteContentDeletesAllArticleData() {
        Article article = TestDataFactory.makeArticle();
        mDatabaseHelper.saveArticle(article).subscribe();

        TestSubscriber testSubscriber = new TestSubscriber<>();
        mDatabaseHelper.deleteContent(article.id).subscribe(testSubscriber);
        testSubscriber.assertCompleted();

        checkNumRowsInContentTable(0, article.id);
        checkNumRowsInArticleTable(0, article.id);
        checkNumRowsInRelatedContentTable(0, article.id, null);
        checkNumRowsInContentTagTable(0, article.id, null);
    }

    @Test
    public void deleteContentDeletesAllVideoData() {
        Video video = TestDataFactory.makeVideo();
        mDatabaseHelper.saveVideo(video).subscribe();

        TestSubscriber testSubscriber = new TestSubscriber<>();
        mDatabaseHelper.deleteContent(video.id).subscribe(testSubscriber);
        testSubscriber.assertCompleted();

        checkNumRowsInContentTable(0, video.id);
        checkNumRowsInVideoTable(0, video.id);
    }

    @Test
    public void deleteContentDeletesAllExternalData() {
        External external = TestDataFactory.makeExternal();
        mDatabaseHelper.saveExternal(external).subscribe();

        TestSubscriber testSubscriber = new TestSubscriber<>();
        mDatabaseHelper.deleteContent(external.id).subscribe(testSubscriber);
        testSubscriber.assertCompleted();

        checkNumRowsInContentTable(0, external.id);
        checkNumRowsInExternalTable(0, external.id);
    }

    @Test
    public void markContentAsNotSavedSingle() {
        Content content = TestDataFactory.makeArticle();
        content.saved = true;
        insertContent(content);

        TestSubscriber<Void> testSubscriber = new TestSubscriber<>();
        mDatabaseHelper.markContentAsNotSaved(content.id).subscribe(testSubscriber);
        testSubscriber.assertCompleted();

        checkContentMarkedAsNotSaved(content.id);
    }

    private void checkContentMarkedAsNotSaved(String contentId) {
        Cursor cursor = mDatabaseHelper.getDatabase().query(Db.ContentTable.TABLE_NAME,
                null,
                Db.ContentTable.CONTENT_ID + " = ?",
                new String[]{contentId},
                null, null, null);
        cursor.moveToFirst();

        assertTrue(cursor.getInt(cursor.getColumnIndexOrThrow(Db.ContentTable.SAVED)) == 0);
        assertTrue(cursor.isNull(cursor.getColumnIndexOrThrow(Db.ContentTable.SAVED_DATE)));
        assertTrue(cursor.isNull(cursor.getColumnIndexOrThrow(Db.ContentTable.SAVED_HASH)));

        cursor.close();
    }

    @Test
    public void markContentAsNotSavedMultiple() {
        Content content1 = TestDataFactory.makeArticle();
        Content content2 = TestDataFactory.makeArticle();
        content1.saved = true;
        content2.saved = true;
        insertContent(content1);
        insertContent(content2);

        TestSubscriber<Void> testSubscriber = new TestSubscriber<>();
        mDatabaseHelper.markContentAsNotSaved(Arrays.asList(content1.id, content2.id))
                .subscribe(testSubscriber);
        testSubscriber.assertCompleted();

        checkContentMarkedAsNotSaved(content1.id);
        checkContentMarkedAsNotSaved(content2.id);
    }

    @Test
    public void setContentAsRead() {
        Content content = TestDataFactory.makeArticle();
        content.read = false;
        insertContent(content);

        TestSubscriber<Void> testSubscriber = new TestSubscriber<>();
        mDatabaseHelper.setContentRead(content.id, true).subscribe(testSubscriber);
        testSubscriber.assertCompleted();

        assertTrue(retrieveFlagValue(Db.ContentTable.READ, content.id));
    }

    @Test
    public void setContentRating() {
        Article article = TestDataFactory.makeArticle();
        article.rating = 0;
        insertContent(article);

        Integer rating = 4;
        TestSubscriber<Void> testSubscriber = new TestSubscriber<>();
        mDatabaseHelper.setContentRating(article.id, rating).subscribe(testSubscriber);
        testSubscriber.assertCompleted();

        Cursor cursor = mDatabaseHelper.getDatabase().query(Db.ArticleTable.TABLE_NAME,
                new String[] { Db.ArticleTable.RATING },
                Db.ArticleTable.ARTICLE_ID + " = ?",
                new String[]{article.id},
                null, null, null);

        cursor.moveToFirst();
        Integer result = cursor.getInt(cursor.getColumnIndex(Db.ArticleTable.RATING));
        cursor.close();
        assertEquals(rating, result);
    }

    @Test
    public void getSavedArticleReturnsArticle() {
        Article article = TestDataFactory.makeArticle();
        article.saved = true;
        mDatabaseHelper.saveArticle(article).subscribe();

        TestSubscriber<Article> testSubscriber = new TestSubscriber<>();
        mDatabaseHelper.getSavedArticle(article.id).subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        Article retrievedArticle = testSubscriber.getOnNextEvents().get(0);

        // We need to sort the lists so that when comparing them they are of equal order
        Collections.sort(article.tags, mTagComparator);
        Collections.sort(article.related, mContentComparator);

        Collections.sort(retrievedArticle.tags, mTagComparator);
        Collections.sort(retrievedArticle.related, mContentComparator);

        assertEquals(article, retrievedArticle);
    }

    @Test
    public void getSavedArticleReturnsEmptyWhenNoArticlesSaved() {
        Article article = TestDataFactory.makeArticle();
        article.saved = false;
        insertContent(article);

        TestSubscriber<Article> testSubscriber = new TestSubscriber<>();
        mDatabaseHelper.getSavedArticle(article.id).subscribe(testSubscriber);
        testSubscriber.assertCompleted();
        testSubscriber.assertNoValues();
    }

    @Test
    public void getSavedContentReturnsSavedContentData() {
        List<Content> contentList = TestDataFactory.makeRandomContentList(3);
        for (Content content : contentList) {
            content.saved = true;
            if (content instanceof Article) {
                // These values are set to null as saved content only requires the minimum data for
                // an article, whereas makeRandomContentList() returns a complete Article object
                Article article = (Article) content;
                article.language = null;
                article.tags = null;
                article.content = null;
                article.actions = null;
                article.examples = null;
                article.related = null;
                article.rating = null;
                insertContent(content, false);
            } else {
                insertContent(content);
            }
        }

        TestSubscriber<List<Content>> testSubscriber = new TestSubscriber<>();
        mDatabaseHelper.getSavedContent().subscribe(testSubscriber);
        testSubscriber.assertCompleted();

        List<Content> result = testSubscriber.getOnNextEvents().get(0);
        assertEquals(3, result.size());
        assertTrue(result.containsAll(contentList));
    }

    @Test
    public void getSavedContentReturnsSortedBySavedDate() {
        Date now = new Date();
        Date oneHourAgo = new Date(now.getTime() - (60 * 60 * 1000));
        Date twoHourAgo = new Date(now.getTime() - (2 * 60 * 60 * 1000));
        List<Content> contentList = TestDataFactory.makeRandomContentList(3);
        contentList.get(0).savedDate = oneHourAgo; // expected second
        contentList.get(1).savedDate = now; // expected first
        contentList.get(2).savedDate = twoHourAgo; // expected third
        for (Content content : contentList) {
            content.saved = true;
            insertContent(content);
        }

        TestSubscriber<List<Content>> testSubscriber = new TestSubscriber<>();
        mDatabaseHelper.getSavedContent().subscribe(testSubscriber);
        testSubscriber.assertCompleted();

        List<Content> retrieved = testSubscriber.getOnNextEvents().get(0);
        assertEquals(contentList.get(1).id, retrieved.get(0).id);
        assertEquals(contentList.get(0).id, retrieved.get(1).id);
        assertEquals(contentList.get(2).id, retrieved.get(2).id);
    }

    @Test
    public void getSavedContentHashesCompletesAndReturnsHashes() {
        List<Content> contentList = TestDataFactory.makeRandomContentList(3);
        for (Content content : contentList) {
            content.saved = true; // make sure is marked as saved
            insertContent(content);
        }

        TestSubscriber<Map<String, String>> testSubscriber = new TestSubscriber<>();
        mDatabaseHelper.getSavedContentHashes().subscribe(testSubscriber);
        testSubscriber.assertCompleted();

        Map<String, String> map = testSubscriber.getOnNextEvents().get(0);
        for (Content content : contentList) {
            assertEquals(content.hash, map.get(content.id));
        }
    }

    @Test
    public void deleteContentWithIdsCompletesAndRemovesContent() {
        Article articleToDelete = TestDataFactory.makeArticle();
        External externalToDelete = TestDataFactory.makeExternal();
        Video videoToDelete = TestDataFactory.makeVideo();
        Article articleToStay = TestDataFactory.makeArticle();
        List<Content> contentList = Arrays.asList(
                articleToDelete, externalToDelete, videoToDelete, articleToStay);
        for (Content content : contentList) {
            insertContent(content);
        }

        TestSubscriber testSubscriber = new TestSubscriber();
        List<String> ids = Arrays.asList(articleToDelete.id, externalToDelete.id, videoToDelete.id);
        mDatabaseHelper.deleteContentWithIds(ids).subscribe(testSubscriber);
        testSubscriber.assertCompleted();

        // Check one of them hasn't been deleted
        checkNumRowsInContentTable(1, articleToStay.id);
        checkNumRowsInArticleTable(1, articleToStay.id);
        // Check the rows are deleted
        checkNumRowsInContentTable(0, articleToDelete.id);
        checkNumRowsInContentTable(0, videoToDelete.id);
        checkNumRowsInContentTable(0, externalToDelete.id);
        checkNumRowsInArticleTable(0, articleToDelete.id);
        checkNumRowsInVideoTable(0, videoToDelete.id);
        checkNumRowsInExternalTable(0, externalToDelete.id);
    }

    private void checkFullArticleDataSaved(Article article) {
        // Check data is saved in the content table
        checkNumRowsInContentTable(1, article.id);
        // Check data is saved in the article table
        checkNumRowsInArticleTable(1, article.id);
        // Check objective is saved in the tag table
        checkNumRowsInTagTable(1, article.objective.id);
        // Check all tags are saved in the tag table and the relations with the article are
        // saved in the ContentTagTable.
        for (Tag tag : article.tags) {
            checkNumRowsInTagTable(1, tag.id);
            checkNumRowsInContentTagTable(1, article.id, tag.id);
        }
        // Check all related content are saved in the content table and the relations with
        // the article are saved in the RelatedContentTable.
        for (Content content : article.related) {
            checkNumRowsInContentTable(1, content.id);
            checkNumRowsInRelatedContentTable(1, article.id, content.id);
            // Unlike articles, related externals and videos are expected to be saved fully
            if (content instanceof Video) {
                checkNumRowsInVideoTable(1, content.id);
            } else if (content instanceof External) {
                checkNumRowsInExternalTable(1, content.id);
            }
        }
    }

    private void checkExternalArticleDataSaved(External external) {
        checkNumRowsInContentTable(1, external.id);
        checkNumRowsInExternalTable(1, external.id);
        checkNumRowsInTagTable(1, external.objective.id);
    }

    private void checkVideoDataSaved(Video video) {
        checkNumRowsInContentTable(1, video.id);
        checkNumRowsInVideoTable(1, video.id);
        checkNumRowsInTagTable(1, video.objective.id);
    }

    private void checkNumRowsInContentTable(int expectedRows, String contentId) {
        Cursor contentCursor = mDatabaseHelper.getDatabase()
                .query(Db.ContentTable.TABLE_NAME, null, Db.ContentTable.CONTENT_ID + "=?",
                        new String[]{contentId}, null, null, null);
        assertEquals(expectedRows, contentCursor.getCount());
        contentCursor.close();
    }

    private void checkNumRowsInArticleTable(int expectedRows, String articleId) {
        Cursor articleCursor = mDatabaseHelper.getDatabase()
                .query(Db.ArticleTable.TABLE_NAME, null, Db.ArticleTable.ARTICLE_ID + "=?",
                        new String[]{articleId}, null, null, null);
        assertEquals(expectedRows, articleCursor.getCount());
        articleCursor.close();
    }

    private void checkNumRowsInExternalTable(int expectedRows, String externalId) {
        Cursor articleCursor = mDatabaseHelper.getDatabase()
                .query(Db.ExternalTable.TABLE_NAME, null, Db.ExternalTable.EXTERNAL_ID + "=?",
                        new String[]{externalId}, null, null, null);
        assertEquals(expectedRows, articleCursor.getCount());
        articleCursor.close();
    }

    private void checkNumRowsInVideoTable(int expectedRows, String videoId) {
        Cursor articleCursor = mDatabaseHelper.getDatabase()
                .query(Db.VideoTable.TABLE_NAME, null, Db.VideoTable.VIDEO_ID + "=?",
                        new String[]{videoId}, null, null, null);
        assertEquals(expectedRows, articleCursor.getCount());
        articleCursor.close();
    }

    private void checkNumRowsInContentTagTable(int expectedRows, String contentId,
                                               @Nullable String tagId) {
        String where = Db.ContentTagTable.CONTENT_ID + "=?";
        String[] whereArgs = new String[] {contentId};
        if (tagId != null) {
            where +=  "AND " + Db.ContentTagTable.TAG_ID + "=?";
            whereArgs = new String[] {contentId, tagId};
        }

        Cursor cursor = mDatabaseHelper.getDatabase()
                .query(Db.ContentTagTable.TABLE_NAME, null, where, whereArgs, null, null, null);
        assertEquals(expectedRows, cursor.getCount());
        cursor.close();
    }

    private void checkNumRowsInTagTable(int expectedRows, String tagId) {
        Cursor cursor = mDatabaseHelper.getDatabase()
                .query(Db.TagTable.TABLE_NAME, null, Db.TagTable.TAG_ID + "=?",
                        new String[]{tagId}, null, null, null);
        assertEquals(expectedRows, cursor.getCount());
        cursor.close();
    }

    private void checkNumRowsInRelatedContentTable(int expectedRows, String contentId,
                                                   @Nullable String relatedContentId) {
        String where = Db.RelatedContentTable.CONTENT_ID + "=?";
        String[] whereArgs = new String[] {contentId};
        if (relatedContentId != null) {
            where += " AND " + Db.RelatedContentTable.RELATED_CONTENT_ID + "=?";
            whereArgs = new String[] {contentId, relatedContentId};
        }
        Cursor cursor = mDatabaseHelper.getDatabase()
                .query(Db.RelatedContentTable.TABLE_NAME, null, where, whereArgs, null, null, null);
        assertEquals(expectedRows, cursor.getCount());
        cursor.close();
    }

    private String retrieveContentNameFromContentTable(String contentId) {
        Cursor cursor = mDatabaseHelper.getDatabase()
                .query(Db.ContentTable.TABLE_NAME, null, Db.ContentTable.CONTENT_ID + "=?",
                        new String[]{contentId}, null, null, null);
        cursor.moveToFirst();
        String retrievedName = cursor.getString(cursor.getColumnIndexOrThrow(Db.ContentTable.NAME));
        cursor.close();
        return retrievedName;
    }

    private void insertContent(Content content, boolean fullContent) {
        mDatabaseHelper.getDatabase().insertOrThrow(Db.TagTable.TABLE_NAME, null,
                mTagDbMapper.toContentValues(content.objective));
        mDatabaseHelper.getDatabase().insertOrThrow(Db.ContentTable.TABLE_NAME, null,
                mContentDbMapper.toContentValues(content));

        if (!fullContent) return;

        if (content instanceof Article) {
            mDatabaseHelper.getDatabase().insertOrThrow(Db.ArticleTable.TABLE_NAME, null,
                    mArticleDbMapper.toContentValues(((Article) content)));
        } else if (content instanceof External) {
            mDatabaseHelper.getDatabase().insertOrThrow(Db.ExternalTable.TABLE_NAME, null,
                    mExternalDbMapper.toContentValues(((External) content)));
        } else if (content instanceof Video) {
            mDatabaseHelper.getDatabase().insertOrThrow(Db.VideoTable.TABLE_NAME, null,
                    mVideoDbMapper.toContentValues(((Video) content)));
        }
    }

    private void insertContent(Content content) {
        insertContent(content, true);
    }

    private boolean retrieveFlagValue(String columnName, String id) {
        Cursor cursor = mDatabaseHelper.getDatabase().query(Db.ContentTable.TABLE_NAME,
                new String[] { columnName },
                Db.ContentTable.CONTENT_ID + " = ?",
                new String[]{id},
                null, null, null);

        cursor.moveToFirst();
        int result = cursor.getInt(cursor.getColumnIndex(columnName));
        cursor.close();
        return result == 1;
    }

    private Comparator<Tag> mTagComparator = new Comparator<Tag>() {
        @Override
        public int compare(Tag lhs, Tag rhs) {
            return lhs.id.compareTo(rhs.id);
        }
    };

    private Comparator<Content> mContentComparator = new Comparator<Content>() {
        @Override
        public int compare(Content lhs, Content rhs) {
            return lhs.id.compareTo(rhs.id);
        }
    };

}