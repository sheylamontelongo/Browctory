package application.controlador;

import application.librerias.AlertasUI;
import application.modelo.dao.InventarioDAO;
import application.modelo.dao.ProductoDAO;
import application.modelo.entidades.MovimientoInventario;
import application.modelo.entidades.Producto;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

public class CInventario {

    @FXML private ComboBox<Producto> cmbProducto;
    @FXML private ComboBox<String> cmbTipoMovimiento;
    @FXML private TextField txtCantidad, txtBuscarExistencia;
    @FXML private TextArea txtMotivo;
    @FXML private Label lblStockActual, lblStockMinimo, lblCantidad, lblAlertaStock;

    @FXML private TableView<Producto> tablaExistencias;
    @FXML private TableColumn<Producto, String> colExCodigo, colExNombre, colExCategoria;
    @FXML private TableColumn<Producto, Integer> colExActual, colExMinimo;

    @FXML private TableView<MovimientoInventario> tablaHistorial;
    @FXML private TableColumn<MovimientoInventario, String> colMovFecha, colMovProducto, colMovTipo, colMovUsuario, colMovMotivo;
    @FXML private TableColumn<MovimientoInventario, Integer> colMovCantidad;

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final InventarioDAO inventarioDAO = new InventarioDAO();

    @FXML
    public void initialize() {
        configurarCombos();
        configurarTablas();
        refrescarTodo();
    }

    private void configurarCombos() {
        cmbTipoMovimiento.setItems(FXCollections.observableArrayList("ENTRADA", "SALIDA", "AJUSTE"));
        cmbTipoMovimiento.setValue("ENTRADA");

        cmbProducto.setConverter(new StringConverter<>() {
            @Override
            public String toString(Producto p) {
                return p == null ? "" : p.getCodigo() + " - " + p.getNombre();
            }
            @Override
            public Producto fromString(String s) { return null; }
        });
    }

    private void configurarTablas() {
        colExCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colExNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colExCategoria.setCellValueFactory(new PropertyValueFactory<>("nombreCategoria"));
        colExActual.setCellValueFactory(new PropertyValueFactory<>("stockActual"));
        colExMinimo.setCellValueFactory(new PropertyValueFactory<>("stockMinimo"));

        // Resaltar en rojo suave las filas con stock crítico
        tablaExistencias.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Producto p, boolean empty) {
                super.updateItem(p, empty);
                if (p == null || empty) {
                    setStyle("");
                } else if (p.getStockActual() <= p.getStockMinimo()) {
                    setStyle("-fx-background-color: #FDECEC;");
                } else {
                    setStyle("");
                }
            }
        });

        colMovFecha.setCellValueFactory(new PropertyValueFactory<>("fechaFormateada"));
        colMovProducto.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        colMovTipo.setCellValueFactory(new PropertyValueFactory<>("tipoMovimiento"));
        colMovCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colMovUsuario.setCellValueFactory(new PropertyValueFactory<>("nombreUsuario"));
        colMovMotivo.setCellValueFactory(new PropertyValueFactory<>("motivo"));
    }

    private void refrescarTodo() {
        var productos = productoDAO.listarTodos();
        cmbProducto.setItems(FXCollections.observableArrayList(productos));
        tablaExistencias.setItems(FXCollections.observableArrayList(productos));
        tablaHistorial.setItems(FXCollections.observableArrayList(inventarioDAO.listarHistorial()));

        var bajos = inventarioDAO.listarProductosConStockBajo();
        if (bajos.isEmpty()) {
            lblAlertaStock.setText("Inventario saludable • Sin alertas");
        } else {
            lblAlertaStock.setText("Alerta: " + bajos.size() + " producto(s) en stock mínimo o agotado");
        }
    }

    @FXML
    private void alSeleccionarProducto() {
        Producto p = cmbProducto.getValue();
        if (p != null) {
            lblStockActual.setText(String.valueOf(p.getStockActual()));
            lblStockMinimo.setText(String.valueOf(p.getStockMinimo()));
        }
    }

    @FXML
    private void alCambiarTipo() {
        String tipo = cmbTipoMovimiento.getValue();
        if ("AJUSTE".equals(tipo)) {
            lblCantidad.setText("Conteo Físico Real (Nuevo Stock) *");
        } else {
            lblCantidad.setText("Cantidad *");
        }
    }

    @FXML
    private void aplicarMovimiento() {
        Producto p = cmbProducto.getValue();
        String tipo = cmbTipoMovimiento.getValue();
        String motivo = txtMotivo.getText().trim();

        if (p == null || tipo == null || txtCantidad.getText().isBlank() || motivo.isBlank()) {
            AlertasUI.advertencia("Campos requeridos", "Selecciona el producto, tipo, cantidad y escribe el motivo.");
            return;
        }

        try {
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            if (cantidad < 0 || (!"AJUSTE".equals(tipo) && cantidad == 0)) {
                AlertasUI.advertencia("Cantidad inválida", "Ingresa una cantidad válida mayor a cero.");
                return;
            }

            if (inventarioDAO.registrarMovimiento(p.getId(), tipo, cantidad, motivo)) {
                AlertasUI.info("Inventario actualizado", "Movimiento registrado correctamente.");
                txtCantidad.clear();
                txtMotivo.clear();
                lblStockActual.setText("-");
                lblStockMinimo.setText("-");
                cmbProducto.setValue(null);
                refrescarTodo();
            } else {
                AlertasUI.error("No se pudo aplicar", "Verifica que haya suficiente stock si estás registrando una SALIDA.");
            }
        } catch (NumberFormatException e) {
            AlertasUI.advertencia("Formato inválido", "La cantidad debe ser un número entero.");
        }
    }

    @FXML
    private void filtrarStockBajo() {
        tablaExistencias.setItems(FXCollections.observableArrayList(inventarioDAO.listarProductosConStockBajo()));
    }

    @FXML
    private void buscarExistencias() {
        String filtro = txtBuscarExistencia.getText().trim();
        var lista = filtro.isEmpty() ? productoDAO.listarTodos() : productoDAO.buscarPorNombreOCodigo(filtro);
        tablaExistencias.setItems(FXCollections.observableArrayList(lista));
    }

    @FXML
    private void mostrarTodosProductos() {
        txtBuscarExistencia.clear();
        tablaExistencias.setItems(FXCollections.observableArrayList(productoDAO.listarTodos()));
    }
}