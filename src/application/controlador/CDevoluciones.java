package application.controlador;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import application.librerias.AlertasUI;
import application.modelo.dao.DevolucionDAO;
import application.modelo.dao.VentaDAO;
import application.modelo.entidades.DetalleDevolucion;
import application.modelo.entidades.DetalleVenta;
import application.modelo.entidades.Devolucion;
import application.modelo.entidades.Venta;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class CDevoluciones {

    @FXML private TextField txtBuscarFolio;
    @FXML private Label lblEstadoVenta;
    @FXML private Label lblClienteVenta;
    @FXML private Label lblTotalVenta;
    @FXML private Label lblAnticipoVenta;

    @FXML private TableView<FilaPartidaDev> tblPartidas;
    @FXML private TableColumn<FilaPartidaDev, String> colProducto;
    @FXML private TableColumn<FilaPartidaDev, Number> colCantVendida;
    @FXML private TableColumn<FilaPartidaDev, Number> colCantDevolver;
    @FXML private TableColumn<FilaPartidaDev, String> colReingresa;
    @FXML private TableColumn<FilaPartidaDev, Number> colSubtotalDev;

    @FXML private TextField txtCantidadDevolver;
    @FXML private CheckBox chkReingresarStock;
    @FXML private TextField txtMotivo;
    @FXML private Label lblMontoReembolso;

    @FXML private TableView<Devolucion> tblHistorial;
    @FXML private TableColumn<Devolucion, String> colHistFecha;
    @FXML private TableColumn<Devolucion, String> colHistFolio;
    @FXML private TableColumn<Devolucion, String> colHistTipo;
    @FXML private TableColumn<Devolucion, Number> colHistDevuelto;
    @FXML private TableColumn<Devolucion, Number> colHistRetenido;
    @FXML private TableColumn<Devolucion, String> colHistMotivo;

    private final DevolucionDAO devolucionDAO = new DevolucionDAO();
    private final VentaDAO ventaDAO = new VentaDAO();
    private final ObservableList<FilaPartidaDev> listaPartidas = FXCollections.observableArrayList();
    private final DateTimeFormatter fmtFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private Venta ventaActual;

    @FXML
    public void initialize() {
        configurarTablas();
        cargarHistorial();

        tblPartidas.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtCantidadDevolver.setText(String.valueOf(
                    newSel.getCantDevolver() > 0 ? newSel.getCantDevolver() : newSel.getCantVendida()
                ));
                chkReingresarStock.setSelected(newSel.isReingresa());
            }
        });
    }

    private void configurarTablas() {
        colProducto.setCellValueFactory(c -> c.getValue().productoProperty());
        colCantVendida.setCellValueFactory(c -> c.getValue().cantVendidaProperty());
        colCantDevolver.setCellValueFactory(c -> c.getValue().cantDevolverProperty());
        colReingresa.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isReingresa() ? "Vitrina (Stock)" : "Merma"));
        colSubtotalDev.setCellValueFactory(c -> c.getValue().subtotalDevProperty());
        tblPartidas.setItems(listaPartidas);

        colHistFecha.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getFechaDevolucion() != null ? c.getValue().getFechaDevolucion().format(fmtFecha) : "-"
        ));
        colHistFolio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFolioVenta()));
        colHistTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colHistDevuelto.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getMontoDevuelto()));
        colHistRetenido.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getAnticipoRetenido()));
        colHistMotivo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMotivo()));
    }

    @FXML
    private void buscarVenta() {
        String folio = txtBuscarFolio.getText() != null ? txtBuscarFolio.getText().trim() : "";
        if (folio.isEmpty()) {
            AlertasUI.advertencia("Folio requerido", "Escribe el folio del pedido (ej. KB-261202-001).");
            return;
        }

        Venta v = ventaDAO.buscarPorFolio(folio);
        if (v == null) {
            AlertasUI.error("No encontrado", "No se encontró ningún pedido con el folio: " + folio);
            limpiarFormulario();
            return;
        }

        if ("DEVUELTA_TOTAL".equalsIgnoreCase(v.getEstado())) {
            AlertasUI.advertencia("Pedido ya cancelado", "Este pedido ya fue cancelado en su totalidad.");
        }

        ventaActual = v;
        lblEstadoVenta.setText(v.getEstado());
        lblClienteVenta.setText(v.getClienteNombre());
        lblTotalVenta.setText(String.format("$%.2f", v.getTotal()));
        lblAnticipoVenta.setText(String.format("$%.2f", v.getAnticipo()));

        listaPartidas.clear();
        for (DetalleVenta d : ventaDAO.listarDetallesDeVenta(v.getId())) {
            listaPartidas.add(new FilaPartidaDev(
                d.getIdProducto(),
                d.getNombreProducto(),
                d.getCantidad(),
                d.getPrecioUnitario()
            ));
        }
        actualizarResumenPolitica();
    }

    @FXML
    private void seleccionarTodo() {
        for (FilaPartidaDev f : listaPartidas) {
            f.setCantDevolver(f.getCantVendida());
            f.setReingresa(chkReingresarStock.isSelected());
        }
        tblPartidas.refresh();
        actualizarResumenPolitica();
    }

    @FXML
    private void aplicarCantidadFila() {
        FilaPartidaDev sel = tblPartidas.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertasUI.advertencia("Selecciona partida", "Haz clic en una fila de la tabla primero.");
            return;
        }
        try {
            int cant = Integer.parseInt(txtCantidadDevolver.getText().trim());
            if (cant < 0 || cant > sel.getCantVendida()) {
                AlertasUI.advertencia("Cantidad inválida", "Debe ser entre 0 y " + sel.getCantVendida());
                return;
            }
            sel.setCantDevolver(cant);
            sel.setReingresa(chkReingresarStock.isSelected());
            tblPartidas.refresh();
            actualizarResumenPolitica();
        } catch (NumberFormatException e) {
            AlertasUI.error("Dato inválido", "Ingresa una cantidad numérica válida.");
        }
    }

    private void actualizarResumenPolitica() {
        double retenido = ventaActual != null ? ventaActual.getAnticipo() : 0.0;
        lblMontoReembolso.setText(String.format("Sin reembolso ($0.00) • Retenido: $%.2f", retenido));
    }

    @FXML
    private void procesarDevolucion() {
        if (ventaActual == null) {
            AlertasUI.advertencia("Sin pedido", "Busca primero el folio del pedido a cancelar.");
            return;
        }
        if ("DEVUELTA_TOTAL".equalsIgnoreCase(ventaActual.getEstado())) {
            AlertasUI.advertencia("Operación no permitida", "Este pedido ya está cancelado por completo.");
            return;
        }

        String motivo = txtMotivo.getText() != null ? txtMotivo.getText().trim() : "";
        if (motivo.isEmpty()) {
            AlertasUI.advertencia("Motivo requerido", "Describe el motivo o resolución de la cancelación.");
            return;
        }

        List<DetalleDevolucion> detalles = new ArrayList<>();
        int totalVendidas = 0;
        int totalCanceladas = 0;

        for (FilaPartidaDev f : listaPartidas) {
            totalVendidas += f.getCantVendida();
            totalCanceladas += f.getCantDevolver();
            if (f.getCantDevolver() > 0) {
                DetalleDevolucion dd = new DetalleDevolucion();
                dd.setIdProducto(f.getIdProducto());
                dd.setCantidadDevuelta(f.getCantDevolver());
                dd.setPrecioUnitario(f.getCantDevolver() * f.getPrecioUnitario());
                dd.setReingresaStock(f.isReingresa());
                detalles.add(dd);
            }
        }

        if (detalles.isEmpty()) {
            AlertasUI.advertencia("Sin piezas seleccionadas", "Selecciona al menos 1 pieza o haz clic en 'Cancelar Todo el Pedido'.");
            return;
        }

        // Política Kelly's Browctory: sin reembolso monetario ($0.00), anticipo pagado queda retenido
        double anticipoRetenido = ventaActual.getAnticipo();

        Devolucion dev = new Devolucion();
        dev.setIdVenta(ventaActual.getId());
        dev.setFolioVenta(ventaActual.getFolio());
        dev.setIdUsuario(1);
        dev.setTipo(totalCanceladas >= totalVendidas ? "TOTAL" : "PARCIAL");
        dev.setMotivo(motivo);
        dev.setMontoDevuelto(0.0);
        dev.setAnticipoRetenido(anticipoRetenido);
        dev.setDetalles(detalles);

        if (devolucionDAO.registrarDevolucionCompleta(dev)) {
            AlertasUI.info(
                "Cancelación registrada",
                String.format("Cancelación %s aplicada.\nReembolso al cliente: $0.00\nAnticipo retenido: $%.2f",
                    dev.getTipo(), anticipoRetenido)
            );
            limpiarFormulario();
            cargarHistorial();
        } else {
            AlertasUI.error("Error", "No se pudo registrar la cancelación en la base de datos.");
        }
    }

    private void cargarHistorial() {
        tblHistorial.setItems(FXCollections.observableArrayList(devolucionDAO.listarDevoluciones()));
    }

    private void limpiarFormulario() {
        ventaActual = null;
        listaPartidas.clear();
        lblEstadoVenta.setText("Sin pedido cargado");
        lblClienteVenta.setText("-");
        lblTotalVenta.setText("$0.00");
        lblAnticipoVenta.setText("$0.00");
        txtCantidadDevolver.setText("0");
        txtMotivo.clear();
        lblMontoReembolso.setText("Sin reembolso ($0.00)");
    }

    public static class FilaPartidaDev {
        private final int idProducto;
        private final double precioUnitario;
        private final SimpleStringProperty producto;
        private final SimpleIntegerProperty cantVendida;
        private final SimpleIntegerProperty cantDevolver;
        private final SimpleBooleanProperty reingresa;
        private final SimpleDoubleProperty subtotalDev;

        public FilaPartidaDev(int idProducto, String producto, int cantVendida, double precioUnitario) {
            this.idProducto = idProducto;
            this.precioUnitario = precioUnitario;
            this.producto = new SimpleStringProperty(producto);
            this.cantVendida = new SimpleIntegerProperty(cantVendida);
            this.cantDevolver = new SimpleIntegerProperty(0);
            this.reingresa = new SimpleBooleanProperty(true);
            this.subtotalDev = new SimpleDoubleProperty(0.0);
        }

        public int getIdProducto() { return idProducto; }
        public double getPrecioUnitario() { return precioUnitario; }
        public String getProducto() { return producto.get(); }
        public SimpleStringProperty productoProperty() { return producto; }
        public int getCantVendida() { return cantVendida.get(); }
        public SimpleIntegerProperty cantVendidaProperty() { return cantVendida; }
        public int getCantDevolver() { return cantDevolver.get(); }
        public void setCantDevolver(int v) {
            cantDevolver.set(v);
            subtotalDev.set(v * precioUnitario);
        }
        public SimpleIntegerProperty cantDevolverProperty() { return cantDevolver; }
        public boolean isReingresa() { return reingresa.get(); }
        public void setReingresa(boolean v) { reingresa.set(v); }
        public SimpleDoubleProperty subtotalDevProperty() { return subtotalDev; }
    }
}