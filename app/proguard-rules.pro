# Add project specific ProGuard rules here.
# Keep data classes for Gson serialization
-keep class com.yuandl.health.platform.data.model.** { *; }

# Keep Retrofit interfaces
-keep class retrofit2.** { *; }
-keepattributes Signature
-keepattributes Exceptions

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**

# Kotlin
-keep class kotlin.** { *; }
-keepclasseswithmembers class * {
    @kotlin.** <methods>;
}

# Compose
-keep class androidx.compose.** { *; }
