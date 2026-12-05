package model;

import exception.TandonAirHabisException;

public class JadwalPemupukan extends Jadwal {
    private String pupuk;
    private double dosisKg;

    public JadwalPemupukan(String tanggal, String pupuk, double dosisKg) {
        super(tanggal);
        if (dosisKg <= 0) throw new exception.DataTidakValidException("Dosis pupuk harus lebih dari 0.");
        this.pupuk = pupuk;
        this.dosisKg = dosisKg;
    }

    @Override
    public String getJenis() { return "Pemupukan"; }

    @Override
    public String eksekusi(Lahan lahan) throws TandonAirHabisException {
        setSelesai(true);
        return String.format("✔ Pemupukan %s %.1f kg berhasil pada lahan %s.", pupuk, dosisKg, lahan.getNama());
    }

    @Override
    public String deskripsi() {
        return String.format("Pupuk %s %.1f kg pada %s", pupuk, dosisKg, getTanggal());
    }

    @Override
    public String serialisasi(String idLahan) {
        return "J|" + idLahan + "|P|" + getTanggal() + "|" + pupuk + "|" + dosisKg + "|" + isSelesai();
    }

    public String getPupuk() { return pupuk; }
    public double getDosisKg() { return dosisKg; }
}
