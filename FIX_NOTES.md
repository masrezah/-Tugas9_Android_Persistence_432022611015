# Fix Notes

Perbaikan dilakukan pada resource launcher icon.

Masalah sebelumnya:

```text
AAPT: error: resource drawable/ic_launcher_round not found
```

Penyebab:

`AndroidManifest.xml` memanggil `@drawable/ic_launcher_round`, tetapi file `ic_launcher_round.xml` belum tersedia di folder `app/src/main/res/drawable/`.

Perbaikan:

1. Menambahkan file `app/src/main/res/drawable/ic_launcher_round.xml`.
2. Menambahkan `android.suppressUnsupportedCompileSdk=35` pada `gradle.properties` untuk menonaktifkan warning compileSdk 35 pada AGP 8.5.2.

Setelah perbaikan, lakukan:

```bash
File > Sync Project with Gradle Files
Build > Clean Project
Build > Rebuild Project
```
