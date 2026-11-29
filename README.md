# Multi View Browser (Android)

Starter project Android Studio berbasis Kotlin + Android WebView.

## Fitur
- Jumlah tampilan dapat diatur dari 1 sampai 16.
- URL yang sama dapat dibuka di semua tampilan.
- Pengaturan satu proxy HTTP bersama untuk seluruh WebView.
- Tombol buka semua dan muat ulang.

## Cara membuka
1. Buka repository ini melalui Android Studio (File > New > Project from Version Control), atau unduh ZIP repository.
2. Tunggu Gradle Sync selesai.
3. Pilih Build > Build Bundle(s) / APK(s) > Build APK(s).
4. APK debug biasanya berada di `app/build/outputs/apk/debug/app-debug.apk`.

## Catatan
- Repository ini berisi source project, bukan APK yang sudah dikompilasi.
- Proxy diisi sebagai `host:port`. Contoh alamat dokumentasi: `192.0.2.10:8080` (bukan proxy aktif).
- Implementasi memakai AndroidX WebKit `ProxyController`; dukungan bergantung pada versi Android System WebView/Chrome.
- Proxy hanya diterapkan pada WebView aplikasi, bukan seluruh perangkat.
- Antarmuka starter ini belum mendukung autentikasi proxy.
- Panel-panel WebView tidak terisolasi sebagai identitas jaringan terpisah; situs tertentu dapat membatasi banyak sesi.
