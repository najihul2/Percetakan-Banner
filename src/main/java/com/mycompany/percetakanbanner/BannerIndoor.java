package com.mycompany.percetakanbanner;

public class BannerIndoor extends PesananBanner implements DapatDipasang, DapatDinilai {
    private String tipeLaminasi;

    public BannerIndoor(String namaPelanggan, double panjang, double lebar, int jumlah, String tipeLaminasi) throws Exception {
        super(namaPelanggan, panjang, lebar, jumlah);
        this.tipeLaminasi = tipeLaminasi;
    }

    public String getTipeLaminasi() {
        return this.tipeLaminasi;
    }

    public void setTipeLaminasi(String tipeLaminasi) {
        this.tipeLaminasi = tipeLaminasi;
    }

    @Override
    public double hitungTotalHarga() {
        double hargaPerMeter = 45000;
        if (!this.tipeLaminasi.equalsIgnoreCase("Tanpa Laminasi")) {
            hargaPerMeter += 10000;
        }
        return hitungLuas() * hargaPerMeter * getJumlah();
    }

    @Override
    public void hitungDendaKeterlambatan() {
        System.out.println(" -> Info Denda Indoor: Rp10.000/hari jika melewati batas pengambilan 3 hari.");
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
        System.out.printf(" | Tipe: Indoor (%s) | Total: Rp%,.0f\n", this.tipeLaminasi, hitungTotalHarga());
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Indoor]      %-15s | %.1fm x %.1fm | %d pcs | Laminasi: %-15s | Total: Rp%,.0f",
                getNamaPelanggan(), getPanjang(), getLebar(), getJumlah(), this.tipeLaminasi, hitungTotalHarga());
    }

    @Override
    public void prosesCetak() {
        System.out.println(" -> Proses Cetak: Menggunakan tinta Ecosolvent High-Resolution + laminasi " + this.tipeLaminasi + ".");
    }

    @Override
    public void prosesPemasanganFisik() {
        System.out.println(" -> Pemasangan: Siap dipasang pada standing X-Banner atau Roll-Up Banner.");
    }

    @Override
    public void beriRating(int bintang) {
        System.out.println(" -> Rating Kualitas Cetak Indoor: " + bintang + "/5 bintang.");
    }
}