# Code Style and Naming Conventions


### Naming Conventions

```kotlin
// Classes: PascalCase
class UserListFragment
class UserListViewModel
class UserRepository

// Functions/methods: camelCase
fun loadUsers()
fun getUserById(id: String)
fun onCreateView()

// Properties (var / val without const): camelCase, including private members and top level
var userName: String
var isLoading: Boolean
private val userRepository: UserRepository
private var selectedTabIndex: Int = 0

// Compile-time constants (const val): UPPER_SNAKE_CASE only
// Only uppercase letters, digits and underscores; no camelCase names such as ~~autoDialogWaitMs~~.
// Reason: Kotlin style guide, Detekt rule *ConstNaming*, common ktlint/IDE checks.
// const val only for real compiler constants (primitives/String); otherwise a normal val in camelCase.
object Timeouts {
    private const val AUTO_DIALOG_WAIT_MS = 2500L
    const val DEFAULT_NETWORK_TIMEOUT_MS = 5000L
}
companion object {
    private const val ARG_USER_ID = "arg_user_id"
    const val MAX_RETRY_ATTEMPTS = 3
    const val DEFAULT_TIMEOUT_MS = 5000L
    const val EXTRA_USER_ID = "extra_user_id"
}

// Sealed classes: PascalCase
sealed class UiState
sealed class NavigationEvent

// Data classes: PascalCase
data class User(
    val id: String,
    val email: String
)

// Interfaces: PascalCase
interface UserRepository
interface ApiService

// Enums: PascalCase
enum class UserRole {
    ADMIN, USER, GUEST
}
```

### Package structure and folder path

- **`package` must match the folder structure:** the `package` line must correspond exactly to the directory path of the file under its source root. Each package segment is a subfolder (example: file in `…/com/example/app/ui/home/HomeActivity.kt` → `package com.example.app.ui.home`). The same applies to `src/test/java` and `src/androidTest/java`.
- **No package mismatch:** a class must not be declared in a package that differs from its path. When moving files, always adjust the directory, the `package` declaration and affected imports.
- **Logical package layout** (feature/layer) remains; it must be reflected in the folder hierarchy.

```kotlin
// ✅ Good: feature-based package structure (folders = package path)
package com.example.app.ui.feature.user
package com.example.app.ui.feature.auth
package com.example.app.domain.usecase
package com.example.app.data.repository
```

### Imports

- **No unnecessary imports:** every `import` line must actually be used in the file. Before reviews and commits run "Optimize Imports" in the IDE, or make sure the project tooling (e.g. ktlint, Detekt rule *UnusedImports*) passes.
- **Leave no dead imports** behind after refactorings; they confuse readers and can cause warnings or CI failures.

### No ad-hoc scripts in the repository

- Loose helper and bulk-editing scripts (e.g. under `scripts/`, `tools/` or comparable project directories) are **forbidden** for ongoing code or documentation maintenance, or as a mandatory step in reviews or CI. Source and resource changes are made **directly in the IDE** or via **versioned Gradle tasks and official plugins** (Android Gradle Plugin, Kotlin, ktlint, Detekt, license report plugin etc.), not via one-off scripts maintained next to the build system.
- **Add no new** such scripts to the repository. Existing ones are technical debt and should be turned into Gradle tasks or removed when possible.
- **Exceptions** only after explicit team agreement, with a named maintainer and documentation at the **official** build location (e.g. `build.gradle.kts`), not as undocumented extra files.

### Extension Functions

```kotlin
// ✅ Good: extension functions for frequent operations
fun View.show() {
    visibility = View.VISIBLE
}

fun View.hide() {
    visibility = View.GONE
}

fun View.invisible() {
    visibility = View.INVISIBLE
}

fun Context.showToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

fun Fragment.showSnackbar(message: String) {
    view?.let {
        Snackbar.make(it, message, Snackbar.LENGTH_SHORT).show()
    }
}

// ✅ Good: extension functions for collections
fun <T> List<T>.secondOrNull(): T? {
    return if (size >= 2) this[1] else null
}

// ✅ Good: extension functions for String
fun String.isValidEmail(): Boolean {
    return android.util.Patterns.EMAIL_ADDRESS.matcher(this).matches()
}
```

### Null-Safety

```kotlin
// ✅ Good: safe calls / Elvis operator
val user = userRepository.findById(id)
    ?: throw IllegalArgumentException("User not found")

// ✅ Good: let with null check
userRepository.findByIdOrNull(id)?.let { user ->
    // processing
}

// ✅ Good: safe call chain
val email = user?.roles?.firstOrNull()?.name

// ✅ Good: Elvis operator with default
val displayName = user?.firstName ?: "Unknown"

// ✅ Good: not-null assertion only if absolutely certain
val user = userRepository.findById(id)!! // only if 100% certain!
```

### Constants

**Naming rule:** `const val` is always `UPPER_SNAKE_CASE` (see [Naming Conventions](#naming-conventions)). Runtime `val`s (e.g. from `TimeUnit.toMillis`) stay camelCase.

```kotlin
// ✅ Good: constants in a companion object
class UserListFragment : Fragment() {
    companion object {
        private const val ARG_USER_ID = "arg_user_id"
        private const val REQUEST_CODE_EDIT = 100
        
        fun newInstance(userId: String): UserListFragment {
            return UserListFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_USER_ID, userId)
                }
            }
        }
    }
}

// ✅ Good: app-wide constants
object AppConstants {
    const val DATABASE_NAME = "app_database"
    const val PREF_NAME = "app_preferences"
    const val DEFAULT_TIMEOUT_MS = 5000L
    const val MAX_RETRY_ATTEMPTS = 3
}
```

### Comments

```kotlin
// ✅ Good: comments explain WHY, not WHAT
// Use Room for an offline-first strategy and better performance
@Database(entities = [User::class], version = 1)
abstract class AppDatabase : RoomDatabase()

// ✅ Good: comments for complex business logic
// Lock the account for 15 minutes after 5 failed attempts
// This prevents brute force attacks without locking users out for too long
if (failedLoginAttempts >= AppConstants.MAX_FAILED_LOGIN_ATTEMPTS) {
    accountLockedUntil = System.currentTimeMillis() + 
        AppConstants.ACCOUNT_LOCK_DURATION_MS
}

// ✅ Good: TODO comments with context
// TODO: implement rate limiting per IP address (ticket #123)
// Currently limited per user account only

// ❌ Bad: comments that repeat the obvious
// Set the value to 5
val maxAttempts = 5

// ❌ Bad: commented-out code
// val oldValue = calculateOldValue()
```

### Class documentation

The doc text itself is written in English in this project (DOC-02); the examples show that.

```kotlin
/**
 * Fragment that shows a list of users.
 *
 * The ViewModel survives configuration changes so that the list is not reloaded.
 *
 * @see UserListViewModel
 */
class UserListFragment : Fragment() { }
```

### Method documentation

Binding for every documented function:

- Add `@param` for **all** parameters.
- Always add `@return` if the function has a return value.
- Do not use `@return` for `Unit`/`void`.

```kotlin
/**
 * Loads the user list from the repository.
 *
 * @param forceRefresh `true` to bypass the cache and load the data from the backend again.
 * @return loaded users in the order of the repository response.
 * @throws NetworkException if there is no network connection.
 */
private fun loadUsers(forceRefresh: Boolean): List<User> { TODO() }
```

---
