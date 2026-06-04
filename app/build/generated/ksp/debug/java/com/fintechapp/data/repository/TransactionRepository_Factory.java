package com.fintechapp.data.repository;

import com.fintechapp.data.local.dao.TransactionDao;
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
public final class TransactionRepository_Factory implements Factory<TransactionRepository> {
  private final Provider<TransactionDao> transactionDaoProvider;

  private final Provider<BankingApi> bankingApiProvider;

  public TransactionRepository_Factory(Provider<TransactionDao> transactionDaoProvider,
      Provider<BankingApi> bankingApiProvider) {
    this.transactionDaoProvider = transactionDaoProvider;
    this.bankingApiProvider = bankingApiProvider;
  }

  @Override
  public TransactionRepository get() {
    return newInstance(transactionDaoProvider.get(), bankingApiProvider.get());
  }

  public static TransactionRepository_Factory create(
      Provider<TransactionDao> transactionDaoProvider, Provider<BankingApi> bankingApiProvider) {
    return new TransactionRepository_Factory(transactionDaoProvider, bankingApiProvider);
  }

  public static TransactionRepository newInstance(TransactionDao transactionDao,
      BankingApi bankingApi) {
    return new TransactionRepository(transactionDao, bankingApi);
  }
}
