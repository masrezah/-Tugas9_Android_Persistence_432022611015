# Tugas 9 Android Persistence

## Identitas Lengkap

Nama: Fathan Rezah Ardhiansa
NIM: 432022611015

## Deskripsi Singkat Aplikasi

Aplikasi ini dibuat untuk memenuhi Tugas 9 App Architecture Persistence. Aplikasi ini menerapkan penyimpanan data lokal menggunakan Room Persistence Library. Data yang dimasukkan pengguna akan disimpan ke database lokal sehingga tetap tersedia meskipun aplikasi ditutup dan dibuka kembali.

Aplikasi ini menggunakan arsitektur MVVM sederhana dengan pembagian kode yang rapi, yaitu model, DAO, database, repository, viewmodel, dan UI. Operasi database tidak dipanggil langsung dari Activity, tetapi melalui ViewModel dan Repository.

## Fitur Aplikasi

* Menambahkan data catatan.
* Menampilkan data dari database lokal.
* Mengubah data catatan.
* Menghapus data catatan.
* Menyimpan data secara persisten menggunakan Room.
* Menjalankan operasi database menggunakan Kotlin Coroutines.

## Teknologi yang Digunakan

* Kotlin
* Room Persistence Library
* Kotlin Coroutines
* ViewModel
* Repository Pattern
* Android Instrumented Test
* JUnit

## Implementasi Room

Project ini sudah menerapkan komponen utama Room, yaitu:

1. Entity
   Data class `StudyNote` dibuat dengan anotasi `@Entity` dan memiliki `@PrimaryKey`.

2. DAO
   Interface `NoteDao` dibuat dengan anotasi `@Dao`. DAO menyediakan fungsi insert, read, update, dan delete.

3. Database
   Class `NoteDatabase` dibuat sebagai abstract class dengan anotasi `@Database`, mewarisi `RoomDatabase`, dan menggunakan Singleton Pattern melalui fungsi `getInstance()`.

4. ViewModel
   Operasi database dipanggil melalui `NoteViewModel` menggunakan `viewModelScope.launch`.

5. Dispatcher
   Operasi database dijalankan menggunakan `Dispatchers.IO` agar tidak membebani main thread.

## Screenshot Aplikasi

Berikut adalah screenshot aplikasi saat berhasil menyimpan dan menampilkan data secara lokal.

![Screenshot Aplikasi](screenshots/app_screenshot.png)

## Screenshot Hasil Database Test

Berikut adalah screenshot hasil pengujian database yang menunjukkan bahwa test berhasil dijalankan dengan status Passed.

![Screenshot Database Test](screenshots/database_test_passed.png)

## Penjelasan Fungsi suspend pada Operasi Database

Operasi database membutuhkan proses baca dan tulis data ke penyimpanan lokal. Proses ini dapat memakan waktu, terutama jika jumlah data bertambah. Jika operasi database dijalankan langsung di main thread, aplikasi bisa menjadi lambat, tidak responsif, atau mengalami lag.

Karena itu, fungsi DAO dibuat menggunakan keyword `suspend`. Fungsi `suspend` memungkinkan operasi database dijalankan secara asinkron di dalam coroutine. Dengan cara ini, proses database dapat berjalan tanpa mengganggu tampilan utama aplikasi.

Contoh fungsi DAO:

```kotlin
@Insert
suspend fun insert(note: StudyNote)

@Query("SELECT * FROM study_notes ORDER BY id DESC")
suspend fun getAllNotes(): List<StudyNote>

@Update
suspend fun update(note: StudyNote)

@Delete
suspend fun delete(note: StudyNote)
```

## Penjelasan Dispatchers.IO

`Dispatchers.IO` digunakan untuk menjalankan pekerjaan input dan output, seperti membaca file, menulis file, atau mengakses database. Pada aplikasi ini, operasi Room dijalankan melalui `Dispatchers.IO` agar proses database tidak berjalan di main thread.

Dengan menggunakan `Dispatchers.IO`, aplikasi tetap responsif saat pengguna menyimpan, membaca, mengubah, atau menghapus data. Main thread tetap fokus menangani tampilan dan interaksi pengguna.

Contoh penggunaan di ViewModel:

```kotlin
viewModelScope.launch(Dispatchers.IO) {
    repository.insert(note)
}
```

## Pengujian Database

Pengujian database dilakukan menggunakan instrumented test. Test dibuat dengan anotasi:

* `@RunWith(AndroidJUnit4::class)`
* `@Before`
* `@After`
* `@Test`

Pengujian yang dilakukan meliputi:

* Insert data
* Read data
* Update data
* Delete data

Hasil pengujian menunjukkan bahwa seluruh test berhasil dijalankan dengan status Passed.

## Kesimpulan

Project ini telah menerapkan Room Persistence Library untuk menyimpan data secara lokal. Operasi database dijalankan menggunakan Kotlin Coroutines dengan `suspend` dan `Dispatchers.IO`. Struktur kode juga dibuat menggunakan pola MVVM sederhana dan Repository Pattern agar kode lebih rapi, mudah dibaca, dan mudah dikembangkan.
