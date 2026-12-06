# Performance


### RecyclerView Optimization

```kotlin
// ✅ Good: RecyclerView with ViewHolder pattern and DiffUtil
class UserAdapter : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {
    
    private val differ = AsyncListDiffer(this, UserDiffCallback())
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemUserBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return UserViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(differ.currentList[position])
    }
    
    override fun getItemCount(): Int = differ.currentList.size
    
    fun submitList(users: List<User>) {
        differ.submitList(users)
    }
    
    inner class UserViewHolder(
        private val binding: ItemUserBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(user: User) {
            binding.apply {
                textViewName.text = user.fullName
                textViewEmail.text = user.email
                
                // ✅ Good: image loading with Coil/Glide
                imageViewProfile.load(user.profileImageUrl) {
                    placeholder(R.drawable.ic_profile_placeholder)
                    error(R.drawable.ic_profile_error)
                }
            }
        }
    }
}
```

### Image Loading

```kotlin
// ✅ Good: Coil for image loading (lighter than Glide)
// build.gradle.kts
dependencies {
    implementation("io.coil-kt:coil:2.5.0")
}

// Usage
imageView.load(imageUrl) {
    placeholder(R.drawable.ic_placeholder)
    error(R.drawable.ic_error)
    crossfade(true)
    memoryCachePolicy(CachePolicy.ENABLED)
    diskCachePolicy(CachePolicy.ENABLED)
}
```

### Database Optimization

```kotlin
// ✅ Good: database indices for performance
@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
data class UserEntity(
    @PrimaryKey
    val id: String,
    val email: String,
    // ...
)

// ✅ Good: pagination for large data sets
@Query("SELECT * FROM users LIMIT :limit OFFSET :offset")
suspend fun getUsersPaginated(limit: Int, offset: Int): List<UserEntity>
```

### Memory Management

```kotlin
// ✅ Good: null the ViewBinding in onDestroyView
override fun onDestroyView() {
    super.onDestroyView()
    _binding = null // memory leak prevention
}

// ✅ Good: coroutine scope cancellation
override fun onDestroy() {
    super.onDestroy()
    viewModelScope.cancel() // automatic in the ViewModel
}
```

### Performance best practices checklist

- [ ] RecyclerView uses the ViewHolder pattern
- [ ] DiffUtil is used for list updates
- [ ] Images are loaded with Coil/Glide (caching)
- [ ] Database queries are optimized (indices)
- [ ] Pagination for large data sets
- [ ] ViewBinding is nulled in onDestroyView
- [ ] Coroutines are cancelled correctly
- [ ] Lazy loading for data not needed immediately

