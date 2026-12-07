package com.mycompany.percetakanbanner;

import java.util.ArrayList;
import java.util.HashMap;

public class TokoPercetakan {
    private String namaToko;
    private MesinCetak mesinUtama;
    private ArrayList<PesananBanner> daftarPesanan;
    private HashMap<String, Pelanggan> dataPelanggan;

    public TokoPercetakan(String namaToko) {
        this.namaToko = namaToko;
        this.mesinUtama = new MesinCetak("Mesin Large Format Solvent & Ecosolvent", 10);
        this.daftarPesanan = new ArrayList<>();
        this.dataPelanggan = new HashMap<>();
    }

    public void bukaPercetakan() {
        System.out.println("\n*** Menginisialisasi sistem " + this.namaToko + " ***");
        this.mesinUtama.nyalakanMesin();
    }

    public void tambahPesanan(PesananBanner pesanan) {
        this.daftarPesanan.add(pesanan);
        System.out.println(">> Sukses: Pesanan banner ditambahkan ke sistem! (Total Pesanan: " + this.daftarPesanan.size() + ")");
    }

    public void tambahPelanggan(Pelanggan pelanggan) {
        this.dataPelanggan.put(pelanggan.getIdPelanggan(), pelanggan);
        System.out.println(">> Berhasil menambahkan pelanggan langganan!");
    }

    public void lihatSemuaPesanan() {
        if (this.daftarPesanan.isEmpty()) {
            System.out.println("Belum ada data pesanan yang tersimpan.");
            return;
        }
        for (int i = 0; i < this.daftarPesanan.size(); i++) {
            System.out.print((i + 1) + ". ");
            this.daftarPesanan.get(i).tampilkanInfo();
            this.daftarPesanan.get(i).prosesCetak();
            this.daftarPesanan.get(i).hitungDendaKeterlambatan();

            if (this.daftarPesanan.get(i) instanceof DapatDipasang itemPasang) {
                itemPasang.prosesPemasanganFisik();
            }
            if (this.daftarPesanan.get(i) instanceof DapatDinilai itemNilai) {
                itemNilai.beriRating(5);
            }
            System.out.println();
        }
        System.out.println("Total Objek Pesanan Dibuat: " + PesananBanner.totalPesanan);
    }

    public void cariPesanan(String nama) throws PesananTidakDitemukanException {
        System.out.println("\n--- Hasil Pencarian Pelanggan: " + nama + " ---");
        boolean ditemukan = false;
        for (PesananBanner p : this.daftarPesanan) {
            if (p.getNamaPelanggan().equalsIgnoreCase(nama)) {
                p.tampilkanInfo();
                p.prosesCetak();
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            throw new PesananTidakDitemukanException("Gagal: Pesanan atas nama '" + nama + "' tidak ditemukan di sistem!");
        }
    }

    public void cariPelanggan(String id) {
        if (this.dataPelanggan.containsKey(id)) {
            System.out.println("Ditemukan! Nama Pelanggan: " + this.dataPelanggan.get(id).getNama());
        } else {
            System.out.println("Pelanggan dengan ID '" + id + "' tidak terdaftar.");
        }
    }

    public void lihatSemuaPelanggan() {
        System.out.println("Total Pelanggan Terdaftar: " + this.dataPelanggan.size());
        for (Pelanggan p : this.dataPelanggan.values()) {
            System.out.println("- ID: " + p.getIdPelanggan() + " | Nama: " + p.getNama());
        }
    }

    public Pelanggan getPelanggan(String id) {
        return this.dataPelanggan.get(id);
    }

    public PesananBanner getPesananIndex(int index) {
        return this.daftarPesanan.get(index);
    }

    public int getJumlahPesanan() {
        return this.daftarPesanan.size();
    }
}