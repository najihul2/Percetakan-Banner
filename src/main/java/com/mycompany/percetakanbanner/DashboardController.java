package com.mycompany.percetakanbanner;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class DashboardController {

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
        cbFinishing.getItems().addAll("Mata Ayam (Ring)", "Lipat Pinggir", "Selongsong Kayu", "Standing X-Banner", "Tanpa Finishing");
        dpTanggalOrder.setValue(LocalDate.now());
        dpTanggalCetak.setValue(LocalDate.now());
    }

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
        bersihkanErrorPesanan();
        boolean isValid = true;

        String pelanggan = tfPelanggan.getText().trim();
        String teksPanjang = tfPanjang.getText().trim();
        String teksLebar = tfLebar.getText().trim();
        String teksJumlah = tfJumlah.getText().trim();
        String finishing = cbFinishing.getValue();
        LocalDate tanggalOrder = dpTanggalOrder.getValue();
        String teksKhusus = tfKhusus.getText().trim();

        if (pelanggan.isEmpty()) {
            setErrorField(tfPelanggan, lblErrorPelanggan, "Nama pelanggan wajib diisi.");
            isValid = false;
        } else if (pelanggan.length() < 3) {
            setErrorField(tfPelanggan, lblErrorPelanggan, "Nama pelanggan minimal 3 karakter.");
            isValid = false;
        }

        if (teksPanjang.isEmpty()) {
            setErrorField(tfPanjang, lblErrorPanjang, "Panjang banner wajib diisi.");
            isValid = false;
        }

        if (teksLebar.isEmpty()) {
            setErrorField(tfLebar, lblErrorLebar, "Lebar banner wajib diisi.");
            isValid = false;
        }

        if (teksJumlah.isEmpty()) {
            setErrorField(tfJumlah, lblErrorJumlah, "Jumlah pesanan wajib diisi.");
            isValid = false;
        }

        if (finishing == null) {
            cbFinishing.setStyle("-fx-border-color: #dc2626;");
            lblErrorFinishing.setText("Silakan pilih jenis finishing.");
            isValid = false;
        }

        if (tanggalOrder == null) {
            dpTanggalOrder.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal order wajib dipilih.");
            isValid = false;
        } else if (tanggalOrder.isAfter(LocalDate.now())) {
            dpTanggalOrder.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal order tidak boleh melebihi hari ini.");
            isValid = false;
        }

        if (teksKhusus.isEmpty()) {
            setErrorField(tfKhusus, lblErrorKhusus, "Kolom ini wajib diisi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Data Pesanan Belum Lengkap",
                    "Periksa kembali kolom yang ditandai warna merah sebelum menyimpan.");
            return;
        }

        try {
            double panjang = Double.parseDouble(teksPanjang);
            double lebar = Double.parseDouble(teksLebar);
            int jumlah = Integer.parseInt(teksJumlah);
            PesananBanner pesananBaru;

            if (rbOutdoor.isSelected()) {
                pesananBaru = new BannerOutdoor(pelanggan, panjang, lebar, jumlah, teksKhusus);
            } else if (rbIndoor.isSelected()) {
                pesananBaru = new BannerIndoor(pelanggan, panjang, lebar, jumlah, teksKhusus);
            } else {
                pesananBaru = new BannerMerchandise(pelanggan, panjang, lebar, jumlah, teksKhusus);
            }

            pesananBaru.setFinishing(finishing);
            pesananBaru.setTanggalOrder(tanggalOrder);
            pesananBaru.setCatatan(taCatatan.getText().trim());
            pesananBaru.setPrioritas(chkPrioritas.isSelected());

            percetakan.tambahPesanan(pesananBaru);
            resetFormPesanan();
            refreshSemuaTampilan();

            lblStatusBar.setText("Pesanan \"" + pelanggan + "\" berhasil ditambahkan.");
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
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem",
                    "Gagal Menambahkan Pesanan", e.getMessage());
        }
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
        try {
            int idxList = lvPesanan.getSelectionModel().getSelectedIndex();
            if (idxList < 0) {
                throw new NullPointerException("Pilih terlebih dahulu satu pesanan pada daftar sebelum memberi rating.");
            }
            PesananBanner terpilih = percetakan.getPesananIndex(indeksTampil.get(idxList));

            if (!(terpilih instanceof DapatDinilai itemNilai)) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Didukung",
                        "Pesanan \"" + terpilih.getNamaPelanggan() + "\" tidak mendukung fitur rating.");
                return;
            }

            List<Integer> pilihanBintang = List.of(1, 2, 3, 4, 5);
            Optional<Integer> hasilRating = DialogHelper.tampilkanPilihan(
                    "Beri Rating Kualitas Cetak", "Ulasan untuk: " + terpilih.getNamaPelanggan(),
                    "Pilih jumlah bintang (1 - 5):", 5, pilihanBintang);

            hasilRating.ifPresent(bintang -> {
                itemNilai.beriRating(bintang);
                lblStatusBar.setText("Rating " + bintang + "/5 diberikan untuk \"" + terpilih.getNamaPelanggan() + "\".");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Rating Tersimpan",
                        "Terima kasih! Anda memberi " + bintang + "/5 bintang untuk \"" + terpilih.getNamaPelanggan() + "\".");
            });
        } catch (NullPointerException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan", e.getMessage());
        }
    }

    @FXML
    private void handleHapusPesanan(ActionEvent event) {
        int idxList = lvPesanan.getSelectionModel().getSelectedIndex();
        if (idxList < 0) {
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

        bersihkanErrorMember();
        boolean isValid = true;

        String id = tfIdPelanggan.getText().trim().toUpperCase();
        String nama = tfNamaMember.getText().trim();
        String email = tfEmailMember.getText().trim();

        if (id.isEmpty()) {
            setErrorField(tfIdPelanggan, lblErrorId, "ID Pelanggan wajib diisi.");
            isValid = false;
        } else if (!id.matches("^CUST\\d{3}$")) {
            setErrorField(tfIdPelanggan, lblErrorId, "Format ID harus CUST diikuti 3 digit angka (cth: CUST004).");
            isValid = false;
        } else if (percetakan.isIdPelangganTerdaftar(id)) {
            setErrorField(tfIdPelanggan, lblErrorId, "ID " + id + " sudah terdaftar (duplikasi ditolak).");
            isValid = false;
        }

        if (nama.isEmpty()) {
            setErrorField(tfNamaMember, lblErrorNamaMember, "Nama pelanggan wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaMember, lblErrorNamaMember, "Nama minimal 3 karakter.");
            isValid = false;
        }

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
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
            return;
        }

        percetakan.tambahPelanggan(new Pelanggan(id, nama, email));
        resetFormMember();
        refreshSemuaTampilan();
        lblStatusBar.setText("Pelanggan baru terdaftar: " + nama + " (" + id + ")");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pendaftaran Sukses",
                "Pelanggan " + nama + " berhasil didaftarkan ke HashMap toko.");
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

        Pelanggan pelanggan = percetakan.getPelanggan(id);
        if (pelanggan == null) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Pelanggan Tidak Ditemukan",
                    "ID \"" + id + "\" belum terdaftar. Daftarkan di tab Pelanggan Langganan terlebih dahulu.");
            return;
        }

        PesananBanner item = percetakan.getPesananIndex(idxPesanan);
        String struk = TransaksiCetak.prosesTransaksiGUI(pelanggan, item, tglCetak);
        taLogTransaksi.setText(percetakan.bacaLogTransaksiTeks());
        lblStatusBar.setText("Transaksi cetak dicatat untuk " + pelanggan.getNama() + ".");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Transaksi Cetak",
                "Transaksi Berhasil", struk);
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
            if (namaBaru.trim().length() < 3) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Terlalu Pendek",
                        "Nama percetakan minimal 3 karakter.");
            } else {
                percetakan.setNamaToko(namaBaru.trim());
                lblJudulToko.setText(percetakan.getNamaToko().toUpperCase());
                lblStatusBar.setText("Nama percetakan diubah menjadi: " + namaBaru.trim());
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        percetakan.simpanDataKeFile();
        lblStatusBar.setText("Data percetakan berhasil disimpan ke data_percetakan.dat.");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                "Seluruh data pesanan dan pelanggan telah diserialisasi ke data_percetakan.dat.");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout", "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?");
        if (setuju && onLogoutCallback != null) {
            percetakan.simpanDataKeFile();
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
        ArrayList<PesananBanner> semua = percetakan.getDaftarPesanan();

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
        field.setStyle("-fx-border-color: #dc2626;");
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