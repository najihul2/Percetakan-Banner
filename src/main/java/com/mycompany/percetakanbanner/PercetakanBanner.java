package com.mycompany.percetakanbanner;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class PercetakanBanner extends Application {

    private TokoPercetakan percetakan;
    private Stage primaryStage;
    private Scene sceneLogin;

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

            percetakan.tambahPelanggan(new Pelanggan("CUST001", "Kedai Azkia", "azkia@gmail.com"));
            percetakan.tambahPelanggan(new Pelanggan("CUST002", "Toko Komputer", "tokokomputer@gmail.com"));
            percetakan.tambahPelanggan(new Pelanggan("CUST003", "Majelis Ta'lim", "majelistalim@gmail.com"));
        }

        sceneLogin = buatSceneLogin();
        tampilkanHalamanLogin();

        primaryStage.setOnCloseRequest(event -> {
            boolean yakinKeluar = DialogHelper.tampilkanKonfirmasi(
                    "Konfirmasi Keluar Aplikasi",
                    "Simpan & Tutup Percetakan Banner?",
                    "Seluruh data pesanan dan pelanggan akan diserialisasi sebelum aplikasi ditutup.");

            if (yakinKeluar) {
                percetakan.simpanDataKeFile();
            } else {
                event.consume();
            }
        });

        primaryStage.show();
    }

    private void tampilkanHalamanLogin() {
        primaryStage.setTitle("Percetakan Banner - Login Operator");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(430);
        primaryStage.setMinHeight(330);
        primaryStage.setWidth(430);
        primaryStage.setHeight(330);
        primaryStage.centerOnScreen();
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(14);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("PERCETAKAN BANNER KELUARGA");
        lblJudul.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");
        Label lblSubjudul = new Label("Login Operator (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(new Label("Username:"), 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(new Label("Password:"), 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol);
        Scene scene = new Scene(rootLogin, 430, 310);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.isEmpty() || pass.isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Login",
                        "Username dan Password tidak boleh kosong!");
                return;
            }

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                bukaDashboardFXML(user);
                tfUsername.clear();
                pfPassword.clear();
            } else {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Login Gagal",
                        "Kombinasi username atau password salah! Gunakan admin / 1234.");
            }
        };

        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
        });

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
            }
        });

        return scene;
    }

    private void bukaDashboardFXML(String namaOperator) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/mycompany/percetakanbanner/DashboardView.fxml"));
            Parent rootDashboard = loader.load();

            DashboardController controller = loader.getController();
            controller.initData(percetakan, namaOperator, this::tampilkanHalamanLogin);

            Scene sceneDashboard = new Scene(rootDashboard, 980, 670);

            sceneDashboard.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::handleSimpanData);

            primaryStage.setTitle("Percetakan Banner Keluarga - Dashboard FXML");
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(920);
            primaryStage.setMinHeight(620);
            primaryStage.centerOnScreen();

        } catch (IOException | NullPointerException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Memuat Tampilan",
                    "Kesalahan Load FXML",
                    "Pastikan file DashboardView.fxml berada di folder resources/com/mycompany/percetakanbanner/.\nDetail: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}