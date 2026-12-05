package model;

import exception.DataTidakValidException;

public class PembacaanSensor {
    private double kelembapan;
    private double suhu;
    private String waktu;

    public PembacaanSensor(double kelembapan, double suhu, String waktu) {
        if (kelembapan < 0 || kelembapan > 100)
            throw new DataTidakValidException("Kelembapan harus antara 0-100%.");
        if (suhu < -10 || suhu > 60)
            throw new DataTidakValidException("Suhu harus antara -10 s/d 60°C.");
        this.kelembapan = kelembapan;
        this.suhu = suhu;
        this.waktu = waktu;
    }

    public double getKelembapan() { return kelembapan; }
    public double getSuhu() { return suhu; }
    public String getWaktu() { return waktu; }

    @Override
    public String toString() {
        return String.format("Kelembapan: %.1f%% | Suhu: %.1f°C | Waktu: %s", kelembapan, suhu, waktu);
    }
}
