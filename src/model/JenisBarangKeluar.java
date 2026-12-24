package model;

public class JenisBarangKeluar {
    private int id;
    private String keterangan;

    public JenisBarangKeluar() {
    }

    public JenisBarangKeluar(int id, String keterangan) {
        this.id = id;
        this.keterangan = keterangan;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    @Override
    public String toString() {
        return keterangan != null ? keterangan : "";
    }
}
