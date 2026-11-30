# AppHub

แอป Android ที่รวมรายการแอปของคุณไว้ในที่เดียว กดแล้วไปหน้า Play Store หรือหน้า Closed Testing ของแอปนั้น
(Kotlin + Jetpack Compose, sync ผ่าน Firebase Firestore + Google Sign-in แบบไม่บังคับ)

## Build

```
./gradlew testDebugUnitTest assembleDebug
```

ใช้งานได้โดยไม่ต้องมี Firebase (เก็บในเครื่องอย่างเดียว) ถ้าต้องการ sync:

1. สร้าง Firebase project เปิด Google sign-in และ Firestore แล้ววาง `app/google-services.json`
2. ใส่ `webClientId=<Web client ID>` ใน `local.properties`
3. เพิ่ม SHA-1 ของ debug/upload/Play App signing key ใน Firebase
4. ตั้ง rules จาก `firestore.rules`

## Release

คัดลอก `keystore.properties.example` เป็น `keystore.properties` แล้วกรอกข้อมูล upload key จากนั้น `./gradlew bundleRelease`
(เปิด R8 shrink/obfuscate ไว้ เก็บ `mapping.txt` ของแต่ละเวอร์ชัน)

ไฟล์ที่ไม่เข้า repo: `keystore.properties`, `*.jks`, `*.pem`, `local.properties`, `app/google-services.json`

เอกสาร store listing และนโยบายความเป็นส่วนตัวอยู่ใน `store/`

## License

MIT — ดูไฟล์ `LICENSE`
