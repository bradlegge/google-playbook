package com.google.android.apps.secrets.data.local.mapper;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.google.android.apps.secrets.BuildConfig;
import com.google.android.apps.secrets.data.local.Db;
import com.google.android.apps.secrets.data.local.DbOpenHelper;
import com.google.android.apps.secrets.data.model.Content;
import com.google.android.apps.secrets.data.model.Tag;
import com.google.android.apps.secrets.data.model.article.Article;
import com.google.android.apps.secrets.data.model.article.ContentBlock;
import com.google.android.apps.secrets.data.model.article.TextContentBlock;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.DefaultConfig;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(constants = BuildConfig.class, sdk = DefaultConfig.EMULATE_SDK)
public class ArticleDbMapperTest {

    final SQLiteDatabase database =
            new DbOpenHelper(RuntimeEnvironment.application).getWritableDatabase();
    final TagDbMapper tagMapper = new TagDbMapper();
    final ContentDbMapper contentMapper = new ContentDbMapper(tagMapper);
    final ArticleDbMapper mapper = new ArticleDbMapper(contentMapper);


    @Test
    public void saveAndRetrieveArticleWithAllFields() {
        Article article = TestDataFactory.makeArticle();
        // Makes sure there is different types of blocks and spans
        article.content.add(TestDataFactory.makeTextBlock(ContentBlock.Type.HEADING_THREE));
        TextContentBlock blockWithSpan = TestDataFactory.makeTextBlock(ContentBlock.Type.PARAGRAPH);
        blockWithSpan.spans = new ArrayList<>();
        blockWithSpan.spans.add(TestDataFactory.makeSpan(blockWithSpan.text));
        blockWithSpan.spans.add(TestDataFactory.makeSpanWebHyperlink(blockWithSpan.text));
        article.content.add(blockWithSpan);
        article.content.add(TestDataFactory.makeImageBlock());
        // Make sure some flags are set to true;
        article.read = true;
        article.saved = true;
        article.completed = true;
        // We don't care about saving related content and tags in this test
        article.tags = null;
        article.related = null;

        Cursor cursor = insertAndRetrieve(article);
        Article retrievedArticle = mapper.parseCursor(cursor);
        cursor.close();

        assertEquals(article, retrievedArticle);
    }

    @Test
    public void saveAndRetrieveArticleWithOnlyRequiredFields() {
        Article article = TestDataFactory.makeMinimumArticle();
        article.language = "en";
        article.content = TestDataFactory.makeArticleContent(
                new ContentBlock.Type[]{ContentBlock.Type.PARAGRAPH});

        Cursor cursor = insertAndRetrieve(article);
        Article retrievedArticle = mapper.parseCursor(cursor);
        cursor.close();

        assertEquals(article, retrievedArticle);
    }

    @Test
    public void saveAndRetrieveRelatedTags() {
        Article article = TestDataFactory.makeArticle();
        article.tags = TestDataFactory.makeTagList(5);

        insertArticleWithTags(article);

        Cursor cursor = database.rawQuery("SELECT * FROM " +  Db.ContentTagTable.TABLE_NAME, null);
        List<String> articleIds = new ArrayList<>(cursor.getCount());
        while (cursor.moveToNext()) {
            articleIds.add(cursor.getString(cursor
                    .getColumnIndexOrThrow(Db.ContentTagTable.TAG_ID)));
        }
        cursor.close();

        for (Tag tag : article.tags) {
            assertTrue(articleIds.contains(tag.id));
        }
    }

    @Test
    public void saveAndRetrieveRelatedContent() {
        Article article = TestDataFactory.makeArticle();
        article.related = TestDataFactory.makeContentList(new Content.Type[] {
                Content.Type.ARTICLE,
                Content.Type.EXTERNAL,
                Content.Type.VIDEO
        });

        insertArticleWithRelatedContent(article);

        Cursor cursor = database.rawQuery("SELECT * FROM " +  Db.RelatedContentTable.TABLE_NAME,
                null);
        List<String> relatedIds = new ArrayList<>(cursor.getCount());
        while (cursor.moveToNext()) {
            relatedIds.add(cursor.getString(cursor
                    .getColumnIndexOrThrow(Db.RelatedContentTable.RELATED_CONTENT_ID)));
        }
        cursor.close();

        for (Content content : article.related) {
            assertTrue(relatedIds.contains(content.id));
        }
    }

    private Cursor insertAndRetrieve(Article article) {
        insertArticle(article);

        Cursor cursor = database.rawQuery("SELECT * FROM " + Db.ContentTable.TABLE_NAME + " a " +
                "INNER JOIN " + Db.ArticleTable.TABLE_NAME + " b " +
                "ON a." + Db.ContentTable.CONTENT_ID + "=b." + Db.ArticleTable.ARTICLE_ID + " " +
                "INNER JOIN " + Db.TagTable.TABLE_NAME + " c " +
                "ON a." + Db.ContentTable.OBJECTIVE_ID + "=c." + Db.TagTable.TAG_ID,
                null);
        cursor.moveToFirst();
        return cursor;
    }

    private void insertArticle(Article article) {
        insertContentFields(article);
        database.insertOrThrow(Db.ArticleTable.TABLE_NAME, null, mapper.toContentValues(article));
    }

    private void insertContentFields(Content content) {
        database.insertOrThrow(Db.TagTable.TABLE_NAME, null,
                tagMapper.toContentValues(content.objective));
        database.insertOrThrow(Db.ContentTable.TABLE_NAME, null,
                contentMapper.toContentValues(content));
    }

    private void insertArticleWithTags(Article article) {
        insertArticle(article);

        if (article.tags == null) return;
        for (int i = 0; i < article.tags.size(); i++) {
            Tag tag = article.tags.get(i);
            database.insertOrThrow(Db.TagTable.TABLE_NAME, null, tagMapper.toContentValues(tag));
            database.insertOrThrow(Db.ContentTagTable.TABLE_NAME, null,
                    mapper.toContentTagTableValues(article.id, article.tags.get(i).id));
        }
    }

    private void insertArticleWithRelatedContent(Article article) {
        insertArticle(article);

        if (article.related == null) return;
        for (int i = 0; i < article.related.size(); i++) {
            Content relatedItem = article.related.get(i);
            insertContentFields(relatedItem);
            database.insertOrThrow(Db.RelatedContentTable.TABLE_NAME, null,
                    mapper.toRelatedContentTableValues(article.id, relatedItem.id));
        }
    }
}
