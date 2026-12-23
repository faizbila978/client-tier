package model;

import com.google.gson.annotations.SerializedName;

public class Pemasok {
    private int id;
    @SerializedName("kode_pemasok")
    private String kodePemasok;
    @SerializedName("nama_pemasok")
    private String namaPemasok;
    @SerializedName("kontak_person")
    private String kontakPerson;
    @SerializedName("no_telepon")
    private String noTelepon;
    private String email;
    private String alamat;
    private boolean active;

    public Pemasok() {
    }

    public Pemasok(int id, String kodePemasok, String namaPemasok, String kontakPerson,
            String noTelepon, String email, String alamat, boolean active) {
        this.id = id;
        this.kodePemasok = kodePemasok;
        this.namaPemasok = namaPemasok;
        this.kontakPerson = kontakPerson;
        this.noTelepon = noTelepon;
        this.email = email;
        this.alamat = alamat;
        this.active = active;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKodePemasok() {
        return kodePemasok;
    }

    public void setKodePemasok(String kodePemasok) {
        this.kodePemasok = kodePemasok;
    }

    public String getNamaPemasok() {
        return namaPemasok;
    }

    public void setNamaPemasok(String namaPemasok) {
        this.namaPemasok = namaPemasok;
    }

    public String getKontakPerson() {
        return kontakPerson;
    }

    public void setKontakPerson(String kontakPerson) {
        this.kontakPerson = kontakPerson;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return namaPemasok;
    }
}
