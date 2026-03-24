package com.google.android.apps.secrets.data.local.mapper;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.google.android.apps.secrets.BuildConfig;
import com.google.android.apps.secrets.data.local.Db;
import com.google.android.apps.secrets.data.local.DbOpenHelper;
import com.google.android.apps.secrets.data.model.External;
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
public class ExternalDbMapperTest {

    final SQLiteDatabase database =
            new DbOpenHelper(RuntimeEnvironment.application).getWritableDatabase();
    final TagDbMapper tagMapper = new TagDbMapper();
    final ContentDbMapper contentMapper = new ContentDbMapper(tagMapper);
    final ExternalDbMapper mapper = new ExternalDbMapper(contentMapper);


    @Test
    public void saveAndRetrieveExternalWithAllFields() {
        External external = TestDataFactory.makeExternal();
        // Make sure some flags are set to true;
        external.read = true;
        external.saved = true;
        external.completed = true;

        Cursor cursor = insertAndRetrieve(external);
        External retrievedExternal = mapper.parseCursor(cursor);
        cursor.close();

        assertEquals(external, retrievedExternal);
    }

    @Test
    public void saveAndRetrieveExternalWithOnlyRequiredFields() {
        External external = TestDataFactory.makeExternal();
        // Set to null optional fields
        external.source = null;
        external.icon = null;

        Cursor cursor = insertAndRetrieve(external);
        External retrievedExternal = mapper.parseCursor(cursor);
        cursor.close();

        assertEquals(external, retrievedExternal);
    }

    private Cursor insertAndRetrieve(External external) {
        database.insert(Db.TagTable.TABLE_NAME, null,
                tagMapper.toContentValues(external.objective));
        database.insert(Db.ContentTable.TABLE_NAME, null, contentMapper.toContentValues(external));
        database.insert(Db.ExternalTable.TABLE_NAME, null, mapper.toContentValues(external));

        Cursor cursor = database.rawQuery("SELECT * FROM " + Db.ContentTable.TABLE_NAME + " a " +
                "INNER JOIN " + Db.ExternalTable.TABLE_NAME + " b " +
                "ON a." + Db.ContentTable.CONTENT_ID + "=b." + Db.ExternalTable.EXTERNAL_ID + " " +
                "INNER JOIN " + Db.TagTable.TABLE_NAME + " c " +
                "ON a." + Db.ContentTable.OBJECTIVE_ID + "=c." + Db.TagTable.TAG_ID,
                null);

        cursor.moveToFirst();
        return cursor;
    }
}
