# นโยบายความเป็นส่วนตัวของ AppHub / AppHub Privacy Policy

ร่างสำหรับวางที่ `https://siwanont.fyi/privacy-policy?app=Apphub` — ร่างนี้เขียนตามพฤติกรรมของแอปเวอร์ชัน 0.1.0 ที่ตรวจในโค้ด ไม่ใช่คำปรึกษาทางกฎหมาย ควรให้ผู้ที่รับผิดชอบด้านกฎหมายอ่านก่อนเผยแพร่ และเปลี่ยน `[…]` ให้ตรงกับข้อมูลจริง

หมายเหตุสำหรับผู้เผยแพร่: ค่า "ผู้พัฒนา" และอีเมลด้านล่างเป็นข้อมูลที่เปิดเผยสาธารณะ ตรวจให้แน่ใจว่าต้องการใช้ค่านี้

---

## ภาษาไทย

# นโยบายความเป็นส่วนตัวของ AppHub

อัปเดตล่าสุด: 30 พฤศจิกายน 2569 (30 November 2026)

AppHub ("แอป") เป็นแอป Android ที่เก็บรายการลิงก์แอปของคุณไว้ในที่เดียว และพาคุณไปยังหน้า Google Play หรือหน้า Closed Testing ของแอปนั้น พัฒนาโดย Siwanont (ผู้พัฒนา) นโยบายนี้อธิบายว่าแอปเก็บและใช้ข้อมูลอะไรบ้าง

## 1. สรุปสั้น ๆ
- ใช้แอปได้โดยไม่ต้องล็อกอิน ข้อมูลทั้งหมดจะอยู่ในเครื่องของคุณเท่านั้น
- ถ้าคุณเลือกล็อกอินด้วย Google เพื่อ sync รายการข้ามเครื่อง รายการแอปของคุณจะถูกเก็บบนบริการคลาวด์ของ Google (Firebase)
- ไม่มีโฆษณา ไม่มีการวิเคราะห์การใช้งาน ไม่มีการขายหรือแบ่งปันข้อมูลเพื่อการตลาด
- แอปไม่ขอสิทธิ์กล้อง ไมโครโฟน ตำแหน่ง รายชื่อติดต่อ หรือไฟล์ของคุณ

## 2. ข้อมูลที่แอปจัดการ

### 2.1 รายการแอปที่คุณเพิ่มเอง (มีเสมอ)
สำหรับแต่ละรายการ: ชื่อ, package name, โน้ต, ประเภทลิงก์ (Play Store หรือ Closed Testing), ลิงก์กำหนดเอง (ถ้าใส่) และเวลาที่แก้ไขล่าสุด ข้อมูลนี้เก็บในพื้นที่เก็บข้อมูลของแอปบนเครื่องของคุณ

### 2.2 ข้อมูลเมื่อคุณล็อกอินเพื่อ sync (ไม่บังคับ)
เมื่อคุณเลือกล็อกอินด้วยบัญชี Google:
- **ข้อมูลบัญชี:** ไอดีผู้ใช้และอีเมลของบัญชี Google ที่ใช้ล็อกอิน ซึ่งจัดเก็บโดย Firebase Authentication
- **รายการแอปของคุณ:** ข้อมูลตามข้อ 2.1 จะถูกเก็บใน Cloud Firestore แยกตามบัญชีของคุณ และมีกฎความปลอดภัยให้เฉพาะเจ้าของบัญชีอ่านและเขียนได้
- **ข้อมูลทางเทคนิค:** บริการของ Google (Firebase และ Google Play services) อาจประมวลผลข้อมูลทางเทคนิค เช่น ที่อยู่ IP และข้อมูลอุปกรณ์ เพื่อให้บริการและรักษาความปลอดภัย ตามนโยบายของ Google

### 2.3 การตรวจว่าแอปติดตั้งแล้วหรือยัง
แอปตรวจบนเครื่องของคุณว่าแอปในรายการติดตั้งอยู่หรือไม่ เพื่อแสดงสถานะ "ติดตั้งแล้ว" และปุ่มเปิดแอป ผลการตรวจนี้ไม่ถูกส่งออกจากเครื่อง

### 2.4 ไฟล์สำรอง
ถ้าคุณใช้ Export JSON ไฟล์จะถูกบันทึกที่ตำแหน่งที่คุณเลือกเอง ผู้พัฒนาไม่เห็นไฟล์นี้

## 3. วัตถุประสงค์
- แสดงรายการและเปิดลิงก์ที่คุณบันทึกไว้
- ซิงก์รายการระหว่างอุปกรณ์ของคุณ เมื่อคุณเปิดใช้
- ระบุตัวตนบัญชีเพื่อให้มีสิทธิ์เข้าถึงเฉพาะข้อมูลของตัวเอง

## 4. การเปิดเผยและการแบ่งปัน
- ผู้พัฒนาไม่ขาย ให้เช่า หรือแบ่งปันข้อมูลของคุณเพื่อการตลาด
- ข้อมูลที่ sync ถูกประมวลผลโดย Google (Firebase Authentication และ Cloud Firestore) ในฐานะผู้ให้บริการ ที่จัดเก็บในภูมิภาค asia-southeast3 (กรุงเทพฯ)
- อาจเปิดเผยข้อมูลหากกฎหมายกำหนดหรือมีคำสั่งที่ชอบด้วยกฎหมาย
- ลิงก์ที่แอปเปิด (Google Play) เป็นบริการของ Google ซึ่งมีนโยบายของตนเอง

