# Add project-specific ProGuard rules here.

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.ceilingcraft.app.**$$serializer { *; }
-keepclassmembers class com.ceilingcraft.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.ceilingcraft.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}
