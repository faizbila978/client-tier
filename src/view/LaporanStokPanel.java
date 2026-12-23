package view;

import java.awt.Color;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.formdev.flatlaf.FlatClientProperties;

import net.miginfocom.swing.MigLayout;
import view.tablemodel.RekapStokTableModel;

public class LaporanStokPanel extends JPanel {

    private final JTextField dariTanggalField = new JTextField("01/12/2026", 14);
    private final JTextField sampaiTanggalField = new JTextField("31/12/2026", 14);
    private final JButton tampilkanButton = new JButton("Tampilkan");
    private final JButton cetakPdfButton = new JButton("Cetak PDF");

    private final RekapStokTableModel tableModel = new RekapStokTableModel();
    private final JTable rekapTable = new JTable(tableModel);

    public LaporanStokPanel() {
        initializeUI();
    }

    private void initializeUI() {
        setBackground(UiStyleHelper.BG_PAGE);
        setLayout(new MigLayout("fill, insets 24 28 24 28", "[grow]", "[]8[]18[]24[]10[grow]"));

        add(UiStyleHelper.createPageTitle("Laporan Stok"), "wrap");
        add(UiStyleHelper.createDivider(), "growx, wrap");

        // Panel Periode laporan
        JPanel periodeBox = UiStyleHelper.createBoxPanel();
        periodeBox.setLayout(new MigLayout("insets 0, fillx", "[190!]14[190!]14[]8[][grow]", "[]12[]4[]"));

        JLabel periodeHeading = new JLabel("Periode laporan");
        periodeHeading.setFont(new Font("SansSerif", Font.BOLD, 13));
        periodeHeading.setForeground(UiStyleHelper.TEXT_PRIMARY);
        periodeBox.add(periodeHeading, "span, wrap");

        JLabel dariLabel = new JLabel("Dari Tanggal");
        dariLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        dariLabel.setForeground(UiStyleHelper.TEXT_PRIMARY);

        JLabel sampaiLabel = new JLabel("Sampai Tanggal");
        sampaiLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        sampaiLabel.setForeground(UiStyleHelper.TEXT_PRIMARY);

        dariTanggalField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "dd/MM/yyyy");
        sampaiTanggalField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "dd/MM/yyyy");

        tampilkanButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        tampilkanButton.setBackground(new Color(220, 220, 220));
        tampilkanButton.setForeground(UiStyleHelper.TEXT_PRIMARY);
        tampilkanButton.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderColor: #8C8C8C");

        cetakPdfButton.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cetakPdfButton.setBackground(Color.WHITE);
        cetakPdfButton.setForeground(UiStyleHelper.TEXT_PRIMARY);
        cetakPdfButton.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderColor: #8C8C8C");

        periodeBox.add(dariLabel);
        periodeBox.add(sampaiLabel, "wrap");
        periodeBox.add(dariTanggalField, "growx, h 32!");
        periodeBox.add(sampaiTanggalField, "growx, h 32!");
        periodeBox.add(tampilkanButton, "h 32!, w 100!");
        periodeBox.add(cetakPdfButton, "h 32!, w 100!");

        add(periodeBox, "growx, wrap");

        add(UiStyleHelper.createSectionTitle("Rekap Stok"), "wrap");

        var scrollPane = UiStyleHelper.wrapTable(rekapTable);
        UiStyleHelper.applyDefaultLeftAlignment(rekapTable);
        UiStyleHelper.configureColumnAlignment(rekapTable, 1, SwingConstants.RIGHT, false);
        UiStyleHelper.configureColumnAlignment(rekapTable, 2, SwingConstants.RIGHT, false);
        UiStyleHelper.configureColumnAlignment(rekapTable, 3, SwingConstants.RIGHT, false);

        rekapTable.getColumnModel().getColumn(0).setPreferredWidth(360);
        rekapTable.getColumnModel().getColumn(1).setPreferredWidth(140);
        rekapTable.getColumnModel().getColumn(2).setPreferredWidth(140);
        rekapTable.getColumnModel().getColumn(3).setPreferredWidth(140);

        add(scrollPane, "grow");
    }

    public JTextField getDariTanggalField() {
        return dariTanggalField;
    }

    public JTextField getSampaiTanggalField() {
        return sampaiTanggalField;
    }

    public JButton getTampilkanButton() {
        return tampilkanButton;
    }

    public JButton getCetakPdfButton() {
        return cetakPdfButton;
    }

    public RekapStokTableModel getTableModel() {
        return tableModel;
    }

    public JTable getRekapTable() {
        return rekapTable;
    }
}
