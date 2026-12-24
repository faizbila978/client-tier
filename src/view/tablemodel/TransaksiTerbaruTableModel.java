package view.tablemodel;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import model.DashboardSummary.TransaksiTerbaru;

public class TransaksiTerbaruTableModel extends AbstractTableModel {
    private List<TransaksiTerbaru> list = new ArrayList<>();
    private final String[] columnNames = {
            "Tanggal", "No. Transaksi", "Jenis", "Produk", "Jumlah"
    };

    public void setTransaksiList(List<TransaksiTerbaru> list) {
        this.list = list != null ? list : new ArrayList<>();
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return list.size();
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
        TransaksiTerbaru t = list.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> t.getTanggal();
            case 1 -> t.getNoTransaksi();
            case 2 -> t.getJenis();
            case 3 -> t.getProduk();
            case 4 -> t.getJumlah();
            default -> null;
        };
    }
}
