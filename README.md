# 📋 Progress Pengerjaan Software Requirement Specification (SRS)

*Nama Aplikasi:* Poura  
*Judul Proyek:* Aplikasi Kasir dan Inventaris Kafe dengan Sinkronisasi Ketersediaan Menu, Pemotongan Bahan Baku, serta Perhitungan Laba-Rugi Otomatis  
*Versi Dokumen:* v0.1  
*Platform & Teknologi:* Android (100% Jetpack Compose, Navigation Compose, Arsitektur MVVM), REST API (JSON & JWT), PostgreSQL, Local File Storage  


## 🗓️ Log Progress Mingguan

### Minggu 1 (12 November 2026 – 13 November 2026)
*Fokus: Perumusan Ide, Spesifikasi Sistem, Penyusunan Draf Awal SRS, & Validasi Logika Bisnis*

* *Kamis, 12 November 2026*
  * Menyiapkan struktur dasar dokumen *Software Requirement Specification* (SRS) mengacu pada template standar IEEE 830.

* *Jumat, 13 November 2026*
  * Menetapkan judul proyek dan deskripsi spesifikasi teknis aplikasi secara lengkap:
    1. **Authentication:** Login, Register, *Access Token* (JWT), dan *Refresh Token*.
    2. **Authorization:** *Role-based UI* untuk peran **Owner** dan **Karyawan (Kasir)**.
    3. **5 Entitas Data Utama & 5 Fitur CRUDS Penuh (*Create, Read, Update, Delete, Search*):** Katalog Menu & Resep HPP, Stok Bahan Baku, Pengadaan/Restock Bahan, Transaksi Pesanan Kasir, serta Audit Stock Opname & Laba-Rugi.
    4. **File Storage:** Penyimpanan dan pembacaan struk transaksi kasir serta laporan rekapitulasi laba-rugi secara lokal di perangkat.
  * Menyusun draf awal dokumen SRS (Bab 1 s.d. Bab 6 dan Appendix) serta menyesuaikan bagian *Revision History* dan *Sign Off* agar mengikuti ketentuan template.
  * Membuat simulasi prototipe fungsional untuk menguji coba dan memvalidasi rumus otomatis sistem (perhitungan harga pokok bahan per satuan `gr/ml/pcs`, kalkulasi HPP resep, sinkronisasi kuota porsi menu *real-time*, pemotongan bahan baku saat pesanan kasir dibuat, pemisahan halaman kasir & riwayat transaksi, serta perhitungan kerugian selisih *Stock Opname* terhadap laba-rugi).


### Minggu 2 (19 November 2026 – 21 November 2026)
*Fokus: Penyempurnaan Detail Bab 1 (Introduction) & Penetapan Identitas Aplikasi Mobile*

* *Kamis, 19 November 2026*
  * Melakukan peninjauan ulang dan penyempurnaan isi **Bab 1 (Introduction)** agar selaras dengan instruksi template SRS:
    * **1.1 Purpose:** Menjelaskan identitas produk versi 0.1 dan menegaskan cakupan dokumen SRS yang meliputi keseluruhan sistem aplikasi mobile Android berbasis Jetpack Compose (MVVM) beserta integrasinya dengan REST API, PostgreSQL, dan *File Storage*.
    * **1.2 Document Conventions:** Menetapkan aturan gaya penulisan teks (*bold*, *italic*), format kode identifikasi kebutuhan fungsional (`REQ-[Nomor Fitur].[Nomor Urut]`), serta aturan pewarisan tingkat prioritas (*High, Medium, Low*) dari fitur utama ke rincian kebutuhan.
    * **1.3 Intended Audience and Reading Suggestions:** Menetapkan 3 kategori target pembaca (**Developer**, **Asisten dan Instruktur Dosen**, serta **Pembaca Umum/General**), ringkasan organisasi bab dokumen, dan saran urutan membaca untuk masing-masing pembaca.
    * **1.4 Project Scope:** Merumuskan deskripsi ruang lingkup aplikasi, 5 sasaran utama sistem, serta manfaat bisnis dan operasional bagi kafe.
    * **1.6 Acronyms and Abbreviations:** Menyusun tabel daftar singkatan dan akronim yang digunakan dalam dokumen (`SRS`, `MVVM`, `REST`, `API`, `JSON`, `JWT`, `CRUDS`, `HPP`, `POS`, `UI`, `RDBMS`, `REQ`).

* *Sabtu, 21 November 2026*
  * Menetapkan nama resmi produk aplikasi yaitu **Poura** (terinspirasi dari kata *Pour* yang merepresentasikan presisi takaran bahan baku di setiap pesanan menu kafe).
  * Merancang standar penamaan proyek dan struktur *package* arsitektur MVVM untuk pengembangan di Android Studio (`id.poura.app` / `com.poura.pos`) agar siap dikembangkan secara berkelanjutan di masa depan.
