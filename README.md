# 💳 FintechWallet — Android MVVM Architecture

A production-grade Android fintech wallet built with Kotlin,
following clean MVVM architecture with full security, local DB,
and M-Pesa / REST API integration.

## Project Structure

```
app/src/main/kotlin/com/fintechapp/
│
├── data/                          # DATA LAYER
│   ├── local/
│   │   ├── entity/                # Room DB table definitions
│   │   │   ├── AccountEntity.kt
│   │   │   └── TransactionEntity.kt
│   │   ├── dao/                   # Room DB queries
│   │   │   ├── AccountDao.kt
│   │   │   └── TransactionDao.kt
│   │   └── AppDatabase.kt         # Room DB instance
│   │
│   ├── remote/
│   │   ├── api/                   # Retrofit API interfaces
│   │   │   ├── BankingApi.kt
│   │   │   └── MpesaApi.kt
│   │   └── dto/                   # API request/response models
│   │       ├── TransferDto.kt
│   │       └── MpesaDto.kt
│   │
│   └── repository/                # Data source orchestration
│       ├── AccountRepository.kt
│       └── TransactionRepository.kt
│
├── domain/                        # DOMAIN LAYER (business logic)
│   ├── model/                     # Pure Kotlin models (no Android)
│   │   ├── Account.kt
│   │   └── Transaction.kt
│   └── usecase/                   # One action per use case
│       ├── GetBalanceUseCase.kt
│       ├── TransferFundsUseCase.kt
│       └── GetTransactionsUseCase.kt
│
├── presentation/                  # UI LAYER
│   ├── ui/
│   │   ├── home/
│   │   │   ├── HomeFragment.kt
│   │   │   └── HomeViewModel.kt
│   │   ├── transfer/
│   │   │   ├── TransferFragment.kt
│   │   │   └── TransferViewModel.kt
│   │   ├── transactions/
│   │   │   ├── TransactionsFragment.kt
│   │   │   └── TransactionsViewModel.kt
│   │   └── auth/
│   │       ├── LoginFragment.kt
│   │       └── AuthViewModel.kt
│   └── theme/
│       └── Theme.kt
│
├── di/                            # Dependency Injection (Hilt)
│   ├── DatabaseModule.kt
│   ├── NetworkModule.kt
│   └── RepositoryModule.kt
│
├── security/                      # Security utilities
│   ├── KeystoreManager.kt
│   ├── BiometricManager.kt
│   └── SecurityChecker.kt
│
└── util/                          # Helpers
    ├── MoneyFormatter.kt
    ├── Result.kt
    └── Extensions.kt
```

## Architecture Diagram

```
┌──────────────────────────────────────────────────┐
│                  PRESENTATION LAYER               │
│   Fragment (UI) ←→ ViewModel ←→ UiState (sealed) │
└──────────────────┬───────────────────────────────┘
                   │ calls UseCases
┌──────────────────▼───────────────────────────────┐
│                   DOMAIN LAYER                    │
│   UseCase → pure business rules, no Android       │
└──────────────────┬───────────────────────────────┘
                   │ calls Repositories
┌──────────────────▼───────────────────────────────┐
│                    DATA LAYER                     │
│   Repository → Room (local) + Retrofit (remote)   │
└──────────────────────────────────────────────────┘
```

## Tech Stack

| Layer        | Library           | Purpose                    |
|--------------|-------------------|----------------------------|
| UI           | Jetpack Compose   | Declarative UI             |
| State        | StateFlow         | Reactive UI state          |
| DI           | Hilt              | Dependency injection       |
| DB           | Room + SQLCipher  | Encrypted local storage    |
| Network      | Retrofit + OkHttp | REST API calls             |
| Security     | Android Keystore  | Key storage                |
| Async        | Coroutines        | Background operations      |
| Navigation   | Nav Component     | Screen routing             |

## Setup

1. Clone and open in Android Studio Hedgehog or newer
2. Add your API keys to `local.properties`:
   ```
   BASE_URL=https://api.yourbank.com/v1/
   MPESA_CONSUMER_KEY=xxx
   MPESA_CONSUMER_SECRET=xxx
   ```
3. Run on a real device (biometrics won't work on emulator)
