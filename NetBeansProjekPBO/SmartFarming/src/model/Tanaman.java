package model;

import exception.DataTidakValidException;

public abstract class Tanaman {
    private String nama;
    private double minKelembapan;
    private double maxKelembapan;
    private int intervalPupukHari;
    private int jumlah;

    public Tanaman(String nama, double minKelembapan, double maxKelembapan, int intervalPupukHari, int jumlah) {
        if (jumlah <= 0) throw new DataTidakValidException("Jumlah tanaman harus lebih dari 0.");
        this.nama = nama;
        this.minKelembapan = minKelembapan;
        this.maxKelembapan = maxKelembapan;
        this.intervalPupukHari = intervalPupukHari;
        this.jumlah = jumlah;
    }

    public abstract double hitungKebutuhanAir(double suhu);
    public abstract String getPupukDisarankan();

    public Rekomendasi buatRekomendasi(PembacaanSensor p) {
        double kelembapan = p.getKelembapan();
        double suhu = p.getSuhu();
        String tindakan;
        String catatan = "";

        if (kelembapan < minKelembapan) {
            tindakan = "SIRAM";
        } else if (kelembapan > maxKelembapan) {
            tindakan = "TUNDA PENYIRAMAN";
        } else {
            tindakan = "KONDISI OPTIMAL";
        }

        double kebutuhanAir = 0;

        if (tindakan.equals("SIRAM")) {
           kebutuhanAir = hitungKebutuhanAir(suhu) * jumlah;
        }
        if (suhu > 35 && tindakan.equals("SIRAM")) {
            catatan = "⚠ Suhu tinggi! Tambahkan penyiraman sore hari.";
        }

        return new Rekomendasi(nama, tindakan, kebutuhanAir, catatan);
    }

    public String getNama() { return nama; }
    public double getMinKelembapan() { return minKelembapan; }
    public double getMaxKelembapan() { return maxKelembapan; }
    public int getIntervalPupukHari() { return intervalPupukHari; }
    public int getJumlah() { return jumlah; }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) throw new DataTidakValidException("Jumlah tanaman harus lebih dari 0.");
        this.jumlah = jumlah;
    }

    public String getJenis() { return getClass().getSimpleName(); }

    @Override
    public String toString() {
        return nama + " (" + jumlah + " tanaman)";
    }
}
