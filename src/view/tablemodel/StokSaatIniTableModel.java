package view.tablemodel;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import model.ProdukTani;

public class StokSaatIniTableModel extends AbstractTableModel {
    private List<ProdukTani> data = new ArrayList<>();
    private final String[] columnNames = { "Kode", "Nama", "Stok", "Minimum", "Status" };

    public void setData(List<ProdukTani> data) {
        this.data = data != null ? data : new ArrayList<>();
        fireTableDataChanged();
    }

    public ProdukTani getProdukAt(int rowIndex) {
        return data.get(rowIndex);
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
        ProdukTani produk = data.get(rowIndex);
        String satuan = produk.getNamaSatuan() != null ? produk.getNamaSatuan() : "";
        return switch (columnIndex) {
            case 0 -> produk.getKodeBarang();
            case 1 -> produk.getNamaBarang();
            case 2 -> produk.getStok() + " " + satuan;
            case 3 -> produk.getStokMinimum() + " " + satuan;
            case 4 -> produk.getDisplayStatus();
            default -> "";
        };
    }
}
