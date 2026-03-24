package com.google.android.apps.secrets.data.remote.gson;

import com.google.android.apps.secrets.data.model.Content;
import com.google.android.apps.secrets.data.model.External;
import com.google.android.apps.secrets.data.model.Video;
import com.google.android.apps.secrets.data.model.article.Article;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TypeAdapterFactoryContentTest {

    Gson mGson;

    @Before
    public void setUp() {
        mGson = new GsonBuilder()
                .registerTypeAdapterFactory(new ContentTypeAdapterFactory())
                .create();
    }

    @Test
    public void jsonWithTypeArticleMakesArticle() {
        String json = "{\"type\":\"article\"}";
        Content content = mGson.fromJson(json, Content.class);
        assertEquals(Article.class, content.getClass());
    }

    @Test
    public void jsonWithTypeExternalMakesExternal() {
        String json = "{\"type\":\"external\"}";
        Content content = mGson.fromJson(json, Content.class);
        assertEquals(External.class, content.getClass());
    }

    @Test
    public void jsonWithTypeVideoMakesVideo() {
        String json = "{\"type\":\"video\"}";
        Content content = mGson.fromJson(json, Content.class);
        assertEquals(Video.class, content.getClass());
    }

    @Test
    public void jsonWithNoTypeMakesContent() {
        String json = "{}";
        Content content = mGson.fromJson(json, Content.class);
        assertEquals(Content.class, content.getClass());
    }

    @Test
    public void jsonWithUnknownTypeMakesContent() {
        String json = "{\"type\":\"ribot\"}";
        Content content = mGson.fromJson(json, Content.class);
        assertEquals(Content.class, content.getClass());
    }

}