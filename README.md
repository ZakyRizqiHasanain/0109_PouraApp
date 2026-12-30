# 📋 Progress Pengerjaan Aplikasi Poura

- **Nama Aplikasi:** Poura  
- **Judul Proyek:** Aplikasi Kasir dan Inventaris Kafe dengan Sinkronisasi Ketersediaan Menu, Pemotongan Bahan Baku, serta Perhitungan Laba-Rugi Otomatis  
- **Versi Dokumen SRS:** v1.0 (Final)  
- **Platform & Teknologi:** Android (`Jetpack Compose`, `Navigation Compose`, `MVVM`), REST API (`Node.js`, `Express.js`, `JSON`, `JWT`, `BCrypt`), Database (`PostgreSQL 18`), `Local File Storage`  
- **Repository Backend API:** [`0109_API_PouraApp`](https://github.com/ZakyRizqiHasanain/0109_API_PouraApp)

---

## 🗓️ Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengerjaan proyek **Poura** dari perancangan SRS hingga implementasi repositori API berdasarkan catatan progres dan riwayat *git commit*:

📅 **Minggu 1 (12 November 2026 – 13 November 2026)**
- **Perumusan Ide & Standar Spesifikasi:** Menyusun struktur awal dokumen SRS (template IEEE 830), menetapkan judul proyek, serta memetakan cakupan teknis wajib (*Authentication JWT + Refresh Token*, *Role-Based UI* `Owner` & `Kasir`, 5 entitas CRUDS penuh, dan *Local File Storage*).
- **Draf Awal SRS & Validasi Rumus Bisnis:** Menyusun draf awal Bab 1–6 beserta Appendix (`Revision History` & `Sign Off`), serta memvalidasi rumus harga pokok satuan (`gr/ml/pcs`), HPP resep, kuota porsi *real-time*, pemotongan stok saat pesanan, dan dampak *Stock Opname* terhadap laba-rugi.

📅 **Minggu 2 (19 November 2026 – 21 November 2026)**
- **Penyempurnaan Bab 1 (*Introduction*):** Merapikan sub-bab `1.1 Purpose`, `1.2 Document Conventions` (*bold*, *italic*, kode `REQ-[Fitur].[Urut]`, prioritas), `1.3 Intended Audience` (Developer, Dosen/Asisten, Pembaca Umum), `1.4 Project Scope` (5 sasaran utama), dan `1.6 Acronyms and Abbreviations`.
- **Penetapan Identitas & Arsitektur Android:** Menetapkan nama resmi aplikasi **Poura** (*Pour*) serta merancang standar struktur *package* arsitektur MVVM untuk pengembangan di Android Studio.

📅 **Minggu 3 (24 November 2026 – 27 November 2026)**
- **Revisi Pemodelan Diagram (*Use Case*, ERD/RAT, *Activity Diagram*):** Memisahkan use case `Register` dan `Login` (`Login <<include>> Register`, `Logout <<extend>> Login`), menjaga *Restock* tetap mandiri, mengonversi ERD menjadi RAT yang selaras, serta merinci alur langkah pada seluruh *Activity Diagram*.
- **Penyesuaian Template Resmi SRS:** Menata ulang keseluruhan dokumen SRS ke dalam template resmi (Cover, *Copyright Notice*, *Revision History*, *Sign Off*, Daftar Isi, Bab 1–6, Appendix A–C) dan merapikan redaksi sub-bab `1.3`.

📅 **Minggu 4 (04 Desember 2026 – 05 Desember 2026)**
- **Finalisasi Dokumen SRS `v1.0`:** Menyempurnakan resolusi dan alur panah 31 *Activity Diagram*, menyamakan seluruh endpoint dengan prefix `/api/`, menyinkronkan teks Bab 3 dengan diagram (`409 Conflict`, `403 Forbidden` periode terkunci, `file.delete()`, `POST /api/auth/logout`), melengkapi kolom `Contoh Data` pada 8 tabel Kamus Data, serta memperbarui Daftar Isi otomatis (64 halaman) sehingga siap dikumpulkan.
- **Inisialisasi Repositori Backend API (`0109_API_Poura`)** ( `7c5cc33`, `01c3832` ): Membuat repositori terpisah `0109_API_Poura`, inisialisasi proyek Node.js (`express`, `pg`, `bcrypt`, `jsonwebtoken`, `dotenv`, `cors`), konfigurasi `.gitignore`, dan penyusunan template `.env.example`.
- **Skema 8 Tabel & Koneksi PostgreSQL 18** ( `7eb951d`, `695c7c1` ): Implementasi migrasi `sql/001_schema.sql` sesuai RAT SRS (`users`, `menus`, `raw_materials`, `menu_recipes`, `restocks`, `orders`, `order_items`, `stock_opnames`) lengkap dengan `CHECK (current_stock >= 0)` dan `ON DELETE RESTRICT`, serta konfigurasi `pg.Pool` di `src/config/db.js`.
- **Fondasi Server & Modul Autentikasi JWT Dasar** ( `d40ae75`, `386979d`, `c3e9179`, `52f1d0f` ): Implementasi middleware `verifyToken` & `requireRole` (`owner`/`kasir`), endpoint `GET /api/health`, `POST /api/auth/register` (validasi email, `409 Conflict`, hash BCrypt, terbitkan & simpan token JWT), `POST /api/auth/login`, serta konfigurasi server Express di `src/app.js`.

📅 **Minggu 5 (12 Desember 2026)**
- **Pelengkapan Modul Autentikasi JWT (`0109_API_PouraApp`)** ( `e5f7f74`, `a4b052b`, `0db5686` ): Implementasi endpoint `POST /api/auth/refresh` (dengan rotasi token unik `jti`) dan `POST /api/auth/logout` untuk invalidasi `refresh_token` pada tabel `users`.
- **Modul CRUDS Stok Bahan Baku & Field Dinamis** ( `b8b0507`, `00a6262`, `ad725ca` ): Implementasi penuh `GET`, `GET /:id`, `POST`, `PUT`, dan `DELETE /api/raw-materials` beserta kalkulasi otomatis `unit_cost`, `stock_status`, `total_valuation`, `used_in_menus_count`, filter `?search=`, pembatasan peran `owner`/`kasir`, serta proteksi `409 Conflict` saat penghapusan bahan yang terikat resep.
- **Dokumentasi Teknis API** ( `ace797b`, `b939748` ): Pembaruan `README.md` pada repositori API `0109_API_PouraApp` sesuai kontrak endpoint terbaru.

📅 **Minggu 6 (19 Desember 2026)**
- **Konfigurasi Gradle, Manifest & Fondasi Data MVVM (`0109_PouraApp`)** ( `52d18d4`, `591acfe`, `2015e8e` ): Pemasangan plugin `kotlin-serialization` dan `material-icons-extended`, penambahan izin `INTERNET` + `usesCleartextTraffic`, pembuatan `SessionManager` untuk penyimpanan JWT lokal, serta model `@Serializable` Auth dan Bahan Baku beserta pengekstrak error API.
- **Integrasi Jaringan Retrofit, OkHttp & Repository** ( `384a264`, `f82f1eb` ): Implementasi `ApiConfig` lengkap dengan `AuthInterceptor` (`Bearer <access_token>`) dan `TokenAuthenticator` (rotasi otomatis ke `/api/auth/refresh` saat `401`), `AuthApiService`, `RawMaterialApiService`, `AuthRepository`, `RawMaterialRepository`, dan `PouraContainer` + `PouraApplication`.
- **Tema, ViewModel, Komponen UI & Navigasi Compose** ( `bd11c81`, `cc9c43d`, `179fb30`, `d933aba` ): Penerapan palet warna Espresso Material 3, implementasi `AuthViewModel`, `RawMaterialViewModel`, `PenyediaViewModel`, komponen pakai ulang (`PouraTopBar`, `StockStatusBadge`, format Rupiah), serta `PetaNavigasi` (`Navigation Compose`) di `MainActivity`.
- **Layar Autentikasi, Role-Based Dashboard & CRUDS Stok Bahan Baku** ( `b0575d3`, `43da1d6`, `51af502` ): Implementasi `LoginScreen`, `RegisterScreen` (pemilih peran `Owner`/`Kasir`), `DashboardScreen` adaptif berbasis peran dengan konfirmasi `Logout`, serta `RawMaterialListScreen` dan `RawMaterialFormScreen` (pencarian `?search=`, kalkulasi estimasi harga satuan, rincian valuasi & jumlah menu terkait, dan dialog penolakan `409 Conflict` saat hapus).

📅 **Minggu 7 (21 Desember 2026)**
- **Modul Backend CRUDS Katalog Menu & Resep HPP (`0109_API_PouraApp`)** ( `9461244`, `3a42425`, `05caf1f`, `a85821c`, `b2349b9` ): Implementasi penuh `GET`, `GET /:id`, `POST`, `PUT`, dan `DELETE /api/menus` beserta pengelolaan transaksi SQL `menu_recipes`, kalkulasi otomatis `calculated_hpp`, `profit_margin`, `available_portions` (*limiting material*), `availability_status`, filter `?search=`, proteksi `409 Conflict` bila menu sudah tercatat di `order_items`, pengujian ke PostgreSQL, dan pembaruan `README.md` API.
- **Lapisan Data, Network & ViewModel Menu Android (`0109_PouraApp`)** ( `a1e201c`, `d96e16d`, `469947b`, `2dcecef` ): Penambahan `MenuModels`, `MenuApiService`, `MenuRepository`, integrasi ke `PouraContainer`, serta `MenuViewModel` (termasuk pengelola baris resep dinamis dan validasi duplikasi bahan) pada `PenyediaViewModel`.
- **Antarmuka Katalog Menu, Resep Dinamis & Navigasi Compose** ( `8cf7172`, `51ce5b9`, `3492f5b`, `15d0ce8` ): Pengaktifan kartu Menu pada `DashboardScreen`, implementasi `MenuListScreen` (pencarian `?search=`, rincian HPP/margin/kuota porsi/bahan pembatas, dialog penolakan `409 Conflict`), `MenuFormScreen` (pemilih bahan resep dinamis dan pratinjau kalkulasi real-time), serta registrasi rute di `PetaNavigasi`.

📅 **Minggu 8 (29 Desember 2026)**
- **Modul Backend CRUDS Restock & Transaksi Kasir Atomik (`0109_API_PouraApp`)** ( `ceff674`, `983cba4`, `62f206f`, `b6fcce8`, `dd4cf3a`, `c89b8eb`, `d5a1eec` ): Implementasi helper `periodLock.js` (`LOCKED_BEFORE_DATE`), CRUDS penuh `/api/restocks` khusus `owner` (kalkulasi *Weighted Moving Average* `unit_cost` dan penolakan `409` jika stok sudah terpakai transaksi), CRUDS penuh `/api/orders` (transaksi atomik potong stok `raw_materials`, penolakan `422` jika bahan kurang, ringkasan metrik, ubah info nota, serta *void* transaksi dengan pengecekan `403` periode terkunci & pemulihan stok), pengujian terintegrasi ke PostgreSQL, serta pembaruan `README.md` API.
- **Lapisan Data, Network & ViewModel Restock dan Orders (`0109_PouraApp`)** ( `7be0a50`, `2d8af02`, `4310d77`, `88c59c6`, `e719c1b` ): Penambahan `RestockModels`, `OrderModels`, `RestockApiService`, `OrderApiService`, `RestockRepository`, `OrderRepository`, registrasi di `PouraContainer`, serta implementasi `RestockViewModel` dan `OrderViewModel` (keranjang POS & riwayat transaksi) pada `PenyediaViewModel`.
- **Antarmuka Pengadaan Restock, Kasir POS & Riwayat Transaksi** ( `083c268`, `26b56bc`, `5859667`, `c252323` ): Pengaktifan navigasi modul Restock (khusus `Owner`), Kasir POS, dan Riwayat Transaksi di `DashboardScreen`, pembuatan `RestockListScreen` & `RestockFormScreen` (pratinjau WMA & dialog `409`), `PosOrderScreen` (kuota porsi real-time, keranjang, kalkulator pembayaran, dialog struk checkout), `OrderHistoryScreen` (ringkasan metrik, `?search=`, detail nota, edit transaksi, void dengan dialog `403` periode terkunci), serta registrasi rute pada `PetaNavigasi`.

📅 **Minggu 9 (30 Desember 2026)**
- **Modul Backend CRUDS Audit Stock Opname & Laporan Laba-Rugi Otomatis (`0109_API_PouraApp`)** ( `4c1e5c5`, `177ce55`, `4361d1a`, `c5301ac`, `b2b93ff` ): Implementasi penuh CRUDS `/api/stock-opnames` khusus `owner` (kalkulasi selisih `physical_stock - system_stock`, dampak finansial, status `Defisit`/`Surplus`/`Sesuai`, sinkronisasi `raw_materials.current_stock`, rollback saat ubah/hapus dengan proteksi `403` periode terkunci dan `409` stok minus), endpoint laporan otomatis `GET /api/reports/pnl` (`total_revenue`, `total_hpp`, `gross_profit`, `opname_loss`, `opname_surplus`, `net_profit`, `total_inventory_valuation`), pengujian ke PostgreSQL, serta pembaruan `README.md` API.
- **Lapisan Local File Storage, Data, Network & ViewModel Siklus 5 (`0109_PouraApp`)** ( `d2c0821`, `a150371`, `d694841`, `ed62215`, `303673c` ): Implementasi `FileStorageHelper` untuk pengelolaan arsip `.txt` di `files/poura/` (simpan struk & laporan PnL, daftar file, baca via `BufferedReader`, hapus via `file.delete()`), penambahan `OpnameReportModels`, `OpnameApiService`, `ReportApiService`, `OpnameReportRepository`, registrasi ke `PouraContainer`, serta implementasi `OpnameReportViewModel` dan `FileStorageViewModel` pada `PenyediaViewModel`.
- **Antarmuka Audit Opname, Laba-Rugi, Arsip File Lokal & Ekspor Struk** ( `3cf3474`, `6c82c39` ): Pembuatan `OpnameProfitLossScreen` (ringkasan PnL, tombol ekspor `.txt`, `?search=`, detail, hapus dengan dialog `403`/`409`), `OpnameFormScreen` (simulasi selisih & dampak finansial *real-time*), `FileStorageScreen` (daftar file `.txt`, pembaca isi *monospace*, hapus permanen), integrasi tombol **Simpan Struk (.txt)** pada `PosOrderScreen` & `OrderHistoryScreen`, pengaktifan kartu pada `DashboardScreen`, dan registrasi seluruh rute di `PetaNavigasi`.
