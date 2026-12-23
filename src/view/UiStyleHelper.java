package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public final class UiStyleHelper {
    public static final Color BG_PAGE = Color.WHITE;
    public static final Color BG_CARD = new Color(250, 250, 250);
    public static final Color BG_TABLE_HEADER = new Color(240, 240, 240);
    public static final Color BORDER_LIGHT = new Color(204, 204, 204);
    public static final Color GRID_COLOR = new Color(229, 229, 229);
    public static final Color TEXT_PRIMARY = new Color(31, 31, 31);
    public static final Color TEXT_SECONDARY = new Color(90, 90, 90);

    private UiStyleHelper() {
    }

    public static JLabel createPageTitle(String title) {
        JLabel label = new JLabel(title);
        label.setFont(new Font("SansSerif", Font.BOLD, 24));
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    public static JLabel createSectionTitle(String title) {
        JLabel label = new JLabel(title);
        label.setFont(new Font("SansSerif", Font.BOLD, 15));
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    public static JSeparator createDivider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_LIGHT);
        return sep;
    }

    public static Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16));
    }

    public static JScrollPane wrapTable(JTable table) {
        styleTable(table);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        return scrollPane;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(34);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(GRID_COLOR);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setBackground(Color.WHITE);
        table.setForeground(TEXT_PRIMARY);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setSelectionBackground(new Color(232, 240, 254));
        table.setSelectionForeground(TEXT_PRIMARY);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        header.setBackground(BG_TABLE_HEADER);
        header.setForeground(TEXT_PRIMARY);
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT));
    }

    public static DefaultTableCellRenderer createPaddedRenderer(int alignment, boolean bold) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(alignment);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                setFont(getFont().deriveFont(bold ? Font.BOLD : Font.PLAIN));
                return this;
            }
        };
    }

    public static DefaultTableCellRenderer createHeaderRenderer(int alignment) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(alignment);
                setBackground(BG_TABLE_HEADER);
                setForeground(TEXT_PRIMARY);
                setFont(new Font("SansSerif", Font.BOLD, 13));
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                return this;
            }
        };
    }

    public static void configureColumnAlignment(JTable table, int columnIndex, int alignment, boolean bold) {
        table.getColumnModel().getColumn(columnIndex).setCellRenderer(createPaddedRenderer(alignment, bold));
        table.getColumnModel().getColumn(columnIndex).setHeaderRenderer(createHeaderRenderer(alignment));
    }

    public static JPanel createBoxPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(BG_CARD);
        panel.setBorder(createCardBorder());
        return panel;
    }

    public static void applyDefaultLeftAlignment(JTable table) {
        for (int i = 0; i < table.getColumnCount(); i++) {
            configureColumnAlignment(table, i, SwingConstants.LEFT, false);
        }
    }
}
