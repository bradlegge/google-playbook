package com.google.android.apps.secrets.ui.article.span;

import android.text.Spanned;

import com.google.android.apps.secrets.BuildConfig;
import com.google.android.apps.secrets.data.model.TextSize;
import com.google.android.apps.secrets.data.model.article.ContentBlock;
import com.google.android.apps.secrets.data.model.article.TextContentBlock;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.DefaultConfig;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Collections;
import java.util.Locale;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(constants = BuildConfig.class, sdk = DefaultConfig.EMULATE_SDK)
public class TextBlocksToSpannedConverterTest {

    TextBlocksToSpannedConverter mConverter;

    @Before
    public void setUp() {
        mConverter = new TextBlocksToSpannedConverter(new CharacterSpansApplier(),
                RuntimeEnvironment.application);
    }

    @Test
    public void fromTextBlocksSetsBulletPointSpanWhenBlockIsListItem() {
        TextContentBlock block = new TextContentBlock(ContentBlock.Type.LIST_ITEM,
                TestDataFactory.randomUuid());

        Spanned spanned = mConverter.convert(
                Collections.singletonList(block), Locale.getDefault(), TextSize.NORMAL);
        assertSpannedContains(spanned, BulletPointSpan.class);
    }

    @Test
    public void fromTextBlocksSetsNumberedSpanWhenBlockIsOrderedItem() {
        TextContentBlock block = new TextContentBlock(ContentBlock.Type.ORDERED_LIST_ITEM,
                TestDataFactory.randomUuid());

        Spanned spanned = mConverter.convert(
                Collections.singletonList(block), Locale.getDefault(), TextSize.NORMAL);
        assertSpannedContains(spanned, NumberedSpan.class);
    }

    @Test
    public void fromTextBlocksSetsHeadingSpanWhenBlockIsHeadingOne() {
        TextContentBlock block = new TextContentBlock(ContentBlock.Type.HEADING_ONE,
                TestDataFactory.randomUuid());

        Spanned spanned = mConverter.convert(
                Collections.singletonList(block), Locale.getDefault(), TextSize.NORMAL);
        assertSpannedContains(spanned, HeadingSpan.class);
    }

    @Test
    public void fromTextBlocksSetsHeadingSpanWhenBlockIsHeadingTwo() {
        TextContentBlock block = new TextContentBlock(ContentBlock.Type.HEADING_TWO,
                TestDataFactory.randomUuid());

        Spanned spanned = mConverter.convert(
                Collections.singletonList(block), Locale.getDefault(), TextSize.NORMAL);
        assertSpannedContains(spanned, HeadingSpan.class);
    }

    @Test
    public void fromTextBlocksSetsHeadingSpanWhenBlockIsHeadingThree() {
        TextContentBlock block = new TextContentBlock(ContentBlock.Type.HEADING_THREE,
                TestDataFactory.randomUuid());

        Spanned spanned = mConverter.convert(
                Collections.singletonList(block), Locale.getDefault(), TextSize.NORMAL);
        assertSpannedContains(spanned, HeadingSpan.class);
    }

    private void assertSpannedContains(Spanned spanned, Class androidSpanClass) {
        assertSpannedContains(0, spanned.length(), spanned, androidSpanClass);
    }

    private void assertSpannedContains(int start, int end, Spanned spanned,
                                       Class androidSpanClass) {
        Object[] spans = spanned.getSpans(start, end, androidSpanClass);
        assertEquals(1, spans.length);
    }
}
