package com.fintechapp.di;

import com.fintechapp.data.local.dao.TransactionDao;
import com.fintechapp.data.remote.api.MpesaApi;
import com.fintechapp.data.repository.MpesaRepository;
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
public final class RepositoryModule_ProvideMpesaRepositoryFactory implements Factory<MpesaRepository> {
  private final Provider<MpesaApi> apiProvider;

  private final Provider<TransactionDao> daoProvider;

  public RepositoryModule_ProvideMpesaRepositoryFactory(Provider<MpesaApi> apiProvider,
      Provider<TransactionDao> daoProvider) {
    this.apiProvider = apiProvider;
    this.daoProvider = daoProvider;
  }

  @Override
  public MpesaRepository get() {
    return provideMpesaRepository(apiProvider.get(), daoProvider.get());
  }

  public static RepositoryModule_ProvideMpesaRepositoryFactory create(
      Provider<MpesaApi> apiProvider, Provider<TransactionDao> daoProvider) {
    return new RepositoryModule_ProvideMpesaRepositoryFactory(apiProvider, daoProvider);
  }

  public static MpesaRepository provideMpesaRepository(MpesaApi api, TransactionDao dao) {
    return Preconditions.checkNotNullFromProvides(RepositoryModule.INSTANCE.provideMpesaRepository(api, dao));
  }
}
