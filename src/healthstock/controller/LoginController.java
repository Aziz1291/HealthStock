package healthstock.controller;

import healthstock.DatabaseManager;
import healthstock.MainApp;
import healthstock.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class LoginController {

    @FXML TextField loginField;
    @FXML PasswordField passField;
    @FXML Label errLabel;

    /**
     * Authentifie l'utilisateur et redirige vers son interface selon son role.
     * Entree  : Login saisi dans loginField et mot de passe dans passField.
     * Sortie  : Changement de scene vers admin.fxml, supplier.fxml ou manager.fxml.
     * Travail : Verifie les identifiants, controle l'approbation de l'etablissement,
     *           puis redirige l'utilisateur selon son role.
     */
    @FXML
    void handleLogin() {
        String login = loginField.getText().trim();
        String mdp = passField.getText();
        if (login.isEmpty() || mdp.isEmpty()) {
            errLabel.setText("Remplissez tous les champs.");
            return;
        }

        DatabaseManager db = DatabaseManager.getInstance();
        User user = db.authenticate(login, mdp);
        if (user == null) {
            errLabel.setText("Identifiant ou mot de passe incorrect.");
            passField.clear();
            return;
        }

        if (user.getIdEtablissement() > 0) {
            String statut = db.getEtabStatut(user.getIdEtablissement());
            if (!"Approuvee".equals(statut)) {
                errLabel.setText("Compte en attente d'approbation par l'Admin.");
                return;
            }
        }

        MainApp.currentUser = user;
        try {
            if (user.getRole().equals("Admin")) {
                MainApp.switchScene("admin.fxml");
            } else if (user.getRole().equals("Fournisseur")) {
                MainApp.switchScene("supplier.fxml");
            } else if (user.getRole().equals("Manager")) {
                MainApp.switchScene("manager.fxml");
            }
        } catch (Exception e) {
            errLabel.setText("Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Redirige l'utilisateur vers la page d'inscription d'un nouvel etablissement.
     * Entree  : Aucune.
     * Sortie  : Changement de scene vers register.fxml.
     * Travail : Appelle switchScene() avec le nom du fichier FXML cible.
     */
    @FXML
    void handleRegister() {
        try {
            MainApp.switchScene("register.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
