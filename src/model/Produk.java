package model;

import com.google.gson.annotations.SerializedName;

public class Produk {
    private int id;

    @SerializedName("kode_barang")
    private String kodeBarang;

    @SerializedName("nama_barang")
    private String namaBarang;

    @SerializedName("id_kategori_produk")
    private int idKategoriProduk;

    @SerializedName("nama_kategori")
    private String namaKategori;

    @SerializedName("id_satuan")
    private int idSatuan;

    @SerializedName("nama_satuan")
    private String namaSatuan;

    @SerializedName("id_pemasok")
    private int idPemasok;

    @SerializedName("nama_pemasok")
    private String namaPemasok;

    private int stok;

    @SerializedName("stok_minimum")
    private int stokMinimum;

    @SerializedName("status_stok")
    private String statusStok;

    public Produk() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public int getIdKategoriProduk() {
        return idKategoriProduk;
    }

    public void setIdKategoriProduk(int idKategoriProduk) {
        this.idKategoriProduk = idKategoriProduk;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public int getIdSatuan() {
        return idSatuan;
    }

    public void setIdSatuan(int idSatuan) {
        this.idSatuan = idSatuan;
    }

    public String getNamaSatuan() {
        return namaSatuan;
    }

    public void setNamaSatuan(String namaSatuan) {
        this.namaSatuan = namaSatuan;
    }

    public int getIdPemasok() {
        return idPemasok;
    }

    public void setIdPemasok(int idPemasok) {
        this.idPemasok = idPemasok;
    }

    public String getNamaPemasok() {
        return namaPemasok;
    }

    public void setNamaPemasok(String namaPemasok) {
        this.namaPemasok = namaPemasok;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public int getStokMinimum() {
        return stokMinimum;
    }

    public void setStokMinimum(int stokMinimum) {
        this.stokMinimum = stokMinimum;
    }

    public String getStatusStok() {
        return statusStok;
    }

    public void setStatusStok(String statusStok) {
        this.statusStok = statusStok;
    }

    @Override
    public String toString() {
        if (id <= 0) {
            return namaBarang != null ? namaBarang : "Pilih produk";
        }
        String satuanLabel = namaSatuan != null ? " " + namaSatuan : "";
        return kodeBarang + " - " + namaBarang + " (Stok: " + stok + satuanLabel + ")";
    }
}
