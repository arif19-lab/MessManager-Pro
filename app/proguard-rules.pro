# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# GSON rules
-keep class com.google.gson.** { *; }
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes EnclosingMethod
-keepattributes InnerClasses

# BackupData class এবং সব entity ক্লাস রক্ষা করুন
-keep class com.example.myfirstapp.utils.BackupData { *; }
-keep class com.example.myfirstapp.data.entity.** { *; }

# আপনার মডেল ক্লাসগুলো যে প্যাকেজে আছে সেটি উল্লেখ করুন
-keepclassmembers class com.example.myfirstapp.data.entity.** {
    !static !transient <fields>;
    !private <fields>;
    !private <methods>;
    public <methods>;
    public <init>(...);
}

# ফায়ারবেস ইন্টারনাল রুলস
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**

# Firestore specific rules
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <methods>;
    @com.google.firebase.firestore.PropertyName <fields>;
}

# Keep all constructors for Firestore deserialization
-keepclassmembers class com.example.myfirstapp.data.entity.** {
    <init>();
    <init>(...);
}

# Kotlin serialization
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,RuntimeVisibleTypeAnnotations,AnnotationDefault
-keep,allowshrinking,allowoptimization class kotlin.coroutines.Continuation

# Room database
-keep class androidx.room.** { *; }
-dontwarn androidx.room.**