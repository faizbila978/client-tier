package view.tablemodel;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import model.BarangKeluarDetail;

public class BarangKeluarDraftTableModel extends AbstractTableModel {
    private final List<BarangKeluarDetail> draftItems = new ArrayList<>();
    private final String[] columnNames = { "Kode Produk", "Nama Produk", "Jumlah", "Satuan" };

    public void setItems(List<BarangKeluarDetail> items) {
        draftItems.clear();
        if (items != null) {
            for (BarangKeluarDetail d : items) {
                draftItems.add(new BarangKeluarDetail(
                        d.getIdProdukTani(),
                        d.getKodeBarang(),
                        d.getNamaBarang(),
                        d.getNamaSatuan(),
                        d.getJumlahBarangKeluar()));
            }
        }
        fireTableDataChanged();
    }

    public void addOrMergeItem(BarangKeluarDetail item) {
        for (BarangKeluarDetail existing : draftItems) {
            if (existing.getIdProdukTani() == item.getIdProdukTani()) {
                existing.setJumlahBarangKeluar(existing.getJumlahBarangKeluar() + item.getJumlahBarangKeluar());
                fireTableDataChanged();
                return;
            }
        }
        draftItems.add(item);
        fireTableDataChanged();
    }

    public void removeAt(int index) {
        if (index >= 0 && index < draftItems.size()) {
            draftItems.remove(index);
            fireTableDataChanged();
        }
    }

    public void clear() {
        draftItems.clear();
        fireTableDataChanged();
    }

    public List<BarangKeluarDetail> getItems() {
        return new ArrayList<>(draftItems);
    }

    public boolean isEmpty() {
        return draftItems.isEmpty();
    }

    @Override
    public int getRowCount() {
        return draftItems.size();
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
        BarangKeluarDetail d = draftItems.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> d.getKodeBarang();
            case 1 -> d.getNamaBarang();
            case 2 -> d.getJumlahBarangKeluar();
            case 3 -> d.getNamaSatuan();
            default -> null;
        };
    }
}
