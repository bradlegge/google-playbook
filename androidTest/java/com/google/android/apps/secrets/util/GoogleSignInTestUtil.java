package com.google.android.apps.secrets.util;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;
import android.net.Uri;

import com.google.android.apps.secrets.data.BusEvent;
import com.google.android.apps.secrets.data.model.SignInResults;
import com.google.android.apps.secrets.data.model.User;
import com.google.android.apps.secrets.data.model.UserSettings;
import com.google.android.apps.secrets.test.common.TestDataFactory;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.common.api.Scope;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

import rx.Single;

import static android.support.test.espresso.intent.Intents.intending;
import static android.support.test.espresso.intent.matcher.IntentMatchers.hasAction;

public class GoogleSignInTestUtil {

    /**
     * This method uses Espresso intent, so you must use IntentsTestRule in your test class.
     *
     * This is a hack but currently the most reliable approach to test Google sign in.
     * It uses Espressso intents to stub the Intent that the google sign in sdk uses to start
     * the "choose account" dialog.
     * It needs to use reflection to instantiate a GoogleSignInObject because the constructor is
     * package only.
     * This works with Play Service 8.4.0. It will break if future versions change the intent or
     * the GoogleSignInAccount constructor.
     */
    public static void stubGoogleSignInIntent(User user) throws InvocationTargetException,
            NoSuchMethodException, InstantiationException, IllegalAccessException {

        Intent dataResponse = new Intent();
        dataResponse.putExtra("googleSignInAccount", makeGoogleSignInAccountViaReflection(user));
        intending(hasAction("com.google.android.gms.auth.GOOGLE_SIGN_IN"))
                .respondWith(new Instrumentation.ActivityResult(Activity.RESULT_OK, dataResponse));
    }

    private static GoogleSignInAccount makeGoogleSignInAccountViaReflection(User user)
            throws NoSuchMethodException, IllegalAccessException, InvocationTargetException,
            InstantiationException {

        Constructor<GoogleSignInAccount> constructor =
                GoogleSignInAccount.class.getDeclaredConstructor(int.class, String.class,
                        String.class, String.class, String.class, Uri.class, String.class,
                        long.class, String.class, List.class, String.class, String.class);
        constructor.setAccessible(true);

        return constructor.newInstance(0,
                TestDataFactory.randomUuid(),
                TestDataFactory.randomUuid(),
                user.email,
                user.displayName,
                Uri.parse(user.photoUrl),
                null,
                1000000,
                null,
                Collections.<Scope>emptyList(),
                null,
                null);
    }

    // The signInWithGoogle() DataManager method works by posting a UserSignedIn event to the
    // event bus. Because the DataManager is a stub we need to simulate posting the event in the
    // same way that the DataManager would do.
    public static Single<SignInResults> makeSingleForSignInStub(final RxEventBus eventBus,
                                                                final User user,
                                                                final UserSettings settings) {
        return Single.defer(new Callable<Single<SignInResults>>() {
            @Override
            public Single<SignInResults> call() throws Exception {
                eventBus.post(new BusEvent.UserSignedIn(user, settings));
                return Single.just(new SignInResults(settings, false));
            }
        });
    }
}
