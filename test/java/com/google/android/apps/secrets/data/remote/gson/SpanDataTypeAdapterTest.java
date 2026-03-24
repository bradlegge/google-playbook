package com.google.android.apps.secrets.data.remote.gson;

import com.google.android.apps.secrets.data.model.article.DocumentData;
import com.google.android.apps.secrets.data.model.article.SpanData;
import com.google.android.apps.secrets.data.model.article.WebData;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import org.junit.Before;
import org.junit.Test;

import static junit.framework.Assert.assertEquals;

public class SpanDataTypeAdapterTest {

    Gson mGson;

    @Before
    public void setUp() {
        mGson = new GsonBuilder()
                .registerTypeAdapter(SpanData.class, new SpanDataTypeAdapter())
                .create();
    }

    @Test
    public void spanDataWithTypeWebMakesWebData() {
        checkTypeDeserializesCorrectInstance(SpanData.Type.WEB.toString(),
                WebData.class);
    }

    @Test
    public void spanDataWithTypeDocumentsMakesDocumentData() {
        checkTypeDeserializesCorrectInstance(SpanData.Type.DOCUMENT.toString(),
                DocumentData.class);
    }

    @Test
    public void spanDataWithUnknownTypeMakesSpanData() {
        checkTypeDeserializesCorrectInstance("an_unknown_type", SpanData.class);
    }

    private void checkTypeDeserializesCorrectInstance(String type,
                                                      Class<? extends SpanData> expectClass) {
        String json = "{\"type\":\"" + type + "\"}";
        SpanData spanData = mGson.fromJson(json, SpanData.class);
        assertEquals(expectClass, spanData.getClass());
    }
}
