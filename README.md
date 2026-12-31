# Ondi (Android - Jetpack Compose)

Asisten AI minimalis bergaya editorial pastel yang dibangun dengan **Kotlin**, **Jetpack Compose**, **Room**, dan **Firebase AI Logic (Gemini)**.

## Cara Build APK Otomatis di GitHub

1. Push proyek ini ke repositori **GitHub** (menggunakan tombol GitHub di AI Studio).
2. Pastikan **`app/google-services.json`** ikut tersedia agar Firebase AI Logic aktif di APK:
   - Jika repositori **Private**, pastikan file `app/google-services.json` ada di folder `app/`.
   - Atau simpan isinya di **Settings → Secrets and variables → Actions → New repository secret** dengan nama **`GOOGLE_SERVICES_JSON`**.
3. Buka tab **Actions** di repositori GitHub Anda.
4. Workflow **Build Android APK** akan berjalan otomatis setiap ada *push* ke branch `main`/`master` (atau klik **Run workflow** untuk menjalankan manual).
5. Setelah selesai (tanda centang hijau), buka hasil run tersebut lalu unduh **Ondi-Debug-APK** pada bagian **Artifacts**.
6. Ekstrak file ZIP tersebut untuk mendapatkan `app-debug.apk` dan install di perangkat Android Anda.

## Fitur Utama

- **Home Screen** bergaya editorial pastel (tema krem, pita mint melengkung, kartu bento *Talk with Ondi*, *New chat*, *Search by image*, riwayat chat lokal, dan *floating prompt bar*).
- **Chat Streaming** multi-turn dengan dukungan lampiran gambar melalui Android Photo Picker.
- **Talk with Ondi** dengan input suara (`SpeechRecognizer`) dan balasan suara (`TextToSpeech`).
- **Search by Image** untuk analisis foto menggunakan Gemini multimodal.
- **All Chats** dengan pencarian, filter, *pin*, *rename*, dan *delete* (plus *Undo*).
- **Preferensi** melalui avatar profil untuk mengganti nama sapaan, memilih model (`Ondi 2.4`, `Ondi 2.4 Fast`, `Ondi 2.4 Vision`), dan mengaktifkan mode gelap.
