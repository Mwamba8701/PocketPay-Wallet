package com.fintechapp.di

import android.content.Context
import com.fintechapp.BuildConfig
import com.fintechapp.data.local.AppDatabase
import com.fintechapp.data.local.dao.AccountDao
import com.fintechapp.data.local.dao.TransactionDao
import com.fintechapp.data.remote.api.BankingApi
import com.fintechapp.data.remote.api.MpesaApi
import com.fintechapp.data.repository.AccountRepository
import com.fintechapp.data.repository.MpesaRepository
import com.fintechapp.data.repository.TransactionRepository
import com.fintechapp.security.KeystoreManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.CertificatePinner
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

// ─── Database Module ──────────────────────────────────────────────────────────
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        keystoreManager: KeystoreManager
    ): AppDatabase = AppDatabase.create(context, keystoreManager.getDatabasePassphrase())

    @Provides fun provideAccountDao(db: AppDatabase): AccountDao = db.accountDao()
    @Provides fun provideTransactionDao(db: AppDatabase): TransactionDao = db.transactionDao()
}

// ─── Network Module ───────────────────────────────────────────────────────────
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    @Named("BankingOkHttp")
    fun provideBankingOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG)
                HttpLoggingInterceptor.Level.BODY
            else
                HttpLoggingInterceptor.Level.NONE  // No logs in production!
        }

        // Certificate pinning — critical for fintech
        val certificatePinner = CertificatePinner.Builder()
            .add("api.yourbank.com", "sha256/REPLACE_WITH_YOUR_CERT_HASH=")
            .build()

        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor { chain ->
                // Attach JWT auth token to every request
                val token = "retrieve_from_secure_storage"  // real app: DataStore/Keystore
                val request = chain.request().newBuilder()
                    .addHeader("Authorization", "Bearer $token")
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Accept", "application/json")
                    .build()
                chain.proceed(request)
            }
            .certificatePinner(certificatePinner)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideBankingApi(@Named("BankingOkHttp") client: OkHttpClient): BankingApi =
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BankingApi::class.java)

    @Provides
    @Singleton
    @Named("MpesaOkHttp")
    fun provideMpesaOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                // Basic auth for M-Pesa token endpoint
                val credentials = android.util.Base64.encodeToString(
                    "${BuildConfig.MPESA_CONSUMER_KEY}:${BuildConfig.MPESA_CONSUMER_SECRET}".toByteArray(),
                    android.util.Base64.NO_WRAP
                )
                val request = chain.request().newBuilder()
                    .addHeader("Authorization", "Basic $credentials")
                    .build()
                chain.proceed(request)
            }
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideMpesaApi(@Named("MpesaOkHttp") client: OkHttpClient): MpesaApi =
        Retrofit.Builder()
            .baseUrl("https://sandbox.safaricom.co.ke/")  // change to live in production
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MpesaApi::class.java)
}

// ─── Repository Module ────────────────────────────────────────────────────────
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    // Hilt can auto-provide these with @Inject constructors on the repositories,
    // but explicit bindings here make the dependency graph readable at a glance.

    @Provides @Singleton
    fun provideAccountRepository(dao: AccountDao, api: BankingApi) =
        AccountRepository(dao, api)

    @Provides @Singleton
    fun provideTransactionRepository(dao: TransactionDao, api: BankingApi) =
        TransactionRepository(dao, api)

    @Provides @Singleton
    fun provideMpesaRepository(api: MpesaApi, dao: TransactionDao) =
        MpesaRepository(api, dao)
}
