package com.mycompany.percetakanbanner.model;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Layanan pencatatan transaksi cetak banner ke dalam berkas log teks.
 */
public class TransaksiCetak {
    public static final String DEFAULT_FILE_LOG = "log_percetakan.txt";

    public static void prosesTransaksi(Pelanggan pelanggan, PesananBanner banner) throws IOException {
        catatTransaksi(pelanggan, banner, LocalDate.now(), DEFAULT_FILE_LOG);
    }

    public static String catatTransaksi(Pelanggan pelanggan, PesananBanner banner,
            LocalDate tanggalCetak, String pathLog) throws IOException {
        StringBuilder struk = new StringBuilder();
        struk.append("Pelanggan : ").append(pelanggan.getNama()).append(" (").append(pelanggan.getIdPelanggan()).append(")\n");
        struk.append("Pesanan   : ").append(banner.getNamaPelanggan()).append(" (")
             .append(banner.getPanjang()).append("m x ").append(banner.getLebar()).append("m, ")
             .append(banner.getJumlah()).append(" pcs)\n");
        struk.append("Total     : Rp").append(String.format("%,.0f", banner.hitungTotalHarga())).append("\n");
        struk.append("Tanggal   : ").append(tanggalCetak).append("\n");
        struk.append("Status    : Berhasil dicatat dalam antrean produksi.\n");

        if (banner instanceof DapatDipasang itemPasang) {
            itemPasang.prosesPemasanganFisik();
            struk.append("Finishing : Siap dipasang pada rangka / standing banner.");
        } else {
            struk.append("Finishing : Pengemasan kain / merchandise siap ambil.");
        }

        try (FileWriter pipaTulis = new FileWriter(pathLog, true)) {
            String log = String.format("[%s] Pelanggan: %s (%s) | Pesanan: %s (%.1fm x %.1fm, %d pcs) | Total: Rp%.0f\n",
                    tanggalCetak, pelanggan.getNama(), pelanggan.getIdPelanggan(),
                    banner.getNamaPelanggan(), banner.getPanjang(), banner.getLebar(),
                    banner.getJumlah(), banner.hitungTotalHarga());
            pipaTulis.write(log);
        }

        return struk.toString();
    }
}