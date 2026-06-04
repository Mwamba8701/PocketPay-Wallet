package com.fintechapp.security;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava"
})
public final class SecurityChecker_Factory implements Factory<SecurityChecker> {
  @Override
  public SecurityChecker get() {
    return newInstance();
  }

  public static SecurityChecker_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static SecurityChecker newInstance() {
    return new SecurityChecker();
  }

  private static final class InstanceHolder {
    private static final SecurityChecker_Factory INSTANCE = new SecurityChecker_Factory();
  }
}
