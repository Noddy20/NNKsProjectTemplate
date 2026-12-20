# Feature code templates

These templates use a feature called `currency-list`, so the package root is `com.feature.currencylist`. Replace the names, and keep the shapes. The base types (`ResponseResult`, `DataResult`, `UseCase`, `Mapper`, `BaseViewModel`, `Navigator`, `NavigationRoute`) come from `core:architecture:{data,domain,presentation}:api`. Read the project's versions before writing code against them, because their signatures may have changed.

## Contents
- [Data layer](#data-layer)
- [Domain layer](#domain-layer)
- [Presentation layer](#presentation-layer)
- [Wiring into the app](#wiring-into-the-app)
- [Hilt scopes](#hilt-scopes)
- [Tests](#tests)

## Data layer

**`data:api`**: the repository contract, plus DI names when there's more than one implementation.

```kotlin
package com.feature.currencylist.data.repository

interface CurrencyListRepository {
    fun getCurrencyList(): Flow<ResponseResult<Map<String, String>>>
    suspend fun saveCurrencyList(currencyList: Map<String, String>)

    companion object {
        const val DI_NAME_REMOTE = "CurrencyListRemoteRepository"
        const val DI_NAME_LOCAL = "CurrencyListLocalRepository"
    }
}
```

Room `@Entity` and `@Dao` types used across modules also go in `data:api`. That module then needs `room-common`, which is pure JVM, so the module can stay `convention.jvm.library`.

**Room databases:** a single `@Database` in `core:storage` has to list every feature's entities. That makes core depend on features, which breaks rule 5. This is a common violation in older projects.
- **Default:** each feature that persists data owns its own `@Database` in its `data:implementation` module, and builds it with `core:storage`'s shared helpers (a builder factory, converters).
- **Alternative:** when the features truly need one database, such as for cross-feature transactions, put the `@Database` class in the product app, which may see everything. Provide the DAOs, which are declared in each feature's `data:api`, from an app-level Hilt module.

Never solve this by letting core depend on a feature's `data:api`.

**`data:implementation`**: `internal` implementations, the Retrofit service and the Hilt module.

```kotlin
package com.feature.currencylist.data.repository

internal class CurrencyListRemoteRepository(
    networkClientFactory: NetworkClientFactory,
    private val dispatchersProvider: DispatchersProvider,
) : CurrencyListRepository {

    private val apiService = networkClientFactory.create(CurrencyListApiService::class.java)

    override fun getCurrencyList() = flow {
        emit(ResponseResult.Success(apiService.getCurrencyList()))
    }.catch { throwable ->
        Logger.e(throwable)
        emit(ResponseResult.Failure(ErrorResponse.UnknownError))
    }.flowOn(dispatchersProvider.io)
    // ...
}
```

```kotlin
package com.feature.currencylist.data.di

@Module
@InstallIn(ActivityRetainedComponent::class)
internal object CurrencyListDataModule {

    @Provides
    @ActivityRetainedScoped
    @Named(CurrencyListRepository.DI_NAME_REMOTE)
    fun providesRemoteRepository(
        networkClientFactory: NetworkClientFactory,
        dispatchersProvider: DispatchersProvider,
    ): CurrencyListRepository = CurrencyListRemoteRepository(networkClientFactory, dispatchersProvider)
}
```

Each provider's return type is the **api interface**, never the implementation class. That's what keeps the implementation `internal` while Hilt can still provide it to other modules.

## Domain layer

**`domain:api`**: use-case interfaces, domain models and mapper interfaces.

```kotlin
package com.feature.currencylist.domain.usecase

interface GetCurrencyListUseCase : UseCase<Flow<DataResult<List<CurrencyModel>>>>
```

```kotlin
package com.feature.currencylist.domain.model

data class CurrencyModel(val code: String, val name: String)
```

**`domain:implementation`**: `internal` use-case implementations. Each one maps a data-layer `ResponseResult` to a domain `DataResult`.

```kotlin
package com.feature.currencylist.domain.usecase

internal class GetCurrencyListUseCaseImpl(
    private val repository: CurrencyListRepository,
    private val dataMapper: CurrencyModelMapper,
    private val errorResponseMapper: Lazy<ErrorResponseMapper>,
    private val dispatchersProvider: DispatchersProvider,
) : GetCurrencyListUseCase {
    override fun invoke() = repository.getCurrencyList()
        .map { result ->
            when (result) {
                is ResponseResult.Success -> DataResult.Success(dataMapper(result.data))
                is ResponseResult.Failure -> DataResult.Failure(errorResponseMapper.get()(result.errorResponse))
            }
        }
        .flowOn(dispatchersProvider.default)
}
```

```kotlin
package com.feature.currencylist.domain.di

@Module
@InstallIn(ActivityRetainedComponent::class)
internal object CurrencyListDomainModule {

    @Provides
    @ActivityRetainedScoped
    fun providesGetCurrencyListUseCase(
        @Named(CurrencyListRepository.DI_NAME_REMOTE) repository: CurrencyListRepository,
        dispatchersProvider: DispatchersProvider,
    ): GetCurrencyListUseCase = GetCurrencyListUseCaseImpl(
        repository = repository,
        dataMapper = CurrencyModelMapperImpl(),
        errorResponseMapper = { ErrorResponseMapper.getMapper() },
        dispatchersProvider = dispatchersProvider,
    )
}
```

The domain implementation depends on `data:api`, which is a lower layer, so that's allowed. It never depends on `data:implementation`. Hilt resolves the binding at the app level.

## Presentation layer

**`presentation:api`**: the feature's navigation route, plus any argument keys other features use to reach it. This is the only thing other features see.

```kotlin
package com.feature.currencylist.presentation.navigation

@Serializable
object CurrencyListNavigationRoute : NavigationRoute

const val ARGS_EXTRA_SELECTED_CURRENCY = "selected_currency"
```

A route may carry a domain model, because `presentation:api` → `domain:api` is a same-or-lower layer dependency.

**`presentation:implementation`**: screens, the ViewModel, the view state, events, effects and the `internal` navigator. The navigator is contributed to a set through Hilt, so the host can build its navigation graph without knowing about any implementation module.

```kotlin
package com.feature.currencylist.presentation.navigation

internal class CurrencyListNavigator : Navigator {
    override val route: NavigationRoute get() = CurrencyListNavigationRoute

    override fun getDestination(
        navController: NavController,
        modifier: Modifier,
        arguments: Bundle?,
        savedStateHandle: SavedStateHandle?,
    ): @Composable () -> Unit = {
        CurrencyPickerScreen(navController = navController, modifier = modifier)
    }
}
```

```kotlin
package com.feature.currencylist.presentation.di

@Module
@InstallIn(ActivityComponent::class)
internal object CurrencyListPresentationModule {

    @Provides
    @ActivityScoped
    @IntoSet
    @Named("HomeNavigatorSet")
    fun providesCurrencyListNavigator(): Navigator = CurrencyListNavigator()
}
```

```kotlin
package com.feature.currencylist.presentation.viewmodel

@HiltViewModel
internal class CurrencyListViewModel @Inject constructor(
    private val getCurrencyListUseCase: GetCurrencyListUseCase,
) : BaseViewModel<CurrencyListViewStateModel, CurrencyListEvent, CurrencyListEffect>() {
    // ...
}
```

To navigate to another feature, depend on that feature's `presentation:api` and navigate to its route. Never import its screens.

If the project uses Navigation 3, keep the same split: the `NavKey` route goes in `presentation:api`, and an `internal` contribution in `presentation:implementation` registers `entry<Route> { Screen() }` through a Hilt `@IntoSet` of an installer interface defined in `core:architecture:presentation:api`. Use the `android-navigation-3` skill for the Navigation 3 API details.

## Wiring into the app

1. Add each new `:implementation` module to `product/<name>/app/build.gradle.kts`.
2. The host activity injects the navigator set (`@Inject @Named("HomeNavigatorSet") lateinit var navigators: Set<@JvmSuppressWildcards Navigator>`) and registers a destination for each one.
3. Nothing else in the app should reference feature classes directly.

## Hilt scopes

| Where | Component | Scope |
|---|---|---|
| core implementations (dispatchers, network, storage) | `SingletonComponent` | `@Singleton` |
| feature data and domain | `ActivityRetainedComponent` | `@ActivityRetainedScoped` |
| feature navigators | `ActivityComponent` | `@ActivityScoped` |
| ViewModels | `@HiltViewModel` | n/a |

## Tests

- Unit tests live in each implementation module's `src/test`.
- `domain:api` holds tests only if it has logic, such as default mappers.
- Room DAO tests go in `src/androidTest` of the module that owns the database.
- Every module that has tests depends on `testImplementation(projects.core.testUtils)`, which provides `MainCoroutineRule` and `BaseCoroutineUnitTest`.
- Because implementations are `internal`, tests must sit in the same module as the code they test.
