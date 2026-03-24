package com.google.android.apps.secrets.data.local.mapper;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.google.android.apps.secrets.BuildConfig;
import com.google.android.apps.secrets.data.local.Db;
import com.google.android.apps.secrets.data.local.DbOpenHelper;
import com.google.android.apps.secrets.data.model.Content;
import com.google.android.apps.secrets.data.model.External;
import com.google.android.apps.secrets.data.model.Video;
import com.google.android.apps.secrets.data.model.article.Article;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.DefaultConfig;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(constants = BuildConfig.class, sdk = DefaultConfig.EMULATE_SDK)
public class ContentDbMapperTest {

    final SQLiteDatabase database =
            new DbOpenHelper(RuntimeEnvironment.application).getWritableDatabase();
    final TagDbMapper tagMapper = new TagDbMapper();
    final ContentDbMapper mapper = new ContentDbMapper(tagMapper);


    @Test
    public void saveAndRetrieveContentWithAllFields() {
        Article article = TestDataFactory.makeArticle();
        article.read = true;
        article.saved = true;
        article.completed = true;
        // Set any article-only fields to null because we are only testing saving Content fields
        article.content = null;
        article.examples = null;
        article.language = null;
        article.actions = null;
        article.tags = null;
        article.rating = null;
        article.related = null;
        article.language = null;

        Cursor cursor = insertAndRetrieve(article);
        Content retrievedContent = mapper.parseCursor(cursor);
        cursor.close();
        
        assertEquals(article, retrievedContent);
    }

    @Test
    public void saveAndRetrieveContentWithOnlyRequiredFields() {
        Article article = TestDataFactory.makeMinimumArticle();

        Cursor cursor = insertAndRetrieve(article);
        Content retrievedContent = mapper.parseCursor(cursor);
        cursor.close();

        assertEquals(article, retrievedContent);
    }

    @Test
    public void saveExternalContentRetrievesExternalInstance() {
        External external = TestDataFactory.makeExternal();

        Cursor cursor = insertAndRetrieve(external);
        Content retrievedContent = mapper.parseCursor(cursor);
        cursor.close();

        assertTrue(retrievedContent instanceof External);
    }

    @Test
    public void saveVideoContentRetrievesVideoInstance() {
        Video video = TestDataFactory.makeVideo();

        Cursor cursor = insertAndRetrieve(video);
        Content retrievedContent = mapper.parseCursor(cursor);
        cursor.close();

        assertTrue(retrievedContent instanceof Video);
    }


    private Cursor insertAndRetrieve(Content content) {
        database.insert(Db.TagTable.TABLE_NAME, null, tagMapper.toContentValues(content.objective));
        database.insert(Db.ContentTable.TABLE_NAME, null, mapper.toContentValues(content));
        Cursor cursor = database.rawQuery("SELECT * FROM " +
                Db.ContentTable.TABLE_NAME + " a INNER JOIN " + Db.TagTable.TABLE_NAME + " b " +
                "ON a." + Db.ContentTable.OBJECTIVE_ID + "=b." + Db.TagTable.TAG_ID,
                null);
        cursor.moveToFirst();
        return cursor;
    }
}
