package application.controlador;

import java.time.LocalDateTime;
import java.time.LocalTime;
import application.librerias.AlertasUI;
import application.librerias.GestorArchivos;
import application.modelo.dao.ProductoDAO;
import application.modelo.dao.VentaDAO;
import application.modelo.entidades.DetalleVenta;
import application.modelo.entidades.Producto;
import application.modelo.entidades.Venta;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;

public class CVentas {

    @FXML private Label lblFolio, lblProductoSeleccionado, lblSubtotal, lblImpuestos, lblDescuento, lblTotal, lblSaldoPendiente;
    @FXML private TextField txtBuscarProducto, txtCantidadAgregar, txtCliente, txtDireccion, txtEspecificaciones, txtDescuento, txtAnticipo;
    @FXML private DatePicker dpFechaEntrega;
    @FXML private CheckBox chkAplicarIVA;
    @FXML private ImageView imgSeleccionado;

    @FXML private TableView<Producto> tablaCatalogo;
    @FXML private TableColumn<Producto, String> colCatCodigo, colCatNombre;
    @FXML private TableColumn<Producto, Double> colCatPrecio;
    @FXML private TableColumn<Producto, Integer> colCatStock;

    @FXML private TableView<DetalleVenta> tablaCarrito;
    @FXML private TableColumn<DetalleVenta, String> colCarCodigo, colCarProducto;
    @FXML private TableColumn<DetalleVenta, Integer> colCarCant;
    @FXML private TableColumn<DetalleVenta, Double> colCarPrecio, colCarSubtotal;

    @FXML private TextField txtFolioLiquidar;
    
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final VentaDAO ventaDAO = new VentaDAO();
    private final ObservableList<DetalleVenta> carrito = FXCollections.observableArrayList();
    private Producto productoElegido = null;

    @FXML
    public void initialize() {
        configurarTablas();
        cargarCatalogo();
        lblFolio.setText(ventaDAO.generarSiguienteFolio());
        recalcularTotales();
    }

