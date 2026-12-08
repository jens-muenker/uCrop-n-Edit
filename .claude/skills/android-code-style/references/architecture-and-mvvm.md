# Architecture and MVVM


### SOLID principles

- **Single Responsibility**: every class/component has one clear responsibility
- **Open/Closed**: open for extension, closed for modification
- **Liskov Substitution**: derived classes must be able to replace their base classes
- **Interface Segregation**: many specific interfaces instead of few generic ones
- **Dependency Inversion**: depend on abstractions, not on concretions

### DRY (Don't Repeat Yourself)

- No code duplication
- Create reusable components/utilities
- Move shared logic into extension functions or utility classes
- In Compose: move structurally identical UI (regardless of screen content) into shared composables, see [CMP-19](ui-jetpack-compose.md#cmp-19-reusable-compose-ui--structural-duplicates)

### KISS (Keep It Simple, Stupid)

- Prefer simple solutions
- No over-engineering
- Code should be self-explanatory

### YAGNI (You Aren't Gonna Need It)

- Implement only what is needed now
- No premature optimization
- No features for hypothetical requirements

### Clean code principles

- **Meaningful Names**: use meaningful names
- **Small Functions**: functions should be short and focused
- **Comments**: code should be self-explanatory, comments only for complex logic
- **Error Handling**: explicit error handling, no ignored exceptions
- **No Magic Numbers**: use constants instead of magic numbers

---

## Architecture - MVVM

### Android Architecture Components

The app follows the **MVVM (Model-View-ViewModel)** architecture with Android Architecture Components:

```
┌─────────────────────────────────────┐
│         UI Layer (View)              │
│  (Activities, Fragments, XML/Compose) │
└──────────────┬───────────────────────┘
               │
┌──────────────▼───────────────────────┐
│      ViewModel Layer                  │
│  (ViewModels, State Management)      │
└──────────────┬───────────────────────┘
               │
┌──────────────▼───────────────────────┐
│      Domain Layer                     │
│  (Use Cases, Business Logic)          │
└──────────────┬───────────────────────┘
               │
┌──────────────▼───────────────────────┐
│      Data Layer                       │
│  (Repositories, Data Sources)         │
└─────────────────────────────────────┘
```

### Project structure (feature-based)

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/example/app/
│   │   │   ├── di/                    # Dependency Injection (Hilt)
│   │   │   │   ├── AppModule.kt
│   │   │   │   ├── DatabaseModule.kt
│   │   │   │   └── NetworkModule.kt
│   │   │   ├── data/                  # Data Layer
│   │   │   │   ├── local/             # Local Data Sources
│   │   │   │   │   ├── database/
│   │   │   │   │   │   ├── AppDatabase.kt
│   │   │   │   │   │   └── dao/
│   │   │   │   │   └── preferences/
│   │   │   │   │       └── PreferencesManager.kt
│   │   │   │   ├── remote/            # Remote Data Sources
│   │   │   │   │   ├── api/
│   │   │   │   │   │   └── ApiService.kt
│   │   │   │   │   └── dto/
│   │   │   │   │       └── UserDto.kt
│   │   │   │   └── repository/        # repository implementations
│   │   │   │       └── UserRepositoryImpl.kt
│   │   │   ├── domain/                # domain layer
│   │   │   │   ├── model/             # domain models
│   │   │   │   │   └── User.kt
│   │   │   │   ├── repository/        # repository interfaces
│   │   │   │   │   └── UserRepository.kt
│   │   │   │   └── usecase/           # use cases
│   │   │   │       ├── GetUserUseCase.kt
│   │   │   │       └── CreateUserUseCase.kt
│   │   │   ├── ui/                    # UI Layer
│   │   │   │   ├── feature/
│   │   │   │   │   ├── user/
│   │   │   │   │   │   ├── UserListFragment.kt
│   │   │   │   │   │   ├── UserListViewModel.kt
│   │   │   │   │   │   ├── UserDetailFragment.kt
│   │   │   │   │   │   ├── UserDetailViewModel.kt
│   │   │   │   │   │   └── adapter/
│   │   │   │   │   │       └── UserAdapter.kt
│   │   │   │   │   └── auth/
│   │   │   │   │       ├── LoginFragment.kt
│   │   │   │   │       └── LoginViewModel.kt
│   │   │   │   └── common/            # shared UI components
│   │   │   │       ├── BaseFragment.kt
│   │   │   │       ├── BaseActivity.kt
│   │   │   │       └── BaseViewModel.kt
│   │   │   ├── util/                  # Utilities
│   │   │   │   ├── Extensions.kt
│   │   │   │   ├── Constants.kt
│   │   │   │   └── Result.kt
│   │   │   └── MainActivity.kt
│   │   └── res/
│   │       ├── layout/
│   │       │   ├── activity_main.xml
│   │       │   ├── fragment_user_list.xml
│   │       │   └── item_user.xml
│   │       ├── values/
│   │       │   ├── strings.xml
│   │       │   ├── colors.xml
│   │       │   └── dimens.xml
│   │       └── navigation/
│   │           └── nav_graph.xml
│   ├── test/                          # Unit Tests
│   │   └── java/com/example/app/
│   │       ├── domain/
│   │       │   └── usecase/
│   │       │       └── GetUserUseCaseTest.kt
│   │       └── data/
│   │           └── repository/
│   │               └── UserRepositoryImplTest.kt
│   └── androidTest/                   # Instrumented Tests
│       └── java/com/example/app/
│           ├── ui/
│           │   └── feature/
│           │       └── user/
│           │           └── UserListFragmentTest.kt
│           └── data/
│               └── local/
│                   └── database/
│                       └── UserDaoTest.kt
```

**Advantages of the feature-based structure:**
- **High cohesion**: all classes of a feature are together
- **Low coupling**: features are independent of each other
- **Easier refactoring**: features can be changed in isolation
- **Clearer responsibilities**: MVVM principles are clearly separated
- **Better testability**: each layer can be tested in isolation

### MVVM principles

#### View (UI Layer)

```kotlin
// ✅ Good: fragment with ViewBinding and ViewModel
class UserListFragment : BaseFragment<FragmentUserListBinding>() {
    
    private val viewModel: UserListViewModel by viewModels()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentUserListBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeViewModel()
    }
    
    private fun setupRecyclerView() {
        binding.recyclerViewUsers.adapter = UserAdapter { user ->
            viewModel.onUserClicked(user)
        }
    }
    
    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is UserListUiState.Loading -> showLoading()
                        is UserListUiState.Success -> showUsers(state.users)
                        is UserListUiState.Error -> showError(state.message)
                    }
                }
            }
        }
    }
    
    private fun showUsers(users: List<User>) {
        (binding.recyclerViewUsers.adapter as? UserAdapter)?.submitList(users)
    }
    
    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
    }
    
    private fun showError(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }
}
```

#### ViewModel

```kotlin
// ✅ Good: ViewModel with StateFlow and use cases
@HiltViewModel
class UserListViewModel @Inject constructor(
    private val getUserListUseCase: GetUserListUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<UserListUiState>(UserListUiState.Loading)
    val uiState: StateFlow<UserListUiState> = _uiState.asStateFlow()
    
    init {
        loadUsers()
    }
    
    fun loadUsers() {
        viewModelScope.launch {
            _uiState.value = UserListUiState.Loading
            
            getUserListUseCase()
                .onSuccess { users ->
                    _uiState.value = UserListUiState.Success(users)
                }
                .onFailure { error ->
                    _uiState.value = UserListUiState.Error(
                        error.message ?: "Unknown error"
                    )
                }
        }
    }
    
    fun onUserClicked(user: User) {
        // Navigation is handled via events
        _navigationEvent.value = UserListNavigationEvent.NavigateToDetail(user.id)
    }
    
    private val _navigationEvent = MutableSharedFlow<UserListNavigationEvent>()
    val navigationEvent: SharedFlow<UserListNavigationEvent> = _navigationEvent.asSharedFlow()
}

