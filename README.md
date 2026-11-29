# KampusCare — Aplikasi Catatan Fasilitas Kampus

Proyek Ujian Tengah Semester (UTS) Mata Kuliah **Pemrograman Mobile**  
Program Studi Teknologi Informasi — UIN Antasari  
Dosen Pengampu: **Muhayat, M.IT**

---

## 1. Identitas Pengembang

- **Nama:** Ahmad Rifa'i
- **NIM:** 240104040053
- **Kelas:** TI24A *(sesuaikan di `app/src/main/res/values/strings.xml` bila berada di TI24B)*
- **Application ID:** `id.ac.uinantasari.kampuscare.ahmad`

---

## 2. Versi Alat & Konfigurasi Build

- **Bahasa:** Kotlin (Built-in Kotlin AGP 9.0.1)
- **UI Toolkit:** XML Views + Material Components (`com.google.android.material:material:1.12.0`) + ViewBinding
- **Android Gradle Plugin (AGP):** `9.0.1`
- **Gradle Wrapper:** `9.6.0`
- **JDK:** OpenJDK `21.0.10` (kompilasi target Java 17)
- **Compile / Target SDK:** `35` (`minSdk = 24`)
- **Room Database:** `2.8.4` (dengan KSP `2.3.6`, `exportSchema = true`)
- **IDE / Editor:** Visual Studio Code + Android SDK Command-Line Tools

---

## 3. Cara Menjalankan Proyek (VS Code & Terminal)

1. Pastikan **JDK 17/21** dan **Android SDK** (`ANDROID_HOME=/home/ahmad/Android/Sdk`) terpasang.
2. Pastikan file `local.properties` berisi path SDK Anda:
   ```properties
   sdk.dir=/home/ahmad/Android/Sdk
   ```
3. Build APK Debug dan jalankan Unit Test:
   ```bash
   ./gradlew test assembleDebug
   ```
4. Hubungkan perangkat Android (USB Debugging aktif), lalu pasang APK:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
5. Pantau log lifecycle (`MainActivity` & `FormActivity`) melalui Logcat:
   ```bash
   adb logcat -s KampusCareLifecycle
   ```

---

## 4. Fitur Utama

- **Beranda (`BerandaFragment`):** Menampilkan identitas aplikasi, ringkasan jumlah catatan langsung dari database Room, serta tombol **Tambah Catatan** dan **Lihat Daftar Catatan**.
- **Daftar Catatan (`DaftarFragment`):** Menampilkan daftar temuan fasilitas kampus via `RecyclerView` (judul, kategori, lokasi, waktu dibuat), indikator urutan aktif, kondisi kosong yang informatif, serta FAB tambah catatan.
- **Rincian Catatan (`RincianFragment`):** Menampilkan detail lengkap catatan, badge **Tersimpan di perangkat**, tombol **Ubah**, tombol **Hapus** (dengan dialog konfirmasi), dan penanganan aman jika ID tidak ditemukan (`U15`).
- **Formulir Tambah/Ubah (`FormActivity`):** Dipanggil via explicit `Intent`. Mendukung validasi terpusat di `FacilityNoteRepository`, mempertahankan input saat validasi gagal maupun saat rotasi layar (`SavedStateHandle`), serta mencegah record ganda saat tombol ditekan berulang (`isSubmitting`).
- **Pengaturan (`PengaturanFragment`):** Memilih urutan daftar (**Terbaru** / **Terlama**) yang disimpan di `SharedPreferences`, menampilkan identitas pengembang, serta tombol simulasi uji `U15`.

---

## 5. Struktur Aplikasi & Skema Room

