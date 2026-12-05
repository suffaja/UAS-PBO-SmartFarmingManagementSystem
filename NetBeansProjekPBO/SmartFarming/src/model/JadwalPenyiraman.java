package model;

import exception.TandonAirHabisException;

public class JadwalPenyiraman extends Jadwal {
    private double liter;

    public JadwalPenyiraman(String tanggal, double liter) {
        super(tanggal);
        if (liter <= 0) throw new exception.DataTidakValidException("Jumlah liter harus lebih dari 0.");
        this.liter = liter;
    }

    @Override
    public String getJenis() { return "Penyiraman"; }

    @Override
    public String eksekusi(Lahan lahan) throws TandonAirHabisException {
        lahan.getTandon().ambil(liter);
        setSelesai(true);
        return String.format("✔ Penyiraman %.1f L berhasil pada lahan %s.", liter, lahan.getNama());
    }

    @Override
    public String deskripsi() {
        return String.format("Siram %.1f L pada %s", liter, getTanggal());
    }

    @Override
    public String serialisasi(String idLahan) {
        return "J|" + idLahan + "|S|" + getTanggal() + "|" + liter + "|" + isSelesai();
    }

    public double getLiter() { return liter; }
}
