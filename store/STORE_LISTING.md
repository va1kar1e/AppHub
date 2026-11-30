# AppHub — ข้อมูล Store Listing สำหรับ Closed Testing

Package: `com.siwanonts.apphub` · เวอร์ชัน 0.1.0 (versionCode 1)
ไฟล์ที่ใช้อัปโหลด: `app/build/outputs/bundle/release/app-release.aab`

## 1. รายละเอียดหลัก (Main store listing)

### ภาษาไทย (th) — ภาษาเริ่มต้น

**ชื่อแอป (≤30):** `AppHub`

**คำอธิบายสั้น (≤80):**
```
รวมลิงก์แอปที่คุณทำไว้ในที่เดียว กดแล้วไปติดตั้งที่ Play Store ได้ทันที
```

**คำอธิบายเต็ม (≤4000):**
```
AppHub คือร้านแอปส่วนตัวสำหรับคนที่มีแอปหลายตัวใน Closed Testing หรือแอปที่ทำใช้เอง ไม่ต้องจำลิงก์ ไม่ต้องไล่ค้นหาใน Play Store อีกต่อไป

เก็บรายการแอปของคุณไว้ในที่เดียว แล้วกดเพื่อไปยังหน้า Play Store หรือหน้าเข้าร่วม Closed Testing ของแอปนั้น ติดตั้งและอัปเดตผ่าน Play Store ตามปกติ

ฟีเจอร์
• รวมแอปไว้ในรายการเดียว พร้อมช่องค้นหา
• เปิดหน้า Play Store หรือหน้า Closed Testing ของแต่ละแอปได้ในแตะเดียว
• แสดงสถานะ "ติดตั้งแล้ว" หรือ "ยังไม่ติดตั้ง" และมีปุ่มเปิดแอปที่ติดตั้งแล้ว
• เพิ่มแอปง่าย ๆ ด้วยการแชร์ลิงก์จาก Play Store มาที่ AppHub ระบบดึง package name ให้อัตโนมัติ
• แก้ไขหรือลบรายการได้ พร้อมปุ่มเลิกทำ
• ตั้งลิงก์กำหนดเองได้ในกรณีที่แอปไม่ได้อยู่บน Play Store
• Sync รายการข้ามเครื่องด้วยบัญชี Google (ไม่บังคับ) ใช้งานแบบไม่ล็อกอินก็ได้ ข้อมูลจะเก็บในเครื่อง
• สำรองและนำเข้ารายการด้วยไฟล์ JSON

หมายเหตุ
• AppHub ไม่ได้ติดตั้งแอปให้เอง การติดตั้งทั้งหมดทำผ่าน Google Play
• ถ้าเปิดใช้ sync ข้อมูลที่เก็บมีเพียงรายการแอปที่คุณเพิ่มเอง (ชื่อ, package name, โน้ต, ประเภทลิงก์) และบัญชี Google ที่ใช้ล็อกอิน
• ลิงก์ Closed Testing ใช้ได้เฉพาะบัญชีที่ได้รับเชิญเป็นผู้ทดสอบของแอปนั้นเท่านั้น
```

### English (en-US)

**App name (≤30):** `AppHub`

**Short description (≤80):**
```
Your personal app shelf: keep your own apps in one list, install via Play Store.
```

**Full description (≤4000):**
```
AppHub is a personal app shelf for people who build many apps and keep them in Closed Testing. No more hunting for opt-in links or searching the Play Store.

Keep your apps in one list and tap to open each app's Play Store page or its Closed Testing opt-in page. Installs and updates still go through Google Play as usual.

Features
• All your apps in one searchable list
• One tap to the Play Store page or the Closed Testing opt-in page
• Shows whether each app is installed, with an Open button for installed apps
• Add apps by sharing a link from the Play Store to AppHub; the package name is filled in for you
• Edit or delete entries, with Undo
• Custom links for apps that are not on the Play Store
• Optional sync across devices with your Google account; works without signing in too, in which case data stays on the device
• Back up and restore your list as a JSON file

Notes
• AppHub does not install apps itself. All installs go through Google Play.
• If you turn on sync, the only data stored is the app entries you added (name, package name, note, link type) and the Google account used to sign in.
• Closed Testing links only work for accounts that were invited as testers of that app.
```

