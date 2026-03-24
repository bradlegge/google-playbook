package com.google.android.apps.secrets.data;

import com.google.android.apps.secrets.data.model.Content;
import com.google.android.apps.secrets.data.model.ContentData;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.RxSchedulersOverrideRule;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import rx.Single;
import rx.observers.TestSubscriber;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(MockitoJUnitRunner.class)
public class SyncSavedUtilTest {

    @Rule
    // Must be added to every test class that targets app code that uses RxJava
    public final RxSchedulersOverrideRule mOverrideSchedulersRule = new RxSchedulersOverrideRule();

    @Test
    public void calculateSavedContentDiff() {
        // Simulate api content
        Content newContent = TestDataFactory.makeArticle();
        Content existingHashChanged  = TestDataFactory.makeArticle();
        Content existingSameHash = TestDataFactory.makeArticle();
        ContentData apiSavedContentData =
                new ContentData(Arrays.asList(newContent, existingHashChanged, existingSameHash));

        // Simulate database content
        String contentIdToDelete = TestDataFactory.randomUuid();
        Map<String, String> dbMap = new HashMap<>();
        dbMap.put(existingHashChanged.id, TestDataFactory.randomUuid());
        dbMap.put(existingSameHash.id, existingSameHash.hash);
        dbMap.put(contentIdToDelete, TestDataFactory.randomUuid());

        TestSubscriber<SyncSavedUtil.Diff> testSubscriber = new TestSubscriber<>();
        SyncSavedUtil
                .calculateSavedContentDiff(Single.just(apiSavedContentData), Single.just(dbMap))
                .subscribe(testSubscriber);
        testSubscriber.assertCompleted();

        // Check list of contents to delete is correct
        SyncSavedUtil.Diff diff = testSubscriber.getOnNextEvents().get(0);
        assertEquals(Collections.singletonList(contentIdToDelete), diff.contentIdsToUnsave);
        // Check list of contents to save is correct
        assertEquals(2, diff.contentToSave.size());
        assertTrue(diff.contentToSave.contains(newContent));
        assertTrue(diff.contentToSave.contains(existingHashChanged));
    }
}
