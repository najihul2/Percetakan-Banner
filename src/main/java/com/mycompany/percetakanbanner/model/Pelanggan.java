package com.mycompany.percetakanbanner.model;

import java.io.Serializable;

/**
 * Entitas domain pelanggan member percetakan banner dengan validasi format ID dan email.
 */
public class Pelanggan implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final String POLA_ID_PELANGGAN = "^CUST\\d{3}$";
    public static final String POLA_EMAIL = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
    private static final int PANJANG_MINIMAL_NAMA = 3;

    private String idPelanggan;
    private String nama;
    private String email;

    public Pelanggan(String idPelanggan, String nama) {
        validasiIdDanNama(idPelanggan, nama);
        this.idPelanggan = idPelanggan.trim().toUpperCase();
        this.nama = nama.trim();
        this.email = "-";
    }

    public Pelanggan(String idPelanggan, String nama, String email) {
        validasiIdDanNama(idPelanggan, nama);
        if (email == null || !email.trim().matches(POLA_EMAIL)) {
            throw new IllegalArgumentException("Format email tidak valid (contoh: pelanggan@gmail.com).");
        }
        this.idPelanggan = idPelanggan.trim().toUpperCase();
        this.nama = nama.trim();
        this.email = email.trim();
    }

    private void validasiIdDanNama(String id, String nama) {
        if (id == null || !id.trim().toUpperCase().matches(POLA_ID_PELANGGAN)) {
            throw new IllegalArgumentException("ID Pelanggan harus berformat CUST diikuti 3 digit angka (cth: CUST004).");
        }
        if (nama == null || nama.trim().length() < PANJANG_MINIMAL_NAMA) {
            throw new IllegalArgumentException("Nama pelanggan minimal " + PANJANG_MINIMAL_NAMA + " karakter.");
        }
    }

    public String getIdPelanggan() { return this.idPelanggan; }
    public String getNama() { return this.nama; }
    public String getEmail() { return (this.email == null || this.email.isBlank()) ? "-" : this.email; }
}