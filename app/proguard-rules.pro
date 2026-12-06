# Keep data classes used with Gson reflection-based (de)serialization.
-keep class com.uk04explore.app.data.remote.dto.** { *; }
-keepattributes Signature
-keepattributes *Annotation*

# Firebase / WorkManager workers are instantiated by reflection
-keep class com.uk04explore.app.push.** { *; }
