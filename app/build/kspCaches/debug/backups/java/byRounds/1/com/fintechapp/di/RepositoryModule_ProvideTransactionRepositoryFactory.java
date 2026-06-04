package com.fintechapp.di;

import com.fintechapp.data.local.dao.TransactionDao;
import com.fintechapp.data.remote.api.BankingApi;
import com.fintechapp.data.repository.TransactionRepository;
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
public final class RepositoryModule_ProvideTransactionRepositoryFactory implements Factory<TransactionRepository> {
  private final Provider<TransactionDao> daoProvider;

  private final Provider<BankingApi> apiProvider;

  public RepositoryModule_ProvideTransactionRepositoryFactory(Provider<TransactionDao> daoProvider,
      Provider<BankingApi> apiProvider) {
    this.daoProvider = daoProvider;
    this.apiProvider = apiProvider;
  }

  @Override
  public TransactionRepository get() {
    return provideTransactionRepository(daoProvider.get(), apiProvider.get());
  }

  public static RepositoryModule_ProvideTransactionRepositoryFactory create(
      Provider<TransactionDao> daoProvider, Provider<BankingApi> apiProvider) {
    return new RepositoryModule_ProvideTransactionRepositoryFactory(daoProvider, apiProvider);
  }

  public static TransactionRepository provideTransactionRepository(TransactionDao dao,
      BankingApi api) {
    return Preconditions.checkNotNullFromProvides(RepositoryModule.INSTANCE.provideTransactionRepository(dao, api));
  }
}
