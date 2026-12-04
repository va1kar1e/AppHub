# Credential Manager / Google Sign-in: provider ถูกโหลดผ่าน reflection ตามชื่อคลาส R8 จึงต้องไม่ลบหรือเปลี่ยนชื่อ
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-keep class androidx.credentials.playservices.** { *; }
-dontwarn androidx.credentials.**
