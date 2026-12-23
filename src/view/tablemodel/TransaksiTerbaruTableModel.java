package view.tablemodel;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import model.TransaksiTerbaru;

public class TransaksiTerbaruTableModel extends AbstractTableModel {
    private List<TransaksiTerbaru> data = new ArrayList<>();
    private final String[] columnNames = { "Tanggal", "No. Transaksi", "Jenis", "Produk", "Jumlah" };

    public void setData(List<TransaksiTerbaru> data) {
        this.data = data != null ? data : new ArrayList<>();
        fireTableDataChanged();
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
        TransaksiTerbaru row = data.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> row.getTanggal();
            case 1 -> row.getNoTransaksi();
            case 2 -> row.getJenis();
            case 3 -> row.getNamaProduk();
            case 4 -> row.getJumlahFormatted();
            default -> "";
        };
    }
}
