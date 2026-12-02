package application.controlador;

import application.librerias.AlertasUI;
import application.modelo.dao.DevolucionDAO;
import application.modelo.dao.VentaDAO;
import application.modelo.entidades.DetalleDevolucion;
import application.modelo.entidades.DetalleVenta;
import application.modelo.entidades.Devolucion;
import application.modelo.entidades.Venta;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class CDevoluciones {

    @FXML private TextField txtBuscarFolio, txtCantDevolver, txtMotivoDev, txtAnticipoRetenido;
    @FXML private Label lblEstadoVenta, lblClienteVenta, lblTotalVenta, lblAnticipoVenta, lblMontoReembolsar;
    @FXML private CheckBox chkReingresaStock;

    @FXML private TableView<DetalleDevolucion> tablaPartidas;
    @FXML private TableColumn<DetalleDevolucion, String> colPartProducto, colPartReingresa;
    @FXML private TableColumn<DetalleDevolucion, Integer> colPartVendida, colPartDevuelta;
    @FXML private TableColumn<DetalleDevolucion, Double> colPartMonto;

    @FXML private TableView<Devolucion> tablaHistorialDev;
    @FXML private TableColumn<Devolucion, String> colDevFecha, colDevFolio, colDevTipo, colDevMotivo;
    @FXML private TableColumn<Devolucion, Double> colDevMonto, colDevRetenido;

    private final VentaDAO ventaDAO = new VentaDAO();
    private final DevolucionDAO devolucionDAO = new DevolucionDAO();
    private final ObservableList<DetalleDevolucion> partidas = FXCollections.observableArrayList();
    private Venta ventaActual = null;

    @FXML
    public void initialize() {
        configurarTablas();
        cargarHistorial();
    }

    private void configurarTablas() {
        colPartProducto.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        colPartVendida.setCellValueFactory(new PropertyValueFactory<>("cantidadVendida"));
        colPartDevuelta.setCellValueFactory(new PropertyValueFactory<>("cantidadDevuelta"));
        colPartMonto.setCellValueFactory(new PropertyValueFactory<>("montoLinea"));
        colPartReingresa.setCellValueFactory(cell ->
            new SimpleStringProperty(cell.getValue().isReingresaStock() ? "Sí (Stock)" : "No (Merma)")
        );
        tablaPartidas.setItems(partidas);

        colDevFecha.setCellValueFactory(new PropertyValueFactory<>("fechaFormateada"));
        colDevFolio.setCellValueFactory(new PropertyValueFactory<>("folioVenta"));
        colDevTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colDevMonto.setCellValueFactory(new PropertyValueFactory<>("montoDevuelto"));
        colDevRetenido.setCellValueFactory(new PropertyValueFactory<>("anticipoRetenido"));
        colDevMotivo.setCellValueFactory(new PropertyValueFactory<>("motivo"));
    }

    private void cargarHistorial() {
        tablaHistorialDev.setItems(FXCollections.observableArrayList(devolucionDAO.listarDevoluciones()));
    }

    @FXML
    private void buscarVentaPorFolio() {
        String folio = txtBuscarFolio.getText().trim();
        if (folio.isEmpty()) {
            AlertasUI.advertencia("Folio requerido", "Escribe el folio de la venta (ej. KB-261202-001).");
            return;
        }

        Venta v = ventaDAO.buscarPorFolio(folio);
        if (v == null) {
            AlertasUI.error("No encontrada", "No existe ninguna venta con el folio " + folio);
            return;
        }

        if ("DEVUELTA_TOTAL".equals(v.getEstado())) {
            AlertasUI.advertencia("Venta ya devuelta", "Esta venta ya tiene una devolución total registrada.");
            return;
        }

        ventaActual = v;
        lblEstadoVenta.setText(v.getEstado());
        lblClienteVenta.setText(v.getClienteNombre());
        lblTotalVenta.setText(String.format("$%.2f", v.getTotal()));
        lblAnticipoVenta.setText(String.format("$%.2f", v.getAnticipo()));

        partidas.clear();
        for (DetalleVenta dv : v.getDetalles()) {
            partidas.add(new DetalleDevolucion(
                dv.getIdProducto(),
                dv.getCodigoProducto(),
                dv.getNombreProducto(),
                dv.getCantidad(),
                dv.getPrecioUnitario()
            ));
        }
        recalcularResumenDev();
    }

    @FXML
    private void alSeleccionarPartida() {
        DetalleDevolucion sel = tablaPartidas.getSelectionModel().getSelectedItem();
        if (sel != null) {
            txtCantDevolver.setText(String.valueOf(sel.getCantidadDevuelta() > 0 ? sel.getCantidadDevuelta() : sel.getCantidadVendida()));
            chkReingresaStock.setSelected(sel.isReingresaStock());
        }
    }

    @FXML
    private void aplicarAPartida() {
        DetalleDevolucion sel = tablaPartidas.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertasUI.advertencia("Selecciona fila", "Elige un producto de la tabla de partidas.");
            return;
        }
        try {
            int cant = Integer.parseInt(txtCantDevolver.getText().trim());
            if (cant < 0 || cant > sel.getCantidadVendida()) {
                AlertasUI.advertencia("Cantidad inválida", "Debe estar entre 0 y " + sel.getCantidadVendida() + ".");
                return;
            }
            sel.setCantidadDevuelta(cant);
            sel.setReingresaStock(chkReingresaStock.isSelected());
            tablaPartidas.refresh();
            recalcularResumenDev();
        } catch (NumberFormatException e) {
            AlertasUI.advertencia("Formato inválido", "Ingresa un número entero.");
        }
    }

    @FXML
    private void marcarDevolucionTotal() {
        if (partidas.isEmpty()) return;
        for (DetalleDevolucion d : partidas) {
            d.setCantidadDevuelta(d.getCantidadVendida());
            d.setReingresaStock(chkReingresaStock.isSelected());
        }
        tablaPartidas.refresh();
        recalcularResumenDev();
    }

    @FXML
    private void recalcularResumenDev() {
        double brutoDevuelto = partidas.stream().mapToDouble(DetalleDevolucion::getMontoLinea).sum();
        double retenido = leerDoubleSeguro(txtAnticipoRetenido.getText());
        double netoReembolsar = Math.max(0.0, brutoDevuelto - retenido);
        lblMontoReembolsar.setText(String.format("$%.2f", netoReembolsar));
    }

    @FXML
    private void confirmarDevolucion() {
        if (ventaActual == null) {
            AlertasUI.advertencia("Sin venta", "Busca primero una venta por su folio.");
            return;
        }

        int totalPiezasDevueltas = partidas.stream().mapToInt(DetalleDevolucion::getCantidadDevuelta).sum();
        int totalPiezasVendidas = partidas.stream().mapToInt(DetalleDevolucion::getCantidadVendida).sum();

        if (totalPiezasDevueltas <= 0) {
            AlertasUI.advertencia("Sin piezas", "Marca al menos una pieza para devolver.");
            return;
        }

        String motivo = txtMotivoDev.getText().trim();
        if (motivo.isEmpty()) {
            AlertasUI.advertencia("Motivo requerido", "Escribe el motivo de la devolución o cancelación.");
            return;
        }

        double brutoDevuelto = partidas.stream().mapToDouble(DetalleDevolucion::getMontoLinea).sum();
        double retenido = leerDoubleSeguro(txtAnticipoRetenido.getText());
        double netoReembolsar = Math.max(0.0, brutoDevuelto - retenido);

        Devolucion dev = new Devolucion();
        dev.setIdVenta(ventaActual.getId());
        dev.setFolioVenta(ventaActual.getFolio());
        dev.setIdUsuario(1);
        dev.setTipo(totalPiezasDevueltas == totalPiezasVendidas ? "TOTAL" : "PARCIAL");
        dev.setMotivo(motivo);
        dev.setMontoDevuelto(netoReembolsar);
        dev.setAnticipoRetenido(retenido);
        dev.setDetalles(partidas);

        if (devolucionDAO.registrarDevolucionCompleta(dev)) {
            AlertasUI.info("Devolución registrada", "Devolución " + dev.getTipo() + " aplicada correctamente al folio " + ventaActual.getFolio());
            limpiarVista();
            cargarHistorial();
        } else {
            AlertasUI.error("Error", "No se pudo registrar la devolución.");
        }
    }

    private void limpiarVista() {
        ventaActual = null;
        partidas.clear();
        txtBuscarFolio.clear();
        txtMotivoDev.clear();
        txtAnticipoRetenido.setText("0.00");
        txtCantDevolver.setText("0");
        lblEstadoVenta.setText("Sin venta cargada");
        lblClienteVenta.setText("-");
        lblTotalVenta.setText("$0.00");
        lblAnticipoVenta.setText("$0.00");
        lblMontoReembolsar.setText("$0.00");
    }

    private double leerDoubleSeguro(String texto) {
        try {
            return texto == null || texto.isBlank() ? 0.0 : Double.parseDouble(texto.trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}