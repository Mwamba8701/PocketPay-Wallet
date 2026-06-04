package com.fintechapp.data.repository;

import com.fintechapp.data.local.dao.TransactionDao;
import com.fintechapp.data.remote.api.MpesaApi;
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
public final class MpesaRepository_Factory implements Factory<MpesaRepository> {
  private final Provider<MpesaApi> mpesaApiProvider;

  private final Provider<TransactionDao> transactionDaoProvider;

  public MpesaRepository_Factory(Provider<MpesaApi> mpesaApiProvider,
      Provider<TransactionDao> transactionDaoProvider) {
    this.mpesaApiProvider = mpesaApiProvider;
    this.transactionDaoProvider = transactionDaoProvider;
  }

  @Override
  public MpesaRepository get() {
    return newInstance(mpesaApiProvider.get(), transactionDaoProvider.get());
  }

  public static MpesaRepository_Factory create(Provider<MpesaApi> mpesaApiProvider,
      Provider<TransactionDao> transactionDaoProvider) {
    return new MpesaRepository_Factory(mpesaApiProvider, transactionDaoProvider);
  }

  public static MpesaRepository newInstance(MpesaApi mpesaApi, TransactionDao transactionDao) {
    return new MpesaRepository(mpesaApi, transactionDao);
  }
}
