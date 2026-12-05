package model;

import exception.DataTidakValidException;
import java.util.LinkedHashMap;

public class Petani {
    private String username;
    private String password;
    private String nama;
    private LinkedHashMap<String, Lahan> daftarLahan;

    public Petani(String username, String password, String nama) {
        this.username = username;
        this.password = password;
        this.nama = nama;
        this.daftarLahan = new LinkedHashMap<>();
    }

    public boolean cekLogin(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }

    public void tambahLahan(Lahan lahan) {
        if (daftarLahan.containsKey(lahan.getId()))
            throw new DataTidakValidException("ID lahan sudah ada: " + lahan.getId());
        daftarLahan.put(lahan.getId(), lahan);
    }

    public Lahan cariLahan(String id) {
        return daftarLahan.get(id);
    }

    public boolean hapusLahan(String id) {
        return daftarLahan.remove(id) != null;
    }

    public String getUsername() { return username; }
    public String getNama() { return nama; }
    public LinkedHashMap<String, Lahan> getDaftarLahan() { return daftarLahan; }
}
