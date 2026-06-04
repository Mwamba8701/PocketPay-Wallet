package com.fintechapp;

import com.fintechapp.security.SecurityChecker;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class MainActivity_MembersInjector implements MembersInjector<MainActivity> {
  private final Provider<SecurityChecker> securityCheckerProvider;

  public MainActivity_MembersInjector(Provider<SecurityChecker> securityCheckerProvider) {
    this.securityCheckerProvider = securityCheckerProvider;
  }

  public static MembersInjector<MainActivity> create(
      Provider<SecurityChecker> securityCheckerProvider) {
    return new MainActivity_MembersInjector(securityCheckerProvider);
  }

  @Override
  public void injectMembers(MainActivity instance) {
    injectSecurityChecker(instance, securityCheckerProvider.get());
  }

  @InjectedFieldSignature("com.fintechapp.MainActivity.securityChecker")
  public static void injectSecurityChecker(MainActivity instance, SecurityChecker securityChecker) {
    instance.securityChecker = securityChecker;
  }
}
