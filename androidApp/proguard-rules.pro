# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile
# Keep file names and line numbers so Crashlytics stack traces stay readable;
# the Crashlytics Gradle plugin uploads the mapping file to de-obfuscate class and method names.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# kotlinx-datetime's TimeZone.toString() uses java.time.zone.ZoneRulesProvider, which Android doesn't have.
# The app only uses TimeZone.id, so this code never runs; never turn a TimeZone into text on Android.
-dontwarn java.time.zone.ZoneRulesProvider
