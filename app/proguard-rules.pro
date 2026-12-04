# Release (R8 full mode) keep rules for Paper Clash 2.
#
# --- Firebase component discovery --------------------------------------------
# Every Firebase SDK (Analytics, Crashlytics, Messaging, Installations, …) registers
# itself through a ComponentRegistrar whose fully-qualified class name is listed in
# AndroidManifest <meta-data>. At startup FirebaseApp discovers those names and
# instantiates each registrar reflectively via its no-arg constructor.
#
# R8 "full mode" (the default since AGP 8) keeps the registrar classes (Firebase ships
# `-keep class * implements ComponentRegistrar`) but still strips their <init>() because
# nothing calls it directly. The reflective newInstance() then fails, the component is
# never registered, and the app crashes on launch with:
#   java.lang.NullPointerException: FirebaseCrashlytics component is not present
# Keeping the registrar classes whole (constructor + getComponents) fixes it for every
# Firebase SDK at once.
-keep class * implements com.google.firebase.components.ComponentRegistrar { *; }
