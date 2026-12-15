# Keep Kotlinx Serialization models
-keepattributes *Annotation*, InnerClasses, Signature
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.mahsan.navarang.data.model.**$$serializer { *; }
-keepclassmembers class com.mahsan.navarang.data.model.** {
    *** Companion;
}
-keep class com.mahsan.navarang.data.model.** { *; }
