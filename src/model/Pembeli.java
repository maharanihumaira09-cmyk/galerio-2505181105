package model;

/** Orang yang membeli karya. */
public class Pembeli {

    private final String id;
    private final String nama;
    private final String email;

    public Pembeli(String id, String nama, String email) {
        this.id = id;
        this.nama = nama;
        this.email = email;
    }

    public String getId() { return id; }
    public String getNama() { return nama; }
    public String getEmail() { return email; }

    @Override
    public String toString() { return nama; }
}
