package com.example.viewbinding.annotations

import kotlin.reflect.KClass

/**
 * Annotation to automatically generate ViewBinding delegate for Activities.
 *
 * Usage:
 * ```kotlin
 * @AutoBinding(ActivityMainBinding::class)
 * class MainActivity : AppCompatActivity() {
 *     // Generated property delegate
 *     private val binding by viewBinding()
 *
 *     override fun onCreate(savedInstanceState: Bundle?) {
 *         super.onCreate(savedInstanceState)
 *         // binding is automatically inflated and set as content view
 *
 *         binding.welcomeText.text = "Hello!"
 *         binding.submitButton.setOnClickListener { /* ... */ }
 *     }
 * }
 * ```
 *
 * This will generate:
 * ```kotlin
 * fun MainActivity.viewBinding(): Lazy<ActivityMainBinding> = lazy {
 *     ActivityMainBinding.inflate(layoutInflater).also {
 *         setContentView(it.root)
 *     }
 * }
 * ```
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class AutoBinding(
    val bindingClass: KClass<*>
)

/**
 * Annotation for Fragment ViewBinding with automatic lifecycle management.
 *
 * Usage:
 * ```kotlin
 * @FragmentBinding(FragmentHomeBinding::class)
 * class HomeFragment : Fragment() {
 *     // Generated nullable binding with lifecycle awareness
 *     private var _binding: FragmentHomeBinding? = null
 *     private val binding get() = _binding!!
 *
 *     override fun onCreateView(...): View {
 *         _binding = FragmentHomeBinding.inflate(inflater, container, false)
 *         return binding.root
 *     }
 *
 *     override fun onDestroyView() {
 *         super.onDestroyView()
 *         _binding = null
 *     }
 * }
 * ```
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class FragmentBinding(
    val bindingClass: KClass<*>
)

/**
 * Annotation for RecyclerView.ViewHolder with ViewBinding.
 *
 * Usage:
 * ```kotlin
 * @ViewHolderBinding(ItemUserBinding::class)
 * class UserViewHolder(binding: ItemUserBinding) : RecyclerView.ViewHolder(binding.root)
 * ```
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class ViewHolderBinding(
    val bindingClass: KClass<*>
)
