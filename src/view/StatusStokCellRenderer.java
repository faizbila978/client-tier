package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

public class StatusStokCellRenderer extends DefaultTableCellRenderer {
    private static final Color FG_AMAN = new Color(21, 128, 61);
    private static final Color FG_MENIPIS = new Color(181, 71, 8);
    private static final Color FG_HABIS = new Color(180, 35, 24);

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setHorizontalAlignment(SwingConstants.LEFT);
        setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        setFont(getFont().deriveFont(Font.BOLD));

        if (!isSelected) {
            setBackground(Color.WHITE);
            String status = value != null ? value.toString().toUpperCase() : "";
            switch (status) {
                case "HABIS" -> setForeground(FG_HABIS);
                case "STOK MENIPIS", "MENIPIS" -> setForeground(FG_MENIPIS);
                case "AMAN" -> setForeground(FG_AMAN);
                default -> setForeground(UiStyleHelper.TEXT_PRIMARY);
            }
        }
        return this;
    }
}
