package view.tablemodel;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import model.Kategori;

public class KategoriTableModel extends AbstractTableModel {
    private List<Kategori> kategoriList = new ArrayList<>();
    private final String[] columnNames = { "No", "Nama Kategori", "Jenis Produk" };

    public void setKategoriList(List<Kategori> list) {
        this.kategoriList = list != null ? list : new ArrayList<>();
        fireTableDataChanged();
    }

    public Kategori getKategoriAt(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= kategoriList.size()) {
            return null;
        }
        return kategoriList.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return kategoriList.size();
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
        Kategori k = kategoriList.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> rowIndex + 1;
            case 1 -> k.getNamaKategori();
            case 2 -> k.isProdukTani() ? "Sarana Produksi Tani" : "Alat / Perlengkapan";
            default -> null;
        };
    }
}
