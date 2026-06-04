package com.fintechapp.domain.usecase;

import com.fintechapp.data.repository.MpesaRepository;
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
public final class MpesaPayUseCase_Factory implements Factory<MpesaPayUseCase> {
  private final Provider<MpesaRepository> mpesaRepositoryProvider;

  public MpesaPayUseCase_Factory(Provider<MpesaRepository> mpesaRepositoryProvider) {
    this.mpesaRepositoryProvider = mpesaRepositoryProvider;
  }

  @Override
  public MpesaPayUseCase get() {
    return newInstance(mpesaRepositoryProvider.get());
  }

  public static MpesaPayUseCase_Factory create(Provider<MpesaRepository> mpesaRepositoryProvider) {
    return new MpesaPayUseCase_Factory(mpesaRepositoryProvider);
  }

  public static MpesaPayUseCase newInstance(MpesaRepository mpesaRepository) {
    return new MpesaPayUseCase(mpesaRepository);
  }
}
