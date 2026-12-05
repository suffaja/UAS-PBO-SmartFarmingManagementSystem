package model;

public abstract class Jadwal implements DapatDieksekusi {
    private String tanggal;
    private boolean selesai;

    public Jadwal(String tanggal) {
        this.tanggal = tanggal;
        this.selesai = false;
    }

    public abstract String getJenis();
    public abstract String serialisasi(String idLahan);

    public String getTanggal() { return tanggal; }
    public boolean isSelesai() { return selesai; }
    public void setSelesai(boolean selesai) { this.selesai = selesai; }
}
