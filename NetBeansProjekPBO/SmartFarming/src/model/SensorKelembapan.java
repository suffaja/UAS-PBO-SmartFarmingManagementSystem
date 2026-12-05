package model;

public class SensorKelembapan extends Sensor {
    public SensorKelembapan(String id) {
        super(id);
    }

    @Override
    public double bacaNilai() {
        double nilai = 30 + Math.random() * 65;
        setNilaiTerakhir(nilai);
        return getNilaiTerakhir();
    }
    @Override
    public String getSatuan() { return "%"; }
}
