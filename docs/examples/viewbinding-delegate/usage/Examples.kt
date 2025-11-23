package com.example.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.example.app.databinding.ActivityMainBinding
import com.example.app.databinding.FragmentHomeBinding
import com.example.app.databinding.ItemUserBinding
import com.example.viewbinding.annotations.AutoBinding
import com.example.viewbinding.annotations.FragmentBinding
import com.example.viewbinding.annotations.ViewHolderBinding

// ============================================================
// EXAMPLE 1: Activity with AutoBinding
// ============================================================

/**
 * Activity with auto-generated ViewBinding delegate.
 *
 * The @AutoBinding annotation generates:
 * - viewBinding() lazy delegate
 * - MainActivityBindingDelegate property delegate class
 */
@AutoBinding(ActivityMainBinding::class)
class MainActivity : AppCompatActivity() {

    // Use the generated lazy delegate
    private val binding by viewBinding()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Binding is automatically inflated and content view is set

        setupUI()
    }

    private fun setupUI() {
        binding.welcomeText.text = "Welcome to the App!"
        binding.submitButton.setOnClickListener {
            handleSubmit()
        }
        binding.recyclerView.adapter = UserAdapter()
    }

    private fun handleSubmit() {
        val input = binding.inputField.text.toString()
        // Process input...
    }
}

// ============================================================
// EXAMPLE 2: Fragment with FragmentBinding
// ============================================================

/**
 * Fragment with lifecycle-aware ViewBinding delegate.
 *
 * The @FragmentBinding annotation generates:
 * - HomeFragmentBindingDelegate class with lifecycle awareness
 * - fragmentBinding() factory function
 * - inflate() extension for easy binding creation
 */
@FragmentBinding(FragmentHomeBinding::class)
class HomeFragment : Fragment() {

    // Use the generated delegate
    private val bindingDelegate = fragmentBinding()
    private val binding get() = bindingDelegate.getValue(this, ::binding)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Use the generated inflate helper
        return bindingDelegate.inflate(inflater, container, viewLifecycleOwner.lifecycle).root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.headerText.text = "Home"
        binding.refreshButton.setOnClickListener {
            refreshData()
        }
    }

    private fun refreshData() {
        binding.progressBar.visibility = View.VISIBLE
        // Load data...
    }
}

// ============================================================
// EXAMPLE 3: ViewHolder with ViewHolderBinding
// ============================================================

/**
 * RecyclerView.ViewHolder with ViewBinding.
 *
 * The @ViewHolderBinding annotation generates:
 * - UserViewHolder.Companion.create(parent) factory function
 */
@ViewHolderBinding(ItemUserBinding::class)
class UserViewHolder(
    private val binding: ItemUserBinding
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(user: User) {
        binding.userName.text = user.name
        binding.userEmail.text = user.email
        binding.userAvatar.load(user.avatarUrl)
    }

    companion object  // Required for generated extensions
}

/**
 * Example Adapter using the generated ViewHolder factory.
 */
class UserAdapter : RecyclerView.Adapter<UserViewHolder>() {

    private val users = mutableListOf<User>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        // Use the generated factory method
        return UserViewHolder.create(parent)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(users[position])
    }

    override fun getItemCount() = users.size

    fun submitList(newUsers: List<User>) {
        users.clear()
        users.addAll(newUsers)
        notifyDataSetChanged()
    }
}

data class User(
    val id: String,
    val name: String,
    val email: String,
    val avatarUrl: String
)

// ============================================================
// GENERATED CODE (by KSP) - MainActivityBindingDelegate.kt
// ============================================================
/*
package com.example.app.ui

import com.example.app.databinding.ActivityMainBinding
import android.view.LayoutInflater
import androidx.activity.ComponentActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

/**
 * Auto-generated ViewBinding delegate for MainActivity
 * Generated by KSP ViewBindingProcessor
 */

/**
 * Creates a lazy ViewBinding delegate that automatically inflates
 * and sets the content view.
 */
fun MainActivity.viewBinding(): Lazy<ActivityMainBinding> = lazy {
    ActivityMainBinding.inflate(layoutInflater).also { binding ->
        setContentView(binding.root)
    }
}

/**
 * Property delegate for ViewBinding with automatic content view setting.
 */
class MainActivityBindingDelegate : ReadOnlyProperty<MainActivity, ActivityMainBinding> {
    private var binding: ActivityMainBinding? = null

    override fun getValue(thisRef: MainActivity, property: KProperty<*>): ActivityMainBinding {
        return binding ?: ActivityMainBinding.inflate(thisRef.layoutInflater).also {
            binding = it
            thisRef.setContentView(it.root)
        }
    }
}

/**
 * Creates a property delegate for ViewBinding.
 */
fun MainActivity.viewBindingDelegate() = MainActivityBindingDelegate()
*/

// ============================================================
// GENERATED CODE (by KSP) - HomeFragmentBindingDelegate.kt
// ============================================================
/*
package com.example.app.ui

import com.example.app.databinding.FragmentHomeBinding
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

/**
 * Auto-generated ViewBinding delegate for HomeFragment
 * Generated by KSP ViewBindingProcessor
 */

/**
 * Lifecycle-aware ViewBinding delegate for Fragment.
 * Automatically clears binding reference in onDestroyView.
 */
class HomeFragmentBindingDelegate : ReadOnlyProperty<HomeFragment, FragmentHomeBinding> {
    private var binding: FragmentHomeBinding? = null

    override fun getValue(thisRef: HomeFragment, property: KProperty<*>): FragmentHomeBinding {
        return binding ?: throw IllegalStateException(
            "Binding is only valid between onCreateView and onDestroyView"
        )
    }

    fun bind(binding: FragmentHomeBinding, lifecycle: Lifecycle): FragmentHomeBinding {
        this.binding = binding
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) {
                this@HomeFragmentBindingDelegate.binding = null
            }
        })
        return binding
    }
}

/**
 * Creates the binding delegate for use in Fragment.
 */
fun HomeFragment.fragmentBinding() = HomeFragmentBindingDelegate()

/**
 * Inflates the ViewBinding for this Fragment.
 * Call this in onCreateView.
 */
fun HomeFragmentBindingDelegate.inflate(
    inflater: LayoutInflater,
    container: ViewGroup?,
    lifecycle: Lifecycle
): FragmentHomeBinding {
    return bind(FragmentHomeBinding.inflate(inflater, container, false), lifecycle)
}
*/

// ============================================================
// GENERATED CODE (by KSP) - UserViewHolderFactory.kt
// ============================================================
/*
package com.example.app.ui

import com.example.app.databinding.ItemUserBinding
import android.view.LayoutInflater
import android.view.ViewGroup

/**
 * Auto-generated ViewHolder factory for UserViewHolder
 * Generated by KSP ViewBindingProcessor
 */

/**
 * Creates a new UserViewHolder with inflated binding.
 */
fun UserViewHolder.Companion.create(parent: ViewGroup): UserViewHolder {
    val binding = ItemUserBinding.inflate(
        LayoutInflater.from(parent.context),
        parent,
        false
    )
    return UserViewHolder(binding)
}
*/
