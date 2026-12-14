package com.mycompany.percetakanbanner;

import com.mycompany.percetakanbanner.controller.DashboardController;
import com.mycompany.percetakanbanner.controller.LoginController;
import com.mycompany.percetakanbanner.model.*;
import com.mycompany.percetakanbanner.view.DialogHelper;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

/**
 * Bootstrapper utama aplikasi Percetakan Banner Keluarga berbasis JavaFX MVC.
 */
public class PercetakanBanner extends Application {
    private static final String PATH_LOGIN_FXML = "/fxml/LoginView.fxml";
    private static final String PATH_DASHBOARD_FXML = "/fxml/DashboardView.fxml";

    private TokoPercetakan percetakan;
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.percetakan = new TokoPercetakan("Percetakan Banner Keluarga");
        this.percetakan.bukaPercetakan();

        try {
            boolean dataTersedia = percetakan.muatDataDariFile();
            if (!dataTersedia) {
                inisialisasiDataAwal();
            }
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Peringatan Muat Data",
                    "Gagal memuat data awal dari berkas: " + e.getMessage());
            inisialisasiDataAwal();
        }

        primaryStage.setOnCloseRequest(event -> {
            boolean yakinKeluar = DialogHelper.tampilkanKonfirmasi(
                    "Konfirmasi Keluar Aplikasi",
                    "Simpan & Tutup Percetakan Banner?",
                    "Seluruh data pesanan dan pelanggan akan diserialisasi sebelum aplikasi ditutup.");
            if (yakinKeluar) {
                try {
                    percetakan.simpanDataKeFile();
                } catch (IOException e) {
                    DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan",
                            "Data gagal disimpan saat menutup aplikasi: " + e.getMessage());
                }
            } else {
                event.consume();
            }
        });

        tampilkanLogin();
        primaryStage.show();
    }

    private void inisialisasiDataAwal() {
        percetakan.tambahPesanan(new BannerOutdoor("Kedai Azkia", 3.0, 1.0, 2, "Flexi China 280g"));
        percetakan.tambahPesanan(new BannerIndoor("Toko Komputer", 2.0, 0.8, 1, "Glossy"));
        percetakan.tambahPesanan(new BannerMerchandise("Majelis Ta'lim", 4.0, 1.0, 3, "Kain TC Import"));
        percetakan.tambahPesanan(new BannerOutdoor("Soto Bening", 4.0, 1.2, 1, "Flexi Korchin 380g"));

        percetakan.tambahPelanggan(new Pelanggan("CUST001", "Kedai Azkia", "azkia@gmail.com"));
        percetakan.tambahPelanggan(new Pelanggan("CUST002", "Toko Komputer", "tokokomputer@gmail.com"));
        percetakan.tambahPelanggan(new Pelanggan("CUST003", "Majelis Ta'lim", "majelistalim@gmail.com"));
    }

    private void tampilkanLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_LOGIN_FXML));
            Parent root = loader.load();

            LoginController controller = loader.getController();
            controller.setOnLoginSuccess(this::tampilkanDashboard);

            Scene sceneLogin = new Scene(root, 430, 310);
            sceneLogin.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    controller.handleShortcutReset();
                }
            });

            primaryStage.setTitle("Percetakan Banner - Login Operator");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(430);
            primaryStage.setMinHeight(330);
            primaryStage.setWidth(430);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Memuat View",
                    "Gagal memuat LoginView.fxml: " + e.getMessage());
        }
    }

    private void tampilkanDashboard(String namaOperator) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_DASHBOARD_FXML));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.initData(percetakan, namaOperator, this::tampilkanLogin);

            Scene sceneDashboard = new Scene(root, 980, 670);
            sceneDashboard.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::handleSimpanData);

            primaryStage.setTitle("Percetakan Banner Keluarga - Dashboard MVC");
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(920);
            primaryStage.setMinHeight(620);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Memuat View",
                    "Gagal memuat DashboardView.fxml: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}