package model;

import com.google.gson.annotations.SerializedName;

public class Satuan {
    private int id;

    @SerializedName("nama_satuan")
    private String namaSatuan;

    public Satuan() {
    }

    public Satuan(int id, String namaSatuan) {
        this.id = id;
        this.namaSatuan = namaSatuan;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNamaSatuan() {
        return namaSatuan;
    }

    public void setNamaSatuan(String namaSatuan) {
        this.namaSatuan = namaSatuan;
    }

    @Override
    public String toString() {
        return namaSatuan != null ? namaSatuan : "";
    }
}
