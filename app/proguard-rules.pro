# Selif — ProGuard Rules
# Add project specific ProGuard rules here

# Keep DataStore
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}

# Keep Room entities
-keep class com.suraj.selif.data.local.entity.** { *; }

# Keep network models for serialization
-keep class com.suraj.selif.network.ytmusic.model.** { *; }
-keep class com.suraj.selif.network.spotify.model.** { *; }

# Keep MediaSession callbacks
-keep class com.suraj.selif.playback.MusicService { *; }

# Kotlin Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *; }

# Retrofit
-keepattributes Signature
-keepattributes Exceptions
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**

# Coroutines
-dontwarn kotlinx.coroutines.**
