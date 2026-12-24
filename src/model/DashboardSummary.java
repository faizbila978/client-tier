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

    public int getTotalProduk() {
        return totalProduk;
    }

    public int getTotalPemasok() {
        return totalPemasok;
    }

    public int getStokMenipis() {
        return stokMenipis;
    }

    public int getStokHabis() {
        return stokHabis;
    }

    public List<TransaksiTerbaru> getTransaksiTerbaru() {
        return transaksiTerbaru;
    }

    public static class TransaksiTerbaru {
        private String tanggal;

        @SerializedName("no_transaksi")
        private String noTransaksi;

        private String jenis;
        private String produk;
        private String jumlah;

        public String getTanggal() {
            return tanggal;
        }

        public String getNoTransaksi() {
            return noTransaksi;
        }

        public String getJenis() {
            return jenis;
        }

        public String getProduk() {
            return produk;
        }

        public String getJumlah() {
            return jumlah;
        }
    }
}
