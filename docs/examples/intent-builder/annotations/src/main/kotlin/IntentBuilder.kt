package com.example.intentbuilder.annotations

/**
 * Annotation to mark an Activity for automatic Intent builder generation.
 *
 * Usage:
 * ```kotlin
 * @IntentBuilder
 * class ProfileActivity : AppCompatActivity() {
 *     @IntentExtra
 *     lateinit var userId: String
 *
 *     @IntentExtra(name = "user_name")
 *     lateinit var userName: String
 *
 *     @IntentExtra
 *     var isEditing: Boolean = false
 * }
 * ```
 *
 * This will generate:
 * ```kotlin
 * object ProfileActivityIntent {
 *     fun create(
 *         context: Context,
 *         userId: String,
 *         userName: String,
 *         isEditing: Boolean = false
 *     ): Intent {
 *         return Intent(context, ProfileActivity::class.java).apply {
 *             putExtra("userId", userId)
 *             putExtra("user_name", userName)
 *             putExtra("isEditing", isEditing)
 *         }
 *     }
 *
 *     fun ProfileActivity.bindIntentExtras() {
 *         userId = intent.getStringExtra("userId") ?: throw IllegalStateException("...")
 *         userName = intent.getStringExtra("user_name") ?: throw IllegalStateException("...")
 *         isEditing = intent.getBooleanExtra("isEditing", false)
 *     }
 * }
 * ```
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class IntentBuilder

/**
 * Marks a property as an Intent extra.
 *
 * @param name Optional custom key name for the extra. Defaults to property name.
 * @param required Whether the extra is required. Default is true for non-nullable types.
 */
@Target(AnnotationTarget.PROPERTY, AnnotationTarget.FIELD)
@Retention(AnnotationRetention.SOURCE)
annotation class IntentExtra(
    val name: String = "",
    val required: Boolean = true
)
