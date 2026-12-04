module Browctory {
    requires javafx.controls;
    requires javafx.fxml;
    requires transitive javafx.graphics;
    requires java.sql;
    requires java.desktop;
    requires java.net.http;
    requires jasperreports;
    requires com.github.librepdf.openpdf;
    opens application.modelo.entidades;
    opens application to javafx.graphics, javafx.fxml;
    opens application.controlador to javafx.fxml;
    //opens application.modelo.entidades to javafx.base;

}