package model;

/** Pencipta karya. Satu seniman dapat memiliki banyak karya. */
public class Seniman {

    private final String id;
    private final String nama;
    private final String asal;

    public Seniman(String id, String nama, String asal) {
        this.id = id;
        this.nama = nama;
        this.asal = asal;
    }

    public String getId() { return id; }
    public String getNama() { return nama; }
    public String getAsal() { return asal; }

    @Override
    public String toString() { return nama; }
}
