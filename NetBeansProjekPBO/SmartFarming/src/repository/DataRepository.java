package repository;

import model.*;
import java.io.*;
import java.util.*;

public class DataRepository {
    private String filePath;

    public DataRepository(String filePath) {
        this.filePath = filePath;
        // Buat folder data jika belum ada
        new File(filePath).getParentFile().mkdirs();
    }

    public void simpan(Petani petani) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            for (Lahan lahan : petani.getDaftarLahan().values()) {
                pw.println("L|" + lahan.getId() + "|" + lahan.getNama() + "|"
                        + lahan.getLuasM2() + "|" + lahan.getTandon().getKapasitas()
                        + "|" + lahan.getTandon().getVolume());
                for (Tanaman t : lahan.getDaftarTanaman()) {
                    pw.println("T|" + lahan.getId() + "|" + t.getJenis() + "|" + t.getJumlah());
                }
                for (Jadwal j : lahan.getDaftarJadwal()) {
                    pw.println(j.serialisasi(lahan.getId()));
                }
                for (String r : lahan.getRiwayat()) {
                    pw.println("R|" + lahan.getId() + "|" + r);
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal menyimpan data: " + e.getMessage());
        }
    }

    public void muat(Petani petani) {
        File file = new File(filePath);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String baris;
            while ((baris = br.readLine()) != null) {
                String[] bagian = baris.split("\\|");
                if (bagian.length == 0) continue;

                switch (bagian[0]) {
                    case "L":
                        Lahan lahan = new Lahan(bagian[1], bagian[2],
                                Double.parseDouble(bagian[3]), Double.parseDouble(bagian[4]));
                        double vol = Double.parseDouble(bagian[5]);
                        double selisih = lahan.getTandon().getKapasitas() - vol;
                        if (selisih > 0) {
                            try { lahan.getTandon().ambil(selisih); } catch (Exception ignored) {}
                        }
                        try { petani.tambahLahan(lahan); } catch (Exception ignored) {}
                        break;
                    case "T":
                        Lahan l = petani.cariLahan(bagian[1]);
                        if (l != null) {
                            Tanaman t = TanamanFactory.buat(bagian[2], Integer.parseInt(bagian[3]));
                            l.getDaftarTanaman().add(t);
                        }
                        break;
                    case "J":
                        Lahan lj = petani.cariLahan(bagian[1]);
                        if (lj != null) {
                            if ("S".equals(bagian[2])) {
                                JadwalPenyiraman jp = new JadwalPenyiraman(bagian[3], Double.parseDouble(bagian[4]));
                                if ("true".equals(bagian[5])) jp.setSelesai(true);
                                lj.getDaftarJadwal().add(jp);
                            } else if ("P".equals(bagian[2])) {
                                JadwalPemupukan jp2 = new JadwalPemupukan(bagian[3], bagian[4], Double.parseDouble(bagian[5]));
                                if ("true".equals(bagian[6])) jp2.setSelesai(true);
                                lj.getDaftarJadwal().add(jp2);
                            }
                        }
                        break;
                    case "R":
                        Lahan lr = petani.cariLahan(bagian[1]);
                        if (lr != null && bagian.length > 2) {
                            lr.getRiwayat().add(bagian[2]);
                        }
                        break;
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal memuat data: " + e.getMessage());
        }
    }
}
