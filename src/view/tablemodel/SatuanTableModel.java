package view.tablemodel;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import model.Satuan;

public class SatuanTableModel extends AbstractTableModel {
    private List<Satuan> satuanList = new ArrayList<>();
    private final String[] columnNames = { "No", "Nama Satuan" };

    public void setSatuanList(List<Satuan> list) {
        this.satuanList = list != null ? list : new ArrayList<>();
        fireTableDataChanged();
    }

    public Satuan getSatuanAt(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= satuanList.size()) {
            return null;
        }
        return satuanList.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return satuanList.size();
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
        Satuan s = satuanList.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> rowIndex + 1;
            case 1 -> s.getNamaSatuan();
            default -> null;
        };
    }
}
