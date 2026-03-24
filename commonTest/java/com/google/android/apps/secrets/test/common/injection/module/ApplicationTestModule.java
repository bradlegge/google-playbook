package com.google.android.apps.secrets.test.common.injection.module;

import android.app.Application;
import android.app.NotificationManager;
import android.app.job.JobScheduler;
import android.content.Context;

import com.google.android.apps.secrets.data.DataManager;
import com.google.android.apps.secrets.data.remote.SecretsService;
import com.google.android.apps.secrets.fcm.FcmHelper;
import com.google.android.apps.secrets.injection.ApplicationContext;
import com.google.android.apps.secrets.util.ConnectivityHelper;
import com.google.android.apps.secrets.fcm.NotificationChannelHelper;
import com.google.firebase.analytics.FirebaseAnalytics;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;

import static org.mockito.Mockito.mock;

/**
 * Provides application-level dependencies for an app running on a testing environment
 * This allows injecting mocks if necessary.
 */
@Module
public class ApplicationTestModule {
    private final Application mApplication;

    public ApplicationTestModule(Application application) {
        mApplication = application;
    }

    @Provides
    @Singleton
    Application provideApplication() {
        return mApplication;
    }

    @Provides
    @ApplicationContext
    Context provideContext() {
        return mApplication;
    }

    /************* MOCKS *************/

    @Provides
    @Singleton
    DataManager providesDataManager() {
        return mock(DataManager.class);
    }

    @Provides
    @Singleton
    ConnectivityHelper providesConnectivityHelper() {
        return mock(ConnectivityHelper.class);
    }

    @Provides
    @Singleton
    SecretsService provideSecretsService() {
        return mock(SecretsService.class);
    }

    @Provides
    @Singleton
    FirebaseAnalytics provideFirebaseAnalytics() {
        FirebaseAnalytics analytics = FirebaseAnalytics.getInstance(mApplication);
        analytics.setAnalyticsCollectionEnabled(false);
        return analytics;
    }

    @Provides
    NotificationManager provideNotificationManager() {
        return (NotificationManager) mApplication.getSystemService(Context.NOTIFICATION_SERVICE);
    }

    @Provides
    JobScheduler provideJobScheduler() {
        /*
           We need to use a mock JobScheduler to avoid real scheduling of jobs during tests.
           Real scheduling makes tests unreliable because jobs may not be scheduled instantly and
           can affect the result of other tests.
         */
        return mock(JobScheduler.class);
    }

    @Provides
    FcmHelper provideFcmHelper() {
        return mock(FcmHelper.class);
    }

    @Provides
    NotificationChannelHelper provideNotificationChannelHelper() {
        return new NotificationChannelHelper(provideContext(), provideNotificationManager());
    }
}
