package com.example.parcelable.annotations

/**
 * Annotation to automatically generate Parcelable implementation for a data class.
 *
 * This is similar to @Parcelize from kotlin-parcelize but demonstrates
 * how KSP can be used to generate boilerplate code.
 *
 * Usage:
 * ```kotlin
 * @AutoParcelable
 * data class User(
 *     val id: String,
 *     val name: String,
 *     val age: Int,
 *     val email: String?
 * )
 * ```
 *
 * Generated:
 * ```kotlin
 * fun User.Companion.CREATOR(): Parcelable.Creator<User> = object : Parcelable.Creator<User> {
 *     override fun createFromParcel(parcel: Parcel): User = User(
 *         id = parcel.readString()!!,
 *         name = parcel.readString()!!,
 *         age = parcel.readInt(),
 *         email = parcel.readString()
 *     )
 *     override fun newArray(size: Int): Array<User?> = arrayOfNulls(size)
 * }
 *
 * fun User.writeToParcel(parcel: Parcel, flags: Int) {
 *     parcel.writeString(id)
 *     parcel.writeString(name)
 *     parcel.writeInt(age)
 *     parcel.writeString(email)
 * }
 *
 * fun User.describeContents(): Int = 0
 * ```
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class AutoParcelable

/**
 * Marks a property to be ignored during parceling.
 */
@Target(AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.SOURCE)
annotation class ParcelIgnore

/**
 * Specifies a custom parceler for complex types.
 */
@Target(AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.SOURCE)
annotation class ParcelWith(val parceler: kotlin.reflect.KClass<*>)
