JARVIS Android - starter project

PENTING:
- Ini adalah kode sumber proyek Android, bukan APK siap instal.
- Proyek ini dibuat agar APK debug dapat dibangun melalui GitHub Actions.
- Fitur mendengarkan otomatis hanya berjalan saat aplikasi JARVIS terbuka di layar.
  Android membatasi mikrofon yang selalu aktif di latar belakang. "Hey Jarvis"
  tidak dijamin bekerja saat aplikasi ditutup, layar mati, atau aplikasi lain
  mengambil alih mikrofon.
- Perintah suara diproses melalui layanan pengenalan suara Android dan mungkin
  memerlukan internet/layanan Google, bergantung pada perangkat.
- JARVIS meminta izin mikrofon dan kamera (kamera dipakai untuk kontrol senter).
- Pengaturan volume dan senter menggunakan API Android yang tersedia.
- Tidak dapat membaca pesan pribadi, melewati kunci layar, atau mengendalikan
  semua aplikasi tanpa izin khusus.

Perintah contoh (English):
"Hey Jarvis"
"Hey Jarvis, open YouTube"
"Hey Jarvis, open WhatsApp"
"Hey Jarvis, open Chrome"
"Hey Jarvis, turn on the flashlight"
"Hey Jarvis, turn off the flashlight"
"Hey Jarvis, volume up"
"Hey Jarvis, volume down"
"Hey Jarvis, mute"
"Hey Jarvis, battery status"
"Hey Jarvis, open settings"

Build melalui GitHub:
1. Buat repository baru bernama JARVIS di GitHub.
2. Upload semua isi folder proyek ini ke repository (termasuk folder .github).
3. Buka tab Actions di repository.
4. Pilih workflow "Build JARVIS APK", lalu tekan Run workflow.
5. Setelah selesai, buka hasil run dan unduh artifact "JARVIS-debug-APK".
6. Ekstrak ZIP artifact, lalu buka app-debug.apk di HP untuk memasang.
   Android mungkin meminta izin "Install unknown apps" untuk browser/file manager.

Catatan: Jika GitHub menampilkan error build, salin teks errornya untuk diperbaiki.
