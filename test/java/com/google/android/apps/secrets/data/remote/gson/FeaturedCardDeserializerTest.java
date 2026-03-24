package com.google.android.apps.secrets.data.remote.gson;

import com.google.android.apps.secrets.data.model.card.AchievementFeaturedCard;
import com.google.android.apps.secrets.data.model.card.FeaturedCard;
import com.google.android.apps.secrets.data.model.card.ProgressFeaturedCard;
import com.google.android.apps.secrets.data.model.card.RateAppFeaturedCard;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import org.junit.Before;
import org.junit.Test;

import static junit.framework.Assert.assertEquals;

public class FeaturedCardDeserializerTest {

    Gson mGson;

    @Before
    public void setUp() {
        mGson = new GsonBuilder()
                .registerTypeAdapter(FeaturedCard.class, new FeaturedCardDeserializer())
                .create();
    }

    @Test
    public void jsonWithTypeRateAppMakesRateAppFeaturedCard() {
        checkTypeDeserializesCorrectInstance(FeaturedCard.TYPE_RATE_APP, RateAppFeaturedCard.class);
    }

    @Test
    public void jsonWithTypeObjectiveAchievementMakesAchievementFeaturedCard() {
        checkTypeDeserializesCorrectInstance(FeaturedCard.TYPE_OBJECTIVE_ACHIEVEMENT,
                AchievementFeaturedCard.class);
    }

    @Test
    public void jsonWithTypeReadingProgressMakesProgressFeaturedCard() {
        checkTypeDeserializesCorrectInstance(FeaturedCard.TYPE_READING_PROGRESS,
                ProgressFeaturedCard.class);
    }

    private void checkTypeDeserializesCorrectInstance(String type,
                                                      Class<? extends FeaturedCard> expectClass) {
        String json = "{\"type\":\"" + type + "\"}";
        FeaturedCard contentCard = mGson.fromJson(json, FeaturedCard.class);
        assertEquals(expectClass, contentCard.getClass());
    }
}
