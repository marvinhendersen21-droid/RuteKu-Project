# RuteKu

RuteKu adalah aplikasi mobile transportasi publik berbasis Android yang membantu pengguna mencari rute perjalanan dengan lebih mudah, informatif, dan praktis. Aplikasi ini menyediakan fitur pencarian rute, peta, halte/stasiun terdekat, rute favorit, komunitas pengguna, berita transportasi, tips perjalanan, serta profil user.

Project ini dibuat menggunakan **Android Studio Kotlin** untuk aplikasi mobile dan **PHP Native + MySQL** sebagai backend API. Google Maps SDK digunakan untuk menampilkan peta, marker lokasi, dan visualisasi rute.

---

## Deskripsi Project

RuteKu dirancang untuk membantu pengguna transportasi umum menemukan rute perjalanan berdasarkan data halte, stasiun, jalur transportasi, urutan pemberhentian, transfer antar moda, dan titik polyline rute.

Aplikasi ini tidak hanya menampilkan rute, tetapi juga menyediakan fitur komunitas agar pengguna dapat berbagi informasi, laporan, dan pengalaman terkait transportasi publik.

Google Maps digunakan sebagai media visualisasi peta, sedangkan data rute berasal dari database yang dikelola melalui backend API.

---

## Teknologi yang Digunakan

### Mobile App

- Android Studio
- Kotlin
- XML Layout
- Retrofit
- Google Maps SDK
- Google Play Services Location
- Material Design Components
- SharedPreferences untuk session user

### Backend API

- PHP Native
- MySQL
- XAMPP
- REST API
- JSON Response

---

## Fitur Utama

### 1. Autentikasi User

- Register akun
- Login akun
- Logout akun
- Session login user

### 2. Halaman Home

- Ucapan real-time berdasarkan waktu
- Nama depan user berdasarkan data login
- Card pencarian rute
- Quick access
- Rute populer
- Halte/stasiun terdekat
- Preview komunitas
- Berita transportasi
- Tips perjalanan

### 3. Pencarian Rute

- Input lokasi awal dan tujuan
- Menampilkan hasil rute dari database
- Menampilkan estimasi waktu perjalanan
- Menampilkan jumlah transit
- Menampilkan detail langkah perjalanan
- Menampilkan marker halte/stasiun
- Menampilkan polyline rute pada Google Maps

### 4. Rute Favorit

- Menambahkan rute ke favorit
- Menampilkan daftar rute favorit user
- Menghapus rute favorit

### 5. Komunitas

- Membuat postingan komunitas
- Upload gambar postingan
- Like postingan
- Komentar postingan
- Hapus komentar milik sendiri
- Share postingan
- Menampilkan postingan terbaru di halaman Home

### 6. Profil User

- Menampilkan nama dan email user
- Menampilkan jumlah laporan aktif
- Menampilkan total like yang diperoleh user
- Menampilkan skor kontributor
- Edit profil
- Ganti password
- Logout

---

## Struktur Folder Project

```text
RuteKu-Project/
├── RuteKu/
│   └── Project Android Studio
│
├── ruteku-api/
│   └── Backend PHP API
│
└── README.md
```

---

## Cara Menjalankan Backend API

### 1. Install XAMPP

Pastikan XAMPP sudah terinstall di laptop atau komputer.

Jalankan service berikut melalui XAMPP Control Panel:

- Apache
- MySQL

---

### 2. Masukkan Folder API ke XAMPP

Copy folder berikut:

```text
ruteku-api
```

ke dalam folder:

```text
C:\xampp\htdocs
```

Sehingga path menjadi:

```text
C:\xampp\htdocs\ruteku-api
```

---

### 3. Import Database

1. Buka browser.
2. Masuk ke phpMyAdmin:

```text
http://localhost/phpmyadmin
```

3. Buat database baru dengan nama:

```text
ruteku_db
```

4. Import file SQL database jika tersedia.
5. Pastikan database berhasil masuk dan tabel sudah tersedia.

---

### 4. Konfigurasi Database API

Buka file:

```text
ruteku-api/config/database.php
```

Contoh konfigurasi database:

```php
<?php

$host = "localhost";
$db_name = "ruteku_db";
$username = "root";
$password = "";

try {
    $conn = new PDO("mysql:host=$host;dbname=$db_name;charset=utf8", $username, $password);
    $conn->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
} catch (PDOException $e) {
    echo json_encode([
        "success" => false,
        "message" => "Koneksi database gagal",
        "error" => $e->getMessage()
    ]);
}

?>
```

