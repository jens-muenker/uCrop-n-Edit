# Security


### Secure storage

```kotlin
// ✅ Good: EncryptedSharedPreferences for sensitive data
@Singleton
class SecurePreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()
    
    private val encryptedPrefs = EncryptedSharedPreferences.create(
        context,
        "secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    
    fun saveToken(token: String) {
        encryptedPrefs.edit()
            .putString("auth_token", token)
            .apply()
    }
    
    fun getToken(): String? {
        return encryptedPrefs.getString("auth_token", null)
    }
}
```

### Network Security

```kotlin
// ✅ Good: network security config (network_security_config.xml)
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <domain-config cleartextTrafficPermitted="false">
        <domain includeSubdomains="true">api.example.com</domain>
        <pin-set expiration="2025-12-31">
            <pin digest="SHA-256">base64EncodedPublicKeyHash</pin>
        </pin-set>
    </domain-config>
</network-security-config>

// AndroidManifest.xml
<application
    android:networkSecurityConfig="@xml/network_security_config"
    ...>
</application>

// ✅ Good: certificate pinning with OkHttp
class CertificatePinningInterceptor @Inject constructor() : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val certificatePinner = CertificatePinner.Builder()
            .add("api.example.com", "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
            .build()
        
        val request = chain.request()
        val response = certificatePinner.check(request.url.host, chain.connection()?.handshake()?.peerCertificates())
        
        return chain.proceed(request)
    }
}
```

### Input validation

```kotlin
// ✅ Good: input validation
class InputValidator {
    fun validateEmail(email: String): ValidationResult {
        if (email.isBlank()) {
            return ValidationResult.Error("Email must not be empty")
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return ValidationResult.Error("Invalid email address")
        }
        
        return ValidationResult.Success
    }
    
    fun validatePassword(password: String): ValidationResult {
        if (password.length < 8) {
            return ValidationResult.Error("Password must be at least 8 characters long")
        }
        
        if (!password.any { it.isDigit() }) {
            return ValidationResult.Error("Password must contain at least one digit")
        }
        
        if (!password.any { it.isUpperCase() }) {
            return ValidationResult.Error("Password must contain at least one uppercase letter")
        }
        
        return ValidationResult.Success
    }
}

sealed class ValidationResult {
    object Success : ValidationResult()
    data class Error(val message: String) : ValidationResult()
}
```

### ProGuard/R8 rules

```proguard
# ✅ Good: ProGuard rules for security
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Remove logging in release builds
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}

# Hide sensitive information
-keepclassmembers class * {
    @com.yalantis.ucrop.security.HideFromProGuard <fields>;
}
```

### Security best practices checklist

- [ ] Sensitive data is stored encrypted (EncryptedSharedPreferences)
- [ ] API communication uses HTTPS
- [ ] Certificate pinning for critical APIs
- [ ] Input validation for all user input
- [ ] No hardcoded secrets in code
- [ ] ProGuard/R8 is enabled for release builds
- [ ] Logging is removed in release builds
- [ ] Permissions are minimal and requested only when needed
- [ ] Intent export and mutable PendingIntent flags hardened (see below)

### Intent security (AST android-intent-security)

Source: Google AST, adapted to the project stack.

```kotlin
// ✅ Good: explicit intents inside the app
val intent = Intent(context, TargetActivity::class.java)

// ✅ Good: PendingIntent with an explicit mutability flag (API 31+)
PendingIntent.getActivity(
    context,
    requestCode,
    intent,
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
)
```

**MUST:**

- No implicit intents for sensitive actions (only `ComponentName` / explicit class).
- `android:exported` `true` only if reachable externally; otherwise `false`.
- Deep link activities: minimal intent filters; validate input.
- `PendingIntent`: `FLAG_IMMUTABLE` by default; `FLAG_MUTABLE` only with justification.

**MUST NOT:**

- Logging secrets or PII from intent extras.
- Exported activities without authentication/validation.


---

