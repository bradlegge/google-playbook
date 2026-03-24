package com.google.android.apps.secrets.data.remote.gson;

import com.google.android.apps.secrets.data.model.Objective;
import com.google.android.apps.secrets.data.model.Tag;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import org.junit.Before;
import org.junit.Test;

import static junit.framework.Assert.assertEquals;

public class TypeAdapterFactoryTagTest {

    Gson mGson;

    @Before
    public void setUp() {
        mGson = new GsonBuilder()
                .registerTypeAdapterFactory(new TagTypeAdapterFactory())
                .create();
    }

    @Test
    public void jsonTagWithObjectiveTrueMakesObjective() {
        String json = "{\"objective\":" + true + "}";
        Tag tag = mGson.fromJson(json, Tag.class);
        assertEquals(Objective.class, tag.getClass());
    }

    @Test
    public void jsonTagWithObjectiveFalseMakesObjective() {
        String json = "{\"objective\":" + false + "}";
        Tag tag = mGson.fromJson(json, Tag.class);
        assertEquals(Tag.class, tag.getClass());
    }

    @Test
    public void jsonTagWithoutObjectiveFlagMakesTag() {
        String json = "{}";
        Tag tag = mGson.fromJson(json, Tag.class);
        assertEquals(Tag.class, tag.getClass());
    }
}