Untuk XAMPP default:

```text
Username: root
Password: kosong
```

---

### 5. Test API

Buka browser dan akses:

```text
http://localhost/ruteku-api/test_connection.php
```

Jika API berjalan, maka backend sudah siap digunakan.

---

## Cara Menjalankan Android App

### 1. Buka Project di Android Studio

Buka folder project Android:

```text
android-app
```

atau jika folder masih bernama `RuteKu`, buka folder tersebut melalui Android Studio.

---

### 2. Sync Gradle

Setelah project terbuka, klik:

```text
Sync Now
```

Atau pilih menu:

```text
File > Sync Project with Gradle Files
```

---

### 3. Pastikan Dependency Sudah Ada

Di file:

```text
app/build.gradle.kts
```

pastikan dependency utama tersedia, misalnya:

```kotlin
implementation("com.squareup.retrofit2:retrofit:2.9.0")
implementation("com.squareup.retrofit2:converter-gson:2.9.0")
implementation("com.google.android.gms:play-services-maps:18.2.0")
implementation("com.google.android.gms:play-services-location:21.3.0")
implementation("com.google.android.material:material:1.12.0")
```

Versi dependency dapat menyesuaikan dengan project masing-masing.

---

## Konfigurasi IP Server API

Agar aplikasi Android dapat terhubung ke backend API, base URL harus disesuaikan.

Buka file:

```text
app/src/main/java/com/example/ruteku/data/api/ApiClient.kt
```

Contoh isi `ApiClient.kt`:

```kotlin
package com.example.ruteku.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    private const val BASE_URL = "http://192.168.1.10/ruteku-api/"

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
```

---

### Jika Menggunakan Emulator Android Studio

Gunakan IP khusus emulator:

```text
http://10.0.2.2/ruteku-api/
```

Contoh:

```kotlin
private const val BASE_URL = "http://10.0.2.2/ruteku-api/"
```

---

### Jika Menggunakan HP Fisik

Pastikan HP dan laptop berada di jaringan WiFi yang sama.

Cari IP laptop dengan cara:

1. Buka Command Prompt.
2. Jalankan:

```bash
ipconfig
```

3. Cari bagian:

```text
Wireless LAN adapter Wi-Fi
IPv4 Address
```

Contoh:

```text
IPv4 Address . . . . . . . . . . : 192.168.1.10
```

Maka base URL di Android menjadi:

```kotlin
private const val BASE_URL = "http://192.168.1.10/ruteku-api/"
```

Jika IP laptop berubah, ubah juga `BASE_URL` di `ApiClient.kt`.

---

### Catatan Penting Tentang Localhost

Jika menggunakan HP fisik, jangan gunakan:

```text
http://localhost/ruteku-api/
```

Karena `localhost` di HP berarti HP itu sendiri, bukan laptop.

Gunakan IP laptop, contohnya:

```text
http://192.168.1.10/ruteku-api/
```

---

## Konfigurasi Google Maps API

Aplikasi RuteKu menggunakan Google Maps SDK untuk menampilkan peta, marker, dan polyline rute.

### 1. Membuat API Key

1. Buka Google Cloud Console.
2. Buat project baru atau gunakan project yang sudah ada.
3. Aktifkan API berikut:

```text
Maps SDK for Android
```

Jika diperlukan, aktifkan juga:

```text
Places API
Geocoding API
Directions API
```

Namun untuk project ini, minimal yang dibutuhkan adalah:

```text
Maps SDK for Android
```

---

### 2. Masukkan API Key ke AndroidManifest.xml

Buka file:

```text
app/src/main/AndroidManifest.xml
```

Tambahkan di dalam tag `<application>`:

```xml
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="ISI_API_KEY_GOOGLE_MAPS_KAMU" />
```

Contoh:

```xml
<application
    android:allowBackup="true"
    android:icon="@mipmap/ic_launcher"
    android:label="RuteKu"
    android:roundIcon="@mipmap/ic_launcher_round"
    android:supportsRtl="true"
    android:theme="@style/Theme.RuteKu"
    android:usesCleartextTraffic="true">

    <meta-data
        android:name="com.google.android.geo.API_KEY"
        android:value="ISI_API_KEY_GOOGLE_MAPS_KAMU" />

</application>
```

---

### 3. Tambahkan Permission Internet dan Lokasi

