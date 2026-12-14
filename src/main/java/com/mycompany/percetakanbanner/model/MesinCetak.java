package com.mycompany.percetakanbanner.model;

public class MesinCetak {
    private String namaMesin;
    private int kapasitasAntrean;

    public MesinCetak(String namaMesin, int kapasitasAntrean) {
        this.namaMesin = namaMesin;
        this.kapasitasAntrean = kapasitasAntrean;
    }

    public void nyalakanMesin() {
        System.out.println("-> [" + namaMesin + "] siap beroperasi. Kapasitas antrean: " + kapasitasAntrean);
    }
}