# AppHub

แอป Android ที่รวมรายการแอปของคุณไว้ในที่เดียว กดแล้วไปหน้า Play Store, หน้า Closed Testing หรือหน้า Release ล่าสุดบน GitHub (สำหรับแอปที่ไม่ได้อยู่บน Play) เพื่อโหลดของแอปนั้น
(Kotlin + Jetpack Compose, sync ผ่าน Firebase Firestore + Google Sign-in แบบไม่บังคับ)

## ประเภทลิงก์

| ประเภท | กดแล้วไปที่ |
|---|---|
| Play Store | หน้าแอปใน Play Store (`market://`) |
| Closed Testing | หน้า opt-in ของ Closed testing |
| GitHub | `https://github.com/<owner>/<repo>/releases/latest` (GitHub พาไปยัง release ล่าสุด ดาวน์โหลด `.apk` ได้) |

การเพิ่มแอป GitHub: กด + เลือกชิป GitHub ใส่ package name (ใช้ตรวจว่าติดตั้งแล้วหรือยัง) และ URL ของ repo หรือแชร์ลิงก์ repo จากเบราว์เซอร์/GitHub มาที่แอปแล้วกรอก package name เพิ่ม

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

## License

MIT — ดูไฟล์ `LICENSE`
