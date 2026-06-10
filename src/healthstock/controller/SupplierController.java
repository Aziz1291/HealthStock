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

public class SupplierController {

    @FXML TableView<StockItem> stockTable;
    @FXML TableColumn<StockItem, String>  colNom;
    @FXML TableColumn<StockItem, Integer> colQuantite;
    @FXML ComboBox<Produit> cbProduit;
    @FXML TextField tfQte;
    @FXML Label stockStatus, userLabel;

    @FXML TableView<Demande> demandesTable;
    @FXML TableColumn<Demande, String>  colDManager, colDProduit, colDStatut;
    @FXML TableColumn<Demande, Integer> colDQuantite;
    @FXML TextField tfRaison;
    @FXML Label reqStatus;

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

        colNom.setCellValueFactory(new PropertyValueFactory<>("produit"));
        colQuantite.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        stockTable.setItems(stockData);

        colDManager.setCellValueFactory(new PropertyValueFactory<>("loginManager"));
        colDProduit.setCellValueFactory(new PropertyValueFactory<>("nomProduit"));
        colDQuantite.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colDStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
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
        stockData.setAll(db.getCentralStockList());
        demandeData.setAll(db.getAllDemandes());
        stockStatus.setText("");
        reqStatus.setText("");
    }

    /**
     * Ajoute une quantite de stock pour le produit selectionne.
     * Entree  : Produit choisi dans cbProduit et quantite saisie dans tfQte.
     * Sortie  : Stock mis a jour dans la base et le tableau.
     * Travail : Valide les champs, appelle addQuantiteStock() puis refresh().
     */
    @FXML
    void handleAdd() {
        Produit p = cbProduit.getValue();
        if (p == null || tfQte.getText().isBlank()) {
            stockStatus.setText("Selectionnez un produit et entrez une quantite.");
            return;
        }
        try {
            db.addQuantiteStock(p.getId(), Integer.parseInt(tfQte.getText().trim()));
            tfQte.clear();
            cbProduit.setValue(null);
            refresh();
            stockStatus.setText("Quantite ajoutee.");
        } catch (NumberFormatException e) {
            stockStatus.setText("Quantite invalide.");
        }
    }

    /**
     * Approuve une demande de stock soumise par un Manager.
     * Entree  : Demande selectionnee dans demandesTable.
     * Sortie  : Stock transfere et demande mise a jour dans la base.
     * Travail : Verifie le stock central, recupere l'etablissement du manager,
     *           appelle approuverDemande() puis refresh().
     */
    @FXML
    void handleApprove() {
        Demande d = demandesTable.getSelectionModel().getSelectedItem();
        if (d == null) {
            reqStatus.setText("Selectionnez une demande.");
            return;
        }
        if (!"En attente".equals(d.getStatut())) {
            reqStatus.setText("Cette demande est deja traitee.");
            return;
        }

        int central = db.getCentralStock(d.getIdProduit());
        if (central < d.getQuantite()) {
            reqStatus.setText("Stock insuffisant (" + central + " en stock). Veuillez rejeter la demande.");
            reqStatus.setStyle("-fx-text-fill: #C62828;");
            return;
        }
        int idEtabManager = db.getUserEtabId(d.getIdManager());

        db.approuverDemande(d.getId(), d.getIdProduit(), d.getQuantite(), idEtabManager);
        refresh();
        reqStatus.setText("Approuve : " + d.getNomProduit() + " x" + d.getQuantite());
        reqStatus.setStyle("-fx-text-fill: #2E7D32;");
    }

    /**
     * Rejette une demande de stock avec une raison fournie par le fournisseur.
     * Entree  : Demande selectionnee et raison saisie dans tfRaison.
     * Sortie  : Demande mise a jour dans la base avec statut "Rejete".
     * Travail : Valide la selection et la raison, appelle rejeterDemande() puis refresh().
     */
    @FXML
    void handleReject() {
        Demande d = demandesTable.getSelectionModel().getSelectedItem();
        if (d == null) {
            reqStatus.setText("Selectionnez une demande.");
            return;
        }
        if (!"En attente".equals(d.getStatut())) {
            reqStatus.setText("Cette demande est deja traitee.");
            return;
        }
        if (tfRaison.getText().isBlank()) {
            reqStatus.setText("Entrez une raison de rejet.");
            return;
        }
        db.rejeterDemande(d.getId(), tfRaison.getText().trim());
        tfRaison.clear();
        refresh();
        reqStatus.setText("Demande rejetee.");
        reqStatus.setStyle("-fx-text-fill: #C62828;");
    }

    /**
     * Exporte tout le stock dans un fichier texte (rapport.txt).
     * Entree  : Aucune.
     * Sortie  : Fichier rapport.txt genere; chemin affiche dans stockStatus.
     * Travail : Appelle FichiersService.exportRapport() avec la liste complete du stock.
     */
    @FXML
    void handleExport() {
        try {
            String path = FichiersService.exportRapport(db.getAllStock());
            stockStatus.setText("Exporte: " + path);
        } catch (Exception e) {
            stockStatus.setText("Erreur: " + e.getMessage());
        }
    }

    /**
     * Importe un fichier de livraison CSV et met a jour le stock en consequence.
     * Entree  : Fichier CSV choisi par l'utilisateur via une boite de dialogue.
     * Sortie  : Stock mis a jour dans la base; resume affiche dans stockStatus.
     * Travail : Lit le fichier via FichiersService, itere sur chaque ligne,
     *           et appelle addQuantiteStockByName() pour chaque produit trouve.
     */
    @FXML
    void handleImport() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Importer livraison");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers CSV/TXT", "*.csv", "*.txt"));
        File file = fc.showOpenDialog(MainApp.stage);
        if (file == null) {
            return;
        }
        try {
            ArrayList<String[]> lignes = FichiersService.importLivraison(file);
            int ok = 0, skip = 0;
            for (String[] pair : lignes) {
                int added = db.addQuantiteStockByName(pair[0], Integer.parseInt(pair[1]));
                if (added > 0) {
                    ok++;
                } else {
                    skip++;
                }
            }
            refresh();
            stockStatus.setText("Import: " + ok + " produit(s) mis a jour, " + skip + " introuvable(s).");
        } catch (Exception e) {
            stockStatus.setText("Erreur import: " + e.getMessage());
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
