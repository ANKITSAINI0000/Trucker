# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
# ============ GENERAL ============
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes EnclosingMethod
-keepattributes InnerClasses
-keepattributes SourceFile,LineNumberTable
# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}
# Keep Parcelables
-keepclassmembers class * implements android.os.Parcelable {
    static ** CREATOR;
}
# Keep Serializable
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    !static !transient <fields>;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}
# Keep enums
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
# ============ APP MODELS ============
-keep class com.example.trucker.models.** { *; }
# ============ FIREBASE ============
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
# Firebase Auth
-keepattributes Signature
-keepattributes *Annotation*
# Firebase Firestore
-keep class com.google.firebase.firestore.** { *; }
-keep class com.google.firestore.** { *; }
# ============ GLIDE ============
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule {
    <init>(...);
}
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
    **[] $VALUES;
    public *;
}
-keep class com.bumptech.glide.load.data.ParcelFileDescriptorRewinder$InternalRewinder {
    *** rewind();
}
-dontwarn com.bumptech.glide.**
# ============ GSON ============
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn sun.misc.**
-keep class com.google.gson.** { *; }
-keep class * extends com.google.gson.TypeAdapter
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
# ============ OKHTTP ============
-dontwarn okhttp3.**
-dontwarn okio.**
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
# ============ LOTTIE ============
-dontwarn com.airbnb.lottie.**
-keep class com.airbnb.lottie.** { *; }
# ============ ZXING ============
-keep class com.google.zxing.** { *; }
-dontwarn com.google.zxing.**
# ============ ITEXT PDF ============
-keep class com.itextpdf.** { *; }
-dontwarn com.itextpdf.**
-dontwarn org.bouncycastle.**
-dontwarn org.slf4j.**
# ============ MPANDROIDCHART ============
-keep class com.github.mikephil.charting.** { *; }
-dontwarn com.github.mikephil.charting.**
# ============ SHIMMER ============
-keep class com.facebook.shimmer.** { *; }
# ============ CIRCLEIMAGEVIEW ============
-keep class de.hdodenhof.circleimageview.** { *; }
# ============ COUNTRY CODE PICKER ============
-keep class com.hbb20.** { *; }
# ============ PINVIEW ============
-keep class io.github.chaosleung.pinview.** { *; }
# ============ PERMISSIONX ============
-keep class com.guolindev.permissionx.** { *; }
# ============ REMOVE LOGGING ============
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
    public static *** w(...);
    public static *** e(...);
}
