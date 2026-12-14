package com.mycompany.percetakanbanner.controller;

import com.mycompany.percetakanbanner.model.*;
import com.mycompany.percetakanbanner.view.DialogHelper;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

/**
 * Controller utama untuk mengatur alur interaksi antarmuka DashboardView.fxml
 * dengan lapisan Model {@link TokoPercetakan}.
 *
 * @author Tim PercetakanBanner
 * @version 2.0
 */
public class DashboardController {
    private static final String STYLE_ERROR_BORDER = "-fx-border-color: #dc2626;";
    private static final int PANJANG_MINIMAL_TEKS = 3;
    private static final List<String> DAFTAR_FINISHING = List.of(
            "Mata Ayam (Ring)", "Lipat Pinggir", "Selongsong Kayu", "Standing X-Banner", "Tanpa Finishing");

    private TokoPercetakan percetakan;
    private Runnable onLogoutCallback;
    private final List<Integer> indeksTampil = new ArrayList<>();

    @FXML private Label lblJudulToko;
    @FXML private Label lblOperatorAktif;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    @FXML private ToggleGroup tgTipeBanner;
    @FXML private RadioButton rbOutdoor;
    @FXML private RadioButton rbIndoor;
    @FXML private RadioButton rbMerchandise;

    @FXML private TextField tfPelanggan;
    @FXML private Label lblErrorPelanggan;
    @FXML private TextField tfPanjang;
    @FXML private Label lblErrorPanjang;
    @FXML private TextField tfLebar;
    @FXML private Label lblErrorLebar;
    @FXML private TextField tfJumlah;
    @FXML private Label lblErrorJumlah;
    @FXML private ComboBox<String> cbFinishing;
    @FXML private Label lblErrorFinishing;
    @FXML private DatePicker dpTanggalOrder;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblKhusus;
    @FXML private TextField tfKhusus;
    @FXML private Label lblErrorKhusus;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkPrioritas;

    @FXML private TextField tfCariPesanan;
    @FXML private ListView<String> lvPesanan;

    @FXML private TextField tfIdPelanggan;
    @FXML private Label lblErrorId;
    @FXML private TextField tfNamaMember;
    @FXML private Label lblErrorNamaMember;
    @FXML private TextField tfEmailMember;
    @FXML private Label lblErrorEmail;
    @FXML private CheckBox chkSetujuSyarat;
    @FXML private Label lblErrorSyarat;
    @FXML private ListView<String> lvPelanggan;

    @FXML private TextField tfIdTransaksi;
    @FXML private ComboBox<String> cbPilihPesanan;
    @FXML private DatePicker dpTanggalCetak;
    @FXML private TextArea taLogTransaksi;

    @FXML
    public void initialize() {
        cbFinishing.getItems().addAll(DAFTAR_FINISHING);
        dpTanggalOrder.setValue(LocalDate.now());
        dpTanggalCetak.setValue(LocalDate.now());
    }

    /**
     * Menyuntikkan objek Model {@link TokoPercetakan} dan data sesi operator ke Controller.
     *
     * @param toko         objek pengelola data percetakan
     * @param namaOperator nama operator yang sedang login
     * @param onLogout     callback untuk kembali ke halaman login
     */
    public void initData(TokoPercetakan toko, String namaOperator, Runnable onLogout) {
        this.percetakan = toko;
        this.onLogoutCallback = onLogout;

        lblJudulToko.setText(percetakan.getNamaToko().toUpperCase());
        lblOperatorAktif.setText("Operator: " + namaOperator);
        refreshSemuaTampilan();
    }

    @FXML
    private void handlePilihTipe(ActionEvent event) {
        if (rbOutdoor.isSelected()) {
            lblKhusus.setText("Jenis Bahan:");
            tfKhusus.setPromptText("Contoh: Flexi China 280g");
        } else if (rbIndoor.isSelected()) {
            lblKhusus.setText("Tipe Laminasi:");
            tfKhusus.setPromptText("Contoh: Glossy / Doff");
        } else {
            lblKhusus.setText("Jenis Kain:");
            tfKhusus.setPromptText("Contoh: Kain TC Import");
        }
        lblErrorKhusus.setText("");
        tfKhusus.setStyle("");
    }

