package view;

import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;

import net.miginfocom.swing.MigLayout;
import view.tablemodel.TransaksiTerbaruTableModel;

public class DashboardPanel extends JPanel {

    private final JLabel totalProdukValueLabel = createKpiValueLabel();
    private final JLabel totalPemasokValueLabel = createKpiValueLabel();
    private final JLabel stokMenipisValueLabel = createKpiValueLabel();
    private final JLabel stokHabisValueLabel = createKpiValueLabel();

    private final TransaksiTerbaruTableModel tableModel = new TransaksiTerbaruTableModel();
    private final JTable transaksiTable = new JTable(tableModel);

    public DashboardPanel() {
        initializeUI();
    }

    private void initializeUI() {
        setBackground(UiStyleHelper.BG_PAGE);
        setLayout(new MigLayout("fill, insets 24 28 24 28", "[grow]", "[]8[]18[]24[]10[grow]"));

        add(UiStyleHelper.createPageTitle("Dashboard"), "wrap");
        add(UiStyleHelper.createDivider(), "growx, wrap");

        // 4 Kartu KPI
        JPanel cardsPanel = new JPanel(new MigLayout("insets 0, fillx", "[grow, fill]14[grow, fill]14[grow, fill]14[grow, fill]", "[96!]"));
        cardsPanel.setBackground(UiStyleHelper.BG_PAGE);
        cardsPanel.add(createKpiCard("Total Produk", totalProdukValueLabel));
        cardsPanel.add(createKpiCard("Total Pemasok", totalPemasokValueLabel));
        cardsPanel.add(createKpiCard("Stok Menipis", stokMenipisValueLabel));
        cardsPanel.add(createKpiCard("Stok Habis", stokHabisValueLabel));
        add(cardsPanel, "growx, wrap");

        add(UiStyleHelper.createSectionTitle("Transaksi Terbaru"), "wrap");

        var scrollPane = UiStyleHelper.wrapTable(transaksiTable);
        UiStyleHelper.applyDefaultLeftAlignment(transaksiTable);
        UiStyleHelper.configureColumnAlignment(transaksiTable, 4, SwingConstants.RIGHT, false);
        transaksiTable.getColumnModel().getColumn(0).setPreferredWidth(120);
        transaksiTable.getColumnModel().getColumn(1).setPreferredWidth(130);
        transaksiTable.getColumnModel().getColumn(2).setPreferredWidth(140);
        transaksiTable.getColumnModel().getColumn(3).setPreferredWidth(300);
        transaksiTable.getColumnModel().getColumn(4).setPreferredWidth(130);

        add(scrollPane, "grow");
    }

    private JPanel createKpiCard(String title, JLabel valueLabel) {
        JPanel card = UiStyleHelper.createBoxPanel();
        card.setLayout(new MigLayout("insets 0, fill", "[grow]", "[]8[grow]"));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        titleLabel.setForeground(UiStyleHelper.TEXT_PRIMARY);

        card.add(titleLabel, "wrap");
        card.add(valueLabel, "aligny bottom");
        return card;
    }

    private static JLabel createKpiValueLabel() {
        JLabel label = new JLabel("0");
        label.setFont(new Font("SansSerif", Font.BOLD, 28));
        label.setForeground(UiStyleHelper.TEXT_PRIMARY);
        return label;
    }

    public void setSummaryValues(int totalProduk, int totalPemasok, int stokMenipis, int stokHabis) {
        totalProdukValueLabel.setText(String.valueOf(totalProduk));
        totalPemasokValueLabel.setText(String.valueOf(totalPemasok));
        stokMenipisValueLabel.setText(String.valueOf(stokMenipis));
        stokHabisValueLabel.setText(String.valueOf(stokHabis));
    }

    public TransaksiTerbaruTableModel getTableModel() {
        return tableModel;
    }

    public JTable getTransaksiTable() {
        return transaksiTable;
    }
}