## 2. Release notes (Closed Testing, ≤500 ตัวอักษรต่อภาษา)

รูปแบบสำหรับวางในช่อง "Release notes" ของ Play Console:
```
<th-TH>
เวอร์ชันแรกสำหรับทดสอบ
• รวมแอปของคุณไว้ในรายการเดียว ค้นหาได้
• กดเพื่อเปิดหน้า Play Store หรือหน้า Closed Testing ของแอป
• เพิ่มแอปด้วยการแชร์ลิงก์จาก Play Store
• Sync ข้ามเครื่องด้วยบัญชี Google (ไม่บังคับ)
• สำรอง/นำเข้ารายการด้วยไฟล์ JSON

ช่วยทดสอบ: ล็อกอิน Google แล้วเพิ่ม/ลบแอป ดูว่ารายการตรงกันทุกเครื่อง และแจ้งปัญหาที่พบ
</th-TH>
<en-US>
First test version
• Keep your apps in one searchable list
• Tap to open an app's Play Store or Closed Testing page
• Add apps by sharing a link from the Play Store
• Optional sync across devices with your Google account
• Back up / restore your list as JSON

Please test: sign in with Google, add and delete apps, check the list matches on every device, and report any problem you find.
</en-US>
```

## 3. ไฟล์รูปที่เตรียมไว้ (`store/assets/`)

| ช่อง Play Console | ไฟล์ | ขนาด | หมายเหตุ |
|---|---|---|---|
| App icon | `icon-512.png` | 512×512 | สี่เหลี่ยมเต็มพื้น Play ครอบมุมโค้งเอง |
| Feature graphic | `feature-graphic-1024x500.png` | 1024×500 | ไม่มีช่องโปร่งใส |
| Phone screenshots | `phone-01-list.png` … `phone-04-edit.png` | 1080×1920 | 4 รูป (ขั้นต่ำ 2) |

ไอคอนในแอป (adaptive + monochrome) ถูกใส่ในโปรเจกต์แล้ว (`app/src/main/res/`) และรวมอยู่ใน AAB ล่าสุด
ภาพหน้าจอใช้รายการตัวอย่าง (ชื่อและ package สมมติ ยกเว้น LookCam และ AppHub) ที่ลบออกจากบัญชีแล้ว
แถบสถานะของภาพหน้าจอมาจากเครื่อง Pixel จริง (มีไอคอนแจ้งเตือนและนาฬิกา) ถ้าไม่ต้องการ ให้ถ่ายใหม่ตอนปิดการแจ้งเตือน

## 4. ข้อมูลที่ Play Console จะถาม

| หัวข้อ | ค่าที่แนะนำ |
|---|---|
| ประเภท | แอป (App) · ฟรี · หมวด "เครื่องมือ" (Tools) หรือ "ประสิทธิภาพการทำงาน" |
| โฆษณา | ไม่มีโฆษณา |
| กลุ่มเป้าหมาย | 18 ปีขึ้นไป ไม่ใช่แอปสำหรับเด็ก |
| การจัดระดับเนื้อหา | ตอบแบบสอบถาม: ไม่มีความรุนแรง/เนื้อหาผู้ใหญ่/การพนัน/ผู้ใช้สร้างเนื้อหาแชร์ให้ผู้อื่น |
| อีเมลติดต่อ | ใส่อีเมลที่คุณต้องการเปิดเผยต่อสาธารณะ (ไม่ได้ใส่ให้ในเอกสารนี้) |
| Privacy policy URL | **ต้องมี** เพราะแอปใช้ Google Sign-in ดูร่างหัวข้อในข้อ 6 |
| Data safety | ดูข้อ 5 |
| สิทธิ์ที่แอปขอ | `INTERNET`, `ACCESS_NETWORK_STATE` และ `<queries>` (ตรวจว่าแอปติดตั้งแล้วหรือยัง) ไม่ใช้ `QUERY_ALL_PACKAGES` |

## 5. Data safety (ร่างคำตอบ — ตรวจให้ตรงกับพฤติกรรมจริงก่อนส่ง)

