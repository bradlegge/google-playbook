package com.google.android.apps.secrets;

import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.support.test.InstrumentationRegistry;
import android.support.test.rule.ActivityTestRule;
import android.support.test.runner.AndroidJUnit4;

import com.google.android.apps.secrets.data.model.TextSize;
import com.google.android.apps.secrets.data.model.article.Article;
import com.google.android.apps.secrets.test.common.TestComponentRule;
import com.google.android.apps.secrets.test.common.TestDataFactory;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import rx.Single;

import static android.support.test.espresso.Espresso.onView;
import static android.support.test.espresso.assertion.ViewAssertions.matches;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.withText;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Tests that deep linking works by opening ACTION_VIEW intent with the right urls.
 * This test is separate because it can't use the {@link ActivityTestRule} in order to open the
 * ACTION_VIEW intents. It instead uses {@link Instrumentation#startActivitySync(Intent)} directly.
 */
@RunWith(AndroidJUnit4.class)
public class ArticleDeepLinkingTest {

    private Article mArticle;

    @Rule
    public final TestComponentRule component =
            new TestComponentRule(InstrumentationRegistry.getTargetContext());

    @Before
    public void setUp() {
        when(component.getMockDataManager().isUserSignedIn())
                .thenReturn(Single.just(false));
        mArticle = TestDataFactory.makeArticle();
        //So it doesn't try to mark it as read in the background
        mArticle.read = true;
        stubDataManagerGetArticleOffline(Single.just(mArticle));
        stubConnectivityHelperIsNetworkConnected(true);
        when(component.getMockDataManager().getArticleTextSize())
                .thenReturn(Single.just(TextSize.NORMAL));
    }

    @Test
    public void actionViewIntentWithHttpShareUrlOpensArticle() {
        String url = "http://playbookapp.withgoogle.com/share/"
                + mArticle.id;

        startActivity(makeActionViewIntent(url));

        onView(withText(mArticle.name))
                .check(matches(isDisplayed()));
    }

    @Test
    public void actionViewIntentWithHttpsShareUrlOpensArticle() {
        String url = "https://playbookapp.withgoogle.com/share/"
                + mArticle.id;

        startActivity(makeActionViewIntent(url));

        onView(withText(mArticle.name))
                .check(matches(isDisplayed()));
    }

    @Test(expected = RuntimeException.class)
    public void actionViewIntentWithInvalidShareUrlThrowsException() {
        String url = "https://host.wrong/share/" + mArticle.id;

        startActivity(makeActionViewIntent(url));

        onView(withText(mArticle.name))
                .check(matches(isDisplayed()));
    }


    private void stubDataManagerGetArticleOffline(Single<Article> single) {
        when(component.getMockDataManager().getArticleOffline(anyString(), anyString()))
                .thenReturn(single);
    }

    private Intent makeActionViewIntent(String dataUri) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        Context context = InstrumentationRegistry.getTargetContext();
        intent.setPackage(context.getPackageName());
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.setData(Uri.parse(dataUri));
        return intent;
    }

    private void startActivity(Intent intent) {
        Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        instrumentation.startActivitySync(intent);
        instrumentation.waitForIdleSync();
    }

    private void stubConnectivityHelperIsNetworkConnected(boolean connected) {
        when(component.getMockConnectivityHelper().isNetworkConnected())
                .thenReturn(connected);
    }
}
