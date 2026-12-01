# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details on how to customize your configuration and the rules
# that you may need to follow, see the ProGuard guide available at
# https://developer.android.com/topic/guides/graphics/proguard.html

# Keep public API
-keep public class com.nospoilz.** { *; }

# Keep R class
-keepclassmembers class **.R$* {
    public static <fields>;
}

# Keep serialization classes
-keep class kotlinx.serialization.** { *; }
-keep @kotlinx.serialization.Serializable class * { *; }