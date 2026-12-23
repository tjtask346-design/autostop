# Shizuku API সম্পূর্ণভাবে রাখা (রিফ্লেকশন ও প্রসেস কলের জন্য)
-keep class rikka.shizuku.** { *; }
-keep class moe.shizuku.** { *; }
-keep class dev.rikka.shizuku.** { *; }

# Shizuku.newProcess() রিফ্লেকশনের মাধ্যমে কল হয় — R8 যেন না মুছে
-keep class rikka.shizuku.Shizuku {
    private static rikka.shizuku.ShizukuRemoteProcess newProcess(java.lang.String[], java.lang.String[], java.lang.String);
}
-keep class rikka.shizuku.ShizukuRemoteProcess { *; }

# AutoStop-এর সব ক্লাস রাখা (নিরাপত্তার জন্য)
-keep class com.autostop.remote.** { *; }
