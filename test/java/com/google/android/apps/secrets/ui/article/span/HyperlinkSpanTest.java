package com.google.android.apps.secrets.ui.article.span;

import android.net.Uri;

import com.google.android.apps.secrets.BuildConfig;
import com.google.android.apps.secrets.data.model.article.Document;
import com.google.android.apps.secrets.data.model.article.DocumentData;
import com.google.android.apps.secrets.data.model.article.SpanData;
import com.google.android.apps.secrets.data.model.article.WebData;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.DefaultConfig;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(RobolectricTestRunner.class)
@Config(constants = BuildConfig.class, sdk = DefaultConfig.EMULATE_SDK)
public class HyperlinkSpanTest {

    HyperlinkSpan.LinkClickListener mMockLinkClickListener;

    @Before
    public void setUp() {
        mMockLinkClickListener = Mockito.mock(HyperlinkSpan.LinkClickListener.class);
    }

    @Test
    public void clickWhenSpanHasWebData() {
        WebData webData = TestDataFactory.makeWebData();
        HyperlinkSpan hyperlinkSpan = new HyperlinkSpan(webData, mMockLinkClickListener);
        hyperlinkSpan.onClick(null);

        verify(mMockLinkClickListener).onWebLinkClick(Uri.parse(webData.url));
    }

    @Test
    public void clickWhenSpanHasDocumentData() {
        DocumentData documentData = TestDataFactory.makeDocumentData();
        HyperlinkSpan hyperlinkSpan = new HyperlinkSpan(documentData, mMockLinkClickListener);
        hyperlinkSpan.onClick(null);

        verify(mMockLinkClickListener).onDocumentLinkClick(documentData.document);
    }

    @Test
    public void clickWhenUnknownSpanData() {
        SpanData spanData = new SpanData();
        spanData.type = SpanData.Type.UNKNOWN;

        HyperlinkSpan hyperlinkSpan = new HyperlinkSpan(spanData, mMockLinkClickListener);
        hyperlinkSpan.onClick(null);

        verify(mMockLinkClickListener, never()).onWebLinkClick(any(Uri.class));
        verify(mMockLinkClickListener, never()).onDocumentLinkClick(any(Document.class));
    }
}
