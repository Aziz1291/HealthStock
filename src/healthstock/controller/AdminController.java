package healthstock.controller;

import healthstock.DatabaseManager;
import healthstock.MainApp;
import healthstock.model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class AdminController {

    @FXML TableView<Etablissement> pendingTable;
    @FXML TableColumn<Etablissement, Integer> colPendId;
    @FXML TableColumn<Etablissement, String> colPendNom, colPendType;
    @FXML Label pendingStatus;

    @FXML TableView<Etablissement> etabTable;
    @FXML TableColumn<Etablissement, Integer> colEtabId;
    @FXML TableColumn<Etablissement, String> colEtabNom, colEtabType;
    @FXML Label etabStatus;

    @FXML TableView<Produit> produitTable;
    @FXML TableColumn<Produit, String> colProdNom, colProdUnite;
    @FXML TextField tfProdNom, tfProdUnite;
    @FXML Label produitStatus;

    @FXML TableView<User> usersTable;
    @FXML TableColumn<User, Integer> colUserId;
    @FXML TableColumn<User, String> colUserLogin, colUserRole;

    @FXML Label userLabel;

    private final DatabaseManager db = DatabaseManager.getInstance();
    private final ObservableList<Etablissement> pendingData = FXCollections.observableArrayList();
    private final ObservableList<Etablissement> etabData    = FXCollections.observableArrayList();
    private final ObservableList<Produit>       produitData = FXCollections.observableArrayList();
    private final ObservableList<User>          userData    = FXCollections.observableArrayList();

    /**
     * Initialise les colonnes des tableaux et charge les donnees au demarrage.
     * Entree  : Aucune (appelee automatiquement par JavaFX).
     * Sortie  : Aucune.
     * Travail : Lie chaque colonne a son attribut de modele et appelle refresh().
     */
    @FXML
    void initialize() {
        userLabel.setText("Admin: " + MainApp.currentUser.getLogin());

        colPendId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colPendNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPendType.setCellValueFactory(new PropertyValueFactory<>("type"));
        pendingTable.setItems(pendingData);

        colEtabId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colEtabNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colEtabType.setCellValueFactory(new PropertyValueFactory<>("type"));
        etabTable.setItems(etabData);

        colProdNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colProdUnite.setCellValueFactory(new PropertyValueFactory<>("unite"));
        produitTable.setItems(produitData);
        produitTable.getSelectionModel().selectedItemProperty().addListener((o, old, sel) -> {
            if (sel != null) {
                tfProdNom.setText(sel.getNom());
                tfProdUnite.setText(sel.getUnite());
            }
        });

        colUserId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUserLogin.setCellValueFactory(new PropertyValueFactory<>("login"));
        colUserRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        usersTable.setItems(userData);

        refresh();
    }

    /**
     * Recharge toutes les listes depuis la base de donnees.
     * Entree  : Aucune.
     * Sortie  : Aucune.
     * Travail : Met a jour les ObservableLists; les tableaux se rafraichissent automatiquement.
     */
    void refresh() {
        pendingData.setAll(db.getPendingEtablissements());
        etabData.setAll(db.getAllEtablissements());
        produitData.setAll(db.getAllProduits());
        userData.setAll(db.getAllUsers());
        pendingStatus.setText("");
        etabStatus.setText("");
        produitStatus.setText("");
    }

    /**
     * Approuve l'inscription selectionnee dans la table des demandes en attente.
     * Entree  : L'etablissement selectionne dans pendingTable.
     * Sortie  : Mise a jour de la base et du statut affiche.
     * Travail : Appelle approuverEtablissement() puis refresh().
     */
    @FXML
    void handleApprove() {
        Etablissement sel = pendingTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            pendingStatus.setText("Selectionnez une inscription.");
            return;
        }
        db.approuverEtablissement(sel.getId());
        refresh();
        pendingStatus.setText("Approuve : " + sel.getNom());
    }

    /**
     * Rejette l'inscription selectionnee dans la table des demandes en attente.
     * Entree  : L'etablissement selectionne dans pendingTable.
     * Sortie  : Mise a jour de la base et du statut affiche.
     * Travail : Appelle rejeterEtablissement() puis refresh().
     */
    @FXML
    void handleReject() {
        Etablissement sel = pendingTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            pendingStatus.setText("Selectionnez une inscription.");
            return;
        }
        db.rejeterEtablissement(sel.getId());
        refresh();
        pendingStatus.setText("Rejete : " + sel.getNom());
    }

    /**
     * Supprime l'etablissement selectionne de la base de donnees.
     * Entree  : L'etablissement selectionne dans etabTable.
     * Sortie  : Mise a jour de la base et du statut affiche.
     * Travail : Appelle deleteEtablissement() puis refresh().
     */
    @FXML
    void handleDeleteEtab() {
        Etablissement sel = etabTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            etabStatus.setText("Selectionnez un etablissement.");
            return;
        }
        db.deleteEtablissement(sel.getId());
        refresh();
        etabStatus.setText("Supprime.");
    }

    /**
     * Ajoute un nouveau produit en utilisant les champs de saisie.
     * Entree  : Nom et unite saisis dans tfProdNom et tfProdUnite.
     * Sortie  : Nouveau produit insere dans la base et affiche dans le tableau.
     * Travail : Valide les champs, appelle addProduit() puis refresh().
     */
    @FXML
    void handleAddProduit() {
        if (tfProdNom.getText().isBlank()) {
            produitStatus.setText("Entrez un nom.");
            return;
        }
        db.addProduit(tfProdNom.getText().trim(), tfProdUnite.getText().trim());
        tfProdNom.clear();
        tfProdUnite.clear();
        refresh();
        produitStatus.setText("Produit ajoute.");
    }

    /**
     * Modifie le produit selectionne avec les valeurs des champs de saisie.
     * Entree  : Produit selectionne dans produitTable, nouveau nom et unite.
     * Sortie  : Produit mis a jour dans la base et le tableau.
     * Travail : Appelle updateProduit() puis refresh().
     */
    @FXML
    void handleUpdateProduit() {
        Produit sel = produitTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            produitStatus.setText("Selectionnez un produit.");
            return;
        }
        db.updateProduit(sel.getId(), tfProdNom.getText().trim(), tfProdUnite.getText().trim());
        refresh();
        produitStatus.setText("Modifie.");
    }

    /**
     * Supprime le produit selectionne de la base de donnees.
     * Entree  : Produit selectionne dans produitTable.
     * Sortie  : Produit supprime de la base et du tableau.
     * Travail : Appelle deleteProduit() puis refresh().
     */
    @FXML
    void handleDeleteProduit() {
        Produit sel = produitTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            produitStatus.setText("Selectionnez un produit.");
            return;
        }
        db.deleteProduit(sel.getId());
        refresh();
        produitStatus.setText("Supprime.");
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
