package com.fintechapp.di;

import com.fintechapp.data.remote.api.BankingApi;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import okhttp3.OkHttpClient;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("javax.inject.Named")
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
public final class NetworkModule_ProvideBankingApiFactory implements Factory<BankingApi> {
  private final Provider<OkHttpClient> clientProvider;

  public NetworkModule_ProvideBankingApiFactory(Provider<OkHttpClient> clientProvider) {
    this.clientProvider = clientProvider;
  }

  @Override
  public BankingApi get() {
    return provideBankingApi(clientProvider.get());
  }

  public static NetworkModule_ProvideBankingApiFactory create(
      Provider<OkHttpClient> clientProvider) {
    return new NetworkModule_ProvideBankingApiFactory(clientProvider);
  }

  public static BankingApi provideBankingApi(OkHttpClient client) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideBankingApi(client));
  }
}
