package model;

public class SensorSuhu extends Sensor {
    public SensorSuhu(String id) {
        super(id);
    }

    @Override
    public double bacaNilai() {
        double nilai = 20 + Math.random() * 20;
        setNilaiTerakhir(nilai);
        return getNilaiTerakhir();
    }

    @Override
    public String getSatuan() { return "°C"; }
}
