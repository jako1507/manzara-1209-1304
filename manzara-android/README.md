# Manzara — Android fon rasmlari ilovasi

Manzara Studio tomonidan generatsiya qilingan to'liq Android Studio loyihasi.
Barcha 16 ta fon rasmi (1080x2400, JPG) va ikonkalar loyiha ichida — ilova INTERNETSIZ ishlaydi.

## Xususiyatlar
- 16 ta professional fon rasmi, Gradient, Minimal, Geometrik, Topografik, Kosmos, To’lqin kategoriyalari
- Qidiruv, kategoriyalar, sevimlilar (qurilmada saqlanadi)
- Fonni bosh ekran / qulf ekrani / ikkalasiga o'rnatish (WallpaperManager)
- Rasmni galereyaga saqlash (MediaStore, Android 10+)
- Tun/kun mavzusi, 2 yoki 3 ustunli grid
- Adaptive launcher ikonkalari (barcha zichliklar uchun)

## Talablar
- Android Studio Hedgehog (2023.1) yoki yangiroq
- JDK 17 (Android Studio ichida keladi)
- Birinchi Gradle sync uchun internet
- Qurilma: Android 10 (API 29) va undan yuqori

## APK yig'ish (Android Studio)
1. ZIP'ni oching (extract qiling).
2. Android Studio: File -> Open -> "manzara-android" papkasini tanlang.
3. Gradle Sync tugashini kuting (SDK 34 so'ralsa — qabul qiling).
4. Build -> Build App Bundle(s) / APK(s) -> Build APK(s).
5. Tayyor APK: app/build/outputs/apk/debug/app-debug.apk
6. APK'ni telefonga o'tkazing va o'rnating ("Noma'lum manbalar"ga ruxsat so'raladi).

## Terminal orqali yig'ish
Loyihada gradle wrapper jar ataylab yo'q (binar fayl). Bir marta:
    gradle wrapper --gradle-version 8.7
Keyin:
    ./gradlew assembleDebug
Android Studio esa wrapper properties'dan foydalanib o'zi sync qiladi.

## Release (Play Market)
Build -> Generate Signed Bundle / APK -> yangi keystore yarating -> release.
Paket nomi: com.manzara.app

## Arxitektura
- MainActivity.java — WebView + JavascriptInterface ("Android" ko'prigi)
- assets/index.html — butun UI (offline, vanilla JS)
- assets/wallpapers/ — JPG fonlar
- Ko'prik metodlari: setWallpaper(path, target), saveImage(path, nom), toast(msg), setBars(rang, yorug')

## Ruxsatlar
Faqat android.permission.SET_WALLPAPER. Galereyaga saqlash MediaStore orqali
(Android 10+ scoped storage) — xotira ruxsati talab qilinmaydi.

## Rasmlar litsenziyasi
Barcha fon rasmlari va ikonkalar procedural generatsiya qilingan —
ularni ilovangizda erkin ishlatishingiz mumkin.

Manzara Studio · 2026
