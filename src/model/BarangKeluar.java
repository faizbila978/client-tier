package model;

import java.util.ArrayList;
import java.util.List;

import com.google.gson.annotations.SerializedName;

public class BarangKeluar {
    private int id;

    @SerializedName("no_transaksi")
    private String noTransaksi;

    private String tanggal;

    @SerializedName("id_jenis_barang_keluar")
    private int idJenisBarangKeluar;

    @SerializedName("jenis_keluar")
    private String jenisKeluar;

    private String keterangan;

    @SerializedName("produk_ringkasan")
    private String produkRingkasan;

    @SerializedName("jumlah_ringkasan")
    private String jumlahRingkasan;

    @SerializedName("total_qty")
    private int totalQty;

    private List<BarangKeluarDetail> items = new ArrayList<>();

    public BarangKeluar() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNoTransaksi() {
        return noTransaksi;
    }

    public void setNoTransaksi(String noTransaksi) {
        this.noTransaksi = noTransaksi;
    }

    public String getTanggal() {
        return tanggal;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    public int getIdJenisBarangKeluar() {
        return idJenisBarangKeluar;
    }

    public void setIdJenisBarangKeluar(int idJenisBarangKeluar) {
        this.idJenisBarangKeluar = idJenisBarangKeluar;
    }

    public String getJenisKeluar() {
        return jenisKeluar;
    }

    public void setJenisKeluar(String jenisKeluar) {
        this.jenisKeluar = jenisKeluar;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public String getProdukRingkasan() {
        return produkRingkasan;
    }

    public void setProdukRingkasan(String produkRingkasan) {
        this.produkRingkasan = produkRingkasan;
    }

    public String getJumlahRingkasan() {
        return jumlahRingkasan;
    }

    public void setJumlahRingkasan(String jumlahRingkasan) {
        this.jumlahRingkasan = jumlahRingkasan;
    }

    public int getTotalQty() {
        return totalQty;
    }

    public void setTotalQty(int totalQty) {
        this.totalQty = totalQty;
    }

    public List<BarangKeluarDetail> getItems() {
        return items;
    }

    public void setItems(List<BarangKeluarDetail> items) {
        this.items = items;
    }
}
