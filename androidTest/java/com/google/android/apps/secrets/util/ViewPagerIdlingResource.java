package com.google.android.apps.secrets.util;

import android.support.test.espresso.IdlingResource;
import android.support.v4.view.ViewPager;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

// Class from http://stackoverflow.com/a/34116313/99582
public class ViewPagerIdlingResource implements IdlingResource {

    private final String mName;

    private final ScheduledExecutorService mWorker = Executors.newSingleThreadScheduledExecutor();
    private boolean mIdle = true; // Default to idle since we can't query the scroll state.

    private ResourceCallback mResourceCallback;
    private ScheduledFuture<?> mScheduledFuture;

    public ViewPagerIdlingResource(ViewPager viewPager, String name) {
        viewPager.addOnPageChangeListener(new ViewPagerListener());
        mName = name;
    }

    @Override
    public String getName() {
        return mName;
    }

    @Override
    public boolean isIdleNow() {
        return mIdle;
    }

    @Override
    public void registerIdleTransitionCallback(ResourceCallback resourceCallback) {
        mResourceCallback = resourceCallback;
    }

    private class ViewPagerListener extends ViewPager.SimpleOnPageChangeListener {

        @Override
        public void onPageScrollStateChanged(final int state) {
            // Cancel any previously running tasks to avoid setting idle incorrectly
            if (mScheduledFuture != null && !mScheduledFuture.isDone()) {
                mScheduledFuture.cancel(true);
                mScheduledFuture = null;
            }

            // Calculate the new idle value
            final boolean newIdle = (state == ViewPager.SCROLL_STATE_IDLE
                    // Treat dragging as idle, or Espresso will block itself when swiping.
                    || state == ViewPager.SCROLL_STATE_DRAGGING);

            // If we're moving from not idle to idle, delay it slightly to avoid timing issues
            if (!mIdle && newIdle) {
                Runnable task = new Runnable() {
                    public void run() {
                        setNewIdle(newIdle);
                    }
                };
                mScheduledFuture = mWorker.schedule(task, 500, TimeUnit.MILLISECONDS);
            } else {
                setNewIdle(newIdle);
            }
        }

        private void setNewIdle(boolean newIdle) {
            mIdle = newIdle;
            if (mIdle && mResourceCallback != null) {
                mResourceCallback.onTransitionToIdle();
            }
        }
    }
}