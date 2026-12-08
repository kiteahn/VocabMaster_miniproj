# ProGuard / R8 rules cho VocabMaster

# Room Database & Entities / DAOs
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep class com.vocabmaster.data.** { *; }
-keep class com.vocabmaster.core.base.** { *; }
-keep class com.vocabmaster.core.security.** { *; }
