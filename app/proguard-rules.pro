-keepattributes *Annotation*, InnerClasses, Signature
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class **$$serializer {
    *;
}
-keep @kotlinx.serialization.Serializable class ** { *; }
-keep class com.quillwrite.app.data.HistoryEntity { *; }
-keep class com.quillwrite.app.data.HistoryDao { *; }
-keep class com.quillwrite.app.data.HistoryDatabase { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}
