module Browctory {
    requires javafx.controls;
    requires javafx.fxml;
    requires transitive javafx.graphics;
    requires java.sql;
    requires jasperreports;
    requires java.desktop;

    opens application to javafx.graphics, javafx.fxml;
    opens application.controlador to javafx.fxml;
    opens application.modelo.entidades to javafx.base;
}