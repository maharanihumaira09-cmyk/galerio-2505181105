package model;

/** Keadaan sebuah karya di galeri. */
public enum StatusKarya {
    TERSEDIA("Tersedia"),
    TERJUAL("Terjual");

    private final String label;

    StatusKarya(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
