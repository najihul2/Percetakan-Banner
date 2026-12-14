package com.mycompany.percetakanbanner.model;

public class BannerIndoor extends PesananBanner implements DapatDipasang, DapatDinilai {
    private static final long serialVersionUID = 1L;
    private static final double TARIF_PER_METER = 35000.0;
    private String tipeLaminasi;

    public BannerIndoor(String namaPelanggan, double panjang, double lebar, int jumlah, String tipeLaminasi) {
        super(namaPelanggan, panjang, lebar, jumlah);
        if (tipeLaminasi == null || tipeLaminasi.isBlank()) {
            throw new IllegalArgumentException("Tipe laminasi banner indoor wajib diisi.");
        }
        this.tipeLaminasi = tipeLaminasi.trim();
    }

    @Override
    public double hitungTotalHarga() {
        return hitungLuas() * TARIF_PER_METER * getJumlah();
    }

    @Override
    public void hitungDendaKeterlambatan() {
        System.out.println("-> Denda Indoor: Rp 3.000 / hari keterlambatan.");
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Indoor]      %s | Laminasi: %s", super.getInfoTeks(), tipeLaminasi);
    }

    @Override
    public void prosesPemasanganFisik() {
        System.out.println("-> [PROSES] Banner indoor dipasang pada tiang X-Banner / Roll-Up.");
    }

    @Override
    public void beriRating(int bintang) {
        System.out.println("-> [ULASAN INDOOR] Pesanan ini mendapat rating " + bintang + "/5 Bintang.");
    }
}