# Add project specific ProGuard rules here.

# Keep Input Method Service and related components for release builds
-keep class com.laki.keyboard.core.LakiIME { *; }
-keep class * extends android.inputmethodservice.InputMethodService { *; }
-keepclassmembers class * extends android.inputmethodservice.InputMethodService { *; }

# Keep Method helper class
-keep class com.laki.keyboard.utils.Method { *; }