## 5. การจัดเก็บและระยะเวลา
- ข้อมูลในเครื่องอยู่จนกว่าคุณจะลบรายการหรือถอนการติดตั้งแอป
- ข้อมูลบน cloud อยู่จนกว่าคุณจะลบรายการหรือลบบัญชี sync ตามข้อ 6
- การสื่อสารกับ Firebase ใช้การเข้ารหัส (HTTPS) ระหว่างส่ง

## 6. สิทธิ์ของคุณและการลบข้อมูล / บัญชี
**ลบในแอป (แนะนำ):** เปิดแอป กดเมนู ⋮ มุมขวาบน เลือก **"ลบบัญชีและข้อมูล sync"** แล้วยืนยัน ระบบจะลบรายการแอปทั้งหมดของบัญชีบน cloud และบัญชี Firebase ของคุณอย่างถาวร (รายการในเครื่องและบัญชี Google ของคุณไม่ถูกลบ)

**ลบรายการรายตัว:** กดไอคอนแก้ไขที่รายการ แล้วเลือก "ลบ" (ถ้าล็อกอินอยู่ จะลบบน cloud ด้วย)

**ขอผ่านอีเมล:** ส่งคำขอลบบัญชีและข้อมูลมาที่ siwanont1@gmail.com โดยแจ้งอีเมลของบัญชี Google ที่ใช้ล็อกอิน เราจะดำเนินการภายใน [30] วัน

คุณยังขอเข้าถึง แก้ไข หรือสอบถามเกี่ยวกับข้อมูลของคุณได้ที่อีเมลเดียวกัน

## 7. ความปลอดภัย
ใช้บริการของ Google และกฎความปลอดภัยของ Firestore เพื่อจำกัดการเข้าถึงเฉพาะเจ้าของบัญชี อย่างไรก็ตามไม่มีวิธีส่งหรือเก็บข้อมูลบนอินเทอร์เน็ตที่ปลอดภัยสมบูรณ์ 100%

## 8. ข้อมูลของเด็ก
แอปไม่ได้จัดทำสำหรับเด็กอายุต่ำกว่า 13 ปี และไม่เก็บข้อมูลของเด็กโดยเจตนา หากพบว่ามีข้อมูลของเด็ก โปรดแจ้งเรา เราจะลบข้อมูลนั้น

## 9. การเปลี่ยนแปลงนโยบาย
หากมีการเปลี่ยนแปลงที่สำคัญ จะอัปเดตหน้านี้และวันที่ "อัปเดตล่าสุด" ด้านบน

## 10. ติดต่อ
siwanont1@gmail.com

---

## English

# AppHub Privacy Policy

Last updated: 30 November 2026

AppHub (the "App") is an Android app that keeps a list of your apps in one place and takes you to each app's Google Play page or Closed Testing page. It is developed by Siwanont (the "Developer"). This policy explains what the App collects and how it is used.

## 1. Summary
- You can use the App without signing in. In that case all data stays on your device.
- If you choose to sign in with Google to sync your list across devices, your app list is stored on Google's cloud services (Firebase).
- No ads, no analytics, no sale of data or sharing for marketing.
- The App does not request camera, microphone, location, contacts, or file permissions.

## 2. Data the App handles

### 2.1 App entries you add (always)
For each entry: name, package name, note, link type (Play Store or Closed Testing), custom link (if you set one), and last-modified time. This is stored in the App's private storage on your device.

### 2.2 Data when you sign in to sync (optional)
If you sign in with a Google account:
- **Account data:** the user ID and email of the Google account used to sign in, stored by Firebase Authentication.
- **Your app entries:** the data in 2.1 is stored in Cloud Firestore under your account, with security rules that allow only the account owner to read and write it.
- **Technical data:** Google services (Firebase and Google Play services) may process technical data such as IP address and device information to provide the service and keep it secure, under Google's policies.

### 2.3 Installed-app check
The App checks on your device whether each listed app is installed, to show "Installed" and an Open button. This result does not leave your device.

### 2.4 Backup files
If you use Export JSON, the file is saved where you choose. The Developer does not receive it.

## 3. Purposes
- Show your list and open the links you saved.
- Sync your list between your devices, if you turn sync on.
- Identify your account so you can access only your own data.

## 4. Sharing and disclosure
- The Developer does not sell or rent your data or share it for marketing.
- Synced data is processed by Google (Firebase Authentication and Cloud Firestore) as a service provider, stored in region asia-southeast3 (Bangkok).
- Data may be disclosed if required by law or a valid legal order.
- Google Play, which the App links to, is a Google service with its own policies.

## 5. Storage and retention
- Local data stays until you delete entries or uninstall the App.
- Cloud data stays until you delete entries or delete your sync account (section 6).
- Communication with Firebase is encrypted in transit (HTTPS).

## 6. Your rights, and deleting your data / account
**In the App (recommended):** open the App, tap the ⋮ menu at the top right, choose **"ลบบัญชีและข้อมูล sync" (Delete account and sync data)**, and confirm. This permanently deletes all of your app entries stored in the cloud and your Firebase account. (Entries on your device and your Google account itself are not deleted.)

**Delete one entry:** tap the edit icon on the entry and choose Delete (also deletes it in the cloud if you are signed in).

**By email:** send a request to siwanont1@gmail.com with the email of the Google account you signed in with. We will act on it within [30] days.

You may also contact us at that address to request access to or correction of your data.

## 7. Security
We rely on Google's services and Firestore security rules to restrict access to the account owner. No method of transmission or storage on the Internet is 100% secure.

## 8. Children
The App is not directed at children under 13 and does not knowingly collect their data. If you believe a child's data was provided, contact us and we will delete it.

## 9. Changes
If we make material changes we will update this page and the "Last updated" date above.

## 10. Contact
siwanont1@gmail.com
