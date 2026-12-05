package model;

public class Cabai extends Tanaman {
    public Cabai(int jumlah) {
        super("Cabai", 50, 80, 10, jumlah);
    }

    @Override
    public double hitungKebutuhanAir(double suhu) {
        double dasar = 0.8;
        if (suhu > 35) return dasar * 1.3;
        if (suhu < 20) return dasar * 0.7;
        return dasar;
    }

    @Override
    public String getPupukDisarankan() {
        return "KCl + Pupuk Daun (interval " + getIntervalPupukHari() + " hari)";
    }
}
