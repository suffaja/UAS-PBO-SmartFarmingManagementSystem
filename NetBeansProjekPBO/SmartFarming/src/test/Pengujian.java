package test;

import model.*;
import service.FarmService;
import exception.*;
import java.util.List;

public class Pengujian {
    private static int lulus = 0, gagal = 0;

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   UJI OTOMATIS Smart Farming System   ");
        System.out.println("========================================\n");

        FarmService svc = new FarmService("data/test_pertanian.dat");

        // TC01 - Tambah lahan valid
        uji("TC01 - Tambah lahan valid", () -> {
            svc.tambahLahan("L10", "Lahan Test", 500, 1000);
            assert svc.getLahan("L10") != null : "Lahan tidak ditemukan";
        });

        // TC02 - Tambah lahan luas negatif
        uji("TC02 - Luas lahan negatif → exception", () -> {
            try {
                svc.tambahLahan("L99", "Invalid", -100, 500);
                throw new AssertionError("Seharusnya exception");
            } catch (DataTidakValidException e) {
                assert e.getMessage().contains("Luas") : "Pesan salah: " + e.getMessage();
            }
        });

        // TC03 - Kelembapan rendah → SIRAM
        uji("TC03 - Kelembapan rendah (40%) → SIRAM 20L", () -> {
            svc.tambahLahan("L11", "Lahan Padi", 200, 500);
            svc.tambahTanaman("L11", "Padi", 10);
            svc.inputSensorManual("L11", 40, 30);
            List<Rekomendasi> list = svc.buatRekomendasi("L11");
            assert !list.isEmpty() : "Rekomendasi kosong";
            assert list.get(0).getTindakan().equals("SIRAM") : "Harus SIRAM, dapat: " + list.get(0).getTindakan();
            assert list.get(0).getKebutuhanAirLiter() == 20.0 : "Harus 20L, dapat: " + list.get(0).getKebutuhanAirLiter();
        });

        // TC04 - Kelembapan tinggi → TUNDA
        uji("TC04 - Kelembapan tinggi (95%) → TUNDA PENYIRAMAN", () -> {
            svc.tambahLahan("L12", "Lahan Cabai", 100, 200);
            svc.tambahTanaman("L12", "Cabai", 50);
            svc.inputSensorManual("L12", 95, 28);
            List<Rekomendasi> list = svc.buatRekomendasi("L12");
            assert list.get(0).getTindakan().equals("TUNDA PENYIRAMAN") : "Harus TUNDA, dapat: " + list.get(0).getTindakan();
        });

        // TC05 - Suhu > 35 → air bertambah + catatan
        uji("TC05 - Suhu 38°C → kebutuhan air 28L + catatan sore", () -> {
            svc.tambahLahan("L13", "Lahan Panas", 300, 500);
            svc.tambahTanaman("L13", "Padi", 10);
            svc.inputSensorManual("L13", 40, 38);
            List<Rekomendasi> list = svc.buatRekomendasi("L13");
            assert list.get(0).getKebutuhanAirLiter() == 28.0 : "Harus 28L, dapat: " + list.get(0).getKebutuhanAirLiter();
            assert !list.get(0).getCatatan().isEmpty() : "Harus ada catatan suhu";
        });

        // TC06 - Tandon tidak cukup → exception
        uji("TC06 - Tandon tidak cukup → TandonAirHabisException", () -> {
            svc.tambahLahan("L14", "Lahan Kecil", 100, 10);
            // Jadwalkan untuk hari berikutnya (hari simulasi akan maju 1)
            String hariBerikutnya = java.time.LocalDate.parse(svc.getHariSimulasi()).plusDays(1).toString();
            svc.jadwalkanPenyiraman("L14", hariBerikutnya, 50);
            List<String> log = svc.simulasiHariBerikutnya();
            boolean adaGagal = log.stream().anyMatch(l -> l.contains("GAGAL") || l.contains("tidak cukup"));
            assert adaGagal : "Harus ada log GAGAL, log: " + log;
        });

