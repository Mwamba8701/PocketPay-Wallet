package com.fintechapp.domain.usecase;

import com.fintechapp.data.repository.AccountRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class ObserveAccountUseCase_Factory implements Factory<ObserveAccountUseCase> {
  private final Provider<AccountRepository> accountRepositoryProvider;

  public ObserveAccountUseCase_Factory(Provider<AccountRepository> accountRepositoryProvider) {
    this.accountRepositoryProvider = accountRepositoryProvider;
  }

  @Override
  public ObserveAccountUseCase get() {
    return newInstance(accountRepositoryProvider.get());
  }

  public static ObserveAccountUseCase_Factory create(
      Provider<AccountRepository> accountRepositoryProvider) {
    return new ObserveAccountUseCase_Factory(accountRepositoryProvider);
  }

  public static ObserveAccountUseCase newInstance(AccountRepository accountRepository) {
    return new ObserveAccountUseCase(accountRepository);
  }
}
