# ProGuard rules for VibeYouTube Player

# Keep InnerTube API models
-keep class com.vibeyoutube.player.data.** { *; }

# Keep ExoPlayer classes
-keep class com.google.android.exoplayer2.** { *; }
-keep interface com.google.android.exoplayer2.** { *; }

# Keep Coil classes
-keep class coil3.** { *; }

# Keep OkHttp classes
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
-dontwarn okhttp3.**

# Keep Kotlinx Serialization
-keep class kotlinx.serialization.** { *; }
-keep class kotlinx.coroutines.** { *; }

# Keep Room entities
-keep class com.vibeyoutube.player.db.** { *; }

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }

# Keep Lottie
-keep class com.airbnb.lottie.** { *; }

# Keep Accompanist
-keep class com.google.accompanist.** { *; }

# Optimization for Redmi Note 11
-optimizationpasses 5
-allowaccessmodification
-overloadaggressively
-repackageclasses ''
-useuniqueclassmembernames
-mergeinterfacesaggressively

# Remove logging in release
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}

# Keep Parcelable implementations
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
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