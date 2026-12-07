package com.mycompany.percetakanbanner;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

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
    }

    public void tambahPelanggan(Pelanggan pelanggan) {
        this.dataPelanggan.put(pelanggan.getIdPelanggan(), pelanggan);
    }

    public void simpanDataKeFile() {
        try (ObjectOutputStream mesinPembeku = new ObjectOutputStream(new FileOutputStream("data_percetakan.dat"))) {
            mesinPembeku.writeObject(this.daftarPesanan);
            mesinPembeku.writeObject(this.dataPelanggan);
            System.out.println("-> [SERIALIZATION] Data berhasil disimpan ke data_percetakan.dat!");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public boolean muatDataDariFile() {
        try {
            File cekFile = new File("data_percetakan.dat");
            if (!cekFile.exists()) return false;

            try (ObjectInputStream mesinPembangkit = new ObjectInputStream(new FileInputStream(cekFile))) {
                this.daftarPesanan = (ArrayList<PesananBanner>) mesinPembangkit.readObject();
                this.dataPelanggan = (HashMap<String, Pelanggan>) mesinPembangkit.readObject();
                PesananBanner.totalPesanan = this.daftarPesanan.size();
            }
            return true;
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal memuat data: " + e.getMessage());
            return false;
        }
    }

    public String getNamaToko() { return this.namaToko; }
    public void setNamaToko(String namaToko) { this.namaToko = namaToko; }
    public int getJumlahPesanan() { return this.daftarPesanan.size(); }
    public int getJumlahPelanggan() { return this.dataPelanggan.size(); }
    public Pelanggan getPelanggan(String id) { return this.dataPelanggan.get(id); }
    public boolean isIdPelangganTerdaftar(String id) { return this.dataPelanggan.containsKey(id); }
    public PesananBanner getPesananIndex(int index) { return this.daftarPesanan.get(index); }
    public ArrayList<PesananBanner> getDaftarPesanan() { return this.daftarPesanan; }
    public ArrayList<Pelanggan> getDaftarPelanggan() { return new ArrayList<>(this.dataPelanggan.values()); }

    public void hapusPesanan(int index) {
        if (index < 0 || index >= daftarPesanan.size()) {
            throw new IndexOutOfBoundsException("Indeks pesanan tidak valid.");
        }
        daftarPesanan.remove(index);
        PesananBanner.totalPesanan = daftarPesanan.size();
    }

    public PesananBanner cariPesananObjek(String namaPelanggan) throws PesananTidakDitemukanException {
        for (PesananBanner p : daftarPesanan) {
            if (p.getNamaPelanggan().equalsIgnoreCase(namaPelanggan.trim())) {
                return p;
            }
        }
        throw new PesananTidakDitemukanException(
                "Pesanan atas nama '" + namaPelanggan + "' tidak ditemukan di sistem.");
    }

    public String bacaLogTransaksiTeks() {
        File fileLog = new File("log_percetakan.txt");
        if (!fileLog.exists()) {
            return "Belum ada catatan transaksi pada log_percetakan.txt.";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner mesinBaca = new Scanner(fileLog)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.toString();
    }
}