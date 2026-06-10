package healthstock.model;

public class Demande {
    private int id, idManager, idProduit, quantite;
    private String loginManager, nomProduit, statut, raison;

    public Demande(int id, int idManager, String loginManager,
                   int idProduit, String nomProduit, int quantite,
                   String statut, String raison) {
        this.id = id; this.idManager = idManager; this.loginManager = loginManager;
        this.idProduit = idProduit; this.nomProduit = nomProduit;
        this.quantite = quantite; this.statut = statut; this.raison = raison;
    }

    public int getId()              { return id; }
    public int getIdManager()       { return idManager; }
    public String getLoginManager() { return loginManager; }
    public int getIdProduit()       { return idProduit; }
    public String getNomProduit()   { return nomProduit; }
    public int getQuantite()        { return quantite; }
    public String getStatut()       { return statut; }
    public String getRaison()       { return raison != null ? raison : ""; }

    @Override public String toString() { return nomProduit + " x" + quantite; }
}
