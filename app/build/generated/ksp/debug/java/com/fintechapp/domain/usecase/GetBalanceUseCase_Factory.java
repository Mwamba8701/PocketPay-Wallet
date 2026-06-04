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
public final class GetBalanceUseCase_Factory implements Factory<GetBalanceUseCase> {
  private final Provider<AccountRepository> accountRepositoryProvider;

  public GetBalanceUseCase_Factory(Provider<AccountRepository> accountRepositoryProvider) {
    this.accountRepositoryProvider = accountRepositoryProvider;
  }

  @Override
  public GetBalanceUseCase get() {
    return newInstance(accountRepositoryProvider.get());
  }

  public static GetBalanceUseCase_Factory create(
      Provider<AccountRepository> accountRepositoryProvider) {
    return new GetBalanceUseCase_Factory(accountRepositoryProvider);
  }

  public static GetBalanceUseCase newInstance(AccountRepository accountRepository) {
    return new GetBalanceUseCase(accountRepository);
  }
}
