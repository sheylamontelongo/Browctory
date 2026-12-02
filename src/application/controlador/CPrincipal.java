package application.controlador;

import java.io.IOException;
import java.util.List;
import application.librerias.AlertasUI;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

public class CPrincipal {

    @FXML private StackPane contenedorModulo;
    @FXML private Button btnProductos, btnInventario, btnVentas, btnDevoluciones, btnReportes, btnIA;

    private List<Button> botonesMenu;

    @FXML
    public void initialize() {
        botonesMenu = List.of(btnProductos, btnInventario, btnVentas, btnDevoluciones, btnReportes, btnIA);
        abrirProductos();
    }

    @FXML
    private void abrirProductos() {
        cargarVista("/application/vista/Productos.fxml", btnProductos);
    }

    @FXML
    private void abrirInventario() {
        cargarVista("/application/vista/Inventario.fxml", btnInventario);
    }

    @FXML
    private void abrirVentas() {
        AlertasUI.info("Próximo módulo", "El módulo de Punto de Venta se habilitará en el paso 3.");
    }

    @FXML
    private void abrirDevoluciones() {
        AlertasUI.info("Próximo módulo", "El módulo de Devoluciones se habilitará en el paso 3.");
    }

    @FXML
    private void abrirReportes() {
        AlertasUI.info("Próximo módulo", "El módulo de Reportes se habilitará en el paso 4.");
    }

    @FXML
    private void abrirIA() {
        AlertasUI.info("Próximo módulo", "El módulo de Asistente IA se habilitará en el paso 5.");
    }

    private void cargarVista(String rutaFxml, Button botonActivo) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(rutaFxml));
            contenedorModulo.getChildren().setAll(vista);
            actualizarEstiloBoton(botonActivo);
        } catch (IOException e) {
            e.printStackTrace();
            AlertasUI.error("Error de navegación", "No se pudo cargar la pantalla: " + rutaFxml);
        }
    }

    private void actualizarEstiloBoton(Button activo) {
        for (Button b : botonesMenu) {
            b.getStyleClass().removeAll("boton-menu", "boton-menu-activo");
            b.getStyleClass().add(b == activo ? "boton-menu-activo" : "boton-menu");
        }
    }
}