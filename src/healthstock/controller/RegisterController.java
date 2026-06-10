package healthstock.controller;

import healthstock.DatabaseManager;
import healthstock.MainApp;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class RegisterController {
    @FXML TextField tfNom, tfLogin;
    @FXML PasswordField pfMdp;
    @FXML ComboBox<String> cbType;
    @FXML Label statusLabel;

    @FXML void initialize() {
        cbType.setItems(FXCollections.observableArrayList("Hopital", "Pharmacie"));
    }

    @FXML void handleSubmit() {
        if (tfNom.getText().isBlank() || cbType.getValue() == null ||
            tfLogin.getText().isBlank() || pfMdp.getText().isBlank()) {
            statusLabel.setText("Remplissez tous les champs."); return;
        }
        DatabaseManager.getInstance().registerEtablissement(
            tfNom.getText().trim(), cbType.getValue(),
            tfLogin.getText().trim(), pfMdp.getText()
        );
        statusLabel.setText("Demande soumise ! En attente d'approbation de l'Admin.");
        statusLabel.setStyle("-fx-text-fill: #2E7D32;");
        tfNom.clear(); cbType.setValue(null); tfLogin.clear(); pfMdp.clear();
    }

    @FXML void handleBack() {
        try { MainApp.switchScene("login.fxml"); } catch (Exception e) { e.printStackTrace(); }
    }
}
