package healthstock.model;

public class StockItem {
    private int id, idProduit, quantite, idEtablissement;
    private String nomProduit, nomEtablissement;

    public StockItem(int id, int idProduit, String nomProduit, int quantite,
                     int idEtablissement, String nomEtablissement) {
        this.id = id; this.idProduit = idProduit; this.nomProduit = nomProduit;
        this.quantite = quantite; this.idEtablissement = idEtablissement;
        this.nomEtablissement = nomEtablissement;
    }

    public int getId()                   { return id; }
    public int getIdProduit()            { return idProduit; }
    public String getNomProduit()        { return nomProduit; }
    public String getProduit()           { return nomProduit; } // alias for PropertyValueFactory
    public int getQuantite()             { return quantite; }
    public int getIdEtablissement()      { return idEtablissement; }
    public String getNomEtablissement()  { return nomEtablissement; }

    @Override public String toString()   { return nomProduit + " x" + quantite; }
}
