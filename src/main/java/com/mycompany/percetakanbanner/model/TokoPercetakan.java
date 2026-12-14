package com.mycompany.percetakanbanner.model;

import java.io.*;
import java.time.LocalDate;
import java.util.*;

/**
 * Mengelola koleksi {@link PesananBanner}, keanggotaan {@link Pelanggan},
 * aturan validasi bisnis, transaksi cetak, serta penyimpanan data persisten berbasis File I/O.
 *
 * @author Tim PercetakanBanner
 * @version 2.0
 */
public class TokoPercetakan {
    private static final String DEFAULT_FILE_DATABASE = "data_percetakan.dat";
    private static final String DEFAULT_FILE_LOG = TransaksiCetak.DEFAULT_FILE_LOG;
    private static final int RATING_MINIMAL = 1;
    private static final int RATING_MAKSIMAL = 5;
    private static final int PANJANG_MINIMAL_NAMA_TOKO = 3;

    private String namaToko;
    private final String fileDatabase;
    private final String fileLog;
    private MesinCetak mesinUtama;
    private ArrayList<PesananBanner> daftarPesanan;
    private HashMap<String, Pelanggan> dataPelanggan;

    public TokoPercetakan(String namaToko) {
        this(namaToko, DEFAULT_FILE_DATABASE, DEFAULT_FILE_LOG);
    }

    public TokoPercetakan(String namaToko, String fileDatabase, String fileLog) {
        this.namaToko = namaToko;
        this.fileDatabase = fileDatabase;
        this.fileLog = fileLog;
        this.mesinUtama = new MesinCetak("Mesin Large Format Solvent & Ecosolvent", 10);
        this.daftarPesanan = new ArrayList<>();
        this.dataPelanggan = new HashMap<>();
    }

    public void bukaPercetakan() {
        this.mesinUtama.nyalakanMesin();
    }

    public String getNamaToko() { return this.namaToko; }

    public void setNamaToko(String namaToko) {
        if (namaToko == null || namaToko.trim().length() < PANJANG_MINIMAL_NAMA_TOKO) {
            throw new IllegalArgumentException("Nama percetakan minimal " + PANJANG_MINIMAL_NAMA_TOKO + " karakter.");
        }
        this.namaToko = namaToko.trim();
    }

    public int getJumlahPesanan() { return this.daftarPesanan.size(); }
    public int getJumlahPelanggan() { return this.dataPelanggan.size(); }
    public boolean isIdPelangganTerdaftar(String id) { return this.dataPelanggan.containsKey(id); }
    public Pelanggan getPelanggan(String id) { return this.dataPelanggan.get(id); }

    public PesananBanner getPesananIndex(int index) {
        if (index < 0 || index >= daftarPesanan.size()) {
            throw new IndexOutOfBoundsException("Indeks pesanan tidak valid.");
        }
        return this.daftarPesanan.get(index);
    }

    public List<PesananBanner> getDaftarPesanan() {
        return Collections.unmodifiableList(this.daftarPesanan);
    }

    public List<Pelanggan> getDaftarPelanggan() {
        return Collections.unmodifiableList(new ArrayList<>(this.dataPelanggan.values()));
    }

    public void tambahPesanan(PesananBanner pesanan) {
        if (pesanan == null) {
            throw new IllegalArgumentException("Objek pesanan tidak boleh null.");
        }
        this.daftarPesanan.add(pesanan);
    }

