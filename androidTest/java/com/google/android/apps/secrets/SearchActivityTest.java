package com.google.android.apps.secrets;

import android.support.test.InstrumentationRegistry;
import android.support.test.espresso.Espresso;
import android.support.test.espresso.intent.rule.IntentsTestRule;
import android.support.test.runner.AndroidJUnit4;

import com.google.android.apps.secrets.data.model.Content;
import com.google.android.apps.secrets.data.model.ContentData;
import com.google.android.apps.secrets.data.model.SortBy;
import com.google.android.apps.secrets.data.model.article.Article;
import com.google.android.apps.secrets.test.common.TestComponentRule;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.ui.common.SortDialog;
import com.google.android.apps.secrets.ui.search.SearchActivity;
import com.google.android.apps.secrets.util.FeedbackTestUtil;
import com.google.android.apps.secrets.util.OfflineTestUtil;
import com.google.android.apps.secrets.util.SortTestUtil;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.RuleChain;
import org.junit.rules.TestRule;
import org.junit.runner.RunWith;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import rx.Single;

import static android.support.test.espresso.Espresso.onView;
import static android.support.test.espresso.action.ViewActions.click;
import static android.support.test.espresso.action.ViewActions.closeSoftKeyboard;
import static android.support.test.espresso.action.ViewActions.scrollTo;
import static android.support.test.espresso.action.ViewActions.typeText;
import static android.support.test.espresso.assertion.ViewAssertions.doesNotExist;
import static android.support.test.espresso.assertion.ViewAssertions.matches;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.withId;
import static android.support.test.espresso.matcher.ViewMatchers.withText;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(AndroidJUnit4.class)
public class SearchActivityTest {

    public final TestComponentRule component =
            new TestComponentRule(InstrumentationRegistry.getTargetContext());
    public final IntentsTestRule<SearchActivity> main =
            new IntentsTestRule<>(SearchActivity.class, false, false);

    // TestComponentRule needs to go first to make sure the Dagger ApplicationTestComponent is set
    // in the Application before any Activity is launched.
    @Rule
    public TestRule chain = RuleChain.outerRule(component).around(main);

    @Before
    public void setUp() {
        when(component.getMockDataManager().isUserSignedIn()).thenReturn(Single.just(false));
    }

    @Test
    public void typingSearchTermTriggersSearch() throws Exception {
        Article article = TestDataFactory.makeArticle();
        ContentData resultData = new ContentData(Collections.<Content>singletonList(article));
        when(component.getMockDataManager()
                .searchContent(anyString(), Mockito.nullable(SortBy.class)))
                .thenReturn(Single.just(resultData));
        when(component.getMockConnectivityHelper().isNetworkConnected())
                .thenReturn(true);

        main.launchActivity(null);

        searchAndWait("play");

        onView(withText(article.name))
                .perform(closeSoftKeyboard())
                .check(matches(isDisplayed()));
    }

    @Test
    public void clearButtonClearsSearchResults() throws Exception {
        Article article = TestDataFactory.makeArticle();
        ContentData resultData = new ContentData(Collections.<Content>singletonList(article));
        when(component.getMockDataManager()
                .searchContent(anyString(), Mockito.nullable(SortBy.class)))
                .thenReturn(Single.just(resultData));
        when(component.getMockConnectivityHelper().isNetworkConnected())
                .thenReturn(true);

        main.launchActivity(null);

        searchAndWait("play");

        onView(withText(article.name))
                .perform(closeSoftKeyboard())
                .check(matches(isDisplayed()));
        onView(withId(R.id.action_clear))
                .perform(click());
        onView(withText(article.name))
                .check(doesNotExist());
        onView(withId(R.id.edit_text_search))
                .check(matches(withText("")));
    }

    @Test
    public void checkErrorViewDisplays() throws Exception  {
        when(component.getMockConnectivityHelper().isNetworkConnected()).thenReturn(true);
        when(component.getMockDataManager().searchContent(anyString(), any(SortBy.class)))
                .thenReturn(Single.<ContentData>error(new RuntimeException()));

        main.launchActivity(null);

        searchAndWait("play");

        onView(withId(R.id.text_error_title))
                .perform(closeSoftKeyboard())
                .perform(scrollTo())
                .check(matches(withText(R.string.error_title)));
    }

