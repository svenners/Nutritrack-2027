# NutriTrack Release R8 / ProGuard Rules

# Preserve annotations, generics, and Kotlin metadata needed by serialization & reflection
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod
-dontnote kotlinx.serialization.AnnotationsKt

# Keep ALL @Serializable classes (including Navigation 3 NavKeys like com.nutritrack.app.Main)
-keep @kotlinx.serialization.Serializable class ** { *; }
-keep class * implements androidx.navigation3.runtime.NavKey { *; }
-keepclassmembers class * implements androidx.navigation3.runtime.NavKey {
    *** INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.nutritrack.app.**$$serializer { *; }
-keep class com.nutritrack.app.data.** { *; }
-keepclassmembers class com.nutritrack.app.** {
    *** Companion;
    *** INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclasseswithmembers class com.nutritrack.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Health Connect, ML Kit, CameraX, Coil 3, WorkManager & Glance Widgets
-keep class androidx.health.connect.** { *; }
-keep class com.google.mlkit.** { *; }
-keep class com.google.firebase.components.ComponentRegistrar { *; }
-keep class * implements com.google.firebase.components.ComponentRegistrar {
    <init>();
}
-keep class com.google.android.gms.internal.mlkit_code_scanner.** { *; }
-keep class com.nutritrack.app.reminders.** { *; }
-keep class com.nutritrack.app.widget.** { *; }
-keep class androidx.work.** { *; }
-keep class androidx.glance.** { *; }
-dontwarn coil3.PlatformContext
