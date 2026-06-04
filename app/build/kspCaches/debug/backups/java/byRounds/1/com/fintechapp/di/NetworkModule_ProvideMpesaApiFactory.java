package com.fintechapp.di;

import com.fintechapp.data.remote.api.MpesaApi;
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
public final class NetworkModule_ProvideMpesaApiFactory implements Factory<MpesaApi> {
  private final Provider<OkHttpClient> clientProvider;

  public NetworkModule_ProvideMpesaApiFactory(Provider<OkHttpClient> clientProvider) {
    this.clientProvider = clientProvider;
  }

  @Override
  public MpesaApi get() {
    return provideMpesaApi(clientProvider.get());
  }

  public static NetworkModule_ProvideMpesaApiFactory create(Provider<OkHttpClient> clientProvider) {
    return new NetworkModule_ProvideMpesaApiFactory(clientProvider);
  }

  public static MpesaApi provideMpesaApi(OkHttpClient client) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideMpesaApi(client));
  }
}
