package healthstock.model;

public class Etablissement {
    private int id;
    private String nom, type, statut;

    public Etablissement(int id, String nom, String type, String statut) {
        this.id = id; this.nom = nom; this.type = type; this.statut = statut;
    }

    public int getId()        { return id; }
    public String getNom()    { return nom; }
    public String getType()   { return type; }
    public String getStatut() { return statut; }

    @Override public String toString() { return nom + " (" + type + ")"; }
}
