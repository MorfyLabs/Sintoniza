# Sintoniza: regras de seguranca para o build otimizado
-keep class com.morfy3d.sintoniza.playback.** { *; }
-keep class androidx.media3.session.** { *; }
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn okhttp3.internal.platform.**
