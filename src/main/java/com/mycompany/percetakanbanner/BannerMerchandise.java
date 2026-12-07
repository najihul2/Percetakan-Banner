package com.mycompany.percetakanbanner;

public class BannerMerchandise extends PesananBanner implements DapatDinilai {
    private String jenisKain;

    public BannerMerchandise(String namaPelanggan, double panjang, double lebar, int jumlah, String jenisKain) throws Exception {
        super(namaPelanggan, panjang, lebar, jumlah);
        this.jenisKain = jenisKain;
    }

    public String getJenisKain() {
        return this.jenisKain;
    }

    public void setJenisKain(String jenisKain) {
        this.jenisKain = jenisKain;
    }

    @Override
    public double hitungTotalHarga() {
        double hargaPerMeter = this.jenisKain.toLowerCase().contains("satin") ? 55000 : 40000;
        return hitungLuas() * hargaPerMeter * getJumlah();
    }

    @Override
    public void hitungDendaKeterlambatan() {
        System.out.println(" -> Info Denda Merchandise: Rp12.000/hari jika melewati batas pengambilan 3 hari.");
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
        System.out.printf(" | Tipe: Merchandise (%s) | Total: Rp%,.0f\n", this.jenisKain, hitungTotalHarga());
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Merchandise] %-15s | %.1fm x %.1fm | %d pcs | Kain: %-19s | Total: Rp%,.0f",
                getNamaPelanggan(), getPanjang(), getLebar(), getJumlah(), this.jenisKain, hitungTotalHarga());
    }

    @Override
    public void prosesCetak() {
        System.out.println(" -> Proses Cetak: Menggunakan mesin Sublimasi Heat-Press pada bahan " + this.jenisKain + ".");
    }

    @Override
    public void beriRating(int bintang) {
        System.out.println(" -> Rating Kualitas Banner Kain: " + bintang + "/5 bintang.");
    }
}