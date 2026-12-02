# NutriTrack Release R8 / ProGuard Rules

# Keep kotlinx.serialization generated serializers & companion objects
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.nutritrack.app.data.**$$serializer { *; }
-keepclassmembers class com.nutritrack.app.data.** {
    *** Companion;
}
-keepclasseswithmembers class com.nutritrack.app.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Health Connect & Google Play Services
-keep class androidx.health.connect.** { *; }
-keep class com.google.mlkit.** { *; }

# WorkManager & Glance Widgets
-keep class com.nutritrack.app.reminders.** { *; }
-keep class com.nutritrack.app.widget.** { *; }
