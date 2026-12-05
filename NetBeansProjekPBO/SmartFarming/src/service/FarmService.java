package service;

import model.*;
import repository.DataRepository;
import exception.DataTidakValidException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FarmService {
    private Petani petani;
    private DataRepository repository;
    private LocalDate hariSimulasi;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public FarmService(String dataPath) {
        this.petani = new Petani("petani", "1234", "Pak Tani");
        this.repository = new DataRepository(dataPath);
        this.hariSimulasi = LocalDate.now();
        repository.muat(petani);
    }

    public boolean login(String username, String password) {
        return petani.cekLogin(username, password);
    }

    public Petani getPetani() { return petani; }

    public String getHariSimulasi() {
        return hariSimulasi.format(FMT);
    }

    // ── Lahan ──────────────────────────────────────────────
    public void tambahLahan(String id, String nama, double luas, double kapasitasTandon) {
        Lahan lahan = new Lahan(id, nama, luas, kapasitasTandon);
        petani.tambahLahan(lahan);
        simpan();
    }

    public boolean hapusLahan(String id) {
        boolean ok = petani.hapusLahan(id);
        if (ok) simpan();
        return ok;
    }

    public List<Lahan> getDaftarLahan() {
        return new java.util.ArrayList<>(petani.getDaftarLahan().values());
    }

    public Lahan getLahan(String id) {
        return petani.cariLahan(id);
    }

    // ── Tanaman ────────────────────────────────────────────
    public void tambahTanaman(String idLahan, String jenis, int jumlah) {
        Lahan lahan = cekLahan(idLahan);
        Tanaman t = TanamanFactory.buat(jenis, jumlah);
        lahan.tambahTanaman(t);
        simpan();
    }

    // ── Sensor ────────────────────────────────────────────
    public PembacaanSensor bacaSensor(String idLahan) {
        Lahan lahan = cekLahan(idLahan);
        PembacaanSensor p = lahan.bacaSensor();
        simpan();
        return p;
    }

    public PembacaanSensor inputSensorManual(String idLahan, double kelembapan, double suhu) {
        Lahan lahan = cekLahan(idLahan);
        PembacaanSensor p = lahan.inputSensorManual(kelembapan, suhu);
        simpan();
        return p;
    }

    // ── Rekomendasi ───────────────────────────────────────
    public List<Rekomendasi> buatRekomendasi(String idLahan) {
        return cekLahan(idLahan).buatRekomendasi();
    }

    // ── Jadwal ────────────────────────────────────────────
    public void jadwalkanPenyiraman(String idLahan, String tanggal, double liter) {
        Lahan lahan = cekLahan(idLahan);
        lahan.tambahJadwal(new JadwalPenyiraman(tanggal, liter));
        simpan();
    }

    public void jadwalkanPemupukan(String idLahan, String tanggal, String pupuk, double dosisKg) {
        Lahan lahan = cekLahan(idLahan);
        lahan.tambahJadwal(new JadwalPemupukan(tanggal, pupuk, dosisKg));
        simpan();
    }

    public void isiTandon(String idLahan, double liter) {
        cekLahan(idLahan).getTandon().isi(liter);
        simpan();
    }

    // ── Simulasi hari ─────────────────────────────────────
    public List<String> simulasiHariBerikutnya() {
        hariSimulasi = hariSimulasi.plusDays(1);
        String hari = hariSimulasi.format(FMT);
        java.util.List<String> logTotal = new java.util.ArrayList<>();
        logTotal.add("=== Simulasi: " + hari + " ===");
        for (Lahan lahan : petani.getDaftarLahan().values()) {
            List<String> log = lahan.jalankanJadwal(hari);
            logTotal.addAll(log);
        }
        if (logTotal.size() == 1) logTotal.add("Tidak ada jadwal yang jatuh tempo hari ini.");
        simpan();
        return logTotal;
    }

    // ── Util ──────────────────────────────────────────────
    private Lahan cekLahan(String id) {
        Lahan l = petani.cariLahan(id);
        if (l == null) throw new DataTidakValidException("Lahan tidak ditemukan: " + id);
        return l;
    }

    private void simpan() {
        repository.simpan(petani);
    }
}
