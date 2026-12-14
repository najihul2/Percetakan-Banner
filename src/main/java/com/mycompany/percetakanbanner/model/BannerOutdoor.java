package com.mycompany.percetakanbanner.model;

public class BannerOutdoor extends PesananBanner implements DapatDipasang, DapatDinilai {
    private static final long serialVersionUID = 1L;
    private static final double TARIF_PER_METER = 25000.0;
    private String jenisBahan;

    public BannerOutdoor(String namaPelanggan, double panjang, double lebar, int jumlah, String jenisBahan) {
        super(namaPelanggan, panjang, lebar, jumlah);
        if (jenisBahan == null || jenisBahan.isBlank()) {
            throw new IllegalArgumentException("Jenis bahan banner outdoor wajib diisi.");
        }
        this.jenisBahan = jenisBahan.trim();
    }

    @Override
    public double hitungTotalHarga() {
        return hitungLuas() * TARIF_PER_METER * getJumlah();
    }

    @Override
    public void hitungDendaKeterlambatan() {
        System.out.println("-> Denda Outdoor: Rp 5.000 / hari keterlambatan.");
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Outdoor]     %s | Bahan: %s", super.getInfoTeks(), jenisBahan);
    }

    @Override
    public void prosesPemasanganFisik() {
        System.out.println("-> [PROSES] Banner outdoor dipasang pada rangka baliho/spanduk.");
    }

    @Override
    public void beriRating(int bintang) {
        System.out.println("-> [ULASAN OUTDOOR] Pesanan ini mendapat rating " + bintang + "/5 Bintang.");
    }
}