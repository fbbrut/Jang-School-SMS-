Jang School Management System — Ready Android Package
1. Put index.html into: app/src/main/assets/index.html
2. Put MainActivity.kt and AndroidStorageBridge.kt into: app/src/main/java/com/jang/sms/
3. Enable JavaScript + DOM Storage + AndroidStorage interface in WebView.
4. Note: Geyser/web-to-APK builders only bundle HTML/URL; direct WhatsApp-style file saving requires building this Android Studio project (or using a WebView wrapper that includes the Kotlin bridge).
