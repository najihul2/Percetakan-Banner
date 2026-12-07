package com.mycompany.percetakanbanner;

import java.io.FileWriter;
import java.io.IOException;

public class TransaksiCetak {
    public static void prosesTransaksi(Pelanggan pelanggan, PesananBanner banner) {
        System.out.println("\n===== STRUK TRANSAKSI PERCETAKAN =====");
        System.out.println("Pelanggan : " + pelanggan.getNama() + " (" + pelanggan.getIdPelanggan() + ")");
        banner.tampilkanInfo();
        System.out.println("Status    : Berhasil dicatat dalam antrean produksi.");

        banner.prosesCetak();
        banner.hitungDendaKeterlambatan();

        if (banner instanceof DapatDipasang itemPasang) {
            itemPasang.prosesPemasanganFisik();
        }
        if (banner instanceof DapatDinilai itemNilai) {
            itemNilai.beriRating(5);
        }
        System.out.println("======================================");

        try {
            FileWriter pipaTulis = new FileWriter("log_percetakan.txt", true);
            String log = String.format("Pelanggan: %s (%s) | Pesanan: %s (%.1fm x %.1fm, %d pcs) | Total: Rp%.0f\n",
                    pelanggan.getNama(), pelanggan.getIdPelanggan(), banner.getNamaPelanggan(),
                    banner.getPanjang(), banner.getLebar(), banner.getJumlah(), banner.hitungTotalHarga());
            pipaTulis.write(log);
            pipaTulis.close();
            System.out.println("-> [FILE LOG] Riwayat transaksi berhasil ditulis ke log_percetakan.txt");
        } catch (IOException e) {
            System.out.println("-> [FILE ERROR] Gagal menulis log transaksi: " + e.getMessage());
        }
    }
}