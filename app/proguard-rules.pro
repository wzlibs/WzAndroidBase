# WzBaseProject release R8 rules.
# Keep source file names and line numbers for readable stack traces.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# kotlinx.serialization — keep @Serializable classes and serializers.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.wz.base.**$$serializer { *; }
-keepclassmembers class com.wz.base.** { *** Companion; }
-keepclasseswithmembers class com.wz.base.** { kotlinx.serialization.KSerializer serializer(...); }

# Retrofit
-dontwarn retrofit2.**
-keepattributes Signature, Exceptions
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**

# Hilt / Dagger (rules come from the library; keep transitive for safety)
-dontwarn dagger.hilt.**

# adflow / AdMob / billing_library keep rules are declared via consumer rules in those AARs.
