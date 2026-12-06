# Domain Layer


### Use Cases

```kotlin
// ✅ Good: use case with a single responsibility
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

// ✅ Good: use case with parameters
class GetUserByIdUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(userId: String): Result<User> {
        return try {
            val user = userRepository.getUserById(userId)
                ?: return Result.failure(IllegalArgumentException("User not found"))
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

// ✅ Good: use case with complex business logic
class CreateUserUseCase @Inject constructor(
    private val userRepository: UserRepository,
    private val emailValidator: EmailValidator
) {
    suspend operator fun invoke(user: User): Result<User> {
        // Validation
        if (!emailValidator.isValid(user.email)) {
            return Result.failure(IllegalArgumentException("Invalid email"))
        }
        
        // Business logic
        return try {
            val createdUser = userRepository.createUser(user)
            Result.success(createdUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

### Result wrapper

```kotlin
// ✅ Good: result wrapper for error handling
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: Throwable) : Result<Nothing>()
    
    fun isSuccess(): Boolean = this is Success
    fun isError(): Boolean = this is Error
    
    inline fun onSuccess(action: (T) -> Unit): Result<T> {
        if (this is Success) action(data)
        return this
    }
    
    inline fun onFailure(action: (Throwable) -> Unit): Result<T> {
        if (this is Error) action(exception)
        return this
    }
    
    inline fun <R> map(transform: (T) -> R): Result<R> {
        return when (this) {
            is Success -> Success(transform(data))
            is Error -> this
        }
    }
}
```

---

