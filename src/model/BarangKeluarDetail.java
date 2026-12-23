package model;

import com.google.gson.annotations.SerializedName;

public class BarangKeluarDetail {
    private int id;

    @SerializedName("id_barang_keluar")
    private int idBarangKeluar;

    @SerializedName("id_produk_tani")
    private int idProdukTani;

    @SerializedName("kode_barang")
    private String kodeBarang;

    @SerializedName("nama_barang")
    private String namaBarang;

    @SerializedName("nama_satuan")
    private String namaSatuan;

    @SerializedName("jumlah_barang_keluar")
    private int jumlahBarangKeluar;

    public BarangKeluarDetail() {
    }

    public BarangKeluarDetail(int idProdukTani, String kodeBarang, String namaBarang, String namaSatuan, int jumlahBarangKeluar) {
        this.idProdukTani = idProdukTani;
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.namaSatuan = namaSatuan;
        this.jumlahBarangKeluar = jumlahBarangKeluar;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdBarangKeluar() {
        return idBarangKeluar;
    }

    public void setIdBarangKeluar(int idBarangKeluar) {
        this.idBarangKeluar = idBarangKeluar;
    }

    public int getIdProdukTani() {
        return idProdukTani;
    }

    public void setIdProdukTani(int idProdukTani) {
        this.idProdukTani = idProdukTani;
    }

    public String getKodeBarang() {
        return kodeBarang;
    }

    public void setKodeBarang(String kodeBarang) {
        this.kodeBarang = kodeBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public String getNamaSatuan() {
        return namaSatuan;
    }

    public void setNamaSatuan(String namaSatuan) {
        this.namaSatuan = namaSatuan;
    }

    public int getJumlahBarangKeluar() {
        return jumlahBarangKeluar;
    }

    public void setJumlahBarangKeluar(int jumlahBarangKeluar) {
        this.jumlahBarangKeluar = jumlahBarangKeluar;
    }
}
