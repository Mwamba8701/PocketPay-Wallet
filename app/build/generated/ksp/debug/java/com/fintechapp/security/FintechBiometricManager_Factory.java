package com.fintechapp.security;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
public final class FintechBiometricManager_Factory implements Factory<FintechBiometricManager> {
  @Override
  public FintechBiometricManager get() {
    return newInstance();
  }

  public static FintechBiometricManager_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static FintechBiometricManager newInstance() {
    return new FintechBiometricManager();
  }

  private static final class InstanceHolder {
    private static final FintechBiometricManager_Factory INSTANCE = new FintechBiometricManager_Factory();
  }
}
