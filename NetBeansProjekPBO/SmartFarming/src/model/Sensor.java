package model;

public abstract class Sensor {
    private String id;
    private double nilaiTerakhir;

    public Sensor(String id) {
        this.id = id;
        this.nilaiTerakhir = 0;
    }

    public abstract double bacaNilai();
    public abstract String getSatuan();

    public String getId() { return id; }
    public double getNilaiTerakhir() { return nilaiTerakhir; }
    
    protected void setNilaiTerakhir(double nilai) {
        this.nilaiTerakhir = nilai;
    }


    @Override
    public String toString() {
        return id + ": " + String.format("%.1f", nilaiTerakhir) + " " + getSatuan();
    }
}
