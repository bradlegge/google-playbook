package com.google.android.apps.secrets.data.local.mapper;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.google.android.apps.secrets.BuildConfig;
import com.google.android.apps.secrets.data.local.Db;
import com.google.android.apps.secrets.data.local.DbOpenHelper;
import com.google.android.apps.secrets.data.model.Objective;
import com.google.android.apps.secrets.data.model.Tag;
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
public class TagDbMapperTest {

    final SQLiteDatabase database =
            new DbOpenHelper(RuntimeEnvironment.application).getWritableDatabase();
    final TagDbMapper mapper = new TagDbMapper();


    @Test
    public void saveAndRetrieveTag() {
        Tag tag = TestDataFactory.makeTag();
        Cursor cursor = insertAndRetrieve(tag);
        Tag retrievedTag = mapper.parseCursor(cursor);
        cursor.close();

        assertEquals(tag, retrievedTag);
    }

    @Test
    public void saveAndRetrieveObjective() {
        Objective objective = TestDataFactory.makeObjective("android");
        Cursor cursor = insertAndRetrieve(objective);
        Objective retrievedObjective = (Objective) mapper.parseCursor(cursor);
        cursor.close();

        assertEquals(objective, retrievedObjective);
    }

    @Test
    public void saveAndRetrieveObjectiveWithoutProgress() {
        Objective objective = TestDataFactory.makeObjective("android");
        objective.progress = null;
        Cursor cursor = insertAndRetrieve(objective);
        Objective retrievedObjective = (Objective) mapper.parseCursor(cursor);
        cursor.close();

        assertEquals(objective, retrievedObjective);
    }

    private Cursor insertAndRetrieve(Tag tag) {
        database.insert(Db.TagTable.TABLE_NAME, null, mapper.toContentValues(tag));
        Cursor cursor = database.rawQuery("SELECT * FROM " + Db.TagTable.TABLE_NAME, null);
        cursor.moveToFirst();
        return cursor;
    }
}
