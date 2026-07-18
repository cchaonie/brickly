# Proguard rules for Brickly
-keepattributes *Annotation*
-keep class com.brickly.** { *; }

# Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }

# Filament
-keep class com.google.android.filament.** { *; }
