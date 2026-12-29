# SONORA ProGuard rules
-keepattributes *Annotation*
-keepclassmembers class * extends androidx.room.RoomDatabase {
    <init>();
}
-keep class androidx.media3.** { *; }
