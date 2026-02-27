# Simple Notes (Backend)

Project ini adalah sisi backend dari aplikasi Simple Notes, berupa REST API yang dibuat menggunakan Spring Boot. Untuk dokumentasi antarmuka web (frontend), silakan kunjungi:
[Frontend README](./angular/README.md)

## Cara Menjalankan Project

Pastikan Anda sudah menginstal Java 11 (atau lebih baru) dan Maven, kemudian jalankan perintah berikut:

1. **Clone repositori dan masuk ke direktori backend**
```bash
git clone <repository-url>
cd astrapay-springboot
```

2. **Build project**
```bash
mvn clean install
```

3. **Jalankan aplikasi**
```bash
mvn spring-boot:run
```

Aplikasi akan berjalan di `http://localhost:8080`.

---

## API Endpoints & Fitur

Berikut adalah endpoint yang tersedia beserta representasi tampilannya:

### 1. Create Note (`POST /notes`)
Endpoint untuk menambahkan catatan baru. 
- **Request Body**: `title` (3-100 karakter) dan `content` (minimal 1 karakter).
- **Berhasil Menambahkan**:
![Success Create Note](images/success-create-note.png)
- **Error - Title Kosong**:
![Error Empty Title](images/error-empty-title-create-note.png)
- **Error - Title Terlalu Pendek**:
![Error Short Title](images/error-title-under-3-character-create-note.png)

### 2. Get All Notes (`GET /notes`)
Endpoint untuk mengambil daftar catatan dengan dukungan pagination, sorting, dan filter pencarian.
- **Berhasil Menampilkan Catatan (dengan Pagination)**:
![Get All Notes Pagination](images/get-all-notes-with-pagination.png)

### 3. Get Note By ID (`GET /notes/{id}`)
Endpoint untuk mengambil detail spesifik dari satu catatan berdasarkan ID.
- **Berhasil Mendapatkan Catatan**:
![Success Get Note By ID](images/success-get-note-by-id.png)
- **Error - ID Tidak Ditemukan**:
![Error Note Not Found](images/error-not-found-note-with-given-id.png)
- **Error - Format Endpoint/ID Salah**:
![Error Wrong Endpoint](images/error-wrong-endpoint.png)

### 4. Update Note (`PUT /notes/{id}`)
Endpoint untuk mengubah data catatan (title/content) yang sudah ada.
- **Berhasil Mengubah Catatan**:
![Success Update Note](images/success-update-note.png)
- **Error - Content Kosong**:
![Error No Content Update](images/error-no-content-update-note.png)

### 5. Delete Note (`DELETE /notes/{id}`)
Endpoint untuk menghapus catatan berdasarkan ID (menggunakan mekanisme soft-delete).
- **Berhasil Menghapus Catatan**:
![Success Delete Note](images/success-delete-note.png)
