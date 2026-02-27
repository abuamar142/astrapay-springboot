# Simple Notes (Frontend)

Project ini adalah antarmuka web (frontend) untuk aplikasi Simple Notes, dibangun menggunakan Angular. Aplikasi ini terpadu dengan backend untuk mengelola catatan secara sederhana.

## Cara Menjalankan Project

Pastikan Anda sudah menginstal dependensi yang dibutuhkan, kemudian jalankan development server:

```bash
yarn install
yarn dev
```

Aplikasi akan berjalan di `http://localhost:4200/`.

---

## Fitur-Fitur

Berikut adalah fitur-fitur yang tersedia di aplikasi Simple Notes:

### 1. Tampilan Empty State
Menampilkan pesan informatif ketika belum ada catatan yang dibuat.
![Empty State](images/empty.png)

### 2. Error Validation
Validasi form yang menampilkan pesan error (seperti title atau konten kosong/terlalu pendek).
![Error Validation](images/error-validation.png)

### 3. Sukses Create Note
Menampilkan notifikasi sukses saat catatan baru berhasil ditambahkan.
![Success Create Note](images/success-create-note.png)

### 4. Menampilkan 6 Catatan (Ascending & Descending)
Daftar catatan ditampilkan dalam bentuk grid, yang dapat diurutkan menurut tanggal dibuat dan tanggal diubah secara ascending (terlama) maupun descending (terbaru).
**Ascending:**
![6 Notes Ascending](images/6-notes-asc.png)
**Descending:**
![6 Notes Descending](images/6-notes-desc.png)

### 5. Pencarian Catatan (Search)
Fitur untuk mencari catatan berdasarkan kata kunci tertentu.
![Search Note](images/search.png)

### 6. Pagination
Mendukung navigasi halaman jika daftar catatan melebihi batas per halaman.
**Halaman 1:**
![Pagination Page 1](images/pagination-1.png)
**Halaman 2:**
![Pagination Page 2](images/pagination-2.png)

### 7. Edit Catatan
Form modal (atau in-line) untuk mengubah isi catatan yang sudah ada.
![Edit Note](images/edit-note.png)

### 8. Sukses Edit Catatan
Notifikasi yang muncul ketika perubahan catatan telah berhasil disimpan.
![Success Edit Note](images/success-edit-note.png)

### 9. Hapus Catatan
Konfirmasi atau tombol untuk menghapus catatan yang tidak lagi diperlukan.
![Delete Note](images/delete-note.png)

### 10. Sukses Hapus Catatan
Notifikasi yang muncul ketika catatan berhasil dihapus.
![Success Delete Note](images/success-delete-note.png)
