package application.controlador;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import application.librerias.AsistenteIAService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class CAsistenteIA {

    @FXML private Label lblPulsoVivo;
    @FXML private ScrollPane scrollChat;
    @FXML private VBox contenedorMensajes;
    @FXML private TextField txtPregunta;

    private final AsistenteIAService iaService = new AsistenteIAService();
    private final DateTimeFormatter fmtHora = DateTimeFormatter.ofPattern("hh:mm a");

    @FXML
    public void initialize() {
        contenedorMensajes.heightProperty().addListener((obs, oldVal, newVal) -> scrollChat.setVvalue(1.0));

        lblPulsoVivo.setText(iaService.obtenerResumenContextoSQL());
        agregarMensajeAgente("¡Hola! Ya analicé el inventario y las ventas actuales de Kelly's Browctory. ¿En qué te ayudo hoy?");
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
        agregarMensajeUsuario(pregunta);

        new Thread(() -> {
            String respuesta = iaService.responderConsulta(pregunta);
            Platform.runLater(() -> {
                agregarMensajeAgente(respuesta);
                lblPulsoVivo.setText(iaService.obtenerResumenContextoSQL());
            });
        }).start();
    }

    private void agregarMensajeUsuario(String mensaje) {
        agregarBloqueMensaje(
            "Tú  (" + LocalTime.now().format(fmtHora) + ")",
            "#8C1D3B",
            mensaje
        );
    }

    private void agregarMensajeAgente(String mensaje) {
        agregarBloqueMensaje(
            "✨ Kelly's Browctory AI  (" + LocalTime.now().format(fmtHora) + ")",
            "#4A1A33",
            mensaje
        );
    }

    private void agregarBloqueMensaje(String remitente, String colorNombre, String mensaje) {
        if (!contenedorMensajes.getChildren().isEmpty()) {
            Separator sep = new Separator();
            sep.setStyle("-fx-opacity: 0.45;");
            VBox.setMargin(sep, new Insets(4, 0, 4, 0));
            contenedorMensajes.getChildren().add(sep);
        }

        VBox bloque = new VBox(5);
        bloque.setPadding(new Insets(4, 6, 6, 6));

        Label lblNombre = new Label(remitente);
        lblNombre.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: " + colorNombre + ";");

        Label lblCuerpo = new Label(mensaje);
        lblCuerpo.setWrapText(true);
        lblCuerpo.setStyle("-fx-font-size: 13px; -fx-text-fill: #2B131E; -fx-line-spacing: 2px;");

        bloque.getChildren().addAll(lblNombre, lblCuerpo);
        contenedorMensajes.getChildren().add(bloque);
    }

    @FXML
    private void limpiarChat() {
        contenedorMensajes.getChildren().clear();
        lblPulsoVivo.setText(iaService.obtenerResumenContextoSQL());
        agregarMensajeAgente("Chat reiniciado. Listo para analizar tus ventas e inventario.");
    }
}