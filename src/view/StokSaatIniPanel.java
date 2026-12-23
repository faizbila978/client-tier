package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.formdev.flatlaf.FlatClientProperties;

import net.miginfocom.swing.MigLayout;
import view.tablemodel.StokSaatIniTableModel;

public class StokSaatIniPanel extends JPanel {

    private final JComboBox<String> kategoriComboBox = new JComboBox<>();
    private final JComboBox<String> statusComboBox = new JComboBox<>(
            new String[] { "Semua status", "Menipis", "Habis" });

    private final JButton tambahButton = new JButton("Tambah");
    private final JButton ubahButton = new JButton("Ubah Stok");
    private final JButton hapusButton = new JButton("Hapus");

    private final StokSaatIniTableModel tableModel = new StokSaatIniTableModel();
    private final JTable stokTable = new JTable(tableModel);

    public StokSaatIniPanel() {
        initializeUI();
    }

    private void initializeUI() {
        setBackground(UiStyleHelper.BG_PAGE);
        setLayout(new MigLayout("fill, insets 24 28 24 28", "[grow]", "[]8[]18[]22[]10[grow]"));

        add(UiStyleHelper.createPageTitle("Stok Saat Ini"), "wrap");
        add(UiStyleHelper.createDivider(), "growx, wrap");

        // Panel Filter stok
        JPanel filterBox = UiStyleHelper.createBoxPanel();
        filterBox.setLayout(new MigLayout("insets 0, fillx", "[220!]18[220!][grow]", "[]12[]4[]"));

        JLabel filterHeading = new JLabel("Filter stok");
        filterHeading.setFont(new Font("SansSerif", Font.BOLD, 13));
        filterHeading.setForeground(UiStyleHelper.TEXT_PRIMARY);
        filterBox.add(filterHeading, "span, wrap");

        JLabel kategoriLabel = new JLabel("Kategori");
        kategoriLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        kategoriLabel.setForeground(UiStyleHelper.TEXT_PRIMARY);

        JLabel statusLabel = new JLabel("Status");
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        statusLabel.setForeground(UiStyleHelper.TEXT_PRIMARY);

        kategoriComboBox.addItem("Semua kategori");

        filterBox.add(kategoriLabel);
        filterBox.add(statusLabel, "wrap");
        filterBox.add(kategoriComboBox, "growx, h 32!");
        filterBox.add(statusComboBox, "growx, h 32!");

        add(filterBox, "growx, wrap");

        // Header Tabel + Tombol Kelola Stok (CRUD)
        JPanel tableHeaderRow = new JPanel(new MigLayout("insets 0, fillx", "[grow][]8[]8[]", "[]"));
        tableHeaderRow.setBackground(UiStyleHelper.BG_PAGE);

        styleActionButton(tambahButton, true);
        styleActionButton(ubahButton, false);
        styleActionButton(hapusButton, false);

        tableHeaderRow.add(UiStyleHelper.createSectionTitle("Daftar Stok Saat Ini"), "aligny center");
        tableHeaderRow.add(tambahButton, "h 30!, w 86!");
        tableHeaderRow.add(ubahButton, "h 30!, w 94!");
        tableHeaderRow.add(hapusButton, "h 30!, w 80!");
        add(tableHeaderRow, "growx, wrap");

        var scrollPane = UiStyleHelper.wrapTable(stokTable);
        UiStyleHelper.applyDefaultLeftAlignment(stokTable);
        UiStyleHelper.configureColumnAlignment(stokTable, 2, SwingConstants.RIGHT, false);
        UiStyleHelper.configureColumnAlignment(stokTable, 3, SwingConstants.RIGHT, false);
        stokTable.getColumnModel().getColumn(4).setHeaderRenderer(UiStyleHelper.createHeaderRenderer(SwingConstants.LEFT));
        stokTable.getColumnModel().getColumn(4).setCellRenderer(new StatusCellRenderer());

        stokTable.getColumnModel().getColumn(0).setPreferredWidth(140);
        stokTable.getColumnModel().getColumn(1).setPreferredWidth(320);
        stokTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        stokTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        stokTable.getColumnModel().getColumn(4).setPreferredWidth(120);

        add(scrollPane, "grow");
    }

    private void styleActionButton(JButton button, boolean primary) {
        button.setFont(new Font("SansSerif", primary ? Font.BOLD : Font.PLAIN, 12));
        button.setBackground(primary ? new Color(220, 220, 220) : Color.WHITE);
        button.setForeground(UiStyleHelper.TEXT_PRIMARY);
        button.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderColor: #8C8C8C");
    }

    private static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            setFont(getFont().deriveFont(Font.BOLD));
            if (!isSelected) {
                String text = value != null ? value.toString() : "";
                if ("Habis".equalsIgnoreCase(text)) {
                    setForeground(new Color(180, 35, 24));
                } else if ("Menipis".equalsIgnoreCase(text)) {
                    setForeground(new Color(181, 71, 8));
                } else {
                    setForeground(UiStyleHelper.TEXT_PRIMARY);
                }
            }
            return this;
        }
    }

    public JComboBox<String> getKategoriComboBox() {
        return kategoriComboBox;
    }

    public JComboBox<String> getStatusComboBox() {
        return statusComboBox;
    }

    public JButton getTambahButton() {
        return tambahButton;
    }

    public JButton getUbahButton() {
        return ubahButton;
    }

    public JButton getHapusButton() {
        return hapusButton;
    }

    public StokSaatIniTableModel getTableModel() {
        return tableModel;
    }

    public JTable getStokTable() {
        return stokTable;
    }
}
