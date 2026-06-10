package healthstock.model;

public class Produit {
    private int id;
    private String nom, unite;

    public Produit(int id, String nom, String unite) {
        this.id = id; this.nom = nom; this.unite = unite;
    }

    public int getId()      { return id; }
    public String getNom()  { return nom; }
    public String getUnite(){ return unite; }

    @Override public String toString() { return nom; }
}
