package com.fintechapp.domain.usecase;

import com.fintechapp.data.repository.AccountRepository;
import com.fintechapp.data.repository.TransactionRepository;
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
public final class TransferFundsUseCase_Factory implements Factory<TransferFundsUseCase> {
  private final Provider<AccountRepository> accountRepositoryProvider;

  private final Provider<TransactionRepository> transactionRepositoryProvider;

  public TransferFundsUseCase_Factory(Provider<AccountRepository> accountRepositoryProvider,
      Provider<TransactionRepository> transactionRepositoryProvider) {
    this.accountRepositoryProvider = accountRepositoryProvider;
    this.transactionRepositoryProvider = transactionRepositoryProvider;
  }

  @Override
  public TransferFundsUseCase get() {
    return newInstance(accountRepositoryProvider.get(), transactionRepositoryProvider.get());
  }

  public static TransferFundsUseCase_Factory create(
      Provider<AccountRepository> accountRepositoryProvider,
      Provider<TransactionRepository> transactionRepositoryProvider) {
    return new TransferFundsUseCase_Factory(accountRepositoryProvider, transactionRepositoryProvider);
  }

  public static TransferFundsUseCase newInstance(AccountRepository accountRepository,
      TransactionRepository transactionRepository) {
    return new TransferFundsUseCase(accountRepository, transactionRepository);
  }
}
