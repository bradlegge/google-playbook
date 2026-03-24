package com.google.android.apps.secrets.ui.article.span;

import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StyleSpan;

import com.google.android.apps.secrets.BuildConfig;
import com.google.android.apps.secrets.data.model.article.Span;
import com.google.android.apps.secrets.test.util.DefaultConfig;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(constants = BuildConfig.class, sdk = DefaultConfig.EMULATE_SDK)
public class CharacterSpansApplierTest {

    CharacterSpansApplier mApplier;

    @Before
    public void setUp() {
        mApplier = new CharacterSpansApplier();
    }

    @Test
    public void applyToTextSetsHyperlinkSpanWhenSpanIsHyperlink() {
        String text = "this is some text";
        int start = 1;
        int end = 4;
        List<Span> spans = Collections.singletonList(new Span(start, end, Span.Type.HYPERLINK));

        Spanned spanned = mApplier.applyToText(text, spans);
        assertSpannedContains(start, end, spanned, HyperlinkSpan.class);
    }

    @Test
    public void applyToTextSetsStyleSpanWhenSpanIsEm() {
        String text = "this is some text";
        int start = 1;
        int end = 4;
        List<Span> spans = Collections.singletonList(new Span(start, end, Span.Type.EM));

        Spanned spanned = mApplier.applyToText(text, spans);
        assertSpannedContains(start, end, spanned, StyleSpan.class);
    }

    @Test
    public void applyToTextSetsStyleSpanWhenSpanIsStrong() {
        String text = "this is some text";
        int start = 1;
        int end = 4;
        List<Span> spans = Collections.singletonList(new Span(start, end, Span.Type.STRONG));

        Spanned spanned = mApplier.applyToText(text, spans);
        assertSpannedContains(start, end, spanned, StyleSpan.class);
    }

    @Test
    public void applyToSpannableSetsHyperlinkSpanWhenSpanIsHyperlink() {
        Spannable text = new SpannableString("this is some text");
        int start = 1;
        int end = 4;
        List<Span> spans = Collections.singletonList(new Span(start, end, Span.Type.HYPERLINK));

        mApplier.applyToSpannable(text, spans);
        assertSpannedContains(start, end, text, HyperlinkSpan.class);
    }

    @Test
    public void applyToSpannableSetsStyleSpanWhenSpanIsEm() {
        Spannable text = new SpannableString("this is some text");
        int start = 1;
        int end = 4;
        List<Span> spans = Collections.singletonList(new Span(start, end, Span.Type.EM));

        mApplier.applyToSpannable(text, spans);
        assertSpannedContains(start, end, text, StyleSpan.class);
    }

    @Test
    public void applyToSpannableSetsStyleSpanWhenSpanIsStrong() {
        Spannable text = new SpannableString("this is some text");
        int start = 1;
        int end = 4;
        List<Span> spans = Collections.singletonList(new Span(start, end, Span.Type.STRONG));

        mApplier.applyToSpannable(text, spans);
        assertSpannedContains(start, end, text, StyleSpan.class);
    }

    private void assertSpannedContains(int start, int end, Spanned spanned,
                                       Class androidSpanClass) {
        Object[] spans = spanned.getSpans(start, end, androidSpanClass);
        assertEquals(1, spans.length);
    }
}