    /**
     * Mendaftarkan pelanggan baru setelah memvalidasi keunikan ID pelanggan.
     *
     * @param pelanggan objek {@link Pelanggan} yang akan didaftarkan
     * @throws IllegalArgumentException jika objek null atau ID pelanggan sudah terdaftar
     */
    public void tambahPelanggan(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Objek pelanggan tidak boleh null.");
        }
        if (dataPelanggan.containsKey(pelanggan.getIdPelanggan())) {
            throw new IllegalArgumentException(
                    "ID " + pelanggan.getIdPelanggan() + " sudah terdaftar (duplikasi ditolak).");
        }
        this.dataPelanggan.put(pelanggan.getIdPelanggan(), pelanggan);
    }

    public void hapusPesanan(int index) {
        if (index < 0 || index >= daftarPesanan.size()) {
            throw new IndexOutOfBoundsException("Indeks pesanan tidak valid.");
        }
        daftarPesanan.remove(index);
        PesananBanner.totalPesanan = daftarPesanan.size();
    }

    public PesananBanner cariPesananObjek(String namaPelanggan) throws PesananTidakDitemukanException {
        if (namaPelanggan == null || namaPelanggan.isBlank()) {
            throw new PesananTidakDitemukanException("Nama pencarian tidak boleh kosong.");
        }
        for (PesananBanner p : daftarPesanan) {
            if (p.getNamaPelanggan().equalsIgnoreCase(namaPelanggan.trim())) {
                return p;
            }
        }
        throw new PesananTidakDitemukanException(
                "Pesanan atas nama '" + namaPelanggan + "' tidak ditemukan di sistem.");
    }

    public boolean apakahDapatDinilai(int index) {
        return getPesananIndex(index) instanceof DapatDinilai;
    }

    public void beriRatingPesanan(int index, int bintang) {
        if (bintang < RATING_MINIMAL || bintang > RATING_MAKSIMAL) {
            throw new IllegalArgumentException(
                    "Rating harus bernilai antara " + RATING_MINIMAL + " hingga " + RATING_MAKSIMAL + ".");
        }
        PesananBanner target = getPesananIndex(index);
        if (!(target instanceof DapatDinilai itemNilai)) {
            throw new IllegalStateException(
                    "Pesanan \"" + target.getNamaPelanggan() + "\" tidak menerapkan kontrak DapatDinilai.");
        }
        itemNilai.beriRating(bintang);
    }

    /**
     * Memvalidasi aturan bisnis transaksi cetak dan mencatat log transaksi ke berkas teks.
     *
     * @param idPelanggan  ID pelanggan terdaftar
     * @param indexPesanan indeks pesanan banner yang diproses
     * @param tanggalCetak tanggal pencetakan banner
     * @return ringkasan struk transaksi cetak untuk ditampilkan pada antarmuka
     * @throws IOException              jika gagal menulis log ke berkas teks
     * @throws IllegalArgumentException jika ID pelanggan tidak ditemukan atau parameter kosong
     */
    public String prosesTransaksi(String idPelanggan, int indexPesanan, LocalDate tanggalCetak) throws IOException {
        if (idPelanggan == null || idPelanggan.isBlank() || tanggalCetak == null) {
            throw new IllegalArgumentException("ID pelanggan dan tanggal cetak wajib diisi.");
        }
        Pelanggan pelanggan = dataPelanggan.get(idPelanggan.trim().toUpperCase());
        if (pelanggan == null) {
            throw new IllegalArgumentException(
                    "ID \"" + idPelanggan + "\" belum terdaftar. Daftarkan di tab Pelanggan Langganan terlebih dahulu.");
        }
        PesananBanner item = getPesananIndex(indexPesanan);
        return TransaksiCetak.catatTransaksi(pelanggan, item, tanggalCetak, fileLog);
    }

    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileDatabase))) {
            oos.writeObject(this.daftarPesanan);
            oos.writeObject(this.dataPelanggan);
        }
    }

    @SuppressWarnings("unchecked")
    public boolean muatDataDariFile() throws IOException, ClassNotFoundException {
        File cekFile = new File(fileDatabase);
        if (!cekFile.exists()) {
            return false;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(cekFile))) {
            this.daftarPesanan = (ArrayList<PesananBanner>) ois.readObject();
            this.dataPelanggan = (HashMap<String, Pelanggan>) ois.readObject();
            PesananBanner.totalPesanan = this.daftarPesanan.size();
        }
        return true;
    }

    public String bacaLogTransaksiTeks() {
        File fileLogObj = new File(fileLog);
        if (!fileLogObj.exists()) {
            return "Belum ada catatan transaksi pada " + fileLog + ".";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner mesinBaca = new Scanner(fileLogObj)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.toString();
    }
}