Di `AndroidManifest.xml`, tambahkan di atas tag `<application>`:

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
```

Karena backend masih menggunakan HTTP lokal, pastikan di tag `<application>` terdapat:

```xml
android:usesCleartextTraffic="true"
```

---

### 4. Membatasi API Key

Agar API Key lebih aman, atur restriction di Google Cloud Console:

```text
Application restrictions: Android apps
API restrictions: Maps SDK for Android
```

Untuk Android app restriction, isi:

```text
Package name: com.example.ruteku
SHA-1 certificate fingerprint: SHA-1 dari debug/release key
```

Untuk melihat SHA-1, jalankan di terminal Android Studio:

```bash
gradlew signingReport
```

Cari bagian:

```text
Variant: debug
SHA1: ...
```

---

## Contoh AndroidManifest.xml

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
    <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />

    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="RuteKu"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.RuteKu"
        android:usesCleartextTraffic="true">

        <meta-data
            android:name="com.google.android.geo.API_KEY"
            android:value="ISI_API_KEY_GOOGLE_MAPS_KAMU" />

        <activity
            android:name=".SplashActivity"
            android:exported="true">

            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>

        </activity>

        <activity
            android:name=".ui.auth.LoginActivity"
            android:exported="false" />

        <activity
            android:name=".ui.auth.RegisterActivity"
            android:exported="false" />

        <activity
            android:name=".MainActivity"
            android:exported="false" />

    </application>

</manifest>
```

---

## Cara Menjalankan Project Secara Singkat

### Backend

1. Jalankan Apache dan MySQL di XAMPP.
2. Copy folder `ruteku-api` ke `C:\xampp\htdocs`.
3. Buat database `ruteku_db` di phpMyAdmin.
4. Import database.
5. Test API melalui browser.

### Android

1. Buka project Android di Android Studio.
2. Sync Gradle.
3. Atur `BASE_URL` di `ApiClient.kt`.
4. Masukkan Google Maps API Key di `AndroidManifest.xml`.
5. Jalankan aplikasi di emulator atau HP Android.

---

## Contoh Data Demo

Contoh pencarian rute yang dapat digunakan untuk demo:

```text
Stasiun Bogor → Halte Monas
```

Alur rute:

1. Naik KRL Bogor Line arah Jakarta Kota dari Stasiun Bogor.
2. Turun di Stasiun Sudirman.
3. Jalan kaki dari Stasiun Sudirman ke Halte Tosari.
4. Naik TransJakarta Koridor 1 arah Kota.
5. Turun di Halte Monas.

Contoh rute balik:

```text
Halte Monas → Stasiun Bogor
```

Alur rute:

1. Naik TransJakarta Koridor 1 arah Blok M dari Halte Monas.
2. Turun di Halte Tosari.
3. Jalan kaki dari Halte Tosari ke Stasiun Sudirman.
4. Naik KRL Bogor Line arah Bogor.
5. Turun di Stasiun Bogor.

---

## Troubleshooting

### API Tidak Terhubung dari HP

Pastikan:

1. HP dan laptop berada di jaringan WiFi yang sama.
2. `BASE_URL` menggunakan IP laptop, bukan `localhost`.
3. Apache dan MySQL di XAMPP aktif.
4. Firewall tidak memblokir Apache.
5. Folder `ruteku-api` berada di `C:\xampp\htdocs`.

---

### Peta Tidak Muncul

Pastikan:

1. API Key Google Maps sudah benar.
2. Maps SDK for Android sudah aktif.
3. API Key sudah dimasukkan ke `AndroidManifest.xml`.
4. Permission `INTERNET` sudah ada.
5. Package name dan SHA-1 sudah sesuai jika API key dibatasi.

---

### Gambar Komunitas Tidak Muncul

Pastikan:

1. Folder upload tersedia di `ruteku-api/uploads/community`.
2. Path gambar yang dikirim API sudah benar.
3. HP bisa mengakses IP server backend.

---

### Login/Register Gagal

Pastikan:

1. Database sudah diimport.
2. Nama database sesuai dengan `config/database.php`.
3. Apache dan MySQL aktif.
4. `BASE_URL` Android sudah sesuai.
5. API bisa diakses melalui browser.

---

## Developer

Project ini dibuat untuk tugas kuliah jurusan Sistem Informasi dengan fokus pada pengembangan aplikasi transportasi publik berbasis mobile, backend API, database, dan integrasi Google Maps.

```text
Nama Project: RuteKu
Kategori: Transportasi Publik
Platform: Android
Backend: PHP Native + MySQL
```

---

## License

Project ini dibuat untuk kebutuhan pembelajaran dan tugas kuliah.
