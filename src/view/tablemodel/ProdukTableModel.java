package view.tablemodel;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import model.Produk;

public class ProdukTableModel extends AbstractTableModel {
    private List<Produk> produkList = new ArrayList<>();
    private final String[] columnNames = {
            "Kode", "Nama", "Kategori", "Satuan", "Pemasok", "Stok", "Stok Minimum", "Status Stok"
    };

    public void setProdukList(List<Produk> list) {
        this.produkList = list != null ? list : new ArrayList<>();
        fireTableDataChanged();
    }

    public Produk getProdukAt(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= produkList.size()) {
            return null;
        }
        return produkList.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return produkList.size();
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
        Produk p = produkList.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> p.getKodeBarang();
            case 1 -> p.getNamaBarang();
            case 2 -> p.getNamaKategori();
            case 3 -> p.getNamaSatuan();
            case 4 -> p.getNamaPemasok();
            case 5 -> p.getStok();
            case 6 -> p.getStokMinimum();
            case 7 -> p.getStatusStok();
            default -> null;
        };
    }
}
