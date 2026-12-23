package view.tablemodel;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import model.RekapStok;

public class RekapStokTableModel extends AbstractTableModel {
    private List<RekapStok> data = new ArrayList<>();
    private final String[] columnNames = { "Produk", "Masuk", "Keluar", "Sisa" };

    public void setData(List<RekapStok> data) {
        this.data = data != null ? data : new ArrayList<>();
        fireTableDataChanged();
    }

    public List<RekapStok> getData() {
        return data;
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        RekapStok item = data.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> item.getNamaBarang();
            case 1 -> item.getMasukFormatted();
            case 2 -> item.getKeluarFormatted();
            case 3 -> item.getSisaFormatted();
            default -> "";
        };
    }
}
