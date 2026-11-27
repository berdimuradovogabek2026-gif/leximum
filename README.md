# LEXIMUM (Android, Kotlin + Jetpack Compose)

APK olish (kompyuterda Android Studio kerak emas):
1. github.com'da akkaunt oching va yangi repozitoriy yarating.
2. Shu papkadagi BARCHA fayllarni (".github" papkasi bilan) repozitoriyga yuklang.
3. Repozitoriyda "Actions" bo'limiga kiring. "Build APK" ishga tushadi (5-10 daqiqa).
4. Tugagach, ish (run) sahifasi pastidagi "Artifacts" ichidan "LEXIMUM-apk" ni yuklab oling.
5. ZIP ichidagi app-debug.apk ni telefonga o'rnating (Noma'lum manbalardan o'rnatishga ruxsat bering).

Agar ".github/workflows/build-apk.yml" yuklanmay qolsa: GitHub'da "Add file > Create new file" ni bosing,
nom maydoniga `.github/workflows/build-apk.yml` yozing va shu fayl matnini joylang.

Android Studio'da ochish: "Open" orqali shu papkani tanlang (Gradle wrapper'ni Studio o'zi yaratadi).

Holat: kod hali kompilyatsiya qilib sinalmagan. Birinchi build xato bersa, xato matnini yuboring.
Backend, AI yordamchi, admin panel va media ijrosi ulanmagan (arxitektura tayyor: data/Architecture.kt).
