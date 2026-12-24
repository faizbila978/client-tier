package view;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import javax.swing.JButton;
import javax.swing.JCheckBox;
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
import javax.swing.SwingConstants;

import com.formdev.flatlaf.FlatClientProperties;

import model.Kategori;
import model.Pemasok;
import model.Satuan;
import net.miginfocom.swing.MigLayout;
import view.tablemodel.KategoriTableModel;
import view.tablemodel.ProdukTableModel;
import view.tablemodel.SatuanTableModel;

public class DataProdukPanel extends JPanel {
    public static final String TAB_PRODUK = "TAB_PRODUK";
    public static final String TAB_KATEGORI = "TAB_KATEGORI";
    public static final String TAB_SATUAN = "TAB_SATUAN";

    // Sub-tab switcher buttons
    private final JButton tabProdukBtn = new JButton("Produk");
    private final JButton tabKategoriBtn = new JButton("Kategori");
    private final JButton tabSatuanBtn = new JButton("Satuan");

    private final CardLayout subCardLayout = new CardLayout();
    private final JPanel subCardContainer = new JPanel(subCardLayout);

    // ==================== 1. SUB-MODUL PRODUK ====================
    private final JTextField kodeProdukField = new JTextField();
    private final JTextField namaProdukField = new JTextField();
    private final JComboBox<Kategori> kategoriCombo = new JComboBox<>();
    private final JComboBox<Satuan> satuanCombo = new JComboBox<>();
    private final JComboBox<Pemasok> pemasokCombo = new JComboBox<>();
    private final JSpinner stokSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 10_000_000, 1));
    private final JSpinner stokMinSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 10_000_000, 1));

    private final JButton baruProdukBtn = new JButton("Baru");
    private final JButton simpanProdukBtn = new JButton("Simpan");
    private final JButton hapusProdukBtn = new JButton("Hapus");
    private final JTextField searchProdukField = new JTextField();
    private final JButton refreshProdukBtn = new JButton("Refresh");

    private final ProdukTableModel produkTableModel = new ProdukTableModel();
    private final JTable produkTable = new JTable(produkTableModel);
    private final JPanel produkFormFieldsPanel = new JPanel();
    private final MigLayout produkFormFieldsLayout = new MigLayout(
            "insets 0, fillx, gap 14 10",
            "[grow,fill][grow,fill][grow,fill]");
    private int currentProdukCols = 3;

    // ==================== 2. SUB-MODUL KATEGORI ====================
    private final JTextField namaKategoriField = new JTextField();
    private final JCheckBox produkTaniCheck = new JCheckBox("Sarana Produksi Pertanian", true);
    private final JButton baruKategoriBtn = new JButton("Baru");
    private final JButton simpanKategoriBtn = new JButton("Simpan");
    private final JButton hapusKategoriBtn = new JButton("Hapus");
    private final JTextField searchKategoriField = new JTextField();
    private final JButton refreshKategoriBtn = new JButton("Refresh");

    private final KategoriTableModel kategoriTableModel = new KategoriTableModel();
    private final JTable kategoriTable = new JTable(kategoriTableModel);

    // ==================== 3. SUB-MODUL SATUAN ====================
    private final JTextField namaSatuanField = new JTextField();
    private final JButton baruSatuanBtn = new JButton("Baru");
    private final JButton simpanSatuanBtn = new JButton("Simpan");
    private final JButton hapusSatuanBtn = new JButton("Hapus");
    private final JTextField searchSatuanField = new JTextField();
    private final JButton refreshSatuanBtn = new JButton("Refresh");

    private final SatuanTableModel satuanTableModel = new SatuanTableModel();
    private final JTable satuanTable = new JTable(satuanTableModel);

    public DataProdukPanel() {
        initializeUI();
        setupSubTabActions();
        setupResponsiveForm();
        showSubTab(TAB_PRODUK);
    }

    private void initializeUI() {
        setBackground(UiStyleHelper.BG_PAGE);
        setLayout(new MigLayout("fill, insets 24 28 24 28", "[grow]", "[]8[]16[]16[grow]"));

        add(UiStyleHelper.createPageTitle("Data Produk"), "wrap");
        add(UiStyleHelper.createDivider(), "growx, wrap");

        // Sub-tab switcher bar (Produk | Kategori | Satuan)
        JPanel tabBar = new JPanel(new MigLayout("insets 0, gap 8", "[][][]"));
        tabBar.setBackground(UiStyleHelper.BG_PAGE);
        initTabButton(tabProdukBtn);
        initTabButton(tabKategoriBtn);
        initTabButton(tabSatuanBtn);
        tabBar.add(tabProdukBtn, "w 96!, h 32!");
        tabBar.add(tabKategoriBtn, "w 96!, h 32!");
        tabBar.add(tabSatuanBtn, "w 96!, h 32!");
        add(tabBar, "left, wrap");

        subCardContainer.setBackground(UiStyleHelper.BG_PAGE);
        subCardContainer.add(buildProdukTab(), TAB_PRODUK);
        subCardContainer.add(buildKategoriTab(), TAB_KATEGORI);
        subCardContainer.add(buildSatuanTab(), TAB_SATUAN);
        add(subCardContainer, "grow, push");
    }

    private void initTabButton(JButton btn) {
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; borderColor: #8C8C8C; hoverBackground: #ECECEC");
    }

    private JPanel buildProdukTab() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 0", "[grow]", "[]20[]10[grow]"));
        panel.setBackground(UiStyleHelper.BG_PAGE);

        kodeProdukField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Contoh: PRD-009");
        namaProdukField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nama produk");
        searchProdukField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                "Cari kode, nama, kategori, pemasok, atau status stok...");

        JPanel formCard = createFormCard("Form produk");
        produkFormFieldsPanel.setLayout(produkFormFieldsLayout);
        produkFormFieldsPanel.setOpaque(false);
        rebuildProdukFormGrid(3);
        formCard.add(produkFormFieldsPanel, "growx, wrap");

        styleActionButton(baruProdukBtn, false);
        styleActionButton(simpanProdukBtn, true);
        styleActionButton(hapusProdukBtn, false);
        styleActionButton(refreshProdukBtn, false);

        JPanel btnRow = new JPanel(new MigLayout("insets 8 0 0 0, gap 8", "[][][]"));
        btnRow.setOpaque(false);
        btnRow.add(baruProdukBtn, "w 86!, h 30!");
        btnRow.add(simpanProdukBtn, "w 94!, h 30!");
        btnRow.add(hapusProdukBtn, "w 86!, h 30!");
        formCard.add(btnRow, "left");

        panel.add(formCard, "growx, wrap");

        JPanel listHeader = new JPanel(new MigLayout("insets 0, fillx", "[][grow][]"));
        listHeader.setBackground(UiStyleHelper.BG_PAGE);
        listHeader.add(UiStyleHelper.createSectionTitle("Daftar Produk"), "gapright 16, aligny center");
        listHeader.add(searchProdukField, "growx, h 30!");
        listHeader.add(refreshProdukBtn, "h 30!, w 86!");
        panel.add(listHeader, "growx, wrap");

        produkTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = UiStyleHelper.wrapTable(produkTable);
        UiStyleHelper.applyDefaultLeftAlignment(produkTable);
        UiStyleHelper.configureColumnAlignment(produkTable, 5, SwingConstants.RIGHT, false);
        UiStyleHelper.configureColumnAlignment(produkTable, 6, SwingConstants.RIGHT, false);
        produkTable.getColumnModel().getColumn(7).setHeaderRenderer(UiStyleHelper.createHeaderRenderer(SwingConstants.LEFT));
        produkTable.getColumnModel().getColumn(7).setCellRenderer(new StatusStokCellRenderer());
        panel.add(scrollPane, "grow, push");

        return panel;
    }

    private void rebuildProdukFormGrid(int cols) {
        currentProdukCols = cols;
        produkFormFieldsPanel.removeAll();

        String colConstraint = switch (cols) {
            case 1 -> "[grow,fill]";
            case 2 -> "[grow,fill][grow,fill]";
            default -> "[grow,fill][grow,fill][grow,fill]";
        };
        produkFormFieldsLayout.setColumnConstraints(colConstraint);

        JPanel fKode = createLabeledField("Kode", kodeProdukField);
        JPanel fNama = createLabeledField("Nama", namaProdukField);
        JPanel fKategori = createLabeledField("Kategori", kategoriCombo);
        JPanel fSatuan = createLabeledField("Satuan", satuanCombo);
        JPanel fPemasok = createLabeledField("Pemasok", pemasokCombo);

        JPanel stokGroup = new JPanel(new MigLayout("insets 0, fillx, gap 8", "[grow,fill][grow,fill]"));
        stokGroup.setOpaque(false);
        stokGroup.add(createLabeledField("Stok", stokSpinner));
        stokGroup.add(createLabeledField("Stok Minimum", stokMinSpinner));

        JPanel[] fields = { fKode, fNama, fKategori, fSatuan, fPemasok, stokGroup };
        for (int i = 0; i < fields.length; i++) {
            boolean shouldWrap = ((i + 1) % cols == 0) || (i == fields.length - 1);
            produkFormFieldsPanel.add(fields[i], shouldWrap ? "wrap" : "");
        }

        produkFormFieldsPanel.revalidate();
        produkFormFieldsPanel.repaint();
    }

    private JPanel buildKategoriTab() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 0", "[grow]", "[]20[]10[grow]"));
        panel.setBackground(UiStyleHelper.BG_PAGE);

        namaKategoriField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Contoh: Pupuk");
        searchKategoriField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari nama kategori...");

        JPanel formCard = createFormCard("Form kategori");
        JPanel fieldsRow = new JPanel(new MigLayout("insets 0, fillx, gap 16", "[320:380:460][]"));
        fieldsRow.setOpaque(false);
        fieldsRow.add(createLabeledField("Nama Kategori", namaKategoriField), "growx");
        produkTaniCheck.setOpaque(false);
        produkTaniCheck.setFont(new Font("SansSerif", Font.PLAIN, 12));
        produkTaniCheck.setForeground(UiStyleHelper.TEXT_PRIMARY);
        fieldsRow.add(produkTaniCheck, "aligny bottom, gapbottom 6, wrap");
        formCard.add(fieldsRow, "growx, wrap");

        styleActionButton(baruKategoriBtn, false);
        styleActionButton(simpanKategoriBtn, true);
        styleActionButton(hapusKategoriBtn, false);
        styleActionButton(refreshKategoriBtn, false);

        JPanel btnRow = new JPanel(new MigLayout("insets 8 0 0 0, gap 8", "[][][]"));
        btnRow.setOpaque(false);
        btnRow.add(baruKategoriBtn, "w 86!, h 30!");
        btnRow.add(simpanKategoriBtn, "w 94!, h 30!");
        btnRow.add(hapusKategoriBtn, "w 86!, h 30!");
        formCard.add(btnRow, "left");

        panel.add(formCard, "growx, wrap");

        JPanel listHeader = new JPanel(new MigLayout("insets 0, fillx", "[][grow][]"));
        listHeader.setBackground(UiStyleHelper.BG_PAGE);
        listHeader.add(UiStyleHelper.createSectionTitle("Daftar Kategori"), "gapright 16, aligny center");
        listHeader.add(searchKategoriField, "growx, h 30!");
        listHeader.add(refreshKategoriBtn, "h 30!, w 86!");
        panel.add(listHeader, "growx, wrap");

        kategoriTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = UiStyleHelper.wrapTable(kategoriTable);
        UiStyleHelper.applyDefaultLeftAlignment(kategoriTable);
        kategoriTable.getColumnModel().getColumn(0).setMaxWidth(80);
        panel.add(scrollPane, "grow, push");

        return panel;
    }

    private JPanel buildSatuanTab() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 0", "[grow]", "[]20[]10[grow]"));
        panel.setBackground(UiStyleHelper.BG_PAGE);

        namaSatuanField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Contoh: karung");
        searchSatuanField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari nama satuan...");

        JPanel formCard = createFormCard("Form satuan");
        JPanel fieldsRow = new JPanel(new MigLayout("insets 0, fillx", "[320:380:460]"));
        fieldsRow.setOpaque(false);
        fieldsRow.add(createLabeledField("Nama Satuan", namaSatuanField), "growx, wrap");
        formCard.add(fieldsRow, "growx, wrap");

        styleActionButton(baruSatuanBtn, false);
        styleActionButton(simpanSatuanBtn, true);
        styleActionButton(hapusSatuanBtn, false);
        styleActionButton(refreshSatuanBtn, false);

        JPanel btnRow = new JPanel(new MigLayout("insets 8 0 0 0, gap 8", "[][][]"));
        btnRow.setOpaque(false);
        btnRow.add(baruSatuanBtn, "w 86!, h 30!");
        btnRow.add(simpanSatuanBtn, "w 94!, h 30!");
        btnRow.add(hapusSatuanBtn, "w 86!, h 30!");
        formCard.add(btnRow, "left");

        panel.add(formCard, "growx, wrap");

        JPanel listHeader = new JPanel(new MigLayout("insets 0, fillx", "[][grow][]"));
        listHeader.setBackground(UiStyleHelper.BG_PAGE);
        listHeader.add(UiStyleHelper.createSectionTitle("Daftar Satuan"), "gapright 16, aligny center");
        listHeader.add(searchSatuanField, "growx, h 30!");
        listHeader.add(refreshSatuanBtn, "h 30!, w 86!");
        panel.add(listHeader, "growx, wrap");

        satuanTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = UiStyleHelper.wrapTable(satuanTable);
        UiStyleHelper.applyDefaultLeftAlignment(satuanTable);
        satuanTable.getColumnModel().getColumn(0).setMaxWidth(80);
        panel.add(scrollPane, "grow, push");

        return panel;
    }

    private void setupSubTabActions() {
        tabProdukBtn.addActionListener(e -> showSubTab(TAB_PRODUK));
        tabKategoriBtn.addActionListener(e -> showSubTab(TAB_KATEGORI));
        tabSatuanBtn.addActionListener(e -> showSubTab(TAB_SATUAN));
    }

    public void showSubTab(String tabName) {
        subCardLayout.show(subCardContainer, tabName);
        styleTabButton(tabProdukBtn, TAB_PRODUK.equals(tabName));
        styleTabButton(tabKategoriBtn, TAB_KATEGORI.equals(tabName));
        styleTabButton(tabSatuanBtn, TAB_SATUAN.equals(tabName));
    }

    private void setupResponsiveForm() {
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = getWidth();
                int targetCols = w < 580 ? 1 : (w < 860 ? 2 : 3);
                if (targetCols != currentProdukCols) {
                    rebuildProdukFormGrid(targetCols);
                }
            }
        });
    }

    private JPanel createFormCard(String title) {
        JPanel card = UiStyleHelper.createBoxPanel();
        card.setLayout(new MigLayout("insets 0, fillx", "[grow]", "[]10[]"));
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        titleLbl.setForeground(UiStyleHelper.TEXT_PRIMARY);
        card.add(titleLbl, "left, wrap");
        return card;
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

    private void styleTabButton(JButton btn, boolean active) {
        if (active) {
            btn.setBackground(new Color(214, 214, 214));
            btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        } else {
            btn.setBackground(Color.WHITE);
            btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        }
        btn.setForeground(UiStyleHelper.TEXT_PRIMARY);
    }

    // ==================== GETTERS ====================
    public JTextField getKodeProdukField() { return kodeProdukField; }
    public JTextField getNamaProdukField() { return namaProdukField; }
    public JComboBox<Kategori> getKategoriCombo() { return kategoriCombo; }
    public JComboBox<Satuan> getSatuanCombo() { return satuanCombo; }
    public JComboBox<Pemasok> getPemasokCombo() { return pemasokCombo; }
    public JSpinner getStokSpinner() { return stokSpinner; }
    public JSpinner getStokMinSpinner() { return stokMinSpinner; }
    public JButton getBaruProdukBtn() { return baruProdukBtn; }
    public JButton getSimpanProdukBtn() { return simpanProdukBtn; }
    public JButton getHapusProdukBtn() { return hapusProdukBtn; }
    public JTextField getSearchProdukField() { return searchProdukField; }
    public JButton getRefreshProdukBtn() { return refreshProdukBtn; }
    public ProdukTableModel getProdukTableModel() { return produkTableModel; }
    public JTable getProdukTable() { return produkTable; }

    public JTextField getNamaKategoriField() { return namaKategoriField; }
    public JCheckBox getProdukTaniCheck() { return produkTaniCheck; }
    public JButton getBaruKategoriBtn() { return baruKategoriBtn; }
    public JButton getSimpanKategoriBtn() { return simpanKategoriBtn; }
    public JButton getHapusKategoriBtn() { return hapusKategoriBtn; }
    public JTextField getSearchKategoriField() { return searchKategoriField; }
    public JButton getRefreshKategoriBtn() { return refreshKategoriBtn; }
    public KategoriTableModel getKategoriTableModel() { return kategoriTableModel; }
    public JTable getKategoriTable() { return kategoriTable; }

    public JTextField getNamaSatuanField() { return namaSatuanField; }
    public JButton getBaruSatuanBtn() { return baruSatuanBtn; }
    public JButton getSimpanSatuanBtn() { return simpanSatuanBtn; }
    public JButton getHapusSatuanBtn() { return hapusSatuanBtn; }
    public JTextField getSearchSatuanField() { return searchSatuanField; }
    public JButton getRefreshSatuanBtn() { return refreshSatuanBtn; }
    public SatuanTableModel getSatuanTableModel() { return satuanTableModel; }
    public JTable getSatuanTable() { return satuanTable; }
}
