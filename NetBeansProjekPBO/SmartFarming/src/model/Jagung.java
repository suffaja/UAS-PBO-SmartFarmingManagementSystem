package model;

public class Jagung extends Tanaman {
    public Jagung(int jumlah) {
        super("Jagung", 45, 75, 12, jumlah);
    }

    @Override
    public double hitungKebutuhanAir(double suhu) {
        double dasar = 1.2;
        if (suhu > 35) return dasar * 1.25;
        return dasar;
    }

    @Override
    public String getPupukDisarankan() {
        return "Urea + SP-36 (interval " + getIntervalPupukHari() + " hari)";
    }
}
