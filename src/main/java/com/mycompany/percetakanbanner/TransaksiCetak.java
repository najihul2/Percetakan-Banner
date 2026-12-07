package com.mycompany.percetakanbanner;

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
    }
}