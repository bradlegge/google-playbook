package com.google.android.apps.secrets.data.remote.gson;

import com.google.android.apps.secrets.data.model.article.ContentBlock;
import com.google.android.apps.secrets.data.model.article.ImageContentBlock;
import com.google.android.apps.secrets.data.model.article.TextContentBlock;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import org.junit.Before;
import org.junit.Test;

import static junit.framework.Assert.assertEquals;

public class ContentBlockTypeAdapterTest {

    Gson mGson;

    @Before
    public void setUp() {
        mGson = new GsonBuilder()
                .registerTypeAdapter(ContentBlock.class, new ContentBlockTypeAdapter())
                .create();
    }

    @Test
    public void contentBlockWithTypeImageMakesImageContentBlock() {
        checkTypeDeserializesCorrectInstance(ContentBlock.Type.IMAGE.toString(),
                ImageContentBlock.class);
    }

    @Test
    public void contentBlockWithTypeParagraphMakesTextContentBlock() {
        checkTypeDeserializesCorrectInstance(ContentBlock.Type.PARAGRAPH.toString(),
                TextContentBlock.class);
    }

    @Test
    public void contentBlockWithTypeHeadingOneMakesTextContentBlock() {
        checkTypeDeserializesCorrectInstance(ContentBlock.Type.HEADING_ONE.toString(),
                TextContentBlock.class);
    }

    @Test
    public void contentBlockWithTypeHeadingTwoMakesTextContentBlock() {
        checkTypeDeserializesCorrectInstance(ContentBlock.Type.HEADING_TWO.toString(),
                TextContentBlock.class);
    }

    @Test
    public void contentBlockWithTypeHeadingThreeMakesTextContentBlock() {
        checkTypeDeserializesCorrectInstance(ContentBlock.Type.HEADING_THREE.toString(),
                TextContentBlock.class);
    }

    @Test
    public void contentBlockWithTypeListItemMakesTextContentBlock() {
        checkTypeDeserializesCorrectInstance(ContentBlock.Type.LIST_ITEM.toString(),
                TextContentBlock.class);
    }

    @Test
    public void contentBlockWithTypeOrderedListItemMakesTextContentBlock() {
        checkTypeDeserializesCorrectInstance(ContentBlock.Type.ORDERED_LIST_ITEM.toString(),
                TextContentBlock.class);
    }

    @Test
    public void contentBlockWithUnknownTypeMakesContentBlock() {
        checkTypeDeserializesCorrectInstance("an_unknown_type", ContentBlock.class);
    }

    private void checkTypeDeserializesCorrectInstance(String type,
                                                      Class<? extends ContentBlock> expectClass) {
        String json = "{\"type\":\"" + type + "\"}";
        ContentBlock contentBlock = mGson.fromJson(json, ContentBlock.class);
        assertEquals(expectClass, contentBlock.getClass());
    }
}
