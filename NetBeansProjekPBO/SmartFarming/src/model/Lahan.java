package model;

import exception.DataTidakValidException;
import exception.TandonAirHabisException;
import java.util.ArrayList;
import java.util.List;

public class Lahan {
    private String id;
    private String nama;
    private double luasM2;
    private TandonAir tandon;
    private SensorKelembapan sensorKelembapan;
    private SensorSuhu sensorSuhu;
    private List<Tanaman> daftarTanaman;
    private List<Jadwal> daftarJadwal;
    private List<String> riwayat;
    private PembacaanSensor pembacaanTerakhir;

    public Lahan(String id, String nama, double luasM2, double kapasitasTandon) {
        if (luasM2 <= 0) throw new DataTidakValidException("Luas lahan harus lebih dari 0.");
        if (id == null || id.isBlank()) throw new DataTidakValidException("ID lahan tidak boleh kosong.");
        this.id = id;
        this.nama = nama;
        this.luasM2 = luasM2;
        this.tandon = new TandonAir(kapasitasTandon, kapasitasTandon);
        this.sensorKelembapan = new SensorKelembapan("SK-" + id);
        this.sensorSuhu = new SensorSuhu("SS-" + id);
        this.daftarTanaman = new ArrayList<>();
        this.daftarJadwal = new ArrayList<>();
        this.riwayat = new ArrayList<>();
    }

    public void tambahTanaman(Tanaman t) {
        daftarTanaman.add(t);
        tambahRiwayat("Tambah tanaman: " + t);
    }

    public PembacaanSensor bacaSensor() {
        double k = sensorKelembapan.bacaNilai();
        double s = sensorSuhu.bacaNilai();
        String waktu = java.time.LocalDateTime.now().toString().substring(0, 16);
        pembacaanTerakhir = new PembacaanSensor(k, s, waktu);
        tambahRiwayat("Baca sensor: " + pembacaanTerakhir);
        return pembacaanTerakhir;
    }

    public PembacaanSensor inputSensorManual(double kelembapan, double suhu) {
        String waktu = java.time.LocalDateTime.now().toString().substring(0, 16);
        pembacaanTerakhir = new PembacaanSensor(kelembapan, suhu, waktu);
        tambahRiwayat("Input sensor manual: " + pembacaanTerakhir);
        return pembacaanTerakhir;
    }

    public List<Rekomendasi> buatRekomendasi() {
        if (pembacaanTerakhir == null)
            throw new DataTidakValidException("Belum ada data sensor. Baca sensor terlebih dahulu.");
        if (daftarTanaman.isEmpty())
            throw new DataTidakValidException("Lahan belum memiliki tanaman.");
        List<Rekomendasi> hasil = new ArrayList<>();
        for (Tanaman t : daftarTanaman) {
            hasil.add(t.buatRekomendasi(pembacaanTerakhir));
        }
        return hasil;
    }

    public void tambahJadwal(Jadwal j) {
        daftarJadwal.add(j);
        tambahRiwayat("Jadwal ditambahkan: " + j.deskripsi());
    }

    public List<String> jalankanJadwal(String hariIni) {
        List<String> log = new ArrayList<>();
        for (Jadwal j : daftarJadwal) {
            if (!j.isSelesai() && j.getTanggal().equals(hariIni)) {
                try {
                    String hasil = j.eksekusi(this);
                    log.add(hasil);
                    tambahRiwayat("BERHASIL: " + hasil);
                } catch (TandonAirHabisException e) {
                    log.add("✘ GAGAL: " + e.getMessage());
                    tambahRiwayat("GAGAL: " + e.getMessage());
                }
            }
        }
        return log;
    }

    public void tambahRiwayat(String teks) {
        riwayat.add(teks);
    }

    // Getters
    public String getId() { return id; }
    public String getNama() { return nama; }
    public double getLuasM2() { return luasM2; }
    public TandonAir getTandon() { return tandon; }
    public List<Tanaman> getDaftarTanaman() { return daftarTanaman; }
    public List<Jadwal> getDaftarJadwal() { return daftarJadwal; }
    public List<String> getRiwayat() { return riwayat; }
    public PembacaanSensor getPembacaanTerakhir() { return pembacaanTerakhir; }

    @Override
    public String toString() { return id + " - " + nama + " (" + luasM2 + " m²)"; }
}