        // TC07 - Jadwal pupuk dieksekusi besok
        uji("TC07 - Jadwal pupuk berhasil dieksekusi", () -> {
            svc.tambahLahan("L15", "Lahan Jagung", 200, 500);

            String besok = java.time.LocalDate.parse(
                svc.getHariSimulasi()
            ).plusDays(1).toString();

            svc.jadwalkanPemupukan("L15", besok, "Urea", 5);

            List<String> log = svc.simulasiHariBerikutnya();

            Lahan l = svc.getLahan("L15");

            assert !l.getDaftarJadwal().isEmpty()
                : "Jadwal harus ada";

            assert l.getDaftarJadwal().get(0).isSelesai()
                : "Jadwal pupuk seharusnya selesai";

            assert log.stream().anyMatch(
                s -> s.contains("Pemupukan Urea")
                && s.contains("berhasil")
            ) : "Log keberhasilan tidak ditemukan: " + log;
        });

        // TC08 - Simpan & muat ulang
        uji("TC08 - Simpan lalu muat ulang data persisten", () -> {
            svc.tambahLahan("L16", "Lahan Persist", 400, 800);
            svc.tambahTanaman("L16", "Jagung", 30);
            svc.jadwalkanPenyiraman("L16", "2027-01-01", 20);
            FarmService svc2 = new FarmService("data/test_pertanian.dat");
            Lahan l = svc2.getLahan("L16");
            assert l != null : "Lahan tidak termuat";
            assert l.getDaftarTanaman().size() >= 1 : "Tanaman tidak termuat";
            assert !l.getDaftarJadwal().isEmpty() : "Jadwal tidak termuat";
        });

        // TC09 - Login benar & salah
        uji("TC09 - Login benar diterima, salah ditolak", () -> {
            assert svc.login("petani", "1234") : "Login benar harus berhasil";
            assert !svc.login("petani", "salah") : "Login salah harus gagal";
            assert !svc.login("admin", "1234") : "Username salah harus gagal";
        });

        // TC10 - Polymorphism tiga tanaman
        uji("TC10 - Polymorphism: kebutuhan air berbeda tiap tanaman", () -> {
            Tanaman padi = new Padi(1);
            Tanaman cabai = new Cabai(1);
            Tanaman jagung = new Jagung(1);
            double airPadi = padi.hitungKebutuhanAir(28);
            double airCabai = cabai.hitungKebutuhanAir(28);
            double airJagung = jagung.hitungKebutuhanAir(28);
            assert airPadi == 2.0 : "Padi harus 2.0, dapat: " + airPadi;
            assert airCabai == 0.8 : "Cabai harus 0.8, dapat: " + airCabai;
            assert airJagung == 1.2 : "Jagung harus 1.2, dapat: " + airJagung;
        });

        // TC11 - Sensor kelembapan 150% → exception
        uji("TC11 - Input kelembapan 150% → DataTidakValidException", () -> {
            try {
                svc.inputSensorManual("L10", 150, 28);
                throw new AssertionError("Seharusnya exception");
            } catch (DataTidakValidException e) {
                assert e.getMessage().contains("0-100") : "Pesan harus menyebut rentang: " + e.getMessage();
            }
        });

        // TC12 - Rekomendasi tanpa data sensor
        uji("TC12 - Rekomendasi tanpa sensor → DataTidakValidException", () -> {
            svc.tambahLahan("L17", "Lahan Baru", 100, 200);
            svc.tambahTanaman("L17", "Padi", 10);
            try {
                svc.buatRekomendasi("L17");
                throw new AssertionError("Seharusnya exception");
            } catch (DataTidakValidException e) {
                assert e.getMessage().toLowerCase().contains("sensor") : "Pesan harus menyebut sensor";
            }
        });

        // Ringkasan
        System.out.println("\n========================================");
        System.out.println("  HASIL: " + lulus + " lulus | " + gagal + " gagal");
        System.out.println("  Total: " + (lulus + gagal) + " skenario");
        System.out.println("========================================");

        // Hapus file test
        new java.io.File("data/test_pertanian.dat").delete();
    }

    private static void uji(String nama, Runnable tes) {
        System.out.print("[" + (lulus + gagal + 1) + "] " + nama + " ... ");
        try {
            tes.run();
            System.out.println("LULUS ✔");
            lulus++;
        } catch (Throwable t) {
            System.out.println("GAGAL ✘ → " + t.getMessage());
            gagal++;
        }
    }
}
