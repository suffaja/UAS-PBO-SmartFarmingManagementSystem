package ui;

import model.*;
import service.FarmService;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private FarmService svc;
    private JComboBox<String> cbLahan;
    private JLabel lblHari, lblTandon;

    // Panel tab
    private JTable tblLahan, tblTanaman, tblJadwal, tblRiwayat;
    private DefaultTableModel mdlLahan, mdlTanaman, mdlJadwal, mdlRiwayat;
    private JTextArea areaRekomendasi, areaLog;

    public MainFrame(FarmService svc) {
        this.svc = svc;
        setTitle("🌾 Smart Farming Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);
        initUI();
        refreshSemua();
    }

    private void initUI() {
        // Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        header.setBackground(new Color(34, 85, 34));
        header.add(label("Lahan Aktif:", Color.WHITE));
        cbLahan = new JComboBox<>();
        cbLahan.setPreferredSize(new Dimension(200, 26));
        cbLahan.addActionListener(e -> {
            refreshInfoLahan();
            refreshJadwal();
            refreshRiwayat();
        });
        header.add(cbLahan);
        lblTandon = new JLabel();
        lblTandon.setForeground(new Color(200, 255, 200));
        header.add(lblTandon);
        lblHari = new JLabel();
        lblHari.setForeground(new Color(255, 230, 100));
        lblHari.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.add(Box.createHorizontalStrut(20));
        header.add(lblHari);
        add(header, BorderLayout.NORTH);

        // Tab
        JTabbedPane tab = new JTabbedPane();
        tab.addTab("🌱 Lahan & Tanaman", buatTabLahan());
        tab.addTab("📡 Sensor & Rekomendasi", buatTabSensor());
        tab.addTab("📅 Jadwal", buatTabJadwal());
        tab.addTab("📋 Riwayat", buatTabRiwayat());
        add(tab, BorderLayout.CENTER);
    }

    // ── Tab Lahan & Tanaman ──────────────────────────────────────
    private JPanel buatTabLahan() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Tabel Lahan
        mdlLahan = new DefaultTableModel(new String[]{"ID", "Nama", "Luas (m²)", "Tandon (L)"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblLahan = new JTable(mdlLahan);
        tblLahan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblLahan.getSelectionModel().addListSelectionListener(e -> syncLahanSelection());

        // Tabel Tanaman
        mdlTanaman = new DefaultTableModel(new String[]{"Jenis", "Jumlah", "Min Kelembapan", "Max Kelembapan"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblTanaman = new JTable(mdlTanaman);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(tblLahan), new JScrollPane(tblTanaman));
        split.setDividerLocation(180);
        p.add(split, BorderLayout.CENTER);

        // Tombol
        JPanel btn = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton bTambahLahan = tombol("+ Tambah Lahan", new Color(0, 120, 0));
        JButton bHapusLahan = tombol("− Hapus Lahan", new Color(180, 0, 0));
        JButton bTambahTanaman = tombol("+ Tambah Tanaman", new Color(0, 100, 160));
        JButton bIsiTandon = tombol("💧 Isi Tandon", new Color(0, 130, 180));

        bTambahLahan.addActionListener(e -> dialogTambahLahan());
        bHapusLahan.addActionListener(e -> hapusLahan());
        bTambahTanaman.addActionListener(e -> dialogTambahTanaman());
        bIsiTandon.addActionListener(e -> dialogIsiTandon());

        btn.add(bTambahLahan); btn.add(bHapusLahan);
        btn.add(bTambahTanaman); btn.add(bIsiTandon);
        p.add(btn, BorderLayout.SOUTH);
        return p;
    }

    // ── Tab Sensor & Rekomendasi ─────────────────────────────────
    private JPanel buatTabSensor() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        areaRekomendasi = new JTextArea();
        areaRekomendasi.setEditable(false);
        areaRekomendasi.setFont(new Font("Monospaced", Font.PLAIN, 13));
        areaRekomendasi.setBackground(new Color(245, 255, 245));
        p.add(new JScrollPane(areaRekomendasi), BorderLayout.CENTER);

        JPanel btn = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton bBacaSensor = tombol("📡 Baca Sensor (Auto)", new Color(0, 120, 0));
        JButton bManual = tombol("⌨ Input Manual", new Color(80, 80, 180));
        JButton bRekom = tombol("💡 Buat Rekomendasi", new Color(180, 120, 0));
        JButton bJadwalDariRekom = tombol("📅 Jadwalkan dari Rekomendasi", new Color(0, 130, 100));

        bBacaSensor.addActionListener(e -> bacaSensor());
        bManual.addActionListener(e -> dialogInputManual());
        bRekom.addActionListener(e -> buatRekomendasi());
        bJadwalDariRekom.addActionListener(e -> jadwalkanDariRekomendasi());

        btn.add(bBacaSensor); btn.add(bManual); btn.add(bRekom); btn.add(bJadwalDariRekom);
        p.add(btn, BorderLayout.SOUTH);
        return p;
    }

    // ── Tab Jadwal ───────────────────────────────────────────────
    private JPanel buatTabJadwal() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        mdlJadwal = new DefaultTableModel(new String[]{"Tanggal", "Jenis", "Keterangan", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblJadwal = new JTable(mdlJadwal);

        areaLog = new JTextArea(6, 0);
        areaLog.setEditable(false);
        areaLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaLog.setBackground(new Color(240, 240, 255));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(tblJadwal), new JScrollPane(areaLog));
        split.setDividerLocation(260);
        p.add(split, BorderLayout.CENTER);

        JPanel btn = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton bSiram = tombol("💧 Jadwal Siram", new Color(0, 120, 180));
        JButton bPupuk = tombol("🌿 Jadwal Pupuk", new Color(0, 150, 50));
        JButton bSimulasi = tombol("⏭ Simulasi Hari Berikutnya", new Color(150, 0, 150));

        bSiram.addActionListener(e -> dialogJadwalSiram());
        bPupuk.addActionListener(e -> dialogJadwalPupuk());
        bSimulasi.addActionListener(e -> simulasiHari());

        btn.add(bSiram); btn.add(bPupuk); btn.add(bSimulasi);
        p.add(btn, BorderLayout.SOUTH);
        return p;
    }

    // ── Tab Riwayat ──────────────────────────────────────────────
    private JPanel buatTabRiwayat() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        mdlRiwayat = new DefaultTableModel(new String[]{"No", "Riwayat"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblRiwayat = new JTable(mdlRiwayat);
        tblRiwayat.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblRiwayat.getColumnModel().getColumn(1).setPreferredWidth(800);
        p.add(new JScrollPane(tblRiwayat), BorderLayout.CENTER);

        JButton bRefresh = tombol("🔄 Refresh", new Color(80, 80, 80));
        bRefresh.addActionListener(e -> refreshRiwayat());
        JPanel btn = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btn.add(bRefresh);
        p.add(btn, BorderLayout.SOUTH);
        return p;
    }

    // ── Dialog Tambah Lahan ──────────────────────────────────────
    private void dialogTambahLahan() {
        JTextField fId = new JTextField(10), fNama = new JTextField(15),
                fLuas = new JTextField("1000", 8), fKap = new JTextField("500", 8);
        JPanel form = formPanel(new String[]{"ID Lahan:", "Nama Lahan:", "Luas (m²):", "Kapasitas Tandon (L):"},
                new JComponent[]{fId, fNama, fLuas, fKap});
        int ok = JOptionPane.showConfirmDialog(this, form, "Tambah Lahan", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        try {
            svc.tambahLahan(fId.getText().trim(), fNama.getText().trim(),
                    Double.parseDouble(fLuas.getText().trim()),
                    Double.parseDouble(fKap.getText().trim()));
            refreshSemua();
        } catch (Exception ex) { error(ex.getMessage()); }
    }

    private void hapusLahan() {
        String id = getSelectedLahanId();
        if (id == null) { error("Pilih lahan terlebih dahulu."); return; }
        int ok = JOptionPane.showConfirmDialog(this, "Hapus lahan " + id + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            svc.hapusLahan(id);
            refreshSemua();
        }
    }

    private void dialogTambahTanaman() {
        String id = getSelectedLahanId();
        if (id == null) { error("Pilih lahan terlebih dahulu."); return; }
        String[] jenis = {"Padi", "Cabai", "Jagung"};
        JComboBox<String> cbJenis = new JComboBox<>(jenis);
        JTextField fJumlah = new JTextField("100", 8);
        JPanel form = formPanel(new String[]{"Jenis Tanaman:", "Jumlah:"}, new JComponent[]{cbJenis, fJumlah});
        int ok = JOptionPane.showConfirmDialog(this, form, "Tambah Tanaman ke " + id, JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        try {
            svc.tambahTanaman(id, (String) cbJenis.getSelectedItem(), Integer.parseInt(fJumlah.getText().trim()));
            refreshSemua();
        } catch (Exception ex) { error(ex.getMessage()); }
    }

    private void dialogIsiTandon() {
        String id = getSelectedLahanId();
        if (id == null) { error("Pilih lahan terlebih dahulu."); return; }
        String input = JOptionPane.showInputDialog(this, "Jumlah liter yang diisi:", "Isi Tandon", JOptionPane.PLAIN_MESSAGE);
        if (input == null) return;
        try {
            svc.isiTandon(id, Double.parseDouble(input.trim()));
            refreshSemua();
        } catch (Exception ex) { error(ex.getMessage()); }
    }

    private void bacaSensor() {
        String id = getSelectedLahanId();
        if (id == null) { error("Pilih lahan terlebih dahulu."); return; }
        try {
            PembacaanSensor p = svc.bacaSensor(id);
            areaRekomendasi.setText("📡 Hasil Baca Sensor:\n" + p + "\n\nTekan [Buat Rekomendasi] untuk analisis.");
        } catch (Exception ex) { error(ex.getMessage()); }
    }

    private void dialogInputManual() {
        String id = getSelectedLahanId();
        if (id == null) { error("Pilih lahan terlebih dahulu."); return; }
        JTextField fK = new JTextField("70", 8), fS = new JTextField("28", 8);
        JPanel form = formPanel(new String[]{"Kelembapan (0-100%):", "Suhu (-10 s/d 60°C):"}, new JComponent[]{fK, fS});
        int ok = JOptionPane.showConfirmDialog(this, form, "Input Sensor Manual", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        try {
            PembacaanSensor p = svc.inputSensorManual(id, Double.parseDouble(fK.getText().trim()), Double.parseDouble(fS.getText().trim()));
            areaRekomendasi.setText("⌨ Input Manual:\n" + p + "\n\nTekan [Buat Rekomendasi] untuk analisis.");
        } catch (Exception ex) { error(ex.getMessage()); }
    }

    private void buatRekomendasi() {
        String id = getSelectedLahanId();
        if (id == null) { error("Pilih lahan terlebih dahulu."); return; }
        try {
            List<Rekomendasi> list = svc.buatRekomendasi(id);
            StringBuilder sb = new StringBuilder("💡 Rekomendasi untuk lahan " + id + ":\n");
            sb.append("─".repeat(50)).append("\n");
            for (Rekomendasi r : list) sb.append(r).append("\n");
            areaRekomendasi.setText(sb.toString());
        } catch (Exception ex) { error(ex.getMessage()); }
    }

    private void jadwalkanDariRekomendasi() {
        String id = getSelectedLahanId();
        if (id == null) { error("Pilih lahan terlebih dahulu."); return; }
        try {
            List<Rekomendasi> list = svc.buatRekomendasi(id);
            double totalLiter = list.stream()
                    .filter(r -> r.getTindakan().equals("SIRAM"))
                    .mapToDouble(Rekomendasi::getKebutuhanAirLiter).sum();
            if (totalLiter <= 0) {
                info("Tidak ada rekomendasi SIRAM saat ini.");
                return;
            }
            String tgl = JOptionPane.showInputDialog(this,
                    String.format("Total kebutuhan air: %.1f L\nTanggal penyiraman (yyyy-MM-dd):", totalLiter),
                    svc.getHariSimulasi());
            if (tgl == null) return;
            svc.jadwalkanPenyiraman(id, tgl, totalLiter);
            refreshJadwal();
            info("Jadwal penyiraman " + totalLiter + " L ditambahkan untuk " + tgl);
        } catch (Exception ex) { error(ex.getMessage()); }
    }

    private void dialogJadwalSiram() {
        String id = getSelectedLahanId();
        if (id == null) { error("Pilih lahan terlebih dahulu."); return; }
        JTextField fTgl = new JTextField(svc.getHariSimulasi(), 12), fLiter = new JTextField("50", 8);
        JPanel form = formPanel(new String[]{"Tanggal (yyyy-MM-dd):", "Jumlah Liter:"}, new JComponent[]{fTgl, fLiter});
        int ok = JOptionPane.showConfirmDialog(this, form, "Jadwal Penyiraman", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        try {
            svc.jadwalkanPenyiraman(id, fTgl.getText().trim(), Double.parseDouble(fLiter.getText().trim()));
            refreshJadwal();
        } catch (Exception ex) { error(ex.getMessage()); }
    }

    private void dialogJadwalPupuk() {
        String id = getSelectedLahanId();
        if (id == null) { error("Pilih lahan terlebih dahulu."); return; }
        JTextField fTgl = new JTextField(svc.getHariSimulasi(), 12),
                fPupuk = new JTextField("Urea", 12), fDosis = new JTextField("10", 8);
        JPanel form = formPanel(new String[]{"Tanggal (yyyy-MM-dd):", "Jenis Pupuk:", "Dosis (kg):"},
                new JComponent[]{fTgl, fPupuk, fDosis});
        int ok = JOptionPane.showConfirmDialog(this, form, "Jadwal Pemupukan", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        try {
            svc.jadwalkanPemupukan(id, fTgl.getText().trim(), fPupuk.getText().trim(), Double.parseDouble(fDosis.getText().trim()));
            refreshJadwal();
        } catch (Exception ex) { error(ex.getMessage()); }
    }

    private void simulasiHari() {
        List<String> log = svc.simulasiHariBerikutnya();
        areaLog.setText(String.join("\n", log));
        lblHari.setText("Hari: " + svc.getHariSimulasi());
        refreshJadwal();
        refreshInfoLahan();
        refreshRiwayat();
    }

    // ── Refresh helpers ──────────────────────────────────────────
    private void refreshSemua() {
        String selectedId = getSelectedLahanId();
        mdlLahan.setRowCount(0);
        cbLahan.removeAllItems();
        for (Lahan l : svc.getDaftarLahan()) {
            mdlLahan.addRow(new Object[]{l.getId(), l.getNama(), l.getLuasM2(),
                    String.format("%.1f / %.1f", l.getTandon().getVolume(), l.getTandon().getKapasitas())});
            cbLahan.addItem(l.getId());
        }
        if (selectedId != null) cbLahan.setSelectedItem(selectedId);
        lblHari.setText("Hari: " + svc.getHariSimulasi());
        refreshInfoLahan();
        refreshJadwal();
        refreshRiwayat();
    }

    private void refreshInfoLahan() {
        String id = getSelectedLahanId();
        mdlTanaman.setRowCount(0);
        areaRekomendasi.setText("");
        
        if (id == null) { lblTandon.setText(""); return; }
        Lahan l = svc.getLahan(id);
        if (l == null) return;
        lblTandon.setText("  " + l.getTandon());
        for (Tanaman t : l.getDaftarTanaman()) {
            mdlTanaman.addRow(new Object[]{t.getJenis(), t.getJumlah(),
                    t.getMinKelembapan() + "%", t.getMaxKelembapan() + "%"});
        }
    }

    private void refreshJadwal() {
        String id = getSelectedLahanId();
        mdlJadwal.setRowCount(0);
        if (id == null) return;
        Lahan l = svc.getLahan(id);
        if (l == null) return;
        for (Jadwal j : l.getDaftarJadwal()) {
            mdlJadwal.addRow(new Object[]{j.getTanggal(), j.getJenis(), j.deskripsi(),
                    j.isSelesai() ? "✔ Selesai" : "⏳ Menunggu"});
        }
    }

    private void refreshRiwayat() {
        String id = getSelectedLahanId();
        mdlRiwayat.setRowCount(0);
        if (id == null) return;
        Lahan l = svc.getLahan(id);
        if (l == null) return;
        List<String> rw = l.getRiwayat();
        for (int i = rw.size() - 1; i >= 0; i--) {
            mdlRiwayat.addRow(new Object[]{rw.size() - i, rw.get(i)});
        }
    }

    private void syncLahanSelection() {
        int row = tblLahan.getSelectedRow();
        if (row >= 0) {
            String id = (String) mdlLahan.getValueAt(row, 0);
            cbLahan.setSelectedItem(id);
        }
    }

    private String getSelectedLahanId() {
        Object sel = cbLahan.getSelectedItem();
        return sel != null ? sel.toString() : null;
    }

    // ── Util UI ──────────────────────────────────────────────────
    private JButton tombol(String teks, Color bg) {
        JButton b = new JButton(teks);
        b.setBackground(bg);
        b.setForeground(Color.BLACK);
        b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        return b;
    }

    private JLabel label(String teks, Color fg) {
        JLabel l = new JLabel(teks);
        l.setForeground(fg);
        return l;
    }

    private JPanel formPanel(String[] labels, JComponent[] fields) {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < labels.length; i++) {
            g.gridx = 0; g.gridy = i; p.add(new JLabel(labels[i]), g);
            g.gridx = 1; p.add(fields[i], g);
        }
        return p;
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}
