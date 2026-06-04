package com.fintechapp.di;

import com.fintechapp.data.local.dao.AccountDao;
import com.fintechapp.data.remote.api.BankingApi;
import com.fintechapp.data.repository.AccountRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class RepositoryModule_ProvideAccountRepositoryFactory implements Factory<AccountRepository> {
  private final Provider<AccountDao> daoProvider;

  private final Provider<BankingApi> apiProvider;

  public RepositoryModule_ProvideAccountRepositoryFactory(Provider<AccountDao> daoProvider,
      Provider<BankingApi> apiProvider) {
    this.daoProvider = daoProvider;
    this.apiProvider = apiProvider;
  }

  @Override
  public AccountRepository get() {
    return provideAccountRepository(daoProvider.get(), apiProvider.get());
  }

  public static RepositoryModule_ProvideAccountRepositoryFactory create(
      Provider<AccountDao> daoProvider, Provider<BankingApi> apiProvider) {
    return new RepositoryModule_ProvideAccountRepositoryFactory(daoProvider, apiProvider);
  }

  public static AccountRepository provideAccountRepository(AccountDao dao, BankingApi api) {
    return Preconditions.checkNotNullFromProvides(RepositoryModule.INSTANCE.provideAccountRepository(dao, api));
  }
}
