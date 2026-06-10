package healthstock;

import healthstock.model.User;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    public static Stage stage;
    public static User currentUser;

    @Override
    public void start(Stage s) throws Exception {
        stage = s;
        stage.setTitle("HealthStockPro");
        stage.setWidth(950);
        stage.setHeight(650);
        switchScene("login.fxml");
        stage.show();
    }

    public static void switchScene(String fxml) throws Exception {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/healthstock/view/" + fxml));
        stage.setScene(new Scene(loader.load()));
        stage.centerOnScreen();
    }

    public static void main(String[] args) { launch(args); }
}