    private void configurarTablas() {
        colCatCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colCatNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCatPrecio.setCellValueFactory(new PropertyValueFactory<>("precioVenta"));
        colCatStock.setCellValueFactory(new PropertyValueFactory<>("stockActual"));

        colCarCodigo.setCellValueFactory(new PropertyValueFactory<>("codigoProducto"));
        colCarProducto.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        colCarCant.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colCarPrecio.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));
        colCarSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotalLinea"));

        tablaCarrito.setItems(carrito);
    }

    private void cargarCatalogo() {
        tablaCatalogo.setItems(FXCollections.observableArrayList(productoDAO.listarTodos()));
    }

    @FXML
    private void filtrarCatalogo() {
        String filtro = txtBuscarProducto.getText().trim();
        var lista = filtro.isEmpty() ? productoDAO.listarTodos() : productoDAO.buscarPorNombreOCodigo(filtro);
        tablaCatalogo.setItems(FXCollections.observableArrayList(lista));
    }

    @FXML
    private void alSeleccionarProductoCatalogo() {
        productoElegido = tablaCatalogo.getSelectionModel().getSelectedItem();
        if (productoElegido != null) {
            lblProductoSeleccionado.setText(productoElegido.getNombre() + " ($" + String.format("%.2f", productoElegido.getPrecioVenta()) + ")");
            imgSeleccionado.setImage(GestorArchivos.cargarImagenProducto(productoElegido.getRutaImagen()));
        }
    }

    @FXML
    private void agregarAlCarrito() {
        if (productoElegido == null) {
            AlertasUI.advertencia("Selecciona producto", "Haz clic en un producto del menú izquierdo.");
            return;
        }
        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidadAgregar.getText().trim());
            if (cantidad <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            AlertasUI.advertencia("Cantidad inválida", "Ingresa un número entero mayor a cero.");
            return;
        }

        // Verificar si ya está en el carrito para sumar cantidades y validar stock total
        DetalleVenta existente = carrito.stream()
            .filter(d -> d.getIdProducto() == productoElegido.getId())
            .findFirst()
            .orElse(null);

        int cantidadTotalDeseada = cantidad + (existente != null ? existente.getCantidad() : 0);
        if (cantidadTotalDeseada > productoElegido.getStockActual()) {
            AlertasUI.advertencia("Stock insuficiente", "Solo hay " + productoElegido.getStockActual() + " unidades disponibles de " + productoElegido.getNombre() + ".");
            return;
        }

        if (existente != null) {
            existente.setCantidad(cantidadTotalDeseada);
            tablaCarrito.refresh();
        } else {
            carrito.add(new DetalleVenta(
                productoElegido.getId(),
                productoElegido.getCodigo(),
                productoElegido.getNombre(),
                cantidad,
                productoElegido.getPrecioVenta()
            ));
        }

        txtCantidadAgregar.setText("1");
        recalcularTotales();
    }

    @FXML
    private void quitarDelCarrito() {
        DetalleVenta sel = tablaCarrito.getSelectionModel().getSelectedItem();
        if (sel != null) {
            carrito.remove(sel);
            recalcularTotales();
        }
    }

    @FXML
    private void vaciarCarrito() {
        carrito.clear();
        txtCliente.setText("Público General");
        txtDireccion.clear();
        txtEspecificaciones.clear();
        dpFechaEntrega.setValue(null);
        txtDescuento.setText("0.00");
        txtAnticipo.clear();
        recalcularTotales();
    }

    @FXML
    private void recalcularTotales() {
        double subtotal = carrito.stream().mapToDouble(DetalleVenta::getSubtotalLinea).sum();
        double impuestos = chkAplicarIVA.isSelected() ? subtotal * 0.16 : 0.0;
        double descuento = leerDoubleSeguro(txtDescuento.getText());
        double total = Math.max(0, subtotal + impuestos - descuento);

        double anticipo = txtAnticipo.getText().isBlank() ? total : leerDoubleSeguro(txtAnticipo.getText());
        double saldo = Math.max(0, total - anticipo);

        lblSubtotal.setText(String.format("$%.2f", subtotal));
        lblImpuestos.setText(String.format("$%.2f", impuestos));
        lblDescuento.setText(String.format("-$%.2f", descuento));
        lblTotal.setText(String.format("$%.2f", total));
        lblSaldoPendiente.setText(String.format("$%.2f", saldo));
    }

    @FXML
    private void confirmarVenta() {
        if (carrito.isEmpty()) {
            AlertasUI.advertencia("Carrito vacío", "Agrega al menos un producto antes de confirmar la venta.");
            return;
        }

        double subtotal = carrito.stream().mapToDouble(DetalleVenta::getSubtotalLinea).sum();
        double impuestos = chkAplicarIVA.isSelected() ? subtotal * 0.16 : 0.0;
        double descuento = leerDoubleSeguro(txtDescuento.getText());
        double total = Math.max(0, subtotal + impuestos - descuento);
        double anticipo = txtAnticipo.getText().isBlank() ? total : leerDoubleSeguro(txtAnticipo.getText());

        if (anticipo > total) {
            AlertasUI.advertencia("Anticipo mayor al total", "El anticipo no puede superar el total de $" + String.format("%.2f", total));
            return;
        }

        Venta v = new Venta();
        v.setFolio(lblFolio.getText());
        v.setIdUsuario(1);
        v.setClienteNombre(txtCliente.getText().isBlank() ? "Público General" : txtCliente.getText().trim());
        v.setDireccionEntrega(txtDireccion.getText().trim());
        if (dpFechaEntrega.getValue() != null) {
            v.setFechaEntrega(LocalDateTime.of(dpFechaEntrega.getValue(), LocalTime.of(14, 0)));
        }
        v.setEspecificaciones(txtEspecificaciones.getText().trim());
        v.setSubtotal(subtotal);
        v.setImpuestos(impuestos);
        v.setDescuento(descuento);
        v.setTotal(total);
        v.setAnticipo(anticipo);
        v.setSaldoPendiente(total - anticipo);
        v.setEstado((total - anticipo) > 0.01 ? "PENDIENTE_ENTREGA" : "COMPLETADA");
        v.setDetalles(carrito);

        if (ventaDAO.registrarVentaCompleta(v)) {
            mostrarTicket(v);
            vaciarCarrito();
            cargarCatalogo();
            lblFolio.setText(ventaDAO.generarSiguienteFolio());
        } else {
            AlertasUI.error("Error en venta", "No se pudo registrar la venta. Verifica existencias.");
        }
    }

    private void mostrarTicket(Venta v) {
        StringBuilder sb = new StringBuilder();
        sb.append("      KELLY'S BROWCTORY\n");
        sb.append("    Bakery & Sweet Studio\n");
        sb.append("--------------------------------\n");
        sb.append("Folio: ").append(v.getFolio()).append("\n");
        sb.append("Cliente: ").append(v.getClienteNombre()).append("\n");
        sb.append("Estado: ").append(v.getEstado()).append("\n");
        if (v.getFechaEntrega() != null) {
            sb.append("Entrega: ").append(v.getFechaEntrega().toLocalDate()).append("\n");
        }
        sb.append("--------------------------------\n");
        for (DetalleVenta d : v.getDetalles()) {
            sb.append(String.format("%dx %-16s $%.2f\n", d.getCantidad(), d.getNombreProducto(), d.getSubtotalLinea()));
        }
        sb.append("--------------------------------\n");
        sb.append(String.format("Subtotal:        $%.2f\n", v.getSubtotal()));
        sb.append(String.format("Impuestos:       $%.2f\n", v.getImpuestos()));
        sb.append(String.format("Descuento:      -$%.2f\n", v.getDescuento()));
        sb.append(String.format("TOTAL:           $%.2f\n", v.getTotal()));
        sb.append(String.format("Pagado/Anticipo: $%.2f\n", v.getAnticipo()));
        sb.append(String.format("Saldo pendiente: $%.2f\n", v.getSaldoPendiente()));
        sb.append("--------------------------------\n");
        sb.append("  ¡Gracias por endulzar tu día!");

        TextArea areaTicket = new TextArea(sb.toString());
        areaTicket.setEditable(false);
        areaTicket.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 12px;");
        areaTicket.setPrefRowCount(18);

        Alert ticketDialog = new Alert(Alert.AlertType.INFORMATION);
        ticketDialog.setTitle("Comprobante de Venta");
        ticketDialog.setHeaderText("Venta registrada con éxito");
        ticketDialog.getDialogPane().setContent(areaTicket);
        ticketDialog.showAndWait();
    }
    
    @FXML
    private void liquidarPedidoPendiente() {
        String folio = txtFolioLiquidar.getText() != null ? txtFolioLiquidar.getText().trim() : "";
        if (folio.isEmpty()) {
            AlertasUI.advertencia("Folio requerido", "Ingresa el folio del pedido pendiente (ej. KB-261202-003).");
            return;
        }

        Venta v = ventaDAO.buscarPorFolio(folio);
        if (v == null) {
            AlertasUI.error("No encontrado", "No existe ningún pedido con el folio: " + folio);
            return;
        }

        if (!"PENDIENTE_ENTREGA".equalsIgnoreCase(v.getEstado())) {
            AlertasUI.advertencia("Sin saldo pendiente", "El pedido " + folio + " ya tiene estado: " + v.getEstado());
            return;
        }

        boolean ok = AlertasUI.confirmar(
            "Liquidar Pedido",
            String.format("Cliente: %s\nTotal del pedido: $%.2f\nAnticipo pagado: $%.2f\nSaldo a cobrar hoy: $%.2f\n\n¿Confirmar pago completo?",
                v.getClienteNombre(), v.getTotal(), v.getAnticipo(), v.getSaldoPendiente())
        );

        if (ok && ventaDAO.liquidarPedido(folio)) {
            AlertasUI.info("Pedido liquidado", "El pedido " + folio + " quedó marcado como COMPLETADA ($0.00 pendiente).");
            txtFolioLiquidar.clear();
        }
    }

    private double leerDoubleSeguro(String texto) {
        try {
            return texto == null || texto.isBlank() ? 0.0 : Double.parseDouble(texto.trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}