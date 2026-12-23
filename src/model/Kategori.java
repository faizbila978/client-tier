package model;

import com.google.gson.annotations.SerializedName;

public class Kategori {
    private int id;

    @SerializedName("nama_kategori")
    private String namaKategori;

    @SerializedName("is_produk_tani")
    private boolean isProdukTani = true;

    public Kategori() {
    }

    public Kategori(int id, String namaKategori, boolean isProdukTani) {
        this.id = id;
        this.namaKategori = namaKategori;
        this.isProdukTani = isProdukTani;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public boolean isProdukTani() {
        return isProdukTani;
    }

    public void setProdukTani(boolean produkTani) {
        isProdukTani = produkTani;
    }

    @Override
    public String toString() {
        return namaKategori != null ? namaKategori : "";
    }
}
