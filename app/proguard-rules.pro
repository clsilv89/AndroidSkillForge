# Default ProGuard rules for SkillForge
-keepattributes *Annotation*
-keep class * extends androidx.room.RoomDatabase
-keep @dagger.hilt.android.lifecycle.HiltViewModel class * { *; }
