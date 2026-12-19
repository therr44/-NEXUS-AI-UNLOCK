# NEXUS AI UNLOCK

Android 13+ prototype with a Thai-language interface for in-app biometric confirmation, voice phrase recognition, and official recovery guidance.

## ภาษาไทย
- **ยืนยันตัวตนด้วยชีวมิติ:** ใช้ BiometricPrompt ของ Android ภายในแอป
- **ยืนยันด้วยวลีเสียง:** พูดว่า "nexus confirm access" แล้วจึงยืนยันชีวมิติอีกครั้ง
- **ผู้ช่วยแนะนำการกู้คืน:** แสดงแนวทางกู้คืนผ่านช่องทางทางการ

## ข้อจำกัดสำคัญ
แอปนี้ไม่สามารถปลดล็อกหน้าจอ Android, ข้าม PIN/Pattern/Password หรือข้าม Factory Reset Protection (FRP) ได้ การตรวจวลีเสียงใช้ระบบรู้จำคำพูด ไม่ใช่การพิสูจน์ตัวตนด้วยเสียงของเจ้าของเครื่อง

## Build
Open in Android Studio or AndroidIDE and build the `app` debug variant. GitHub Actions workflow is included in `.github/workflows/android-build.yml`.
