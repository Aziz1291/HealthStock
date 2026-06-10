module healthstock {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.sql;

    opens healthstock to javafx.graphics, javafx.fxml;
    opens healthstock.controller to javafx.fxml;
    opens healthstock.model to javafx.base;
}
