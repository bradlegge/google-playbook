package com.google.android.apps.secrets.util;

import android.app.Activity;
import android.os.IBinder;
import android.support.annotation.StringRes;
import android.support.test.espresso.Root;
import android.view.View;
import android.view.WindowManager;

import com.google.android.apps.secrets.R;
import com.google.android.apps.secrets.data.model.Content;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;

import static android.support.test.espresso.Espresso.onView;
import static android.support.test.espresso.action.ViewActions.click;
import static android.support.test.espresso.action.ViewActions.swipeLeft;
import static android.support.test.espresso.assertion.ViewAssertions.doesNotExist;
import static android.support.test.espresso.assertion.ViewAssertions.matches;
import static android.support.test.espresso.matcher.RootMatchers.withDecorView;
import static android.support.test.espresso.matcher.ViewMatchers.hasSibling;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.is;

public class ActionsTestHelper {

    private boolean mIsTabletLayout;
    private RxEventBus mEventBus;

    public ActionsTestHelper(boolean isTabletLayout, RxEventBus eventBus) {
        mIsTabletLayout = isTabletLayout;
        mEventBus = eventBus;
    }

    public void openContentActions(Content content) {
        onView(withText(content.name)).perform(swipeLeft());
    }

    public void checkActionsDisplay(Activity activity, @StringRes int[] actionNamesRes) {
        for (int nameRes : actionNamesRes) {
            // Save reverse text needs a special matcher because that same text is displayed twice
            Matcher<View> actionMatcher = nameRes == R.string.action_save_reverse ?
                    savedActionViewMatcher() : withText(nameRes);

            onView(allOf(actionMatcher, isDisplayed()))
                    .inRoot(chooseActionsRoot(activity))
                    .check(matches(isDisplayed()));
        }
    }

    public void clickActionWithText(Activity activity, @StringRes int actionNameRes) {
        // Save reverse text needs a special matcher because that same text is displayed twice
        Matcher<View> actionMatcher = actionNameRes == R.string.action_save_reverse ?
                savedActionViewMatcher() : withText(actionNameRes);

        onView(actionMatcher)
                .inRoot(chooseActionsRoot(activity))
                .perform(click());
    }

    public void checkMessageShows(@StringRes int messageRes) throws InterruptedException {
        onView(withText(messageRes))
                .inRoot(isToast())
                .check(matches(isDisplayed()));
        // It's not good to use sleeps in Espresso. This is a temporary measure to allow the Toast
        // to have dismissed before another test runs.
        Thread.sleep(3500);
    }

    public void checkClickingActionRemovesItemAndShowsMessage(Activity activity, Content content,
                        @StringRes int actionNameRes, @StringRes int messageRes) throws Exception {

        clickActionWithText(activity, actionNameRes);
        onView(withText(content.name))
                .check(doesNotExist());
        checkMessageShows(messageRes);
    }

    public void checkClickingSaveChangesStateToSavedAndShowsMessage(Activity activity,
                                                                Content content) throws Exception {
        clickActionWithText(activity, R.string.action_save);
        checkMessageShows(R.string.action_save_confirmation);

        //Open actions again and check that the item has updated the state to saved
        openContentActions(content);

        onView(savedActionViewMatcher())
                .inRoot(chooseActionsRoot(activity))
                .check(matches(isDisplayed()));
    }

    public void checkClickingSavedChangesStateToSaveAndShowsMessage(Activity activity,
                                                                Content content) throws Exception {
        clickActionWithText(activity, R.string.action_save_reverse);

        checkMessageShows(R.string.action_save_confirmation_reverse);

        //Open actions again and check that the item has updated the state to saved
        openContentActions(content);

        onView(withText(R.string.action_save))
                .inRoot(chooseActionsRoot(activity))
                .check(matches(isDisplayed()));
    }

    public void checkSendingEventShowsErrorMessage(Object event, Activity activity)
            throws InterruptedException {
        mEventBus.post(event);
        checkMessageShows(R.string.error_performing_content_action);
    }


    private Matcher<Root> chooseActionsRoot(Activity activity) {
        View activityDecorView = activity.getWindow().getDecorView();
        return withDecorView(is(activityDecorView));
    }

    // Special case for the word "Saved" because it's already in the same screen so we need to check
    // sibling.
    private Matcher<View> savedActionViewMatcher() {
        return allOf(withText(R.string.action_save_reverse),
                hasSibling(withText(R.string.action_share)));
    }

    private Matcher<Root> isToast() {
        return new ToastMatcher();
    }

    private class ToastMatcher extends TypeSafeMatcher<Root> {
        @Override
        public void describeTo(Description description) {

        }

        @Override
        protected boolean matchesSafely(Root root) {
            int type = root.getWindowLayoutParams().get().type;
            if (type == WindowManager.LayoutParams.TYPE_TOAST) {
                IBinder windowToken = root.getDecorView().getWindowToken();
                IBinder appToken = root.getDecorView().getApplicationWindowToken();
                if (windowToken == appToken) {
                    // windowToken == appToken means this window isn't contained by any other window
                    // if it was a window for an activity, it would have TYPE_BASE_APPLICATION.
                    return true;
                }
            }
            return false;
        }
    }
}