// ✅ Good: sealed class for UI state
sealed class UserListUiState {
    object Loading : UserListUiState()
    data class Success(val users: List<User>) : UserListUiState()
    data class Error(val message: String) : UserListUiState()
}

// ✅ Good: sealed class for navigation events
sealed class UserListNavigationEvent {
    data class NavigateToDetail(val userId: String) : UserListNavigationEvent()
}
```

#### Model (Domain Layer)

```kotlin
// ✅ Good: domain model (no Android dependencies)
data class User(
    val id: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val profileImageUrl: String? = null
) {
    val fullName: String
        get() = "$firstName $lastName"
}

// ✅ Good: use case for business logic
class GetUserListUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(): Result<List<User>> {
        return try {
            val users = userRepository.getUsers()
            Result.success(users)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

#### Repository (Data Layer)

```kotlin
// ✅ Good: repository interface (domain layer)
interface UserRepository {
    suspend fun getUsers(): List<User>
    suspend fun getUserById(id: String): User?
    suspend fun createUser(user: User): Result<User>
}

// ✅ Good: repository implementation (data layer)
@Singleton
class UserRepositoryImpl @Inject constructor(
    private val remoteDataSource: UserRemoteDataSource,
    private val localDataSource: UserLocalDataSource
) : UserRepository {
    
    override suspend fun getUsers(): List<User> {
        return try {
            // Offline first: load local data first
            val localUsers = localDataSource.getUsers()
            
            // Then refresh remote data
            val remoteUsers = remoteDataSource.getUsers()
            localDataSource.saveUsers(remoteUsers)
            
            remoteUsers
        } catch (e: Exception) {
            // On error: return local data
            localDataSource.getUsers()
        }
    }
    
    override suspend fun getUserById(id: String): User? {
        return localDataSource.getUserById(id)
            ?: remoteDataSource.getUserById(id)?.also {
                localDataSource.saveUser(it)
            }
    }
    
    override suspend fun createUser(user: User): Result<User> {
        return try {
            val createdUser = remoteDataSource.createUser(user)
            localDataSource.saveUser(createdUser)
            Result.success(createdUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

### Architecture rules

1. **View (Fragment/Activity)**
   - Knows only the ViewModel, no use cases or repositories
   - Observes only UI state and events
   - Executes no business logic
   - Uses ViewBinding to access the layout

2. **ViewModel**
   - Knows only use cases, no repositories directly
   - Holds UI state (StateFlow/LiveData)
   - Survives configuration changes
   - No Android framework dependencies (except ViewModel itself)

3. **Use Cases (Domain Layer)**
   - Contain the business logic
   - Have no Android dependencies
   - Can be tested in isolation
   - One use case = one responsibility

4. **Repository**
   - Abstracts data sources (remote/local)
   - Implements the offline-first strategy
   - Returns domain models, no DTOs

5. **Data Sources**
   - Remote: API calls, DTOs
   - Local: Room Database, SharedPreferences, DataStore

---

## Date and time (AND-DT)

The API returns `OffsetDateTime` (UTC), the domain uses `Instant`; mapper `toDomainInstant()`. Display only in the UI with `ZoneId.systemDefault()`; time suffix per language as on web/iOS (`de` "Uhr", `es` "h", `en` none).
