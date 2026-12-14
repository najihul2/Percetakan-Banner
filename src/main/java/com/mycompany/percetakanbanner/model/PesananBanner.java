package com.mycompany.percetakanbanner.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Kelas abstrak induk untuk seluruh jenis pesanan percetakan banner.
 * Menegakkan validasi ukuran dan jumlah pesanan pada lapisan Model.
 *
 * @author Tim PercetakanBanner
 * @version 2.0
 */
public abstract class PesananBanner implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final double UKURAN_MINIMAL = 0.1;
    public static final int JUMLAH_MINIMAL = 1;

    private String namaPelanggan;
    private double panjang;
    private double lebar;
    private int jumlah;
    private String finishing = "Lipat Pinggir";
    private LocalDate tanggalOrder;
    private String catatan = "-";
    private boolean prioritas = false;

    public static int totalPesanan = 0;

    public PesananBanner(String namaPelanggan, double panjang, double lebar, int jumlah) {
        if (namaPelanggan == null || namaPelanggan.isBlank()) {
            throw new IllegalArgumentException("Nama pelanggan wajib diisi.");
        }
        if (panjang < UKURAN_MINIMAL || lebar < UKURAN_MINIMAL) {
            throw new IllegalArgumentException("Panjang dan lebar banner minimal " + UKURAN_MINIMAL + " meter!");
        }
        if (jumlah < JUMLAH_MINIMAL) {
            throw new IllegalArgumentException("Jumlah pemesanan minimal " + JUMLAH_MINIMAL + " pcs!");
        }
        this.namaPelanggan = namaPelanggan.trim();
        this.panjang = panjang;
        this.lebar = lebar;
        this.jumlah = jumlah;
        totalPesanan++;
    }

    public String getNamaPelanggan() { return this.namaPelanggan; }
    public double getPanjang() { return this.panjang; }
    public double getLebar() { return this.lebar; }
    public int getJumlah() { return this.jumlah; }

    public String getFinishing() { return (finishing == null) ? "Lipat Pinggir" : finishing; }
    public void setFinishing(String finishing) { this.finishing = finishing; }
    public LocalDate getTanggalOrder() { return tanggalOrder; }
    public void setTanggalOrder(LocalDate tanggalOrder) { this.tanggalOrder = tanggalOrder; }
    public String getCatatan() { return (catatan == null || catatan.isBlank()) ? "-" : catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }
    public boolean isPrioritas() { return prioritas; }
    public void setPrioritas(boolean prioritas) { this.prioritas = prioritas; }

    public double hitungLuas() {
        return this.panjang * this.lebar;
    }

    public abstract double hitungTotalHarga();
    public abstract void hitungDendaKeterlambatan();

    public String getInfoTeks() {
        return String.format("Pelanggan: %-15s | Ukuran: %.1fm x %.1fm | Jml: %d pcs | Total: Rp%,.0f",
                this.namaPelanggan, this.panjang, this.lebar, this.jumlah, hitungTotalHarga());
    }

    public String getDetailLengkap() {
        String tgl = (tanggalOrder != null) ? tanggalOrder.toString() : "-";
        String statusPrioritas = prioritas ? "Express (Prioritas)" : "Reguler";
        return getInfoTeks()
                + "\nFinishing      : " + getFinishing()
                + "\nTanggal Order  : " + tgl
                + "\nLayanan        : " + statusPrioritas
                + "\nCatatan Desain : " + getCatatan();
    }
}