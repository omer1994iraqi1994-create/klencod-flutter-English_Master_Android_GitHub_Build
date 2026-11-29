# Add project specific ProGuard rules here.
# Preserve Firestore data models and Room entities for release builds.
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class * {
    @androidx.annotation.Keep <fields>;
    @androidx.annotation.Keep <methods>;
}
-keep @androidx.annotation.Keep class * { *; }
-keep class com.example.data.firebase.** { *; }
-keep class com.example.data.local.** { *; }