    @Test
    public void clickingErrorContactButtonStartsIntent() throws Exception {
        main.launchActivity(null);

        // Stub with an error so the error screen is shown the first time we search
        when(component.getMockConnectivityHelper().isNetworkConnected()).thenReturn(true);
        when(component.getMockDataManager().searchContent(anyString(), any(SortBy.class)))
                .thenReturn(Single.<ContentData>error(new RuntimeException()));


        searchAndWait("play");

        Espresso.closeSoftKeyboard();
        FeedbackTestUtil.checkContactButtonStartsCorrectIntent();
    }

    @Test
    public void checkOfflineViewDisplaysWhenNoNetworkConnected() throws Exception {
        when(component.getMockConnectivityHelper().isNetworkConnected()).thenReturn(false);
        when(component.getMockDataManager().isUserSignedIn()).thenReturn(Single.just(true));

        main.launchActivity(null);

        Espresso.closeSoftKeyboard();
        OfflineTestUtil.checkOfflineViewsDisplay(true);
    }


    @Test
    public void clickingSavedWhenOfflineNavigatesToSavedContent() throws Exception {
        when(component.getMockConnectivityHelper().isNetworkConnected()).thenReturn(false);
        when(component.getMockDataManager().isUserSignedIn()).thenReturn(Single.just(true));
        Article article = TestDataFactory.makeArticle();
        ContentData savedContentData = new ContentData(Collections.<Content>singletonList(article));
        when(component.getMockDataManager().getSavedContentOffline())
                .thenReturn(Single.just(savedContentData));

        main.launchActivity(null);

        Espresso.closeSoftKeyboard();
        OfflineTestUtil.checkClickingSavedShowsSavedContent(savedContentData.content);
    }

    @Test
    public void clickingSortDisplaysSortDialogSignedOut() {
        main.launchActivity(null);

        SortTestUtil.checkSortDialogDisplaysWithOptions(SortDialog.SortOption.DATE,
                SortDialog.SortOption.TYPE,
                SortDialog.SortOption.POPULAR);
    }

    @Test
    public void clickingSortDialogDisplaysSortDialogSignedIn() {
        when(component.getMockDataManager().isUserSignedIn()).thenReturn(Single.just(true));
        main.launchActivity(null);

        SortTestUtil.checkSortDialogDisplaysWithOptions(SortDialog.SortOption.DATE,
                SortDialog.SortOption.TYPE,
                SortDialog.SortOption.POPULAR,
                SortDialog.SortOption.UNREAD);
    }

    @Test
    public void clickingSortOptionReloadsContent() throws Exception {
        when(component.getMockDataManager().isUserSignedIn()).thenReturn(Single.just(true));
        when(component.getMockConnectivityHelper().isNetworkConnected()).thenReturn(true);

        main.launchActivity(null);

        List<Content> contentList = new ArrayList<>();
        contentList.add(TestDataFactory.makeArticle("non-sorted"));
        when(component.getMockDataManager()
                .searchContent(anyString(), Mockito.nullable(SortBy.class)))
                .thenReturn(Single.just(new ContentData(contentList)));

        // Perform an initial search to add some data.
        searchAndWait("play");

        onView(withText(contentList.get(0).name))
                .perform(closeSoftKeyboard())
                .check(matches(isDisplayed()));

        // Change the stub so we can check the data is reloaded.
        contentList.clear();
        contentList.add(TestDataFactory.makeArticle("sorted"));

        SortTestUtil.checkClickingSortOptionsShowsSortedContent(contentList.get(0).name);
    }

    private void searchAndWait(String text) throws InterruptedException {
        onView(withId(R.id.edit_text_search))
                .perform(typeText(text));

        // Unfortunately this sleep is necessary because the search Observable has a 500
        // milliseconds debounce() so the search won't be triggered straight away after typing
        // unless we wait.
        Thread.sleep(600);
    }
}
