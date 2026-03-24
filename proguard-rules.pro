# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in <android-sdk>/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Add any project specific keep options here:

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

-keepattributes Signature
-keepattributes Exceptions

# ButterKnife rules
-keep class butterknife.** { *; }
-dontwarn butterknife.internal.**
-keep class **$$ViewBinder { *; }

-keepclasseswithmembernames class * {
    @butterknife.* <fields>;
}

-keepclasseswithmembernames class * {
    @butterknife.* <methods>;
}

# To match the bottom nav designs we use reflection to evenly space the nav items.
# This won't work if proguard obfuscates the mShiftingMode field.
-keepclassmembers class android.support.design.internal.BottomNavigationMenuView {
    boolean mShiftingMode;
}

# Retrofit rules
-dontwarn retrofit2.**
-keep, includedescriptorclasses class retrofit2.** { *; }

# OkHttp rules
-dontwarn okio.**
-dontwarn javax.annotation.Nullable
-dontwarn javax.annotation.ParametersAreNonnullByDefault
-dontwarn com.squareup.okhttp3.**

# RxJava rules
# RxAndroid will soon ship with rules so this may not be needed in the future
# https://github.com/ReactiveX/RxAndroid/issues/219
-dontwarn sun.misc.Unsafe
-keep, includedescriptorclasses class rx.internal.util.unsafe.** { *; }

# Gson rules
-keep class sun.misc.Unsafe { *; }
# Keep non static or private fields of models so Gson can find their names
-keepclassmembers class com.google.android.apps.secrets.data.model.** {
    !static !private <fields>;
}
# Some models used by notifications are inner classes inside the FcmMessageListenerService 
-keepclassmembers class com.google.android.apps.secrets.fcm.** {
    !static !private <fields>;
}
# Some models used by gson are inner classes inside the retrofit service
-keepclassmembers class com.google.android.apps.secrets.data.remote.SecretsService$** {
    !static !private <fields>;
}

# Keep database migration classes so field names can be used during upgrades
-keep class com.google.android.apps.secrets.data.local.migration.** { *; }

# Resource file rules
-keepclassmembers class **.R$* {public static <fields>;}
-keep class **.R$*

# Produces useful obfuscated stack traces
# http://proguard.sourceforge.net/manual/examples.html#stacktrace
-renamesourcefileattribute SourceFile
-keepattributes SourceFile,LineNumberTable
