package com.google.android.apps.secrets.data.model;

import android.os.Parcel;

import com.google.android.apps.secrets.BuildConfig;
import com.google.android.apps.secrets.data.model.article.Article;
import com.google.android.apps.secrets.data.model.article.ContentBlock;
import com.google.android.apps.secrets.data.model.article.TextContentBlock;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.DefaultConfig;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;

// Testing parcelable following this approach
// http://stuffikeepforgettinghowtodo.blogspot.co.uk/2009/02/unit-test-your-custom-parcelable.html
@RunWith(RobolectricTestRunner.class)
@Config(constants = BuildConfig.class, sdk = DefaultConfig.EMULATE_SDK)
public class ArticleParcelableTest {

    @Test
    public void parcelFullArticle() {
        Article article = TestDataFactory.makeArticle();
        article.content.add(TestDataFactory.makeImageBlock());
        TextContentBlock textBlock = TestDataFactory.makeTextBlock(ContentBlock.Type.HEADING_THREE);
        textBlock.spans = Arrays.asList(
                TestDataFactory.makeSpan(textBlock.text),
                TestDataFactory.makeSpanWebHyperlink(textBlock.text)
        );
        article.content.add(textBlock);

        Parcel parcel = Parcel.obtain();
        article.writeToParcel(parcel, 0);
        //done writing, now reset parcel for reading
        parcel.setDataPosition(0);

        Article readArticle = Article.CREATOR.createFromParcel(parcel);
        parcel.recycle();

        assertEquals(article, readArticle);
    }

    @Test
    public void parcelMinimumArticle() {
        Article article = TestDataFactory.makeMinimumArticle();

        Parcel parcel = Parcel.obtain();
        article.writeToParcel(parcel, 0);
        //done writing, now reset parcel for reading
        parcel.setDataPosition(0);

        Article readArticle = Article.CREATOR.createFromParcel(parcel);
        parcel.recycle();

        assertEquals(article, readArticle);
    }

}
