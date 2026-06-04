package com.fintechapp.data.repository;

import com.fintechapp.data.local.dao.AccountDao;
import com.fintechapp.data.remote.api.BankingApi;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class AccountRepository_Factory implements Factory<AccountRepository> {
  private final Provider<AccountDao> accountDaoProvider;

  private final Provider<BankingApi> bankingApiProvider;

  public AccountRepository_Factory(Provider<AccountDao> accountDaoProvider,
      Provider<BankingApi> bankingApiProvider) {
    this.accountDaoProvider = accountDaoProvider;
    this.bankingApiProvider = bankingApiProvider;
  }

  @Override
  public AccountRepository get() {
    return newInstance(accountDaoProvider.get(), bankingApiProvider.get());
  }

  public static AccountRepository_Factory create(Provider<AccountDao> accountDaoProvider,
      Provider<BankingApi> bankingApiProvider) {
    return new AccountRepository_Factory(accountDaoProvider, bankingApiProvider);
  }

  public static AccountRepository newInstance(AccountDao accountDao, BankingApi bankingApi) {
    return new AccountRepository(accountDao, bankingApi);
  }
}
