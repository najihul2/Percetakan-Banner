package com.mycompany.percetakanbanner;

import java.util.InputMismatchException;
import java.util.Scanner;

public class PercetakanBanner {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        TokoPercetakan percetakan = new TokoPercetakan("Percetakan Banner Keluarga");
        percetakan.bukaPercetakan();

        boolean dataTersedia = percetakan.muatDataDariFile();

        if (!dataTersedia) {
            try {
                percetakan.tambahPesanan(new BannerOutdoor("Kedai Azkia", 3.0, 1.0, 2, "Flexi China 280g"));
                percetakan.tambahPesanan(new BannerIndoor("Toko Komputer", 2.0, 0.8, 1, "Glossy"));
                percetakan.tambahPesanan(new BannerMerchandise("Majelis Ta'lim", 4.0, 1.0, 3, "Kain TC Import"));
                percetakan.tambahPesanan(new BannerOutdoor("Soto Bening", 4.0, 1.2, 1, "Flexi Korchin 380g"));
            } catch (Exception e) {
                System.out.println("Inisialisasi data gagal: " + e.getMessage());
            }

            percetakan.tambahPelanggan(new Pelanggan("CUST001", "Kedai Azkia"));
            percetakan.tambahPelanggan(new Pelanggan("CUST002", "Toko Komputer"));
            percetakan.tambahPelanggan(new Pelanggan("CUST003", "Majelis Ta'lim"));
        }

        boolean isRunning = true;

        System.out.println("\n=================================================");
        System.out.println("   SELAMAT DATANG DI SISTEM PERCETAKAN BANNER   ");
        System.out.println("=================================================");

