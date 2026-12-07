package com.mycompany.percetakanbanner;

public class MesinCetak {
    private String namaMesin;
    private int kapasitasRoll;

    public MesinCetak(String namaMesin, int kapasitasRoll) {
        this.namaMesin = namaMesin;
        this.kapasitasRoll = kapasitasRoll;
    }

    public void nyalakanMesin() {
        System.out.println("-> [" + this.namaMesin + "] aktif dan siap produksi. Kapasitas maksimal: " + this.kapasitasRoll + " roll bahan.");
    }
}