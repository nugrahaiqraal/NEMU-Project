ANALISIS KEBUTUHAN : https://drive.google.com/file/d/1Iog7O5IBvLW1LuoceWxn_uKi2c-DaJfi/view?usp=sharing

LINK NEMU UI/UX : https://www.figma.com/design/LXF1rZ4kTODsqrc0EloeDA/NEMU-UI?t=Hq2h3Yyqvk1KMqOI-0

DOKUMEN PUBLIKASI APLIKASI NEMU : https://drive.google.com/file/d/1cLd5EachGijtFZB0DoCoT3Tx-akcn_9-/view?usp=sharing

Manajemen Data : State Management Data yang sudah di-input ke dalam aplikasi akan di-render secara Real-time di halaman Beranda. Jika ada barang baru yang diunggah, feed akan langsung ter-update otomatis.

Interaksi dengan Hardware Perangkat Bergerak : Galeri (Storage Access), Notifikasi (Push Notification), Layar Sentuh (Touchscreen).
<div align="center">

<img src="docs/logo-nemu.png" alt="Logo NEMU" width="120" />

# NEMU

### Sistem Informasi Barang Hilang — *Temukan Barangmu di Kampus*

Aplikasi Android untuk melaporkan, mencari, dan mengembalikan barang hilang atau temuan di lingkungan Universitas, lengkap dengan obrolan langsung antara pemilik dan penemu.

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Bahasa](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Backend](https://img.shields.io/badge/Firebase-Auth%20%7C%20Firestore-FFCA28?logo=firebase&logoColor=black)
![minSdk](https://img.shields.io/badge/minSdk-24-blue)
![targetSdk](https://img.shields.io/badge/targetSdk-36-blue)
![Status](https://img.shields.io/badge/Status-Dalam%20Pengembangan-orange)

</div>

---

## Daftar Isi

- [Tentang Proyek](#tentang-proyek)
- [Fitur Utama](#fitur-utama)
- [Tampilan Aplikasi](#tampilan-aplikasi)
- [Teknologi](#teknologi)
- [Alur Penggunaan](#alur-penggunaan)
- [Struktur Proyek](#struktur-proyek)
- [Struktur Data Firestore](#struktur-data-firestore)
- [Instalasi dan Menjalankan](#instalasi-dan-menjalankan)
- [Aturan Keamanan Firestore](#aturan-keamanan-firestore)
- [Interaksi dengan Perangkat](#interaksi-dengan-perangkat)
- [Dokumen Pendukung](#dokumen-pendukung)
- [Rencana Pengembangan](#rencana-pengembangan)
- [Pengembang](#pengembang)

---

## Tentang Proyek

Kehilangan barang di kampus, seperti kunci, dompet, buku, atau perangkat elektronik, sering berakhir tanpa kabar karena informasi tersebar di grup chat dan papan pengumuman. **NEMU** mengumpulkan semuanya di satu tempat: mahasiswa cukup membuat laporan, dan semua pengguna dapat melihatnya secara langsung di Beranda.

Ketika ada barang yang cocok, pemilik dan penemu dapat saling menghubungi lewat obrolan di dalam aplikasi, tanpa perlu membagikan nomor pribadi.

## Fitur Utama

| Fitur | Deskripsi |
|---|---|
| **Autentikasi** | Registrasi dan login menggunakan email dan password (Firebase Authentication). |
| **Lapor Kehilangan / Temuan** | Formulir lengkap: foto, nama barang, kategori, lokasi di UNIPMA, waktu kejadian, dan deskripsi. |
| **Foto otomatis ringan** | Foto dipilih dari galeri, dikoreksi orientasinya, lalu diperkecil dan dikompres sebelum dikirim. |
| **Beranda real-time** | Laporan baru langsung muncul tanpa muat ulang, dengan sapaan sesuai waktu dan nama akun. |
| **Pencarian dan filter** | Cari berdasarkan nama, lokasi, atau kategori, serta filter status *Dicari* dan *Ditemukan*. |
| **Detail barang** | Halaman detail dengan foto, lokasi, deskripsi, dan tombol hubungi pemilik atau penemu. |
| **Obrolan per barang** | Setiap barang memiliki ruang obrolan sendiri, dengan bubble modern, jam kirim, dan penanda pesan terbaca. |
| **Notifikasi pesan baru** | Ikon lonceng menampilkan badge jumlah pesan belum dibaca dan daftar notifikasi real-time. |
| **Kelola laporan** | Menu Aktivitas untuk mengubah status laporan (*Dicari*, *Ditemukan*, *Selesai*) dan menghapus laporan yang sudah selesai. |
| **Profil** | Ringkasan akun dan statistik laporan (total, aktif, selesai), serta logout dengan konfirmasi. |
| **Tips keamanan** | Pengingat untuk tidak mentransfer uang dan memverifikasi ciri khusus barang sebelum bertemu. |

> Laporan berstatus **Selesai** otomatis disembunyikan dari Beranda, tetapi tetap tampil di Aktivitas milik pelapor sampai dihapus.

## Tampilan Aplikasi

> Letakkan tangkapan layar di folder `docs/screenshots/` lalu sesuaikan nama file di bawah.

| Splash | Login | Beranda |
|:---:|:---:|:---:|
| ![Splash](docs/screenshots/splash.png) | ![Login](docs/screenshots/login.png) | ![Beranda](docs/screenshots/home.png) |

| Lapor | Aktivitas | Chat | Profil |
|:---:|:---:|:---:|:---:|
| ![Lapor](docs/screenshots/report.png) | ![Aktivitas](docs/screenshots/activity.png) | ![Chat](docs/screenshots/chat.png) | ![Profil](docs/screenshots/profile.png) |

Desain antarmuka dirancang di Figma, tautannya ada di bagian [Dokumen Pendukung](#dokumen-pendukung).

## Teknologi

| Kategori | Teknologi |
|---|---|
| Bahasa | Kotlin |
| IDE | Android Studio |
| UI | Material Components, ConstraintLayout, RecyclerView, Fragment |
| Autentikasi | Firebase Authentication |
| Database | Cloud Firestore (real-time listener) |
| Build | Gradle Kotlin DSL, JDK 17 |
| SDK | `minSdk 24`, `targetSdk 36`, `compileSdk 36` |

Daftar dependensi lengkap ada di [`app/build.gradle.kts`](app/build.gradle.kts).

## Alur Penggunaan

```mermaid
flowchart LR
    A[Splash] --> B{Sudah login?}
    B -- Belum --> C[Login / Daftar]
    B -- Sudah --> D[Beranda]
    C --> D
    D --> E[Lihat detail barang]
    D --> F[Buat laporan]
    E --> G[Hubungi pemilik/penemu]
    G --> H[Obrolan per barang]
    H --> I[Notifikasi pesan baru]
    F --> J[Kelola di Aktivitas]
    J --> K[Tandai Selesai / Hapus]
```

## Struktur Proyek

```
NEMU/
├── app/
│   ├── google-services.json            # Konfigurasi Firebase (lihat bagian instalasi)
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/unipma/nemu/
│       │   ├── SplashActivity.kt        # Layar pembuka + pengecekan sesi login
│       │   ├── LoginActivity.kt         # Masuk akun
│       │   ├── RegisterActivity.kt      # Pendaftaran akun
│       │   ├── MainActivity.kt          # Navigasi bawah (Beranda, Lapor, Aktivitas, Profil)
│       │   ├── HomeFragment.kt          # Beranda, pencarian, filter, notifikasi lonceng
│       │   ├── ReportFragment.kt        # Formulir lapor + pemilihan foto
│       │   ├── ActivityFragment.kt      # Laporan saya dan daftar obrolan
│       │   ├── ProfileFragment.kt       # Profil, statistik, logout
│       │   ├── DetailActivity.kt        # Detail barang dan tombol hubungi
│       │   ├── ChatActivity.kt          # Ruang obrolan real-time
│       │   ├── ReportAdapter.kt         # Daftar laporan (kelola status / hapus)
│       │   ├── ChatAdapter.kt           # Bubble pesan
│       │   ├── ChatListAdapter.kt       # Daftar obrolan
│       │   ├── NotificationAdapter.kt   # Daftar notifikasi pesan baru
│       │   ├── ImageUtils.kt            # Perkecil, putar, dan kompres foto
│       │   ├── Report.kt                # Model data laporan
│       │   └── Chat.kt                  # Model data obrolan dan pesan
│       └── res/                         # Layout, drawable, ikon, tema, dan warna
├── gradle/
└── README.md
```

## Struktur Data Firestore

**`users/{uid}`**

| Field | Tipe | Keterangan |
|---|---|---|
| `nama` | string | Nama tampilan pengguna |

**`reports/{reportId}`**

| Field | Tipe | Keterangan |
|---|---|---|
| `userId` | string | UID pembuat laporan |
| `type` | string | `hilang` atau `temuan` |
| `itemName` | string | Nama barang |
| `category` | string | Elektronik, Dompet, Kunci, Buku, Lainnya |
| `location` | string | Lokasi di kampus |
| `time` | string | Waktu kejadian |
| `description` | string | Ciri khusus barang |
| `imageUrl` | string | Foto dalam Base64 (sudah dikompres) |
| `status` | string | `Dicari`, `Ditemukan`, atau `Selesai` |
| `timestamp` | timestamp | Waktu laporan dibuat (server) |

**`chats/{reportId}_{uidPenghubung}`**

| Field | Tipe | Keterangan |
|---|---|---|
| `senderId` / `receiverId` | string | Penghubung dan pemilik laporan |
| `reportId` / `itemName` | string | Barang yang dibahas |
| `lastMessage` / `lastSenderId` | string | Pesan terakhir dan pengirimnya |
| `unread` | boolean | Penanda notifikasi belum dibaca |
| `time` | number | Waktu pesan terakhir (ms) |

**`chats/{chatId}/messages/{messageId}`**

| Field | Tipe | Keterangan |
|---|---|---|
| `senderId` | string | UID pengirim |
| `text` | string | Isi pesan |
| `timestamp` | timestamp | Waktu kirim (server) |

## Instalasi dan Menjalankan

### Prasyarat

- Android Studio versi terbaru
- JDK 17
- Android SDK 34
- Perangkat atau emulator dengan Android 7.0 (API 24) ke atas
- Akun Google untuk Firebase

### Langkah-langkah

1. **Clone repositori**
   ```bash
   git clone https://github.com/nugrahaiqraal/NEMU-Project.git
   cd NEMU-Project
   ```

2. **Siapkan proyek Firebase milik Anda**
   - Buka [Firebase Console](https://console.firebase.google.com) dan buat proyek baru.
   - Tambahkan aplikasi Android dengan nama paket `com.unipma.nemu`.
   - Unduh `google-services.json` dan letakkan di folder `app/`.
   - Aktifkan **Authentication → Sign-in method → Email/Password**.
   - Buat **Firestore Database**, lalu atur aturan keamanan (lihat bagian berikut).

3. **Buka di Android Studio**, tunggu sinkronisasi Gradle selesai.

4. **Jalankan** aplikasi (`Run ▶`) di emulator atau perangkat fisik.

> **Catatan keamanan:** jangan mengunggah `google-services.json` milik proyek produksi ke repositori publik. Gunakan proyek Firebase terpisah untuk pengembangan.

## Aturan Keamanan Firestore

Untuk **pengembangan**, aturan sederhana ini cukup:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

Untuk **produksi**, batasi akses, misalnya hanya pemilik yang boleh mengubah atau menghapus laporan:

```
match /reports/{id} {
  allow read, create: if request.auth != null;
  allow update, delete: if request.auth != null
                        && resource.data.userId == request.auth.uid;
}
```

## Interaksi dengan Perangkat

- **Galeri / penyimpanan:** memilih foto barang dengan pemilih berkas sistem, tanpa izin penyimpanan khusus.
- **Layar sentuh:** seluruh navigasi, filter, dan pengelolaan laporan.
- **Data real-time:** setiap laporan dan pesan baru diperbarui otomatis di layar melalui listener Firestore.

## Dokumen Pendukung

- **Analisis Kebutuhan:** [Lihat dokumen](https://drive.google.com/file/d/1Iog7O5IBvLW1LuoceWxn_uKi2c-DaJfi/view?usp=sharing)
- **Desain UI/UX (Figma):** [Lihat desain](https://www.figma.com/design/LXF1rZ4kTODsqrc0EloeDA/NEMU-UI?t=Hq2h3Yyqvk1KMqOI-0)

## Rencana Pengembangan

- [ ] Push notification saat aplikasi tertutup (Firebase Cloud Messaging)
- [ ] Penyimpanan foto di Firebase Storage menggantikan Base64
- [ ] Mode gelap sepenuhnya
- [ ] Edit profil dan edit laporan
- [ ] Verifikasi klaim kepemilikan barang
- [ ] Pagination pada daftar laporan
- [ ] Pengujian otomatis (unit dan UI test)

## Pengembang

- GitHub: [@nugrahaiqraal](https://github.com/nugrahaiqraal)

<div align="center">

Dibuat untuk mempermudah mahasiswa menemukan kembali barangnya.

</div>