เมื่อล็อกอิน sync ข้อมูลจะถูกส่งไป Firebase (Google) และถ้าไม่ล็อกอินจะไม่มีการส่งข้อมูลออกจากเครื่อง

| ข้อมูล | เก็บหรือไม่ | แชร์กับบุคคลที่สาม | วัตถุประสงค์ |
|---|---|---|---|
| อีเมล / ไอดีผู้ใช้ (บัญชี Google) | เก็บ (เมื่อล็อกอิน) | ไม่แชร์ (Firebase เป็นผู้ประมวลผลแทนคุณ) | ฟังก์ชันของแอป, การจัดการบัญชี |
| เนื้อหาที่ผู้ใช้สร้าง (ชื่อแอป, package, โน้ต) | เก็บ (เมื่อล็อกอิน) | ไม่แชร์ | ฟังก์ชันของแอป (sync) |
| ตำแหน่ง, รายชื่อติดต่อ, ไฟล์, การเงิน, สุขภาพ | ไม่เก็บ | — | — |

- การเข้ารหัสระหว่างส่ง: ใช่ (HTTPS)
- ผู้ใช้ขอลบข้อมูลได้: ลบรายการได้ในแอป และมีเมนู ⋮ → "ลบบัญชีและข้อมูล sync" (ลบข้อมูลบน cloud และบัญชี Firebase) ส่วนช่อง "URL สำหรับขอลบบัญชี" ของ Play Console ต้องมีหน้าเว็บอธิบายขั้นตอนเดียวกัน

## 6. ร่างหัวข้อ Privacy policy (ต้องมี URL สาธารณะ)

1. ข้อมูลที่เก็บ: บัญชี Google (อีเมล, ไอดี) เมื่อเลือกล็อกอิน และรายการแอปที่คุณเพิ่มเอง
2. วัตถุประสงค์: ซิงก์รายการระหว่างเครื่องของคุณเท่านั้น ไม่ใช้โฆษณา ไม่ขายข้อมูล
3. ที่เก็บ: Google Firebase (Authentication, Firestore) โดยข้อมูลของแต่ละผู้ใช้แยกกัน และมีสิทธิ์อ่าน/เขียนเฉพาะเจ้าของบัญชี
4. ถ้าไม่ล็อกอิน: ข้อมูลอยู่ในเครื่องเท่านั้น
5. การลบข้อมูล: ลบรายการในแอป หรือแจ้งขอลบบัญชีที่อีเมลติดต่อ
6. ช่องทางติดต่อ: (ใส่อีเมลของคุณ)

## 7. สิ่งที่ยังขาดหรือควรตรวจก่อนส่งรีวิว

1. **Privacy policy URL**: ต้องมีที่อยู่เว็บสาธารณะ ผมยังไม่ได้สร้างหรือเผยแพร่ให้ เพราะต้องใช้อีเมลติดต่อและที่เก็บเว็บของคุณ
2. **ทางลบบัญชี**: ในแอปมีแล้ว (เมนู ⋮ → "ลบบัญชีและข้อมูล sync") แต่ Play น่าจะขอลิงก์เว็บสำหรับขอลบบัญชีด้วย (ผมไม่ได้เช็กข้อความนโยบายล่าสุด) ให้ใส่ในหน้า privacy policy ว่าลบได้ที่ไหน
3. **เงื่อนไข Closed Testing ของบัญชีนักพัฒนา**: บัญชีส่วนตัวที่สร้างใหม่อาจต้องมีผู้ทดสอบขั้นต่ำและทดสอบต่อเนื่องเป็นเวลาหนึ่งก่อนขึ้น Production (จากความจำของผม ไม่ได้ยืนยัน) ดูที่หน้า Closed testing ใน Play Console ของคุณ
4. **SHA-1 ของ App signing key**: หลังอัปโหลดครั้งแรก เอาไปเพิ่มใน Firebase ไม่งั้นล็อกอิน sync จะใช้ไม่ได้บนเวอร์ชันจาก Play
5. **versionCode**: ตอนนี้ 1 ถ้าอัปโหลดซ้ำต้องเพิ่มก่อน build
6. **แอปเป็นของนักพัฒนาเดียวกัน**: ชื่อ AppHub อาจซ้ำกับแอปอื่นบน Play ตรวจชื่อก่อนยืนยัน
