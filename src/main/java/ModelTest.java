package com.mycompany.percetakanbanner.test;

import com.mycompany.percetakanbanner.model.*;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

public class ModelTest {
    public static void main(String[] args) {
        System.out.println("=== MENJALANKAN UNIT & INTEGRATION TEST PERCETAKAN BANNER ===");

        // TC-01 (Positive): Pembuatan objek BannerOutdoor valid
        try {
            BannerOutdoor banner = new BannerOutdoor("Kedai Azkia", 3.0, 1.0, 2, "Flexi China 280g");
            assert "Kedai Azkia".equals(banner.getNamaPelanggan()) : "Nama pelanggan tidak sesuai";
            assert banner.hitungTotalHarga() == 150000.0 : "Perhitungan total harga salah";
            System.out.println("[PASS] TC-01: Pembuatan objek BannerOutdoor & perhitungan harga valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-01: " + e.getMessage());
        }

        // TC-02 (Negative): Menolak ukuran banner <= 0
        try {
            new BannerOutdoor("Toko Gagal", 0.0, 1.5, 1, "Flexi");
            System.out.println("[FAIL] TC-02: Seharusnya melempar IllegalArgumentException.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-02: Ukuran banner tidak valid berhasil ditolak.");
        }

        // TC-03 (Negative): Menolak tipe laminasi BannerIndoor kosong
        try {
            new BannerIndoor("Toko Komputer", 2.0, 1.0, 1, "   ");
            System.out.println("[FAIL] TC-03: Seharusnya menolak laminasi kosong.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-03: Validasi laminasi BannerIndoor tepat -> " + e.getMessage());
        }

        // TC-04 (Negative & Encapsulation): Daftar pesanan read-only & getJumlahPesanan akurat
        try {
            TokoPercetakan model = new TokoPercetakan("Uji Enkapsulasi", "test_db.dat", "test_log.txt");
            model.tambahPesanan(new BannerMerchandise("Majelis", 2.0, 1.0, 1, "Kain TC"));
            assert model.getJumlahPesanan() == 1 : "Jumlah pesanan seharusnya 1";

            List<PesananBanner> readOnly = model.getDaftarPesanan();
            readOnly.clear();
            System.out.println("[FAIL] TC-04: Seharusnya melempar UnsupportedOperationException.");
        } catch (UnsupportedOperationException e) {
            System.out.println("[PASS] TC-04: Enkapsulasi unmodifiableList & getJumlahPesanan valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-04: " + e.getMessage());
        }

        // TC-05 (Negative): Penolakan duplikasi ID Pelanggan di Model
        try {
            TokoPercetakan model = new TokoPercetakan("Uji Pelanggan", "test_db.dat", "test_log.txt");
            model.tambahPelanggan(new Pelanggan("CUST001", "Budi Santoso", "budi@gmail.com"));
            model.tambahPelanggan(new Pelanggan("CUST001", "Budi Kedua", "budi2@gmail.com"));
            System.out.println("[FAIL] TC-05: Seharusnya menolak duplikasi ID pelanggan.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-05: Duplikasi ID Pelanggan ditolak di Model.");
        }

        // TC-06 (Integration): Persistensi File I/O (.dat dan log .txt)
        String fileDbUji = "test_percetakan.dat";
        String fileLogUji = "test_log_percetakan.txt";
        try {
            TokoPercetakan modelSimpan = new TokoPercetakan("Uji I/O", fileDbUji, fileLogUji);
            modelSimpan.tambahPesanan(new BannerOutdoor("Soto Bening", 4.0, 1.0, 1, "Flexi Korchin"));
            modelSimpan.tambahPelanggan(new Pelanggan("CUST010", "Ahmad", "ahmad@gmail.com"));
            modelSimpan.prosesTransaksi("CUST010", 0, LocalDate.now());
            modelSimpan.simpanDataKeFile();

            TokoPercetakan modelMuat = new TokoPercetakan("Uji I/O", fileDbUji, fileLogUji);
            modelMuat.muatDataDariFile();

            PesananBanner ditemukan = modelMuat.cariPesananObjek("Soto Bening");
            assert ditemukan != null && modelMuat.getJumlahPesanan() == 1 : "Pesanan gagal dimuat";
            assert modelMuat.getJumlahPelanggan() == 1 : "Pelanggan gagal dimuat";
            assert modelMuat.bacaLogTransaksiTeks().contains("CUST010") : "Log transaksi tidak tercatat";
            System.out.println("[PASS] TC-06: Integrasi File I/O (.dat & .txt) berhasil.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-06: " + e.getMessage());
        } finally {
            new File(fileDbUji).delete();
            new File(fileLogUji).delete();
        }
    }
}