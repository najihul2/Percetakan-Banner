package com.mycompany.percetakanbanner;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class PesananBanner implements Serializable {
    private static final long serialVersionUID = 1L;
    private String namaPelanggan;
    private double panjang;
    private double lebar;
    private int jumlah;

    private String finishing = "Lipat Pinggir";
    private LocalDate tanggalOrder;
    private String catatan = "-";
    private boolean prioritas = false;

    public static int totalPesanan = 0;

    public PesananBanner(String namaPelanggan, double panjang, double lebar, int jumlah) throws Exception {
        if (panjang <= 0 || lebar <= 0) {
            throw new IllegalArgumentException("Ukuran panjang dan lebar banner harus lebih dari 0 meter!");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pemesanan banner minimal 1 pcs!");
        }
        this.namaPelanggan = namaPelanggan;
        this.panjang = panjang;
        this.lebar = lebar;
        this.jumlah = jumlah;
        totalPesanan++;
    }

    public String getNamaPelanggan() { return this.namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }
    public double getPanjang() { return this.panjang; }
    public void setPanjang(double panjang) throws Exception {
        if (panjang <= 0) throw new IllegalArgumentException("Panjang harus lebih dari 0!");
        this.panjang = panjang;
    }
    public double getLebar() { return this.lebar; }
    public void setLebar(double lebar) throws Exception {
        if (lebar <= 0) throw new IllegalArgumentException("Lebar harus lebih dari 0!");
        this.lebar = lebar;
    }
    public int getJumlah() { return this.jumlah; }
    public void setJumlah(int jumlah) throws Exception {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah minimal 1!");
        this.jumlah = jumlah;
    }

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

    public void tampilkanInfo() {
        System.out.printf("Pelanggan: %-15s | Ukuran: %.1fm x %.1fm | Jml: %d",
                this.namaPelanggan, this.panjang, this.lebar, this.jumlah);
    }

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

    public void prosesCetak() {
        System.out.println(" -> Proses: Pesanan sedang dicetak pada mesin standar.");
    }
}