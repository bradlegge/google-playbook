package com.google.android.apps.secrets.data.local.mapper;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.google.android.apps.secrets.BuildConfig;
import com.google.android.apps.secrets.data.local.Db;
import com.google.android.apps.secrets.data.local.DbOpenHelper;
import com.google.android.apps.secrets.data.model.Video;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.DefaultConfig;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static junit.framework.TestCase.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(constants = BuildConfig.class, sdk = DefaultConfig.EMULATE_SDK)
public class VideoDbMapperTest {

    final SQLiteDatabase database =
            new DbOpenHelper(RuntimeEnvironment.application).getWritableDatabase();
    final TagDbMapper tagMapper = new TagDbMapper();
    final ContentDbMapper contentMapper = new ContentDbMapper(tagMapper);
    final VideoDbMapper mapper = new VideoDbMapper(contentMapper);


    @Test
    public void saveAndRetrieveVideoWithAllFields() {
        Video video = TestDataFactory.makeVideo();
        // Make sure some flags are set to true;
        video.read = true;
        video.saved = true;
        video.completed = true;

        Cursor cursor = insertAndRetrieve(video);
        Video retrievedVideo = mapper.parseCursor(cursor);
        cursor.close();

        assertEquals(video, retrievedVideo);
    }

    @Test
    public void saveAndRetrieveVideoWithOnlyRequiredFields() {
        Video video = TestDataFactory.makeVideo();
        // Set to null optional fields
        video.source = null;
        video.icon = null;
        video.duration = null;
        video.youtubeId = null;

        Cursor cursor = insertAndRetrieve(video);
        Video retrievedVideo = mapper.parseCursor(cursor);
        cursor.close();

        assertEquals(video, retrievedVideo);
    }

    private Cursor insertAndRetrieve(Video video) {
        database.insert(Db.TagTable.TABLE_NAME, null, tagMapper.toContentValues(video.objective));
        database.insert(Db.ContentTable.TABLE_NAME, null, contentMapper.toContentValues(video));
        database.insert(Db.VideoTable.TABLE_NAME, null, mapper.toContentValues(video));

        Cursor cursor = database.rawQuery("SELECT * FROM " + Db.ContentTable.TABLE_NAME + " a " +
                "INNER JOIN " + Db.VideoTable.TABLE_NAME + " b " +
                "ON a." + Db.ContentTable.CONTENT_ID + "=b." + Db.VideoTable.VIDEO_ID + " " +
                "INNER JOIN " + Db.TagTable.TABLE_NAME + " c " +
                "ON a." + Db.ContentTable.OBJECTIVE_ID + "=c." + Db.TagTable.TAG_ID,
                null);
        cursor.moveToFirst();
        return cursor;
    }
}
