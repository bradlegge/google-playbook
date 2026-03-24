package com.google.android.apps.secrets.util;

import android.content.Intent;
import android.support.test.InstrumentationRegistry;

import com.google.android.apps.secrets.R;
import com.google.android.apps.secrets.data.model.External;
import com.google.android.apps.secrets.data.model.Video;
import com.google.android.apps.secrets.data.model.article.Article;
import com.google.android.apps.secrets.ui.article.ArticleActivity;

import static android.support.test.espresso.Espresso.onView;
import static android.support.test.espresso.action.ViewActions.click;
import static android.support.test.espresso.assertion.ViewAssertions.matches;
import static android.support.test.espresso.intent.Intents.intended;
import static android.support.test.espresso.intent.matcher.IntentMatchers.hasAction;
import static android.support.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static android.support.test.espresso.intent.matcher.IntentMatchers.hasData;
import static android.support.test.espresso.intent.matcher.IntentMatchers.hasExtra;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.withId;
import static android.support.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.not;

public class ContentTestHelper {

    private boolean mIsTabletLayout;

    public ContentTestHelper(boolean isTabletLayout) {
        mIsTabletLayout = isTabletLayout;
    }

    public void checkNewTextIsShownOnContentItem() {
        onView(withId(R.id.text_new))
                .check(matches(isDisplayed()));
    }

    public void checkNewTextIsNotShownOnContentItem() {
        onView(withId(R.id.text_new))
                .check(matches(not(isDisplayed())));
    }

    public void checkArticleItemViewsDisplay(Article article) {
        onView(withText(article.name))
                .check(matches(isDisplayed()));
        onView(withText(article.objective.shortTitle))
                .check(matches(isDisplayed()));
        onView(withId(R.id.image_avatar))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_new))
                .check(matches(not(isDisplayed())));
    }

    public void checkExternalArticleItemViewsDisplay(External external) {
        onView(withText(external.name))
                .check(matches(isDisplayed()));
        onView(withId(R.id.image_avatar))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_new))
                .check(matches(not(isDisplayed())));
        onView(withText(external.source))
                .check(matches(isDisplayed()));
    }

    public void checkClickingExternalLaunchesActionViewIntent(External external) {
        // Needs to stub ACTION_VIEW intent launched so tests don't get block
        // trying to open the browser.
        IntentTestHelper.stubActionViewIntent();
        onView(withText(external.name))
                .perform(click());
        intended(allOf(hasAction(Intent.ACTION_VIEW), hasData(external.url)));
    }

    public void checkClickingVideoLaunchesActionViewIntentWithVideoUrl(Video video) {
        IntentTestHelper.stubActionViewIntent();
        onView(withText(video.name))
                .perform(click());
        intended(allOf(hasAction(Intent.ACTION_VIEW), hasData(video.url)));
    }

    public void checkClickingVideoLaunchesActionViewIntentWithYouTubeUri(Video video) {
        IntentTestHelper.stubActionViewIntent();
        onView(withId(R.id.image_hero));
        onView(withText(video.name))
                .perform(click());
        String dataUri = InstrumentationRegistry.getTargetContext()
                .getString(R.string.youtube_video_uri, video.youtubeId);
        intended(allOf(hasAction(Intent.ACTION_VIEW), hasData(dataUri)));
    }

    public void checkClickingArticleOpensArticleActivity(Article article) {
        onView(withText(article.name))
                .perform(click());

        intended(allOf(hasComponent(ArticleActivity.class.getName()),
                hasExtra(ArticleActivity.EXTRA_ARTICLE, article)));
    }

    public void checkVideoItemViewDisplays(Video video) {
        onView(withText(video.name))
                .check(matches(isDisplayed()));
        onView(withId(R.id.image_avatar))
                .check(matches(isDisplayed()));
        onView(withId(R.id.image_hero))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_new))
                .check(matches(not(isDisplayed())));
    }

}