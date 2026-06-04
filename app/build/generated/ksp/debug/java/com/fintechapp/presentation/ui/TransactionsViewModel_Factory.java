package com.fintechapp.presentation.ui;

import com.fintechapp.domain.usecase.GetTransactionsUseCase;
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
public final class TransactionsViewModel_Factory implements Factory<TransactionsViewModel> {
  private final Provider<GetTransactionsUseCase> getTransactionsProvider;

  public TransactionsViewModel_Factory(Provider<GetTransactionsUseCase> getTransactionsProvider) {
    this.getTransactionsProvider = getTransactionsProvider;
  }

  @Override
  public TransactionsViewModel get() {
    return newInstance(getTransactionsProvider.get());
  }

  public static TransactionsViewModel_Factory create(
      Provider<GetTransactionsUseCase> getTransactionsProvider) {
    return new TransactionsViewModel_Factory(getTransactionsProvider);
  }

  public static TransactionsViewModel newInstance(GetTransactionsUseCase getTransactions) {
    return new TransactionsViewModel(getTransactions);
  }
}
