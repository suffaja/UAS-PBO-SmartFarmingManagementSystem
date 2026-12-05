package model;

public class Rekomendasi {
    private String namaTanaman;
    private String tindakan;
    private double kebutuhanAirLiter;
    private String catatan;

    public Rekomendasi(String namaTanaman, String tindakan, double kebutuhanAirLiter, String catatan) {
        this.namaTanaman = namaTanaman;
        this.tindakan = tindakan;
        this.kebutuhanAirLiter = kebutuhanAirLiter;
        this.catatan = catatan;
    }

    public String getNamaTanaman() { return namaTanaman; }
    public String getTindakan() { return tindakan; }
    public double getKebutuhanAirLiter() { return kebutuhanAirLiter; }
    public String getCatatan() { return catatan; }

    @Override
    public String toString() {
        String hasil;

        if (tindakan.equals("SIRAM")) {
            hasil = String.format(
                "[%s] %s → %.1f L",
                namaTanaman, tindakan, kebutuhanAirLiter
            );
        } else {
            hasil = String.format(
                "[%s] %s",
                namaTanaman, tindakan
            );
        }

        if (!catatan.isEmpty()) {
            hasil += "\n   " + catatan;
        }

        return hasil;
    }
}
