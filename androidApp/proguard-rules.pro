# Keep OpenGL ES renderer implementations invoked on GL thread
-keep class * implements android.opengl.GLSurfaceView$Renderer { *; }

# Keep kotlinx.serialization runtime & generated serializers referenced reflectively
-keepattributes *Annotation*,InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keep,includedescriptorclasses class com.dirzaaulia.countries.**$$serializer { *; }
-keepclassmembers class com.dirzaaulia.countries.** {
    *** Companion;
}
-keepclasseswithmembers class com.dirzaaulia.countries.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep Play Feature Delivery reflection / SplitCompat hooks
-keep class com.google.android.play.core.** { *; }
-dontwarn com.google.android.play.core.**
