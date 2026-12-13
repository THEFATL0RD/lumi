# Keep LUMI model/enum classes used in DataStore or serialization safe if minified
-keepclassmembers class * extends java.lang.Enum {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
