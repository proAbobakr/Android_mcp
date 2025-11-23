# KSP Examples for Android Automation

This directory contains practical examples of using KSP (Kotlin Symbol Processing) to automate common Android development tasks.

## Examples Overview

### 1. Intent Builder Generator (`intent-builder/`)

Automatically generates type-safe Intent builders for Activities.

**Problem Solved**: Eliminates boilerplate code for passing data between Activities via Intents. No more string keys, type casting, or null checks.

**Files**:
- `annotations/` - `@IntentBuilder`, `@IntentExtra` annotations
- `processor/` - KSP processor that generates Intent builders
- `usage/` - Example Activity using the annotations

**Before KSP**:
```kotlin
// Starting activity - verbose and error-prone
val intent = Intent(this, ProfileActivity::class.java)
intent.putExtra("userId", user.id)
intent.putExtra("user_name", user.name)
intent.putExtra("is_editing", false)
startActivity(intent)

// Receiving in activity - requires casting and null checks
val userId = intent.getStringExtra("userId") ?: throw IllegalStateException()
val userName = intent.getStringExtra("user_name") ?: throw IllegalStateException()
val isEditing = intent.getBooleanExtra("is_editing", false)
```

**After KSP**:
```kotlin
// Type-safe, compile-time checked
val intent = ProfileActivityIntent.create(
    context = this,
    userId = user.id,
    userName = user.name,
    isEditing = false
)
startActivity(intent)

// In activity - one line
bindIntentExtras()  // All properties bound automatically
```

---

### 2. Parcelable Generator (`parcelable-generator/`)

Automatically generates Parcelable implementations for data classes.

**Problem Solved**: Eliminates verbose Parcelable boilerplate (writeToParcel, CREATOR, describeContents).

**Files**:
- `annotations/` - `@AutoParcelable`, `@ParcelIgnore` annotations
- `processor/` - KSP processor that generates Parcelable code
- `usage/` - Example data classes using the annotations

**Before KSP**:
```kotlin
data class User(
    val id: String,
    val name: String,
    val age: Int
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString()!!,
        parcel.readString()!!,
        parcel.readInt()
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(id)
        parcel.writeString(name)
        parcel.writeInt(age)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<User> {
        override fun createFromParcel(parcel: Parcel): User = User(parcel)
        override fun newArray(size: Int): Array<User?> = arrayOfNulls(size)
    }
}
```

**After KSP**:
```kotlin
@AutoParcelable
data class User(
    val id: String,
    val name: String,
    val age: Int
) {
    companion object
}
// All Parcelable methods generated automatically!
```

---

### 3. ViewBinding Delegate Generator (`viewbinding-delegate/`)

Automatically generates ViewBinding delegates for Activities, Fragments, and ViewHolders.

**Problem Solved**: Simplifies ViewBinding setup with proper lifecycle management.

**Files**:
- `annotations/` - `@AutoBinding`, `@FragmentBinding`, `@ViewHolderBinding` annotations
- `processor/` - KSP processor that generates binding delegates
- `usage/` - Examples for Activity, Fragment, and RecyclerView.ViewHolder

**Before KSP**:
```kotlin
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(...): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null  // Important for memory!
    }
}
```

**After KSP**:
```kotlin
@AutoBinding(ActivityMainBinding::class)
class MainActivity : AppCompatActivity() {
    private val binding by viewBinding()  // Auto-inflated!
}

@FragmentBinding(FragmentHomeBinding::class)
class HomeFragment : Fragment() {
    private val bindingDelegate = fragmentBinding()
    // Lifecycle-aware, auto-cleared in onDestroyView!
}
```

---

## Build Setup

See [BUILD_SETUP.md](BUILD_SETUP.md) for complete instructions on:
- Project structure
- Gradle configuration
- Processor registration
- Testing processors
- Using KotlinPoet

## Key Concepts Demonstrated

| Concept | Example |
|---------|---------|
| Finding annotated classes | All examples |
| Reading annotation parameters | Intent Builder, ViewBinding |
| Processing constructor parameters | Parcelable Generator |
| Handling nullable types | All examples |
| Generating extension functions | All examples |
| Generating property delegates | ViewBinding |
| Lifecycle awareness | Fragment ViewBinding |
| Incremental processing | All processors |

## Running the Examples

1. Clone this repository
2. Follow the build setup in [BUILD_SETUP.md](BUILD_SETUP.md)
3. Add the annotations to your classes
4. Build the project - generated code appears in `build/generated/ksp/`

## Real-World Libraries Using KSP

These examples demonstrate patterns used by popular libraries:

| Library | Similar Pattern |
|---------|-----------------|
| **Room** | Database DAO generation |
| **Hilt/Dagger** | Dependency injection |
| **Moshi** | JSON serialization |
| **Koin** | DI module generation |
| **Compose Destinations** | Navigation generation |
| **Arrow Meta** | Functional programming utilities |

## Further Reading

- [Official KSP Documentation](https://kotlinlang.org/docs/ksp-overview.html)
- [KSP GitHub](https://github.com/google/ksp)
- [KSP Quickstart](https://kotlinlang.org/docs/ksp-quickstart.html)
- [KSP API Reference](https://kotlinlang.org/docs/ksp-reference.html)
