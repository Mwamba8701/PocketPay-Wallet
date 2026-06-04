package com.fintechapp.presentation.ui;

import com.fintechapp.domain.usecase.MpesaPayUseCase;
import com.fintechapp.domain.usecase.TransferFundsUseCase;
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
public final class TransferViewModel_Factory implements Factory<TransferViewModel> {
  private final Provider<TransferFundsUseCase> transferFundsProvider;

  private final Provider<MpesaPayUseCase> mpesaPayProvider;

  public TransferViewModel_Factory(Provider<TransferFundsUseCase> transferFundsProvider,
      Provider<MpesaPayUseCase> mpesaPayProvider) {
    this.transferFundsProvider = transferFundsProvider;
    this.mpesaPayProvider = mpesaPayProvider;
  }

  @Override
  public TransferViewModel get() {
    return newInstance(transferFundsProvider.get(), mpesaPayProvider.get());
  }

  public static TransferViewModel_Factory create(
      Provider<TransferFundsUseCase> transferFundsProvider,
      Provider<MpesaPayUseCase> mpesaPayProvider) {
    return new TransferViewModel_Factory(transferFundsProvider, mpesaPayProvider);
  }

  public static TransferViewModel newInstance(TransferFundsUseCase transferFunds,
      MpesaPayUseCase mpesaPay) {
    return new TransferViewModel(transferFunds, mpesaPay);
  }
}
