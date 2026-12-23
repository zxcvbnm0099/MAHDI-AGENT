-dontobfuscate

# Android reads this field reflectively when restoring saved view state.
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}
