package view.tablemodel;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import model.BarangKeluar;

public class BarangKeluarTableModel extends AbstractTableModel {
    private List<BarangKeluar> list = new ArrayList<>();
    private final String[] columnNames = {
            "No. Transaksi", "Tanggal", "Jenis Keluar", "Produk", "Jumlah", "Keterangan"
    };

    public void setBarangKeluarList(List<BarangKeluar> list) {
        this.list = list != null ? list : new ArrayList<>();
        fireTableDataChanged();
    }

    public BarangKeluar getBarangKeluarAt(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= list.size()) {
            return null;
        }
        return list.get(rowIndex);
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
        BarangKeluar bk = list.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> bk.getNoTransaksi();
            case 1 -> bk.getTanggal();
            case 2 -> bk.getJenisKeluar();
            case 3 -> bk.getProdukRingkasan();
            case 4 -> bk.getJumlahRingkasan();
            case 5 -> bk.getKeterangan();
            default -> null;
        };
    }
}
