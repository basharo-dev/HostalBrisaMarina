module com.hostal.brisamarina {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens com.hostal.brisamarina to javafx.fxml;
    opens com.hostal.brisamarina.controller to javafx.fxml;
    exports com.hostal.brisamarina;
}