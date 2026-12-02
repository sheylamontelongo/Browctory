package application.controlador;

import application.librerias.AsistenteIAService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class CAsistenteIA {

    @FXML private Label lblPulsoVivo;
    @FXML private TextArea txtHistorialChat;
    @FXML private TextField txtPregunta;

    private final AsistenteIAService iaService = new AsistenteIAService();

    @FXML
    public void initialize() {
        lblPulsoVivo.setText(iaService.obtenerResumenContextoSQL());
        txtHistorialChat.setText("Asistente Browctory: ¡Hola! Ya analicé el inventario y las ventas actuales de Kelly's Browctory. ¿En qué te ayudo hoy?\n\n");
    }

    @FXML
    private void enviarPregunta() {
        String pregunta = txtPregunta.getText() != null ? txtPregunta.getText().trim() : "";
        if (pregunta.isEmpty()) return;

        txtPregunta.clear();
        procesarConsulta(pregunta);
    }

    @FXML
    private void consultaHorneado() {
        procesarConsulta("¿Qué productos tienen stock bajo y debo hornear hoy?");
    }

    @FXML
    private void consultaVentas() {
        procesarConsulta("Dame el resumen de ventas de hoy y saldos pendientes por cobrar.");
    }

    @FXML
    private void consultaPromocion() {
        procesarConsulta("Sugiéreme una promoción o combo según los productos más vendidos.");
    }

    private void procesarConsulta(String pregunta) {
        txtHistorialChat.appendText("Tú: " + pregunta + "\n");
        new Thread(() -> {
            String respuesta = iaService.responderConsulta(pregunta);
            Platform.runLater(() -> {
                txtHistorialChat.appendText("Asistente Browctory:\n" + respuesta + "\n\n----------------------------------------\n\n");
                lblPulsoVivo.setText(iaService.obtenerResumenContextoSQL());
            });
        }).start();
    }

    @FXML
    private void limpiarChat() {
        txtHistorialChat.clear();
        lblPulsoVivo.setText(iaService.obtenerResumenContextoSQL());
    }
}