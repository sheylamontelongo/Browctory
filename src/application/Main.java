package application;

import application.modelo.Conexion_SQL;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Prueba de conexión usando exactamente la clase del maestro
        Conexion_SQL db = new Conexion_SQL(
            "localhost\\SQLEXPRESS;encrypt=true;trustServerCertificate=true",
            "ReposteriaPOS",
            "sa",
            "12345"
        );

        if (db.getConexion() != null) {
            System.out.println("🚀 Listo para arrancar el POS de Repostería.");
            db.cerrarConexion();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}