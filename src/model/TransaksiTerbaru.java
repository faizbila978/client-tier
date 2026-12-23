package model;

import com.google.gson.annotations.SerializedName;

public class TransaksiTerbaru {
    private String tanggal;
    @SerializedName("no_transaksi")
    private String noTransaksi;
    private String jenis;
    @SerializedName("nama_barang")
    private String namaProduk;
    private int jumlah;
    @SerializedName("nama_satuan")
    private String namaSatuan;

    public TransaksiTerbaru() {
    }

    public TransaksiTerbaru(String tanggal, String noTransaksi, String jenis,
            String namaProduk, int jumlah, String namaSatuan) {
        this.tanggal = tanggal;
        this.noTransaksi = noTransaksi;
        this.jenis = jenis;
        this.namaProduk = namaProduk;
        this.jumlah = jumlah;
        this.namaSatuan = namaSatuan;
    }

    public String getTanggal() {
        return tanggal;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    public String getNoTransaksi() {
        return noTransaksi;
    }

    public void setNoTransaksi(String noTransaksi) {
        this.noTransaksi = noTransaksi;
    }

    public String getJenis() {
        return jenis;
    }

    public void setJenis(String jenis) {
        this.jenis = jenis;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public void setNamaProduk(String namaProduk) {
        this.namaProduk = namaProduk;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public String getNamaSatuan() {
        return namaSatuan;
    }

    public void setNamaSatuan(String namaSatuan) {
        this.namaSatuan = namaSatuan;
    }

    public String getJumlahFormatted() {
        return jumlah + " " + (namaSatuan != null ? namaSatuan : "");
    }
}
