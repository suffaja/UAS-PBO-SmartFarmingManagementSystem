package model;

import exception.DataTidakValidException;
import exception.TandonAirHabisException;

public class TandonAir {
    private double kapasitas;
    private double volume;

    public TandonAir(double kapasitas, double volumeAwal) {
        if (kapasitas <= 0) throw new DataTidakValidException("Kapasitas tandon harus lebih dari 0.");
        if (volumeAwal < 0 || volumeAwal > kapasitas)
            throw new DataTidakValidException("Volume awal tidak valid.");
        this.kapasitas = kapasitas;
        this.volume = volumeAwal;
    }

    public void ambil(double liter) throws TandonAirHabisException {
        if (liter > volume)
            throw new TandonAirHabisException(
                String.format("Tandon tidak cukup! Butuh %.1f L, tersedia %.1f L.", liter, volume));
        volume -= liter;
    }

    public void isi(double liter) {
        if (liter <= 0) throw new DataTidakValidException("Jumlah pengisian harus lebih dari 0.");
        volume = Math.min(kapasitas, volume + liter);
    }

    public double getKapasitas() { return kapasitas; }
    public double getVolume() { return volume; }

    @Override
    public String toString() {
        return String.format("Tandon: %.1f / %.1f L", volume, kapasitas);
    }
}
