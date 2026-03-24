package com.google.android.apps.secrets.test.common.injection.component;

import com.google.android.apps.secrets.injection.component.ApplicationComponent;
import com.google.android.apps.secrets.test.common.injection.module.ApplicationTestModule;

import javax.inject.Singleton;

import dagger.Component;

@Singleton
@Component(modules = ApplicationTestModule.class)
public interface TestComponent extends ApplicationComponent {

}