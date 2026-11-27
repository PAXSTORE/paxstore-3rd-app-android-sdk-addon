# Add project specific ProGuard rules here.
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.

# keep the demo service which is started by the SDK with explicit action
-keep class com.pax.android.custom.demoapp.UploadLogcatService { *; }
