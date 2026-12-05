package model;

public class Padi extends Tanaman {
    public Padi(int jumlah) {
        super("Padi", 60, 90, 14, jumlah);
    }

    @Override
    public double hitungKebutuhanAir(double suhu) {
        double dasar = 2.0;
        if (suhu > 35) return dasar * 1.4;
        if (suhu < 20) return dasar * 0.9;
        return dasar;
    }

    @Override
    public String getPupukDisarankan() {
        return "Urea + NPK (interval " + getIntervalPupukHari() + " hari)";
    }
}
