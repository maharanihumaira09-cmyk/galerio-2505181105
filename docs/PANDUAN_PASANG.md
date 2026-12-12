# Langkah memasang Galerio di komputermu (Windows, NetBeans)

1. Salin folder `Galerio` ini ke `C:\PBO\Galerio` (jangan di OneDrive).
2. NetBeans → **File → New Project → Java with Ant → Java Application**. Nama `Galerio`, lokasi `C:\PBO`, **hapus centang Create Main Class**.
3. Di Windows Explorer salin isi folder `src` zip ini ke `C:\PBO\Galerio\src` (termasuk folder `gambar`), dan folder `test` ke `C:\PBO\Galerio\test`.
   Di NetBeans klik kanan proyek → **Properties → Libraries**: Compile → **Add Library → MySQL JDBC Driver**; Test → **Add Library → JUnit 5**. Di **Run → Main Class** pilih `AplikasiGalerio`.
4. Nyalakan **MySQL di XAMPP** (matikan layanan MySQL80). Import `galerio.sql` lewat phpMyAdmin.
5. **Run Project (F6)**. Tanpa MySQL, aplikasi menawarkan mode demo.
6. **Clean and Build** → `dist\Galerio.jar` + folder `dist\lib`. Uji: `cd dist` lalu `java -jar Galerio.jar`.
7. Git: `git init`, salin `.gitignore`, `README.md`, `galerio.sql`, `docs`, `manifest.txt`, `src`, `test` → `git add .` → `git commit -m "Galerio versi 1.0"` → buat repo GitHub `galerio-2505181105` → `git push`.
   Cek `git ls-files` tidak memuat `build/`, `dist/`, `.class`, `.jar`.
8. GitHub → Releases → tag `v1.0`, unggah `Galerio.jar` dan `lib.zip` (zip folder `dist\lib`).
9. Ambil ulang 5 tangkapan layar di Windows, rekam video (naskah di `docs/showcase.md`), unggah ke YouTube, isi tautan di `showcase.md`.
