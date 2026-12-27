# BoxMetric R8 Full-Mode Keep Rules

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.boxmetric.**$$serializer { *; }
-keepclassmembers class com.northfield.boxmetric.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.boxmetric.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class *
-keep class <1>$Companion {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}
-dontwarn androidx.room.paging.**

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }

# Firebase AI Logic, Auth & Firestore
-keepattributes Signature
-keepclassmembers class com.northfield.boxmetric.data.remote.** { *; }

# Glance AppWidget
-keep class com.northfield.boxmetric.widget.** { *; }

# Quick Settings Tile
-keep class com.northfield.boxmetric.service.** { *; }
