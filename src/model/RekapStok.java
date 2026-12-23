package model;

import com.google.gson.annotations.SerializedName;

public class RekapStok {
    @SerializedName("id_produk_tani")
    private int idProdukTani;
    @SerializedName("kode_barang")
    private String kodeBarang;
    @SerializedName("nama_barang")
    private String namaBarang;
    @SerializedName("nama_satuan")
    private String namaSatuan;
    private int masuk;
    private int keluar;
    private int sisa;

    public RekapStok() {
    }

    public RekapStok(int idProdukTani, String kodeBarang, String namaBarang, String namaSatuan,
            int masuk, int keluar, int sisa) {
        this.idProdukTani = idProdukTani;
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.namaSatuan = namaSatuan;
        this.masuk = masuk;
        this.keluar = keluar;
        this.sisa = sisa;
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

    public int getMasuk() {
        return masuk;
    }

    public void setMasuk(int masuk) {
        this.masuk = masuk;
    }

    public int getKeluar() {
        return keluar;
    }

    public void setKeluar(int keluar) {
        this.keluar = keluar;
    }

    public int getSisa() {
        return sisa;
    }

    public void setSisa(int sisa) {
        this.sisa = sisa;
    }

    public String getMasukFormatted() {
        return masuk + " " + (namaSatuan != null ? namaSatuan : "");
    }

    public String getKeluarFormatted() {
        return keluar + " " + (namaSatuan != null ? namaSatuan : "");
    }

    public String getSisaFormatted() {
        return sisa + " " + (namaSatuan != null ? namaSatuan : "");
    }
}
