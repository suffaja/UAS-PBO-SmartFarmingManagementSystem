package model;

import exception.DataTidakValidException;

public class TanamanFactory {
    public static Tanaman buat(String jenis, int jumlah) {
        switch (jenis.toLowerCase()) {
            case "padi":  return new Padi(jumlah);
            case "cabai": return new Cabai(jumlah);
            case "jagung": return new Jagung(jumlah);
            default: throw new DataTidakValidException("Jenis tanaman tidak dikenal: " + jenis);
        }
    }
}
