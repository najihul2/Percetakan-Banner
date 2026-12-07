package com.mycompany.percetakanbanner;

public class BannerOutdoor extends PesananBanner implements DapatDipasang, DapatDinilai {
    private String jenisBahan;

    public BannerOutdoor(String namaPelanggan, double panjang, double lebar, int jumlah, String jenisBahan) throws Exception {
        super(namaPelanggan, panjang, lebar, jumlah);
        this.jenisBahan = jenisBahan;
    }

    public String getJenisBahan() {
        return this.jenisBahan;
    }

    public void setJenisBahan(String jenisBahan) {
        this.jenisBahan = jenisBahan;
    }

    @Override
    public double hitungTotalHarga() {
        double hargaPerMeter = this.jenisBahan.toLowerCase().contains("korchin") ? 35000 : 25000;
        return hitungLuas() * hargaPerMeter * getJumlah();
    }

    @Override
    public void hitungDendaKeterlambatan() {
        System.out.println(" -> Info Denda Outdoor: Rp15.000/hari jika melewati batas pengambilan 3 hari.");
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
        System.out.printf(" | Tipe: Outdoor (%s) | Total: Rp%,.0f\n", this.jenisBahan, hitungTotalHarga());
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Outdoor]     %-15s | %.1fm x %.1fm | %d pcs | Bahan: %-18s | Total: Rp%,.0f",
                getNamaPelanggan(), getPanjang(), getLebar(), getJumlah(), this.jenisBahan, hitungTotalHarga());
    }

    @Override
    public void prosesCetak() {
        System.out.println(" -> Proses Cetak: Menggunakan tinta Solvent tahan cuaca & sinar UV.");
    }

    @Override
    public void prosesPemasanganFisik() {
        System.out.println(" -> Pemasangan: Finishing mata ayam (ring) & siap dipasang pada rangka baliho.");
    }

    @Override
    public void beriRating(int bintang) {
        System.out.println(" -> Rating Kualitas Cetak Outdoor: " + bintang + "/5 bintang.");
    }
}