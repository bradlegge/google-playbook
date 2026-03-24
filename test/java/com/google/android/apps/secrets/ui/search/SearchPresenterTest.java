package com.google.android.apps.secrets.ui.search;

import com.google.android.apps.secrets.data.DataManager;
import com.google.android.apps.secrets.data.model.Content;
import com.google.android.apps.secrets.data.model.ContentData;
import com.google.android.apps.secrets.data.model.SortBy;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.apps.secrets.test.util.RxSchedulersOverrideRule;
import com.google.android.apps.secrets.util.ConnectivityHelper;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import rx.Observable;
import rx.Single;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class SearchPresenterTest {

    @Mock SearchMvpView mSearchMvpView;
    @Mock DataManager mMockDataManager;
    @Mock ConnectivityHelper mConnectivityHelper;
    private SearchPresenter mSearchPresenter;

    @Rule
    public final RxSchedulersOverrideRule mOverrideSchedulersRule = new RxSchedulersOverrideRule();

    @Before
    public void setUp() {
        mSearchPresenter = new SearchPresenter(mMockDataManager, mConnectivityHelper);
    }

    @After
    public void detachView() {
        mSearchPresenter.detachView();
    }

    @Test
    public void attachViewShowsOfflineViewWhenOffline() {
        when(mConnectivityHelper.isNetworkConnected()).thenReturn(false);
        mSearchPresenter.attachView(mSearchMvpView);
        verify(mSearchMvpView).showOfflineView();
    }

    @Test
    public void attachViewShowsSoftKeyboardWhenNetworkConnected() {
        when(mConnectivityHelper.isNetworkConnected()).thenReturn(true);
        mSearchPresenter.attachView(mSearchMvpView);
        verify(mSearchMvpView).showSoftKeyboard();
    }

    @Test
    public void attachViewShowsSoftKeyboardNoMoreThanOnce() {
        when(mConnectivityHelper.isNetworkConnected()).thenReturn(true);
        mSearchPresenter.attachView(mSearchMvpView);
        mSearchPresenter.detachView();
        mSearchPresenter.attachView(mSearchMvpView);
        verify(mSearchMvpView, times(1)).showSoftKeyboard();
    }

    @Test
    public void attachViewDoesNotShowSoftKeyboardWhenNetworkNotConnected() {
        when(mConnectivityHelper.isNetworkConnected()).thenReturn(false);
        mSearchPresenter.attachView(mSearchMvpView);
        verify(mSearchMvpView, never()).showSoftKeyboard();
    }

    @Test
    public void searchOnTextChangesShowsSearchResult() {
        List<Content> results = TestDataFactory.makeRandomContentList(3);
        when(mMockDataManager.searchContent(anyString(), Mockito.nullable(SortBy.class)))
                .thenReturn(Single.just(new ContentData(results)));

        mSearchPresenter.attachView(mSearchMvpView);
        mSearchPresenter.searchOnTextChanges(Observable.just("android"), false);

        verify(mSearchMvpView).showSearchResult(results);
        verify(mSearchMvpView, never()).showErrorView();
    }

    @Test
    public void searchOnTextChangesShowsErrorView() {
        when(mConnectivityHelper.isNetworkConnected()).thenReturn(true);
        when(mMockDataManager.searchContent(anyString(), Mockito.nullable(SortBy.class)))
                .thenReturn(Single.<ContentData>error(new RuntimeException()));

        mSearchPresenter.attachView(mSearchMvpView);
        mSearchPresenter.searchOnTextChanges(Observable.just("android"), false);

        verify(mSearchMvpView).showErrorView();
        verify(mSearchMvpView).hideSoftKeyboard();
    }

    @Test
    public void searchOnTextChangesShowsOfflineView() {
        // Initially true so showOfflineView it's not called onAttache
        when(mConnectivityHelper.isNetworkConnected()).thenReturn(true);
        mSearchPresenter.attachView(mSearchMvpView);

        when(mMockDataManager.searchContent(anyString(), Mockito.nullable(SortBy.class)))
                .thenReturn(Single.<ContentData>error(new IOException()));
        when(mConnectivityHelper.isNetworkConnected()).thenReturn(false);
        mSearchPresenter.searchOnTextChanges(Observable.just("android"), false);

        verify(mSearchMvpView).showOfflineView();
        verify(mSearchMvpView).hideSoftKeyboard();
    }

    @Test
    public void searchOnTextChangesDoesNotSearchWhenEmptyText() {
        mSearchPresenter.attachView(mSearchMvpView);
        mSearchPresenter.searchOnTextChanges(Observable.just(" "), false);

        verify(mSearchMvpView).showSearchResult(Collections.<Content>emptyList());
        verify(mMockDataManager, never())
                .searchContent(anyString(), Mockito.nullable(SortBy.class));
    }

    @Test
    public void searchOnTextChangesShowsNoResultsView() {
        mSearchPresenter.attachView(mSearchMvpView);

        when(mMockDataManager.searchContent(anyString(), Mockito.nullable(SortBy.class)))
                .thenReturn(Single.just(new ContentData(Collections.<Content>emptyList())));
        mSearchPresenter.searchOnTextChanges(Observable.just("android"), false);

        verify(mSearchMvpView).showNoResultsView();
        verify(mSearchMvpView, never()).showSearchResult(ArgumentMatchers.<Content>anyList());
    }

    @Test
    public void onSortButtonClickedShowsSortDialogWithSignInFlag() {
        when(mMockDataManager.isUserSignedIn()).thenReturn(Single.just(true));

        mSearchPresenter.attachView(mSearchMvpView);
        mSearchPresenter.onSortButtonClicked();

        verify(mSearchMvpView).showSortDialog(true, null);
    }

    @Test
    public void onSortButtonClickedShowsSortDialogWithSignedOutFlag() {
        when(mMockDataManager.isUserSignedIn()).thenReturn(Single.just(false));

        mSearchPresenter.attachView(mSearchMvpView);
        mSearchPresenter.onSortButtonClicked();

        verify(mSearchMvpView).showSortDialog(false, null);
    }

    @Test
    public void onSortButtonClickedShowsSortDialogWithPreviouslySelectedSortOption() {
        when(mMockDataManager.isUserSignedIn()).thenReturn(Single.just(false));

        mSearchPresenter.attachView(mSearchMvpView);
        mSearchPresenter.setSortBy(SortBy.TYPE);
        mSearchPresenter.onSortButtonClicked();

        verify(mSearchMvpView).showSortDialog(false, SortBy.TYPE);
    }

    @Test
    public void setSortByReloadsDataWithNewSortOption() {
        List<Content> results = TestDataFactory.makeRandomContentList(3);
        when(mMockDataManager.searchContent(anyString(), any(SortBy.class)))
                .thenReturn(Single.just(new ContentData(results)));

        mSearchPresenter.attachView(mSearchMvpView);
        // Simulates a previous search of "google"
        String searchTerm = "google";
        mSearchPresenter.searchOnTextChanges(Observable.just(searchTerm), false);
        mSearchPresenter.setSortBy(SortBy.POPULAR);

        // Check it performs a new search with the search option.
        verify(mMockDataManager).searchContent(searchTerm, SortBy.POPULAR);
    }

}
