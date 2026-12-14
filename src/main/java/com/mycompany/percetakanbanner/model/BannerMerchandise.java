package com.mycompany.percetakanbanner.model;

public class BannerMerchandise extends PesananBanner implements DapatDinilai {
    private static final long serialVersionUID = 1L;
    private static final double TARIF_PER_METER = 45000.0;
    private String jenisKain;

    public BannerMerchandise(String namaPelanggan, double panjang, double lebar, int jumlah, String jenisKain) {
        super(namaPelanggan, panjang, lebar, jumlah);
        if (jenisKain == null || jenisKain.isBlank()) {
            throw new IllegalArgumentException("Jenis kain merchandise wajib diisi.");
        }
        this.jenisKain = jenisKain.trim();
    }

    @Override
    public double hitungTotalHarga() {
        return hitungLuas() * TARIF_PER_METER * getJumlah();
    }

    @Override
    public void hitungDendaKeterlambatan() {
        System.out.println("-> Denda Merchandise: Rp 4.000 / hari keterlambatan.");
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Merchandise] %s | Kain: %s", super.getInfoTeks(), jenisKain);
    }

    @Override
    public void beriRating(int bintang) {
        System.out.println("-> [ULASAN MERCHANDISE] Pesanan ini mendapat rating " + bintang + "/5 Bintang.");
    }
}