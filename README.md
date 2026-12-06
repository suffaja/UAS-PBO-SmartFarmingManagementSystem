# UAS-PBO-SmartFarmingManagementSystem
# 🌱 Smart Farming Management System

*Smart Farming Management System* merupakan aplikasi desktop berbasis Java yang dikembangkan untuk membantu pengelolaan lahan pertanian secara terstruktur melalui sistem manajemen tanaman, rekomendasi penyiraman, penjadwalan aktivitas pertanian, dan pencatatan riwayat.

Project ini dikembangkan sebagai bagian dari tugas UAS mata kuliah *Pemrograman Berorientasi Objek (PBO)* dengan menerapkan konsep Object-Oriented Programming (OOP).

## ✨ Fitur Utama

- *Manajemen Lahan:* Menambahkan dan menghapus lahan serta mengelola kapasitas tandon air.
- *Manajemen Tanaman:* Mengelola jenis dan jumlah tanaman beserta batas kelembapan masing-masing.
- *Sensor & Rekomendasi:* Membaca atau memasukkan data sensor secara manual dan menghasilkan rekomendasi penyiraman berdasarkan kondisi tanaman.
- *Manajemen Jadwal:* Membuat dan mengelola jadwal penyiraman serta pemupukan.
- *Simulasi Aktivitas:* Menjalankan simulasi kegiatan pertanian berdasarkan jadwal yang tersedia.
- *Riwayat Aktivitas:* Mencatat aktivitas dan hasil pelaksanaan kegiatan pertanian.
- *Penyimpanan Data:* Menggunakan file pertanian.dat untuk menyimpan dan memuat data aplikasi sehingga tetap tersedia setelah aplikasi ditutup.

## 🛠️ Teknologi yang Digunakan

- *Bahasa Pemrograman:* Java
- *GUI Framework:* Java Swing
- *IDE:* Apache NetBeans
- *Penyimpanan Data:* File-based storage (pertanian.dat)

## 🧩 Penerapan Konsep OOP

Project ini menerapkan beberapa konsep utama Object-Oriented Programming:

- Encapsulation
- Inheritance
- Polymorphism
- Abstraction

Selain itu, project juga menggunakan konsep exception handling, collection, dan pemisahan tanggung jawab kelas untuk mendukung struktur aplikasi.

## 💾 Mekanisme Penyimpanan

Aplikasi menggunakan pendekatan file-based storage melalui kelas DataRepository.java.

Terdapat dua proses utama:
- simpan(): Menyimpan data aplikasi ke file pertanian.dat.
- muat(): Membaca kembali data dari file ketika aplikasi dijalankan.

Metode ini dipilih karena sesuai dengan kebutuhan dan skala aplikasi yang masih menggunakan penyimpanan lokal.

## 🎓 Informasi Project

Project ini dibuat untuk memenuhi tugas Ujian Akhir Semester (UAS) mata kuliah Pemrograman Berorientasi Objek.

*Universitas:* Universitas Siliwangi  
*Project:* Smart Farming Management System  
*Kategori:* Desktop Application – Java

---

Developed as an academic project for Object-Oriented Programming (OOP).
