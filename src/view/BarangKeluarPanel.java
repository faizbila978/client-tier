package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDate;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;

import com.formdev.flatlaf.FlatClientProperties;

import model.JenisBarangKeluar;
import model.Produk;
import net.miginfocom.swing.MigLayout;
import view.tablemodel.BarangKeluarDraftTableModel;
import view.tablemodel.BarangKeluarTableModel;

public class BarangKeluarPanel extends JPanel {
    private final JLabel modeBadgeLabel = new JLabel("Mode: Transaksi Baru");
    private final JTextField tanggalField = new JTextField(LocalDate.now().toString());
    private final JComboBox<JenisBarangKeluar> jenisKeluarCombo = new JComboBox<>();
    private final JComboBox<Produk> produkCombo = new JComboBox<>();
    private final JSpinner jumlahSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1_000_000, 1));
    private final JTextField keteranganField = new JTextField();

    private final JButton tambahItemBtn = new JButton("Tambah Item");
    private final JButton hapusItemBtn = new JButton("Hapus Item");
    private final JButton baruBtn = new JButton("Baru");
    private final JButton simpanBtn = new JButton("Simpan");
    private final JButton hapusTransaksiBtn = new JButton("Hapus Transaksi");

    private final BarangKeluarDraftTableModel draftTableModel = new BarangKeluarDraftTableModel();
    private final JTable draftTable = new JTable(draftTableModel);
    private final JPanel draftContainer = new JPanel(new MigLayout("insets 8 0 0 0, fillx", "[grow][]"));

    private final JTextField searchField = new JTextField();
    private final JButton refreshBtn = new JButton("Refresh");
    private final BarangKeluarTableModel riwayatTableModel = new BarangKeluarTableModel();
    private final JTable riwayatTable = new JTable(riwayatTableModel);

    private final JPanel formFieldsPanel = new JPanel();
    private final MigLayout formFieldsLayout = new MigLayout(
            "insets 0, fillx, gap 14 10",
            "[grow,fill][grow,fill][grow,fill]");
    private int currentCols = 3;

    public BarangKeluarPanel() {
        initializeUI();
        setupResponsiveForm();
    }

    private void initializeUI() {
        setBackground(UiStyleHelper.BG_PAGE);
        setLayout(new MigLayout("fill, insets 24 28 24 28", "[grow]", "[]8[]18[]20[]10[grow]"));

        JPanel headerRow = new JPanel(new MigLayout("insets 0, fillx", "[grow][]"));
        headerRow.setBackground(UiStyleHelper.BG_PAGE);
        headerRow.add(UiStyleHelper.createPageTitle("Barang Keluar"), "left");

        modeBadgeLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        modeBadgeLabel.setForeground(UiStyleHelper.TEXT_SECONDARY);
        headerRow.add(modeBadgeLabel, "right, aligny center");
        add(headerRow, "growx, wrap");

        add(UiStyleHelper.createDivider(), "growx, wrap");

        tanggalField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "YYYY-MM-DD (contoh: 2026-08-07)");
        keteranganField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Keterangan pengeluaran");
        searchField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                "Cari No. Transaksi, tanggal, jenis keluar, produk, keterangan...");

        JPanel formCard = UiStyleHelper.createBoxPanel();
        formCard.setLayout(new MigLayout("insets 0, fillx", "[grow]", "[]10[]"));

        JLabel formTitle = new JLabel("Form barang keluar");
        formTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
        formTitle.setForeground(UiStyleHelper.TEXT_PRIMARY);
        formCard.add(formTitle, "left, wrap");

        formFieldsPanel.setLayout(formFieldsLayout);
        formFieldsPanel.setOpaque(false);
        rebuildFormGrid(3);
        formCard.add(formFieldsPanel, "growx, wrap");

        // Draft item list (untuk transaksi multi-item)
        draftContainer.setOpaque(false);
        draftTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane draftScroll = UiStyleHelper.wrapTable(draftTable);
        UiStyleHelper.applyDefaultLeftAlignment(draftTable);
        draftScroll.setPreferredSize(new Dimension(400, 108));

        JLabel draftLbl = new JLabel("Daftar Item pada Transaksi Ini:");
        draftLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        draftLbl.setForeground(UiStyleHelper.TEXT_PRIMARY);
        styleActionButton(hapusItemBtn, false);

        draftContainer.add(draftLbl, "span 2, wrap");
        draftContainer.add(draftScroll, "growx");
        draftContainer.add(hapusItemBtn, "top, h 30!");
        draftContainer.setVisible(false);
        formCard.add(draftContainer, "growx, hidemode 3, wrap");

        styleActionButton(tambahItemBtn, false);
        styleActionButton(simpanBtn, true);
        styleActionButton(baruBtn, false);
        styleActionButton(hapusTransaksiBtn, false);
        styleActionButton(refreshBtn, false);

        JPanel btnPanel = new JPanel(new MigLayout("insets 8 0 0 0, gap 8", "[][][][grow][]"));
        btnPanel.setOpaque(false);
        btnPanel.add(tambahItemBtn, "h 30!");
        btnPanel.add(simpanBtn, "w 94!, h 30!");
        btnPanel.add(baruBtn, "w 86!, h 30!");
        btnPanel.add(new JLabel(""), "growx");
        btnPanel.add(hapusTransaksiBtn, "h 30!");
        formCard.add(btnPanel, "growx");

        add(formCard, "growx, wrap");

        JPanel riwayatHeader = new JPanel(new MigLayout("insets 0, fillx", "[][grow][]"));
        riwayatHeader.setBackground(UiStyleHelper.BG_PAGE);
        riwayatHeader.add(UiStyleHelper.createSectionTitle("Riwayat Barang Keluar"), "gapright 16, aligny center");
        riwayatHeader.add(searchField, "growx, h 30!");
        riwayatHeader.add(refreshBtn, "h 30!, w 86!");
        add(riwayatHeader, "growx, wrap");

        riwayatTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane riwayatScroll = UiStyleHelper.wrapTable(riwayatTable);
        UiStyleHelper.applyDefaultLeftAlignment(riwayatTable);
        add(riwayatScroll, "grow, push");
    }

    private void rebuildFormGrid(int cols) {
        currentCols = cols;
        formFieldsPanel.removeAll();

        JPanel fTanggal = createLabeledField("Tanggal (YYYY-MM-DD)", tanggalField);
        JPanel fJenis = createLabeledField("Jenis Keluar", jenisKeluarCombo);
        JPanel fProduk = createLabeledField("Produk", produkCombo);
        JPanel fJumlah = createLabeledField("Jumlah", jumlahSpinner);
        JPanel fKeterangan = createLabeledField("Keterangan", keteranganField);

        if (cols == 3) {
            formFieldsLayout.setColumnConstraints("[grow,fill][grow,fill][grow,fill]");
            formFieldsPanel.add(fTanggal);
            formFieldsPanel.add(fJenis);
            formFieldsPanel.add(fProduk, "wrap");
            formFieldsPanel.add(fJumlah);
            formFieldsPanel.add(fKeterangan, "span 2, growx, wrap");
        } else if (cols == 2) {
            formFieldsLayout.setColumnConstraints("[grow,fill][grow,fill]");
            formFieldsPanel.add(fTanggal);
            formFieldsPanel.add(fJenis, "wrap");
            formFieldsPanel.add(fProduk);
            formFieldsPanel.add(fJumlah, "wrap");
            formFieldsPanel.add(fKeterangan, "span 2, growx, wrap");
        } else {
            formFieldsLayout.setColumnConstraints("[grow,fill]");
            formFieldsPanel.add(fTanggal, "wrap");
            formFieldsPanel.add(fJenis, "wrap");
            formFieldsPanel.add(fProduk, "wrap");
            formFieldsPanel.add(fJumlah, "wrap");
            formFieldsPanel.add(fKeterangan, "wrap");
        }

        formFieldsPanel.revalidate();
        formFieldsPanel.repaint();
    }

    private void setupResponsiveForm() {
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = getWidth();
                int targetCols = w < 580 ? 1 : (w < 860 ? 2 : 3);
                if (targetCols != currentCols) {
                    rebuildFormGrid(targetCols);
                }
            }
        });
    }

    private JPanel createLabeledField(String labelText, JComponent field) {
        JPanel p = new JPanel(new MigLayout("insets 0, fillx, gapy 4", "[grow,fill]"));
        p.setOpaque(false);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(UiStyleHelper.TEXT_PRIMARY);
        p.add(lbl, "wrap");
        p.add(field, "h 32!, growx");
        return p;
    }

    private void styleActionButton(JButton button, boolean primary) {
        button.setFont(new Font("SansSerif", primary ? Font.BOLD : Font.PLAIN, 12));
        button.setBackground(primary ? new Color(220, 220, 220) : Color.WHITE);
        button.setForeground(UiStyleHelper.TEXT_PRIMARY);
        button.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderColor: #8C8C8C");
    }

    public void updateDraftVisibility() {
        draftContainer.setVisible(!draftTableModel.isEmpty());
        revalidate();
        repaint();
    }

    // ==================== GETTERS ====================
    public JLabel getModeBadgeLabel() { return modeBadgeLabel; }
    public JTextField getTanggalField() { return tanggalField; }
    public JComboBox<JenisBarangKeluar> getJenisKeluarCombo() { return jenisKeluarCombo; }
    public JComboBox<Produk> getProdukCombo() { return produkCombo; }
    public JSpinner getJumlahSpinner() { return jumlahSpinner; }
    public JTextField getKeteranganField() { return keteranganField; }
    public JButton getTambahItemBtn() { return tambahItemBtn; }
    public JButton getHapusItemBtn() { return hapusItemBtn; }
    public JButton getBaruBtn() { return baruBtn; }
    public JButton getSimpanBtn() { return simpanBtn; }
    public JButton getHapusTransaksiBtn() { return hapusTransaksiBtn; }
    public BarangKeluarDraftTableModel getDraftTableModel() { return draftTableModel; }
    public JTable getDraftTable() { return draftTable; }
    public JTextField getSearchField() { return searchField; }
    public JButton getRefreshBtn() { return refreshBtn; }
    public BarangKeluarTableModel getRiwayatTableModel() { return riwayatTableModel; }
    public JTable getRiwayatTable() { return riwayatTable; }
}
