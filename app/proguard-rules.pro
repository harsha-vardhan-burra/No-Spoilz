# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface {
#   public *;
#}

# Keep serialization
-keep class kotlinx.serialization.** { *; }
-keep @kotlinx.serialization.Serializable class * {
    <fields>;
}

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.HiltAndroidApp
-keep class * extends dagger.hilt.android.HiltApplication

# Keep Room
-keep class androidx.room.** { *; }
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao class *
-keep @androidx.room.Database class *

# Keep DataStore
-keep class androidx.datastore.** { *; }

# Keep ML Kit
-keep class com.google.mlkit.** { *; }

# Keep Ktor
-keep class io.ktor.** { *; }

# Keep Tink
-keep class com.google.crypto.tink.** { *; }

# Keep Coil
-keep class coil.** { *; }

# Keep our model classes
-keep class com.nospoilz.model.** { *; }
-keep class com.nospoilz.detection.** { *; }

# Keep Compose
-keep class androidx.compose.** { *; }
-keep class androidx.compose.runtime.** { *; }

# Keep Navigation
-keep class androidx.navigation.** { *; }

# Keep Coroutines
-keep class kotlinx.coroutines.** { *; }

# Keep OkHttp/Ktor networking
-keep class okhttp3.** { *; }
-keep class io.ktor.client.** { *; }

# Prevent obfuscation of resource references
-keepclassmembers class **.R$* {
    public static <fields>;
}

# Keep enum values
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}