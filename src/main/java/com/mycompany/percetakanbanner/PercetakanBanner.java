package com.mycompany.percetakanbanner;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class PercetakanBanner extends Application {

    private TokoPercetakan percetakan;

    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label lblOperatorAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarPesanan;
    private TextField tfCari;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        percetakan = new TokoPercetakan("Percetakan Banner Keluarga");
        percetakan.bukaPercetakan();
        boolean dataTersedia = percetakan.muatDataDariFile();

        if (!dataTersedia) {
            try {
                percetakan.tambahPesanan(new BannerOutdoor("Kedai Azkia", 3.0, 1.0, 2, "Flexi China 280g"));
                percetakan.tambahPesanan(new BannerIndoor("Toko Komputer", 2.0, 0.8, 1, "Glossy"));
                percetakan.tambahPesanan(new BannerMerchandise("Majelis Ta'lim", 4.0, 1.0, 3, "Kain TC Import"));
                percetakan.tambahPesanan(new BannerOutdoor("Soto Bening", 4.0, 1.2, 1, "Flexi Korchin 380g"));
            } catch (Exception e) {
                System.out.println("Inisialisasi data gagal: " + e.getMessage());
            }

            percetakan.tambahPelanggan(new Pelanggan("CUST001", "Kedai Azkia"));
            percetakan.tambahPelanggan(new Pelanggan("CUST002", "Toko Komputer"));
            percetakan.tambahPelanggan(new Pelanggan("CUST003", "Majelis Ta'lim"));
        }

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        primaryStage.setTitle("Percetakan Banner - Login Operator");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(430);
        primaryStage.setMinHeight(330);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
            percetakan.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data pesanan otomatis tersimpan.");
        });

        primaryStage.show();
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("PERCETAKAN BANNER KELUARGA");
        lblJudul.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");
        Label lblSubjudul = new Label("Silakan login menggunakan akun operator (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 430, 310);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblOperatorAktif.setText("Operator: " + user);
                perbaruiTampilanPesanan();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                primaryStage.setTitle("Percetakan Banner Keluarga - Dashboard Produksi");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(900);
                primaryStage.setMinHeight(580);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
            }
        };

        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
        });

        btnLogin.setOnMouseEntered(event ->
                btnLogin.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event ->
                btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;"));

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #0284c7;");
            }
        });

        return scene;
    }

    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();

        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #1f3a5f;");

        Label lblAppTitle = new Label("PERCETAKAN BANNER - DASHBOARD");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblOperatorAktif = new Label("Operator: -");
        lblOperatorAktif.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblOperatorAktif, btnLogout);
        rootDashboard.setTop(navbar);

        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #e9eef5; -fx-border-color: #cbd5e1; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        lblStatistik = new Label();
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);

        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar pesanan untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnRefresh, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        VBox kontenUtama = new VBox(12);
        kontenUtama.setPadding(new Insets(15));

        Label lblFormHeader = new Label("Tambah Pesanan Banner Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        GridPane gridPesanan = new GridPane();
        gridPesanan.setHgap(10);
        gridPesanan.setVgap(8);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Banner Outdoor", "Banner Indoor", "Banner Merchandise");
        cbJenis.setValue("Banner Outdoor");
        cbJenis.setPrefWidth(220);

        TextField tfPelanggan = new TextField();
        tfPelanggan.setPromptText("Contoh: Warung Bakso");
        tfPelanggan.setPrefWidth(220);

        TextField tfPanjang = new TextField();
        tfPanjang.setPromptText("Contoh: 3.0");

        TextField tfLebar = new TextField();
        tfLebar.setPromptText("Contoh: 1.5");

        TextField tfJumlah = new TextField();
        tfJumlah.setPromptText("Contoh: 2");

        Label lblKhusus = new Label("Jenis Bahan:");
        TextField tfKhusus = new TextField();
        tfKhusus.setPromptText("Contoh: Flexi China 280g");

        Button btnTambah = new Button("Tambah Pesanan");
        btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        gridPesanan.add(new Label("Tipe Banner:"), 0, 0);
        gridPesanan.add(cbJenis, 1, 0);
        gridPesanan.add(new Label("Nama Pelanggan:"), 0, 1);
        gridPesanan.add(tfPelanggan, 1, 1);
        gridPesanan.add(new Label("Panjang (m):"), 0, 2);
        gridPesanan.add(tfPanjang, 1, 2);
        gridPesanan.add(new Label("Lebar (m):"), 2, 0);
        gridPesanan.add(tfLebar, 3, 0);
        gridPesanan.add(new Label("Jumlah (pcs):"), 2, 1);
        gridPesanan.add(tfJumlah, 3, 1);
        gridPesanan.add(lblKhusus, 2, 2);
        gridPesanan.add(tfKhusus, 3, 2);
        gridPesanan.add(btnTambah, 1, 3);

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik nama pelanggan untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Pesanan:"), tfCari);

        taDaftarPesanan = new TextArea();
        taDaftarPesanan.setEditable(false);
        taDaftarPesanan.setPrefRowCount(9);
        taDaftarPesanan.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarPesanan, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridPesanan, barCari, taDaftarPesanan);
        rootDashboard.setCenter(kontenUtama);

        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        cbJenis.setOnAction(event -> {
            String jenis = cbJenis.getValue();
            if ("Banner Outdoor".equals(jenis)) {
                lblKhusus.setText("Jenis Bahan:");
                tfKhusus.setPromptText("Contoh: Flexi China 280g");
            } else if ("Banner Indoor".equals(jenis)) {
                lblKhusus.setText("Tipe Laminasi:");
                tfKhusus.setPromptText("Contoh: Glossy / Doff");
            } else {
                lblKhusus.setText("Jenis Kain:");
                tfKhusus.setPromptText("Contoh: Kain TC Import");
            }
        });

        btnTambah.setOnAction(event -> {
            try {
                String jenis = cbJenis.getValue();
                String pelanggan = tfPelanggan.getText().trim();
                double panjang = Double.parseDouble(tfPanjang.getText().trim());
                double lebar = Double.parseDouble(tfLebar.getText().trim());
                int jumlah = Integer.parseInt(tfJumlah.getText().trim());
                String detailKhusus = tfKhusus.getText().trim();

                if (pelanggan.isEmpty() || detailKhusus.isEmpty()) {
                    lblStatusBar.setText("Gagal: Semua kolom wajib diisi!");
                    return;
                }

                if ("Banner Outdoor".equals(jenis)) {
                    percetakan.tambahPesanan(new BannerOutdoor(pelanggan, panjang, lebar, jumlah, detailKhusus));
                } else if ("Banner Indoor".equals(jenis)) {
                    percetakan.tambahPesanan(new BannerIndoor(pelanggan, panjang, lebar, jumlah, detailKhusus));
                } else {
                    percetakan.tambahPesanan(new BannerMerchandise(pelanggan, panjang, lebar, jumlah, detailKhusus));
                }

                tfPelanggan.clear();
                tfPanjang.clear();
                tfLebar.clear();
                tfJumlah.clear();
                tfKhusus.clear();
                perbaruiTampilanPesanan();
                lblStatusBar.setText("Sukses: Pesanan atas nama \"" + pelanggan + "\" berhasil ditambahkan.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Panjang, lebar, dan jumlah harus berupa angka!");
            } catch (Exception e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        btnSimpanFile.setOnAction(event -> {
            percetakan.simpanDataKeFile();
            lblStatusBar.setText("Data pesanan & pelanggan berhasil disimpan ke data_percetakan.dat.");
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiTampilanPesanan();
            lblStatusBar.setText("Daftar pesanan berhasil dimuat ulang.");
        });

        btnLogout.setOnAction(event -> {
            percetakan.simpanDataKeFile();
            primaryStage.setTitle("Percetakan Banner - Login Operator");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(430);
            primaryStage.setMinHeight(330);
            primaryStage.setWidth(430);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        });

        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarPesanan.setText(percetakan.cariPesananLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;");
            lblStatusBar.setText("Klik untuk menambahkan pesanan banner baru ke sistem.");
        });
        btnTambah.setOnMouseExited(event ->
                btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;"));

        taDaftarPesanan.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanPesanan();
                lblStatusBar.setText("Double-click terdeteksi: Daftar pesanan disegarkan.");
            }
        });

        return new Scene(rootDashboard, 920, 580);
    }

    private void perbaruiTampilanPesanan() {
        taDaftarPesanan.setText(percetakan.getSemuaPesananTeks());
        lblStatistik.setText(
                "Nama: " + percetakan.getNamaToko() + "\n"
                + "Total Pesanan   : " + percetakan.getJumlahPesanan() + "\n"
                + "Total Pelanggan : " + percetakan.getJumlahPelanggan()
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}