    @FXML
    private void handleAksiPesanan(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnTambahPesanan".equals(sumber.getId())) {
            prosesTambahPesanan();
        } else if ("btnResetPesanan".equals(sumber.getId())) {
            resetFormPesanan();
            lblStatusBar.setText("Form pesanan dibersihkan.");
        }
    }

    @FXML
    private void handleKeyFormPesanan(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahPesanan();
        }
    }

    private void prosesTambahPesanan() {
        if (!validasiInputPesanan()) {
            return;
        }
        try {
            PesananBanner pesananBaru = buatPesananDariForm();
            String namaTersimpan = pesananBaru.getNamaPelanggan();
            percetakan.tambahPesanan(pesananBaru);

            resetFormPesanan();
            refreshSemuaTampilan();

            lblStatusBar.setText("Pesanan \"" + namaTersimpan + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Pesanan berhasil ditambahkan ke " + percetakan.getNamaToko() + ".");
        } catch (NumberFormatException e) {
            setErrorField(tfPanjang, lblErrorPanjang, "Pastikan panjang, lebar, dan jumlah berupa angka.");
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data",
                    "NumberFormatException Terdeteksi",
                    "Kolom Panjang, Lebar, dan Jumlah hanya boleh diisi angka valid.");
        } catch (IllegalArgumentException e) {
            setErrorField(tfPanjang, lblErrorPanjang, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar",
                    "Ukuran / Jumlah Tidak Valid", e.getMessage());
        }
    }

    private boolean validasiInputPesanan() {
        bersihkanErrorPesanan();
        boolean isValid = true;

        String pelanggan = tfPelanggan.getText().trim();
        if (pelanggan.isEmpty()) {
            setErrorField(tfPelanggan, lblErrorPelanggan, "Nama pelanggan wajib diisi.");
            isValid = false;
        } else if (pelanggan.length() < PANJANG_MINIMAL_TEKS) {
            setErrorField(tfPelanggan, lblErrorPelanggan, "Nama pelanggan minimal " + PANJANG_MINIMAL_TEKS + " karakter.");
            isValid = false;
        }

        if (tfPanjang.getText().trim().isEmpty()) {
            setErrorField(tfPanjang, lblErrorPanjang, "Panjang banner wajib diisi.");
            isValid = false;
        }
        if (tfLebar.getText().trim().isEmpty()) {
            setErrorField(tfLebar, lblErrorLebar, "Lebar banner wajib diisi.");
            isValid = false;
        }
        if (tfJumlah.getText().trim().isEmpty()) {
            setErrorField(tfJumlah, lblErrorJumlah, "Jumlah pesanan wajib diisi.");
            isValid = false;
        }
        if (cbFinishing.getValue() == null) {
            cbFinishing.setStyle(STYLE_ERROR_BORDER);
            lblErrorFinishing.setText("Silakan pilih jenis finishing.");
            isValid = false;
        }

        LocalDate tanggalOrder = dpTanggalOrder.getValue();
        if (tanggalOrder == null) {
            dpTanggalOrder.setStyle(STYLE_ERROR_BORDER);
            lblErrorTanggal.setText("Tanggal order wajib dipilih.");
            isValid = false;
        } else if (tanggalOrder.isAfter(LocalDate.now())) {
            dpTanggalOrder.setStyle(STYLE_ERROR_BORDER);
            lblErrorTanggal.setText("Tanggal order tidak boleh melebihi hari ini.");
            isValid = false;
        }

        if (tfKhusus.getText().trim().isEmpty()) {
            setErrorField(tfKhusus, lblErrorKhusus, "Kolom ini wajib diisi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Data Pesanan Belum Lengkap",
                    "Periksa kembali kolom yang ditandai warna merah sebelum menyimpan.");
        }
        return isValid;
    }

    private PesananBanner buatPesananDariForm() {
        String pelanggan = tfPelanggan.getText().trim();
        double panjang = Double.parseDouble(tfPanjang.getText().trim());
        double lebar = Double.parseDouble(tfLebar.getText().trim());
        int jumlah = Integer.parseInt(tfJumlah.getText().trim());
        String teksKhusus = tfKhusus.getText().trim();

        PesananBanner pesananBaru;
        if (rbOutdoor.isSelected()) {
            pesananBaru = new BannerOutdoor(pelanggan, panjang, lebar, jumlah, teksKhusus);
        } else if (rbIndoor.isSelected()) {
            pesananBaru = new BannerIndoor(pelanggan, panjang, lebar, jumlah, teksKhusus);
        } else {
            pesananBaru = new BannerMerchandise(pelanggan, panjang, lebar, jumlah, teksKhusus);
        }

        pesananBaru.setFinishing(cbFinishing.getValue());
        pesananBaru.setTanggalOrder(dpTanggalOrder.getValue());
        pesananBaru.setCatatan(taCatatan.getText().trim());
        pesananBaru.setPrioritas(chkPrioritas.isSelected());
        return pesananBaru;
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListPesanan(tfCariPesanan.getText());
        lblStatusBar.setText("Filter aktif: \"" + tfCariPesanan.getText() + "\"");
    }

    @FXML
    private void handleKlikDaftarPesanan(MouseEvent event) {
        int idxList = lvPesanan.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) return;

        PesananBanner terpilih = percetakan.getPesananIndex(indeksTampil.get(idxList));

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Pesanan Banner",
                    terpilih.getNamaPelanggan(), terpilih.getDetailLengkap());
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format(
                    "Klik kanan pada '%s' di koordinat (%.0f, %.0f) — Gunakan tombol di bawah untuk Rating/Hapus.",
                    terpilih.getNamaPelanggan(), event.getX(), event.getY()));
        }
    }

    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Pesanan (Exact)", "Pencarian Nama Pelanggan Tepat",
                "Masukkan nama lengkap pelanggan:", "");

        hasil.ifPresent(namaCari -> {
            if (namaCari.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong", "Nama pencarian tidak boleh kosong.");
                return;
            }
            try {
                PesananBanner ditemukan = percetakan.cariPesananObjek(namaCari);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pesanan Ditemukan",
                        ditemukan.getNamaPelanggan(), ditemukan.getDetailLengkap());
            } catch (PesananTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Ditemukan",
                        "Custom Exception Tertangkap", e.getMessage());
            }
        });
    }

    @FXML
    private void handleBeriRating(ActionEvent event) {
        int idxList = lvPesanan.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan",
                    "Pilih terlebih dahulu satu pesanan pada daftar sebelum memberi rating.");
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        PesananBanner terpilih = percetakan.getPesananIndex(idxAsli);

        if (!percetakan.apakahDapatDinilai(idxAsli)) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Didukung",
                    "Pesanan \"" + terpilih.getNamaPelanggan() + "\" tidak mendukung fitur rating.");
            return;
        }

        List<Integer> pilihanBintang = List.of(1, 2, 3, 4, 5);
        Optional<Integer> hasilRating = DialogHelper.tampilkanPilihan(
                "Beri Rating Kualitas Cetak", "Ulasan untuk: " + terpilih.getNamaPelanggan(),
                "Pilih jumlah bintang (1 - 5):", 5, pilihanBintang);

        hasilRating.ifPresent(bintang -> {
            try {
                percetakan.beriRatingPesanan(idxAsli, bintang);
                lblStatusBar.setText("Rating " + bintang + "/5 diberikan untuk \"" + terpilih.getNamaPelanggan() + "\".");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Rating Tersimpan",
                        "Terima kasih! Anda memberi " + bintang + "/5 bintang untuk \"" + terpilih.getNamaPelanggan() + "\".");
            } catch (IllegalArgumentException | IllegalStateException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Memberi Rating", e.getMessage());
            }
        });
    }

    @FXML
    private void handleHapusPesanan(ActionEvent event) {
        int idxList = lvPesanan.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih pesanan yang ingin dihapus dari daftar terlebih dahulu.");
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        PesananBanner target = percetakan.getPesananIndex(idxAsli);

        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Penghapusan",
                "Hapus Pesanan: " + target.getNamaPelanggan(),
                "Apakah Anda yakin ingin menghapus pesanan ini secara permanen?");

        if (setuju) {
            percetakan.hapusPesanan(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Pesanan \"" + target.getNamaPelanggan() + "\" telah dihapus.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus", "Data pesanan berhasil dihapus.");
        }
    }

    @FXML
    private void handleAksiMember(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnResetMember".equals(sumber.getId())) {
            resetFormMember();
            return;
        }
        prosesDaftarMember();
    }

    private void prosesDaftarMember() {
        if (!validasiFormMember()) {
            return;
        }
        String id = tfIdPelanggan.getText().trim().toUpperCase();
        String nama = tfNamaMember.getText().trim();
        String email = tfEmailMember.getText().trim();

        try {
            percetakan.tambahPelanggan(new Pelanggan(id, nama, email));
            resetFormMember();
            refreshSemuaTampilan();
            lblStatusBar.setText("Pelanggan baru terdaftar: " + nama + " (" + id + ")");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pendaftaran Sukses",
                    "Pelanggan " + nama + " berhasil didaftarkan ke HashMap toko.");
        } catch (IllegalArgumentException e) {
            setErrorField(tfIdPelanggan, lblErrorId, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Pendaftaran Ditolak", e.getMessage());
        }
    }

    private boolean validasiFormMember() {
        bersihkanErrorMember();
        boolean isValid = true;

        String id = tfIdPelanggan.getText().trim().toUpperCase();
        String nama = tfNamaMember.getText().trim();
        String email = tfEmailMember.getText().trim();

        if (id.isEmpty()) {
            setErrorField(tfIdPelanggan, lblErrorId, "ID Pelanggan wajib diisi.");
            isValid = false;
        } else if (!id.matches(Pelanggan.POLA_ID_PELANGGAN)) {
            setErrorField(tfIdPelanggan, lblErrorId, "Format ID harus CUST diikuti 3 digit angka (cth: CUST004).");
            isValid = false;
        }

        if (nama.isEmpty()) {
            setErrorField(tfNamaMember, lblErrorNamaMember, "Nama pelanggan wajib diisi.");
            isValid = false;
        } else if (nama.length() < PANJANG_MINIMAL_TEKS) {
            setErrorField(tfNamaMember, lblErrorNamaMember, "Nama minimal " + PANJANG_MINIMAL_TEKS + " karakter.");
            isValid = false;
        }

        if (!email.matches(Pelanggan.POLA_EMAIL)) {
            setErrorField(tfEmailMember, lblErrorEmail, "Format email tidak valid (cth: pelanggan@gmail.com).");
            isValid = false;
        }

        if (!chkSetujuSyarat.isSelected()) {
            lblErrorSyarat.setText("Wajib menyetujui ketentuan DP & pengambilan.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Pelanggan Gagal",
                    "Periksa kembali kolom ID, Nama, Email, dan persetujuan ketentuan.");
        }
        return isValid;
    }

    @FXML
    private void handleProsesTransaksi(ActionEvent event) {
        String id = tfIdTransaksi.getText().trim().toUpperCase();
        int idxPesanan = cbPilihPesanan.getSelectionModel().getSelectedIndex();
        LocalDate tglCetak = dpTanggalCetak.getValue();

        if (id.isEmpty() || idxPesanan < 0 || tglCetak == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Form Belum Lengkap",
                    "Lengkapi ID Pelanggan, pilihan pesanan banner, dan tanggal cetak.");
            return;
        }

        try {
            String struk = percetakan.prosesTransaksi(id, idxPesanan, tglCetak);
            taLogTransaksi.setText(percetakan.bacaLogTransaksiTeks());
            lblStatusBar.setText("Transaksi cetak dicatat untuk ID " + id + ".");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Transaksi Cetak",
                    "Transaksi Berhasil", struk);
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Transaksi Ditolak", e.getMessage());
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Mencatat Log",
                    "Gagal menulis log_percetakan.txt: " + e.getMessage());
        }
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogTransaksi.setText(percetakan.bacaLogTransaksiTeks());
        lblStatusBar.setText("File log_percetakan.txt berhasil dimuat ulang.");
    }

    @FXML
    private void handleUbahNamaToko(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Toko", "Pembaruan Identitas Sistem",
                "Masukkan nama percetakan baru:", percetakan.getNamaToko());

        hasil.ifPresent(namaBaru -> {
            try {
                percetakan.setNamaToko(namaBaru);
                lblJudulToko.setText(percetakan.getNamaToko().toUpperCase());
                lblStatusBar.setText("Nama percetakan diubah menjadi: " + percetakan.getNamaToko());
            } catch (IllegalArgumentException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Tidak Valid", e.getMessage());
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        try {
            percetakan.simpanDataKeFile();
            lblStatusBar.setText("Data percetakan berhasil disimpan ke data_percetakan.dat.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                    "Seluruh data pesanan dan pelanggan telah diserialisasi ke data_percetakan.dat.");
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan",
                    "Terjadi kesalahan saat menulis data_percetakan.dat: " + e.getMessage());
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout", "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?");
        if (setuju && onLogoutCallback != null) {
            try {
                percetakan.simpanDataKeFile();
            } catch (IOException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Peringatan Simpan Data",
                        "Gagal menyimpan otomatis saat logout: " + e.getMessage());
            }
            onLogoutCallback.run();
        }
    }

    private void refreshSemuaTampilan() {
        muatListPesanan(tfCariPesanan.getText());

        lvPelanggan.getItems().clear();
        for (Pelanggan p : percetakan.getDaftarPelanggan()) {
            lvPelanggan.getItems().add(p.getIdPelanggan() + " — " + p.getNama() + " (" + p.getEmail() + ")");
        }

        cbPilihPesanan.getItems().clear();
        for (PesananBanner b : percetakan.getDaftarPesanan()) {
            cbPilihPesanan.getItems().add(b.getNamaPelanggan() + " (" + b.getPanjang() + "m x " + b.getLebar() + "m, " + b.getJumlah() + " pcs)");
        }

        taLogTransaksi.setText(percetakan.bacaLogTransaksiTeks());
        lblStatistik.setText("Pesanan: " + percetakan.getJumlahPesanan()
                + " | Pelanggan: " + percetakan.getJumlahPelanggan());
    }

    private void muatListPesanan(String filter) {
        lvPesanan.getItems().clear();
        indeksTampil.clear();

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        List<PesananBanner> semua = percetakan.getDaftarPesanan();

        for (int i = 0; i < semua.size(); i++) {
            PesananBanner b = semua.get(i);
            if (kunci.isEmpty() || b.getNamaPelanggan().toLowerCase().contains(kunci)) {
                lvPesanan.getItems().add((indeksTampil.size() + 1) + ". " + b.getInfoTeks()
                        + " [" + b.getFinishing() + "]");
                indeksTampil.add(i);
            }
        }
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        field.setStyle(STYLE_ERROR_BORDER);
        labelError.setText(pesan);
    }

    private void bersihkanErrorPesanan() {
        tfPelanggan.setStyle(""); lblErrorPelanggan.setText("");
        tfPanjang.setStyle(""); lblErrorPanjang.setText("");
        tfLebar.setStyle(""); lblErrorLebar.setText("");
        tfJumlah.setStyle(""); lblErrorJumlah.setText("");
        cbFinishing.setStyle(""); lblErrorFinishing.setText("");
        dpTanggalOrder.setStyle(""); lblErrorTanggal.setText("");
        tfKhusus.setStyle(""); lblErrorKhusus.setText("");
    }

    private void resetFormPesanan() {
        bersihkanErrorPesanan();
        tfPelanggan.clear();
        tfPanjang.clear();
        tfLebar.clear();
        tfJumlah.clear();
        tfKhusus.clear();
        taCatatan.clear();
        cbFinishing.setValue(null);
        dpTanggalOrder.setValue(LocalDate.now());
        chkPrioritas.setSelected(false);
    }

    private void bersihkanErrorMember() {
        tfIdPelanggan.setStyle(""); lblErrorId.setText("");
        tfNamaMember.setStyle(""); lblErrorNamaMember.setText("");
        tfEmailMember.setStyle(""); lblErrorEmail.setText("");
        lblErrorSyarat.setText("");
    }

    private void resetFormMember() {
        bersihkanErrorMember();
        tfIdPelanggan.clear();
        tfNamaMember.clear();
        tfEmailMember.clear();
        chkSetujuSyarat.setSelected(false);
    }
}