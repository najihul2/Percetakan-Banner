# Percetakan Banner Keluarga — Aplikasi Manajemen Percetakan (JavaFX MVC)

Aplikasi desktop berbasis JavaFX untuk mengelola pesanan percetakan banner (`BannerOutdoor`, `BannerIndoor`, `BannerMerchandise`), keanggotaan pelanggan, serta transaksi cetak dengan penerapan prinsip **Separation of Concerns (SoC)**, arsitektur **Model-View-Controller (MVC)**, dan persistensi data berbasis **File I/O** (`.dat` dan `.txt`).

## Arsitektur Paket (MVC)
- `com.mycompany.percetakanbanner` — Bootstrapper aplikasi (`Launcher`, `PercetakanBanner`) untuk inisialisasi Model dan *Dependency Injection* ke Controller.
- `com.mycompany.percetakanbanner.model` — Entitas domain (`PesananBanner`, `BannerOutdoor`, `BannerIndoor`, `BannerMerchandise`, `Pelanggan`, `MesinCetak`), interface (`DapatDinilai`, `DapatDipasang`), exception bisnis (`PesananTidakDitemukanException`), layanan transaksi (`TransaksiCetak`), serta pengelola data/File I/O (`TokoPercetakan`).
- `com.mycompany.percetakanbanner.view` — Utilitas dialog UI (`DialogHelper`) serta tampilan deklaratif FXML pada `src/main/resources/fxml/` (`LoginView.fxml`, `DashboardView.fxml`).
- `com.mycompany.percetakanbanner.controller` — Pengendali interaksi pengguna, validasi form, dan sinkronisasi View (`LoginController`, `DashboardController`).
- `com.mycompany.percetakanbanner.test` — Pengujian unit dan integrasi lapisan Model (`ModelTest`).

## Prasyarat Sistem
- Java Development Kit (JDK) 21 atau sesuai konfigurasi `pom.xml`
- JavaFX 21 (dikelola melalui Maven)
- Apache Maven / IDE (NetBeans, IntelliJ IDEA, atau VS Code)

## Cara Menjalankan Aplikasi & Pengujian
1. Jalankan aplikasi JavaFX melalui `Launcher.java` atau perintah Maven:
   ```bash
   mvn clean javafx:run
