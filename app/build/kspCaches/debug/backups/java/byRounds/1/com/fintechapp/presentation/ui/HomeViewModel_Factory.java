package com.fintechapp.presentation.ui;

import com.fintechapp.domain.usecase.GetBalanceUseCase;
import com.fintechapp.domain.usecase.GetTransactionsUseCase;
import com.fintechapp.domain.usecase.ObserveAccountUseCase;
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
public final class HomeViewModel_Factory implements Factory<HomeViewModel> {
  private final Provider<ObserveAccountUseCase> observeAccountProvider;

  private final Provider<GetBalanceUseCase> getBalanceProvider;

  private final Provider<GetTransactionsUseCase> getTransactionsProvider;

  public HomeViewModel_Factory(Provider<ObserveAccountUseCase> observeAccountProvider,
      Provider<GetBalanceUseCase> getBalanceProvider,
      Provider<GetTransactionsUseCase> getTransactionsProvider) {
    this.observeAccountProvider = observeAccountProvider;
    this.getBalanceProvider = getBalanceProvider;
    this.getTransactionsProvider = getTransactionsProvider;
  }

  @Override
  public HomeViewModel get() {
    return newInstance(observeAccountProvider.get(), getBalanceProvider.get(), getTransactionsProvider.get());
  }

  public static HomeViewModel_Factory create(Provider<ObserveAccountUseCase> observeAccountProvider,
      Provider<GetBalanceUseCase> getBalanceProvider,
      Provider<GetTransactionsUseCase> getTransactionsProvider) {
    return new HomeViewModel_Factory(observeAccountProvider, getBalanceProvider, getTransactionsProvider);
  }

  public static HomeViewModel newInstance(ObserveAccountUseCase observeAccount,
      GetBalanceUseCase getBalance, GetTransactionsUseCase getTransactions) {
    return new HomeViewModel(observeAccount, getBalance, getTransactions);
  }
}
