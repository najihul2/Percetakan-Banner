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

    public void simpanDataKeFile() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_percetakan.dat");
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);

            mesinPembeku.writeObject(this.daftarPesanan);
            mesinPembeku.writeObject(this.dataPelanggan);

            mesinPembeku.close();
            System.out.println("-> [SERIALIZATION] Seluruh data pesanan & pelanggan berhasil disimpan ke data_percetakan.dat!");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal menyimpan data ke file: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public boolean muatDataDariFile() {
        try {
            File cekFile = new File("data_percetakan.dat");
            if (!cekFile.exists()) {
                return false;
            }

            FileInputStream fileMasuk = new FileInputStream(cekFile);
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);

            this.daftarPesanan = (ArrayList<PesananBanner>) mesinPembangkit.readObject();
            this.dataPelanggan = (HashMap<String, Pelanggan>) mesinPembangkit.readObject();

            PesananBanner.totalPesanan = this.daftarPesanan.size();

            mesinPembangkit.close();
            System.out.println("-> [DESERIALIZATION] Data pesanan & pelanggan berhasil dimuat ulang dari data_percetakan.dat!");
            return true;
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal memuat data dari file: " + e.getMessage());
            return false;
        }
    }

    public void bacaLogTransaksi() {
        System.out.println("\n--- RIWAYAT LOG TRANSAKSI (log_percetakan.txt) ---");
        try {
            File fileLog = new File("log_percetakan.txt");
            if (!fileLog.exists()) {
                System.out.println("Belum ada file log transaksi yang tercatat.");
                return;
            }
            Scanner mesinBaca = new Scanner(fileLog);
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membuka file log: " + e.getMessage());
        }
    }

    public String getNamaToko() {
        return this.namaToko;
    }

    public int getJumlahPelanggan() {
        return this.dataPelanggan.size();
    }

    public String getSemuaPesananTeks() {
        if (this.daftarPesanan.isEmpty()) {
            return "Belum ada data pesanan banner yang tersimpan.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < this.daftarPesanan.size(); i++) {
            sb.append(i + 1).append(". ")
              .append(this.daftarPesanan.get(i).getInfoTeks())
              .append("\n");
        }
        return sb.toString();
    }

    public String cariPesananLiveTeks(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return getSemuaPesananTeks();
        }
        StringBuilder sb = new StringBuilder();
        int nomor = 1;
        for (PesananBanner p : this.daftarPesanan) {
            if (p.getNamaPelanggan().toLowerCase().contains(kataKunci.trim().toLowerCase())) {
                sb.append(nomor++).append(". ")
                  .append(p.getInfoTeks())
                  .append("\n");
            }
        }
        if (sb.length() == 0) {
            return "Tidak ada pesanan atas nama pelanggan: \"" + kataKunci + "\"";
        }
        return sb.toString();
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