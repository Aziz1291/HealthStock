package healthstock.controller;

import healthstock.DatabaseManager;
import healthstock.FichiersService;
import healthstock.MainApp;
import healthstock.model.Demande;
import healthstock.model.Produit;
import healthstock.model.StockItem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import java.io.File;
import java.util.ArrayList;

public class ManagerController {

    @FXML TableView<StockItem> stockTable;
    @FXML TableColumn<StockItem, String>  colProduit;
    @FXML TableColumn<StockItem, Integer> colQuantite;
    @FXML Label stockStatus, userLabel;

    @FXML ComboBox<Produit> cbProduit;
    @FXML TextField tfQuantite;
    @FXML Label reqStatus;

    @FXML TableView<Demande>  demandesTable;
    @FXML TableColumn<Demande, String>  colDProduit, colDStatut, colDRaison;
    @FXML TableColumn<Demande, Integer> colDQuantite;

    private final DatabaseManager db = DatabaseManager.getInstance();
    private final ObservableList<StockItem> stockData   = FXCollections.observableArrayList();
    private final ObservableList<Demande>   demandeData = FXCollections.observableArrayList();

    /**
     * Initialise les colonnes des tableaux et charge les donnees au demarrage.
     * Entree  : Aucune (appelee automatiquement par JavaFX).
     * Sortie  : Aucune.
     * Travail : Lie chaque colonne a son attribut de modele et appelle refresh().
     */
    @FXML
    void initialize() {
        userLabel.setText("Connecte: " + MainApp.currentUser.getLogin());

        colProduit.setCellValueFactory(new PropertyValueFactory<>("produit"));
        colQuantite.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        stockTable.setItems(stockData);

        colDProduit.setCellValueFactory(new PropertyValueFactory<>("nomProduit"));
        colDQuantite.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colDStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colDRaison.setCellValueFactory(new PropertyValueFactory<>("raison"));
        demandesTable.setItems(demandeData);

        cbProduit.setItems(FXCollections.observableArrayList(db.getAllProduits()));
        refresh();
    }

    /**
     * Recharge les listes de stock et de demandes depuis la base de donnees.
     * Entree  : Aucune.
     * Sortie  : Aucune.
     * Travail : Met a jour les ObservableLists; les tableaux se rafraichissent automatiquement.
     */
    void refresh() {
        int idEtab = MainApp.currentUser.getIdEtablissement();
        stockData.setAll(db.getStockByEtablissement(idEtab));
        demandeData.setAll(db.getDemandesByManager(MainApp.currentUser.getId()));
        stockStatus.setText("");
        reqStatus.setText("");
    }

    /**
     * Actualise manuellement les tableaux a la demande de l'utilisateur.
     * Entree  : Aucune.
     * Sortie  : Tableaux rafraichis et message de confirmation affiche.
     * Travail : Appelle refresh() et met a jour le label de statut.
     */
    @FXML
    void handleRefresh() {
        refresh();
        stockStatus.setText("Actualise.");
    }

    /**
     * Envoie une demande de stock au fournisseur pour un produit choisi.
     * Entree  : Produit selectionne dans cbProduit et quantite saisie dans tfQuantite.
     * Sortie  : Demande inseree dans la base; tableaux rafraichis.
     * Travail : Valide les champs, appelle addDemande() puis refresh().
     */
    @FXML
    void handleSendRequest() {
        Produit p = cbProduit.getValue();
        if (p == null || tfQuantite.getText().isBlank()) {
            reqStatus.setText("Remplissez tous les champs.");
            return;
        }
        try {
            int qte = Integer.parseInt(tfQuantite.getText().trim());
            db.addDemande(MainApp.currentUser.getId(), p.getId(), qte);
            cbProduit.setValue(null);
            tfQuantite.clear();
            refresh();
            reqStatus.setText("Demande envoyee !");
            reqStatus.setStyle("-fx-text-fill: #2E7D32;");
        } catch (NumberFormatException e) {
            reqStatus.setText("Quantite invalide.");
        }
    }

    /**
     * Importe un fichier CSV de demandes et les envoie en bloc au fournisseur.
     * Entree  : Fichier CSV choisi par l'utilisateur (format: NomProduit;Quantite).
     * Sortie  : Plusieurs demandes inserees dans la base; tableaux rafraichis.
     * Travail : Lit le fichier via FichiersService, trouve l'id de chaque produit
     *           par son nom, puis appelle addDemande() pour chaque ligne valide.
     */
    @FXML
    void handleImport() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Importer des demandes");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers CSV/TXT", "*.csv", "*.txt"));
        File file = fc.showOpenDialog(MainApp.stage);
        if (file == null) {
            return;
        }
        try {
            ArrayList<String[]> lignes = FichiersService.importLivraison(file);
            int ok = 0, skip = 0;
            for (String[] pair : lignes) {
                int idProduit = db.getIdProduitByName(pair[0]);
                if (idProduit != -1) {
                    db.addDemande(MainApp.currentUser.getId(), idProduit, Integer.parseInt(pair[1]));
                    ok++;
                } else {
                    skip++;
                }
            }
            refresh();
            reqStatus.setText(ok + " demande(s) envoyee(s), " + skip + " produit(s) introuvable(s).");
        } catch (Exception e) {
            reqStatus.setText("Erreur import: " + e.getMessage());
        }
    }

    /**
     * Deconnecte l'utilisateur et redirige vers la page de connexion.
     * Entree  : Aucune.
     * Sortie  : Changement de scene vers login.fxml.
     * Travail : Remet currentUser a null et appelle switchScene().
     */
    @FXML
    void handleLogout() {
        MainApp.currentUser = null;
        try {
            MainApp.switchScene("login.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