```text
app/src/main/java/id/ac/uinantasari/kampuscare/ahmad/
├── KampusCareApp.kt
├── MainActivity.kt
├── data/
│   ├── local/
│   │   ├── FacilityNoteEntity.kt
│   │   ├── FacilityNoteDao.kt
│   │   └── KampusCareDatabase.kt
│   ├── prefs/
│   │   └── SortPreferences.kt
│   └── repository/
│       └── FacilityNoteRepository.kt
└── ui/
    ├── DateFormatter.kt
    ├── beranda/BerandaFragment.kt
    ├── daftar/
    │   ├── DaftarFragment.kt
    │   └── FacilityNoteAdapter.kt
    ├── rincian/RincianFragment.kt
    ├── pengaturan/PengaturanFragment.kt
    ├── form/FormActivity.kt
    └── viewmodel/
        ├── MainViewModel.kt
        └── FormViewModel.kt
```

### Skema Room (`facility_notes`)
File skema JSON diekspor otomatis ke `app/schemas/id.ac.uinantasari.kampuscare.ahmad.data.local.KampusCareDatabase/1.json`.

| Kolom | Tipe SQLite | Keterangan |
|---|---|---|
| `id` | `INTEGER PRIMARY KEY AUTOINCREMENT` | ID unik otomatis, tetap saat pembaruan |
| `judul` | `TEXT NOT NULL` | Wajib, 5–100 karakter (setelah `trim()`) |
| `kategori` | `TEXT NOT NULL` | Wajib dipilih: Penerangan, Kebersihan, Perabot, Jaringan, Lainnya |
| `lokasi` | `TEXT NOT NULL` | Wajib, 3–80 karakter (setelah `trim()`) |
| `deskripsi` | `TEXT NOT NULL` | Wajib, 20–500 karakter (setelah `trim()`) |
| `waktuDibuat` | `INTEGER NOT NULL` | Epoch millis saat pertama disimpan; tetap saat diedit |

---

## 6. Keputusan Desain UI/UX (3 Poin)

1. **Posisi Tombol Tambah:** Ditempatkan sebagai CTA utama di **Beranda** dan sebagai **FloatingActionButton (FAB)** di pojok kanan bawah **Daftar Catatan**, serta tombol langsung pada kondisi kosong agar pengguna selalu memiliki akses cepat 1 ketukan.
2. **Label Tombol Simpan ("Simpan ke Perangkat"):** Memberikan kejelasan kepada pengguna bahwa data disimpan secara lokal pada perangkat (offline-first menggunakan SQLite/Room) tanpa memerlukan koneksi internet.
3. **Pembedaan Aksi Hapus:** Tombol **Hapus** menggunakan gaya `OutlinedButton` berwarna merah (`kc_error`) disertai ikon tempat sampah dan wajib melewati dialog konfirmasi (*Batal* / *Hapus*), berbeda dari tombol utama **Ubah** yang menggunakan gaya *Filled Button* berwarna primer (`kc_primary`).

---

## 7. Ringkasan Hasil Uji & Keterbatasan

### Hasil Uji Otomatis (Unit Test)
Dijalankan dengan `./gradlew test`:
- Validasi menolak input kosong/tidak memenuhi panjang minimum & kategori petunjuk: **Lulus**.
- `createNote` & `updateNote` mempertahankan `id` dan `waktuDibuat` tanpa menambah record baru: **Lulus**.
- `updateNote` pada ID tidak ditemukan mengembalikan `NotFound` tanpa menambah record: **Lulus**.
- Pengurutan `TERBARU` / `TERLAMA` berdasarkan `waktuDibuat` dan `id` sebagai pembeda: **Lulus**.

### Daftar Skenario Uji Perangkat (`U01`–`U15`)
Silakan isi bukti screenshot & status aktual setelah menjalankan APK pada perangkat Android:
- `U01`–`U15`: Siap diuji pada perangkat fisik via `adb install`. Tersedia tombol bantu **Uji ID Tidak Ditemukan (U15)** di layar **Pengaturan**.

### Keterbatasan
- Aplikasi bersifat lokal (*offline-first*) pada satu perangkat dan belum memiliki sinkronisasi server/cloud.
- Belum menyertakan lampiran foto temuan fasilitas.
