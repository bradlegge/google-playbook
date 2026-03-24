package com.google.android.apps.secrets;

import android.content.Intent;
import android.support.test.InstrumentationRegistry;
import android.support.test.espresso.contrib.RecyclerViewActions;
import android.support.test.espresso.intent.rule.IntentsTestRule;
import android.support.test.runner.AndroidJUnit4;

import com.google.android.apps.secrets.data.model.Content;
import com.google.android.apps.secrets.data.model.ContentData;
import com.google.android.apps.secrets.data.model.DefaultTab;
import com.google.android.apps.secrets.data.model.External;
import com.google.android.apps.secrets.data.model.Objective;
import com.google.android.apps.secrets.data.model.SortBy;
import com.google.android.apps.secrets.data.model.Tag;
import com.google.android.apps.secrets.data.model.UserHomeSettings;
import com.google.android.apps.secrets.data.model.UserSettings;
import com.google.android.apps.secrets.data.model.Video;
import com.google.android.apps.secrets.data.model.article.Article;
import com.google.android.apps.secrets.test.common.TestComponentRule;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.ui.main.MainActivity;
import com.google.android.apps.secrets.util.LanguageUtil;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.RuleChain;
import org.junit.rules.TestRule;
import org.junit.runner.RunWith;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import rx.Observable;
import rx.Single;

import static android.support.test.espresso.Espresso.onView;
import static android.support.test.espresso.action.ViewActions.click;
import static android.support.test.espresso.assertion.ViewAssertions.matches;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.withId;
import static android.support.test.espresso.matcher.ViewMatchers.withText;
import static com.google.android.apps.secrets.ui.home.HomePresenter.DEFAULT_HOME_CONTENT_LIMIT_NO;
import static org.hamcrest.Matchers.allOf;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(AndroidJUnit4.class)
public class HomeMainActivityTest {

    public final TestComponentRule component =
            new TestComponentRule(InstrumentationRegistry.getTargetContext());
    public final IntentsTestRule<MainActivity> main =
            new IntentsTestRule<MainActivity>(MainActivity.class, false, false) {
                @Override
                protected Intent getActivityIntent() {
                    return MainActivity.getStartIntent(InstrumentationRegistry.getContext(),
                            DefaultTab.HOME.tabIndex, true, false);
                }
            };

    // TestComponentRule needs to go first to make sure the Dagger ApplicationTestComponent is set
    // in the Application before any Activity is launched.
    @Rule
    public TestRule chain = RuleChain.outerRule(component).around(main);

    @Before
    public void setUp() {
        // Default required stubs, each single test can override these.
        stubConnectivityHelperIsNetworkConnected(true);
        when(component.getMockDataManager().shouldShowSignInScreen())
                .thenReturn(Single.just(false));
        when(component.getMockDataManager().getSignedInUser())
                .thenReturn(Single.just(TestDataFactory.makeUser("ribot")));
        when(component.getMockDataManager().isUserSignedIn())
                .thenReturn(Single.just(true));
        when(component.getMockDataManager().loadUserSettings())
                .thenReturn(Observable.just(TestDataFactory.makeUserSettings()));
        List<Content> content = TestDataFactory.makeRandomContentList(0);
        when(component.getMockDataManager().getSavedContentOffline())
                .thenReturn(Single.just(new ContentData(content)));
        UserHomeSettings emptySettings = TestDataFactory.makeEmptyHomeUserSettings();
        when(component.getMockDataManager().getHomeScreenSettings(
                LanguageUtil.getDeviceLanguage(), DEFAULT_HOME_CONTENT_LIMIT_NO))
                .thenReturn(Single.just(emptySettings));
        when(component.getMockDataManager().getHomePreferences())
                .thenReturn(Single.just(UserSettings.makeDefaultHomePreferences()));
        when(component.getMockDataManager().checkForUserTagsAndSaveLocally())
                .thenReturn(Single.just(TestDataFactory.makeTagList(3)));
    }

    @Test
    public void checkBestPracticeGuidesViews() {
        List<Objective> objectives = TestDataFactory.makeObjectives(1);
        stubDataManagerGetObjectives(Single.just(objectives));
        main.launchActivity(null);

        onView(withText(R.string.title_best_practice_guide))
                .check(matches(isDisplayed()));
        onView(withId(R.id.image_objective_icon))
                .check(matches(isDisplayed()));
        onView(withId(R.id.text_objective_name))
                .check(matches(withText(objectives.get(0).getShortTitle())));
    }

    @Test
    public void checkBestPracticeGuidesList() {
        List<Objective> objectives = TestDataFactory.makeObjectives(5);
        stubDataManagerGetObjectives(Single.just(objectives));
        main.launchActivity(null);

        for (int i = 0; i < objectives.size(); i++) {
            onView(withId(R.id.recycler_best_practice_guide))
                    .perform(RecyclerViewActions.scrollToPosition(i));
            onView(withText(objectives.get(i).getShortTitle()))
                    .check(matches(isDisplayed()));
        }
    }

    @Test
    public void clickingGuideOpensGuideScreen() {
        List<Objective> objectives = TestDataFactory.makeObjectives(1);
        stubDataManagerGetObjectives(Single.just(objectives));

        // Needed to open SingleContentTagActivity
        stubDataManagerGetTag(Single.just(TestDataFactory.makeTag()));
        stubDataManagerGetArticlesByTag(Single.just(Collections.<Article>emptyList()));
        stubDataManagerGetExternalsByTag(Single.just(Collections.<External>emptyList()));
        stubDataManagerGetVideosByTag(Single.just(Collections.<Video>emptyList()));
        stubDataManagerGetLanguage(Single.just("en"));

        main.launchActivity(null);

        onView(withId(R.id.card_best_practice_guide))
                .check(matches(isDisplayed()))
                .perform(click());

        onView(allOf(withText(R.string.tag_empty_content), isDisplayed()))
                .check(matches(isDisplayed()));
    }

    /******** Helper methods ********/

    private void stubDataManagerGetObjectives(Single<List<Objective>> single) {
        when(component.getMockDataManager().getExploreObjectives(anyString()))
                .thenReturn(single);
    }

    private void stubConnectivityHelperIsNetworkConnected(boolean connected) {
        when(component.getMockConnectivityHelper().isNetworkConnected())
                .thenReturn(connected);
    }

    private void stubDataManagerGetArticlesByTag(Single<List<Article>> single) {
        when(component.getMockDataManager()
                .getArticlesByTag(anyString(), anyString(), Mockito.nullable(SortBy.class)))
                .thenReturn(single);
    }

    private void stubDataManagerGetVideosByTag(Single<List<Video>> single) {
        when(component.getMockDataManager()
                .getVideosByTag(anyString(), anyString(), anyInt(), Mockito.nullable(SortBy.class)))
                .thenReturn(single);
    }

    private void stubDataManagerGetExternalsByTag(Single<List<External>> single) {
        when(component.getMockDataManager()
                .getExternalsByTag(anyString(), anyString(), anyInt(),
                        Mockito.nullable(SortBy.class)))
                .thenReturn(single);
    }

    private void stubDataManagerGetTag(Single<Tag> single) {
        when(component.getMockDataManager().getTag(anyString(), anyString()))
                .thenReturn(single);
    }

    private void stubDataManagerGetLanguage(Single<String> single) {
        when(component.getMockDataManager().getLanguage())
                .thenReturn(single);
    }
}