        while (isRunning) {
            try {
                System.out.println("\n=== MENU UTAMA ===");
                System.out.println("1. Tambah Pesanan Baru");
                System.out.println("2. Lihat Semua Pesanan");
                System.out.println("3. Cari Pesanan");
                System.out.println("4. Kelola Data Pelanggan Langganan");
                System.out.println("5. Proses Transaksi Cetak (Tulis Log File I/O)");
                System.out.println("6. Baca Riwayat Log Transaksi (Baca File I/O)");
                System.out.println("7. Simpan Data & Keluar (Serialization)");
                System.out.print("Pilih Menu (1-7): ");

                int pilihan = scanner.nextInt();
                scanner.nextLine();

                switch (pilihan) {
                    case 1 -> {
                        System.out.println("\n--- Pilih Tipe Banner ---");
                        System.out.println("1. Banner Outdoor (Flexi 280g/Korchin)");
                        System.out.println("2. Banner Indoor (High-Res + Laminasi)");
                        System.out.println("3. Banner Merchandise (Kain / Sublim)");
                        System.out.print("Pilihan (1/2/3): ");
                        int tipe = scanner.nextInt();
                        scanner.nextLine();

                        System.out.print("Masukkan Nama Pelanggan: ");
                        String nama = scanner.nextLine();
                        System.out.print("Masukkan Panjang Banner (meter): ");
                        double panjang = scanner.nextDouble();
                        System.out.print("Masukkan Lebar Banner (meter): ");
                        double lebar = scanner.nextDouble();
                        System.out.print("Masukkan Jumlah (pcs): ");
                        int jumlah = scanner.nextInt();
                        scanner.nextLine();

                        if (tipe == 1) {
                            System.out.print("Masukkan Jenis Bahan (Flexi 280g / Korchin 380g): ");
                            String bahan = scanner.nextLine();
                            percetakan.tambahPesanan(new BannerOutdoor(nama, panjang, lebar, jumlah, bahan));
                        } else if (tipe == 2) {
                            System.out.print("Masukkan Tipe Laminasi (Glossy / Doff / Tanpa Laminasi): ");
                            String laminasi = scanner.nextLine();
                            percetakan.tambahPesanan(new BannerIndoor(nama, panjang, lebar, jumlah, laminasi));
                        } else if (tipe == 3) {
                            System.out.print("Masukkan Jenis Kain (Kain TC / Satin / Satin Inka): ");
                            String kain = scanner.nextLine();
                            percetakan.tambahPesanan(new BannerMerchandise(nama, panjang, lebar, jumlah, kain));
                        } else {
                            System.out.println("Tipe tidak valid! Batal menambahkan.");
                        }
                    }

                    case 2 -> {
                        System.out.println("\n---------------- DAFTAR PESANAN BANNER ----------------");
                        percetakan.lihatSemuaPesanan();
                        System.out.print("\nTekan Enter untuk melanjutkan...");
                        scanner.nextLine();
                    }

                    case 3 -> {
                        System.out.println("\n--- Fitur Cari Pesanan ---");
                        System.out.print("Masukkan Nama Pelanggan yang dicari: ");
                        String namaCari = scanner.nextLine();

                        try {
                            percetakan.cariPesanan(namaCari);
                        } catch (PesananTidakDitemukanException e) {
                            System.out.println("Peringatan Exception: " + e.getMessage());
                        } finally {
                            System.out.println("-> Sesi pencarian pesanan selesai dieksekusi.");
                        }

                        System.out.print("\nTekan Enter untuk melanjutkan...");
                        scanner.nextLine();
                    }

                    case 4 -> {
                        System.out.println("\n-- Kelola Pelanggan Langganan --");
                        System.out.println("1. Tambah Member Baru");
                        System.out.println("2. Cari Member via ID");
                        System.out.println("3. Tampilkan Semua Member");
                        System.out.print("Pilih (1-3): ");
                        int menuMember = scanner.nextInt();
                        scanner.nextLine();

                        if (menuMember == 1) {
                            System.out.print("Masukkan ID Pelanggan: ");
                            String id = scanner.nextLine();
                            System.out.print("Masukkan Nama Pelanggan: ");
                            String namaMember = scanner.nextLine();
                            percetakan.tambahPelanggan(new Pelanggan(id, namaMember));
                        } else if (menuMember == 2) {
                            System.out.print("Masukkan ID Pelanggan yang dicari: ");
                            String searchId = scanner.nextLine();
                            percetakan.cariPelanggan(searchId);
                        } else if (menuMember == 3) {
                            percetakan.lihatSemuaPelanggan();
                        } else {
                            System.out.println("Pilihan menu member tidak valid.");
                        }

                        System.out.print("\nTekan Enter untuk melanjutkan...");
                        scanner.nextLine();
                    }

                    case 5 -> {
                        System.out.println("\n-- Sistem Transaksi Cetak --");
                        System.out.print("Masukkan ID Pelanggan: ");
                        String inputId = scanner.nextLine();

                        Pelanggan pelanggan = percetakan.getPelanggan(inputId);

                        if (pelanggan == null) {
                            System.out.println("Gagal: ID Pelanggan belum terdaftar di sistem!");
                        } else if (percetakan.getJumlahPesanan() == 0) {
                            System.out.println("Gagal: Belum ada daftar pesanan banner!");
                        } else {
                            percetakan.lihatSemuaPesanan();
                            System.out.print("Pilih Nomor Pesanan Banner yang ingin diproses: ");
                            int noPesanan = scanner.nextInt() - 1;
                            scanner.nextLine();

                            if (noPesanan >= 0 && noPesanan < percetakan.getJumlahPesanan()) {
                                PesananBanner bannerDipilih = percetakan.getPesananIndex(noPesanan);
                                TransaksiCetak.prosesTransaksi(pelanggan, bannerDipilih);
                            } else {
                                System.out.println("Nomor pesanan tidak valid!");
                            }
                        }

                        System.out.print("\nTekan Enter untuk melanjutkan...");
                        scanner.nextLine();
                    }

                    case 6 -> {
                        percetakan.bacaLogTransaksi();
                        System.out.print("\nTekan Enter untuk melanjutkan...");
                        scanner.nextLine();
                    }

                    case 7 -> {
                        System.out.println("\nMenyimpan seluruh data ke penyimpanan permanen...");
                        percetakan.simpanDataKeFile();
                        System.out.println("Terima kasih telah menggunakan Sistem Percetakan Banner!");
                        isRunning = false;
                    }

                    default -> System.out.println("Pilihan tidak valid! Silakan masukkan angka 1-7.");
                }
            } catch (InputMismatchException e) {
                System.out.println("\n[ERROR INPUT] Format input salah! Anda harus memasukkan angka.");
                scanner.nextLine();
            } catch (Exception e) {
                System.out.println("\n[ERROR SISTEM] Terjadi kesalahan: " + e.getMessage());
            }
        }
        scanner.close();
    }
}