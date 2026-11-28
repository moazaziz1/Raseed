# ======== BalanceX ProGuard Rules ========

# ---- Keep line numbers for debugging ----
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ---- Room Database ----
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao class *
-keepclassmembers class * extends androidx.room.RoomDatabase {
    public static ** getInstance(...);
}

# ---- Models ----
-keep class com.example.raseed.data.model.** { *; }

# ---- Navigation ----
-keepnames class androidx.navigation.fragment.NavHostFragment

# ---- Material Components ----
-keep class com.google.android.material.** { *; }

# ---- ZXing ----
-keep class com.google.zxing.** { *; }
-keep class com.journeyapps.** { *; }

# ---- MPAndroidChart ----
-keep class com.github.mikephil.charting.** { *; }

# ---- WorkManager ----
-keep class androidx.work.** { *; }
-keep class * extends androidx.work.Worker
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# ---- Security Crypto ----
-keep class androidx.security.crypto.** { *; }

# ---- Prevent stripping enums ----
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# ---- Keep Parcelable ----
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# ---- Keep Serializable ----
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# ---- Anti-debugging ----
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
    public static int i(...);
}

# ---- Obfuscate aggressively ----
-repackageclasses 'o'
-allowaccessmodification
-optimizationpasses 5