package view;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;

import com.formdev.flatlaf.FlatClientProperties;

import model.DashboardSummary;
import net.miginfocom.swing.MigLayout;
import view.tablemodel.TransaksiTerbaruTableModel;

public class DashboardPanel extends JPanel {
    private final JLabel totalProdukValue = createKpiValueLabel();
    private final JLabel totalPemasokValue = createKpiValueLabel();
    private final JLabel stokMenipisValue = createKpiValueLabel();
    private final JLabel stokHabisValue = createKpiValueLabel();

    private final JButton refreshButton = new JButton("Refresh");
    private final JPanel cardsContainer = new JPanel();
    private final MigLayout cardsLayout = new MigLayout(
            "insets 0, fillx, gap 14",
            "[grow, fill][grow, fill][grow, fill][grow, fill]",
            "[96!]");

    private final TransaksiTerbaruTableModel tableModel = new TransaksiTerbaruTableModel();
    private final JTable transaksiTable = new JTable(tableModel);

    private JPanel card1;
    private JPanel card2;
    private JPanel card3;
    private JPanel card4;
    private int currentColumns = 4;

    public DashboardPanel() {
        initializeUI();
        setupResponsiveBehavior();
    }

    private void initializeUI() {
        setBackground(UiStyleHelper.BG_PAGE);
        setLayout(new MigLayout("fill, insets 24 28 24 28", "[grow]", "[]8[]18[]24[]10[grow]"));

        JPanel headerPanel = new JPanel(new MigLayout("insets 0, fillx", "[grow][]"));
        headerPanel.setBackground(UiStyleHelper.BG_PAGE);
        headerPanel.add(UiStyleHelper.createPageTitle("Dashboard"), "left");

        refreshButton.setFont(new Font("SansSerif", Font.PLAIN, 12));
        refreshButton.setBackground(Color.WHITE);
        refreshButton.setForeground(UiStyleHelper.TEXT_PRIMARY);
        refreshButton.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderColor: #8C8C8C");
        headerPanel.add(refreshButton, "right, h 30!, w 86!");
        add(headerPanel, "growx, wrap");

        add(UiStyleHelper.createDivider(), "growx, wrap");

        cardsContainer.setLayout(cardsLayout);
        cardsContainer.setBackground(UiStyleHelper.BG_PAGE);

        card1 = createSummaryCard("Total Produk", totalProdukValue);
        card2 = createSummaryCard("Total Pemasok", totalPemasokValue);
        card3 = createSummaryCard("Stok Menipis", stokMenipisValue);
        card4 = createSummaryCard("Stok Habis", stokHabisValue);

        rebuildCardsGrid(4);
        add(cardsContainer, "growx, wrap");

        add(UiStyleHelper.createSectionTitle("Transaksi Terbaru"), "wrap");

        JScrollPane scrollPane = UiStyleHelper.wrapTable(transaksiTable);
        UiStyleHelper.applyDefaultLeftAlignment(transaksiTable);
        UiStyleHelper.configureColumnAlignment(transaksiTable, 4, SwingConstants.RIGHT, false);
        transaksiTable.getColumnModel().getColumn(0).setPreferredWidth(120);
        transaksiTable.getColumnModel().getColumn(1).setPreferredWidth(130);
        transaksiTable.getColumnModel().getColumn(2).setPreferredWidth(140);
        transaksiTable.getColumnModel().getColumn(3).setPreferredWidth(300);
        transaksiTable.getColumnModel().getColumn(4).setPreferredWidth(130);

        add(scrollPane, "grow");
    }

    private JPanel createSummaryCard(String labelText, JLabel valueLabel) {
        JPanel card = UiStyleHelper.createBoxPanel();
        card.setLayout(new MigLayout("insets 0, fill", "[grow]", "[]8[grow]"));

        JLabel title = new JLabel(labelText);
        title.setFont(new Font("SansSerif", Font.BOLD, 12));
        title.setForeground(UiStyleHelper.TEXT_PRIMARY);

        card.add(title, "wrap");
        card.add(valueLabel, "aligny bottom");
        return card;
    }

    private static JLabel createKpiValueLabel() {
        JLabel label = new JLabel("0");
        label.setFont(new Font("SansSerif", Font.BOLD, 28));
        label.setForeground(UiStyleHelper.TEXT_PRIMARY);
        return label;
    }

    private void setupResponsiveBehavior() {
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int width = getWidth();
                int targetCols = width < 520 ? 1 : (width < 820 ? 2 : 4);
                if (targetCols != currentColumns) {
                    rebuildCardsGrid(targetCols);
                }
            }
        });
    }

    private void rebuildCardsGrid(int cols) {
        currentColumns = cols;
        cardsContainer.removeAll();
        String colConstraint = switch (cols) {
            case 1 -> "[grow,fill]";
            case 2 -> "[grow,fill][grow,fill]";
            default -> "[grow,fill][grow,fill][grow,fill][grow,fill]";
        };
        String rowConstraint = switch (cols) {
            case 1 -> "[96!][96!][96!][96!]";
            case 2 -> "[96!][96!]";
            default -> "[96!]";
        };
        cardsLayout.setColumnConstraints(colConstraint);
        cardsLayout.setRowConstraints(rowConstraint);

        cardsContainer.add(card1, cols == 1 ? "wrap" : "");
        cardsContainer.add(card2, (cols <= 2) ? "wrap" : "");
        cardsContainer.add(card3, cols == 1 ? "wrap" : "");
        cardsContainer.add(card4, "wrap");

        cardsContainer.revalidate();
        cardsContainer.repaint();
    }

    public void updateSummary(DashboardSummary summary) {
        if (summary == null) {
            return;
        }
        totalProdukValue.setText(String.valueOf(summary.getTotalProduk()));
        totalPemasokValue.setText(String.valueOf(summary.getTotalPemasok()));
        stokMenipisValue.setText(String.valueOf(summary.getStokMenipis()));
        stokHabisValue.setText(String.valueOf(summary.getStokHabis()));
        tableModel.setTransaksiList(summary.getTransaksiTerbaru());
    }

    public JButton getRefreshButton() {
        return refreshButton;
    }
}
