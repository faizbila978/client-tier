package model;

import com.google.gson.annotations.SerializedName;

public class ProdukTani {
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

    public ProdukTani() {
    }

    public ProdukTani(int id, String kodeBarang, String namaBarang,
            int idKategoriProduk, String namaKategori,
            int idSatuan, String namaSatuan,
            int idPemasok, String namaPemasok,
            int stok, int stokMinimum, String statusStok) {
        this.id = id;
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.idKategoriProduk = idKategoriProduk;
        this.namaKategori = namaKategori;
        this.idSatuan = idSatuan;
        this.namaSatuan = namaSatuan;
        this.idPemasok = idPemasok;
        this.namaPemasok = namaPemasok;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
        this.statusStok = statusStok;
    }

    @Override
    public String toString() {
        return kodeBarang + " - " + namaBarang;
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
        if (statusStok != null && !statusStok.isBlank()) {
            return statusStok;
        }
        if (stok <= 0) {
            return "HABIS";
        }
        if (stok <= stokMinimum) {
            return "STOK MENIPIS";
        }
        return "AMAN";
    }

    public void setStatusStok(String statusStok) {
        this.statusStok = statusStok;
    }

    public String getDisplayStatus() {
        String st = getStatusStok().toUpperCase();
        if ("HABIS".equals(st)) {
            return "Habis";
        }
        if ("STOK MENIPIS".equals(st) || "MENIPIS".equals(st)) {
            return "Menipis";
        }
        return "Aman";
    }
}
