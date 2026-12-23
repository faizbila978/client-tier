package model;

import java.util.ArrayList;
import java.util.List;

import com.google.gson.annotations.SerializedName;

public class DashboardSummary {
    @SerializedName("total_produk")
    private int totalProduk;
    @SerializedName("total_pemasok")
    private int totalPemasok;
    @SerializedName("stok_menipis")
    private int stokMenipis;
    @SerializedName("stok_habis")
    private int stokHabis;
    @SerializedName("transaksi_terbaru")
    private List<TransaksiTerbaru> transaksiTerbaru = new ArrayList<>();

    public DashboardSummary() {
    }

    public DashboardSummary(int totalProduk, int totalPemasok, int stokMenipis, int stokHabis,
            List<TransaksiTerbaru> transaksiTerbaru) {
        this.totalProduk = totalProduk;
        this.totalPemasok = totalPemasok;
        this.stokMenipis = stokMenipis;
        this.stokHabis = stokHabis;
        this.transaksiTerbaru = transaksiTerbaru != null ? transaksiTerbaru : new ArrayList<>();
    }

    public int getTotalProduk() {
        return totalProduk;
    }

    public void setTotalProduk(int totalProduk) {
        this.totalProduk = totalProduk;
    }

    public int getTotalPemasok() {
        return totalPemasok;
    }

    public void setTotalPemasok(int totalPemasok) {
        this.totalPemasok = totalPemasok;
    }

    public int getStokMenipis() {
        return stokMenipis;
    }

    public void setStokMenipis(int stokMenipis) {
        this.stokMenipis = stokMenipis;
    }

    public int getStokHabis() {
        return stokHabis;
    }

    public void setStokHabis(int stokHabis) {
        this.stokHabis = stokHabis;
    }

    public List<TransaksiTerbaru> getTransaksiTerbaru() {
        return transaksiTerbaru;
    }

    public void setTransaksiTerbaru(List<TransaksiTerbaru> transaksiTerbaru) {
        this.transaksiTerbaru = transaksiTerbaru;
    }
}
