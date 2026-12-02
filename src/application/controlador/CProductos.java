package application.controlador;

import java.util.Optional;
import application.librerias.AlertasUI;
import application.librerias.GestorArchivos;
import application.modelo.dao.ProductoDAO;
import application.modelo.entidades.Categoria;
import application.modelo.entidades.Producto;
import application.modelo.entidades.Subcategoria;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;

public class CProductos {

    @FXML private TextField txtBuscar, txtCodigo, txtNombre, txtPrecioVenta, txtCostoProduccion, txtStockActual, txtStockMinimo;
    @FXML private TextArea txtDescripcion;
    @FXML private ComboBox<Categoria> cmbCategoria;
    @FXML private ComboBox<Subcategoria> cmbSubcategoria;
    @FXML private CheckBox chkTemporada;
    @FXML private ImageView imgProducto;
    @FXML private Label lblRutaImagen, lblTotalProductos;

    @FXML private TableView<Producto> tablaProductos;
    @FXML private TableColumn<Producto, String> colCodigo, colNombre, colCategoria, colSubcategoria;
    @FXML private TableColumn<Producto, Double> colPrecio;
    @FXML private TableColumn<Producto, Integer> colStock;

    private final ProductoDAO productoDAO = new ProductoDAO();
    private Producto productoSeleccionado = null;
    private String nombreArchivoImagen = "";

    @FXML
    public void initialize() {
        configurarTabla();
        cargarCategorias();
        cargarProductos();
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("nombreCategoria"));
        colSubcategoria.setCellValueFactory(new PropertyValueFactory<>("nombreSubcategoria"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioVenta"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stockActual"));
    }

    private void cargarCategorias() {
        cmbCategoria.setItems(FXCollections.observableArrayList(productoDAO.listarCategorias()));
    }

    @FXML
    private void alSeleccionarCategoria() {
        Categoria cat = cmbCategoria.getValue();
        if (cat != null) {
            cmbSubcategoria.setItems(FXCollections.observableArrayList(
                productoDAO.listarSubcategoriasPorCategoria(cat.getId())
            ));
        }
    }

    private void cargarProductos() {
        var lista = productoDAO.listarTodos();
        tablaProductos.setItems(FXCollections.observableArrayList(lista));
        lblTotalProductos.setText(lista.size() + " productos registrados");
    }

    @FXML
    private void filtrarProductos() {
        String filtro = txtBuscar.getText().trim();
        var lista = filtro.isEmpty() ? productoDAO.listarTodos() : productoDAO.buscarPorNombreOCodigo(filtro);
        tablaProductos.setItems(FXCollections.observableArrayList(lista));
    }

    @FXML
    private void seleccionarImagen() {
        String archivo = GestorArchivos.seleccionarYCopiarImagen(txtNombre.getScene().getWindow());
        if (archivo != null) {
            nombreArchivoImagen = archivo;
            lblRutaImagen.setText(archivo);
            imgProducto.setImage(GestorArchivos.cargarImagenProducto(archivo));
        }
    }

    @FXML
    private void guardarProducto() {
        Producto p = leerFormulario();
        if (p == null) return;

        if (productoDAO.registrar(p)) {
            AlertasUI.info("Kelly's Browctory", "Producto registrado correctamente.");
            limpiarFormulario();
            cargarProductos();
        } else {
            AlertasUI.error("Error", "No se pudo registrar. Verifica que el código no esté repetido.");
        }
    }

    @FXML
    private void actualizarProducto() {
        if (productoSeleccionado == null) {
            AlertasUI.advertencia("Aviso", "Selecciona un producto de la tabla para modificarlo.");
            return;
        }
        Producto p = leerFormulario();
        if (p == null) return;
        p.setId(productoSeleccionado.getId());

        if (productoDAO.actualizar(p)) {
            AlertasUI.info("Kelly's Browctory", "Producto actualizado correctamente.");
            limpiarFormulario();
            cargarProductos();
        } else {
            AlertasUI.error("Error", "No se pudo actualizar el producto.");
        }
    }

    @FXML
    private void eliminarProducto() {
        if (productoSeleccionado == null) {
            AlertasUI.advertencia("Aviso", "Selecciona un producto de la tabla para darle baja.");
            return;
        }
        if (AlertasUI.confirmar("Confirmar baja", "¿Dar de baja lógica a '" + productoSeleccionado.getNombre() + "'?")) {
            if (productoDAO.eliminarLogico(productoSeleccionado.getId())) {
                limpiarFormulario();
                cargarProductos();
            }
        }
    }

    @FXML
    private void seleccionarProductoTabla() {
        productoSeleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (productoSeleccionado == null) return;

        txtCodigo.setText(productoSeleccionado.getCodigo());
        txtNombre.setText(productoSeleccionado.getNombre());
        txtDescripcion.setText(productoSeleccionado.getDescripcion());
        txtPrecioVenta.setText(String.valueOf(productoSeleccionado.getPrecioVenta()));
        txtCostoProduccion.setText(String.valueOf(productoSeleccionado.getCostoProduccion()));
        txtStockActual.setText(String.valueOf(productoSeleccionado.getStockActual()));
        txtStockMinimo.setText(String.valueOf(productoSeleccionado.getStockMinimo()));
        chkTemporada.setSelected(productoSeleccionado.isEsTemporada());

        nombreArchivoImagen = productoSeleccionado.getRutaImagen();
        lblRutaImagen.setText(nombreArchivoImagen);
        imgProducto.setImage(GestorArchivos.cargarImagenProducto(nombreArchivoImagen));

        sincronizarCombos(productoSeleccionado);
    }

    private void sincronizarCombos(Producto p) {
        for (Categoria c : cmbCategoria.getItems()) {
            if (c.getNombre().equals(p.getNombreCategoria())) {
                cmbCategoria.setValue(c);
                alSeleccionarCategoria();
                cmbSubcategoria.getItems().stream()
                    .filter(s -> s.getId() == p.getIdSubcategoria())
                    .findFirst()
                    .ifPresent(cmbSubcategoria::setValue);
                break;
            }
        }
    }

    @FXML
    private void agregarNuevaCategoria() {
        pedirTexto("Nueva Categoría", "Nombre de la categoría:").ifPresent(nombre -> {
            if (productoDAO.registrarCategoria(nombre, "")) cargarCategorias();
        });
    }

    @FXML
    private void agregarNuevaSubcategoria() {
        Categoria cat = cmbCategoria.getValue();
        if (cat == null) {
            AlertasUI.advertencia("Aviso", "Primero selecciona una categoría.");
            return;
        }
        pedirTexto("Nueva Subcategoría", "Agregar dentro de " + cat.getNombre() + ":").ifPresent(nombre -> {
            if (productoDAO.registrarSubcategoria(cat.getId(), nombre, "")) alSeleccionarCategoria();
        });
    }

    private Optional<String> pedirTexto(String titulo, String mensaje) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(titulo);
        dialog.setHeaderText(null);
        dialog.setContentText(mensaje);
        return dialog.showAndWait().map(String::trim).filter(s -> !s.isEmpty());
    }

    @FXML
    public void limpiarFormulario() {
        productoSeleccionado = null;
        txtCodigo.clear();
        txtNombre.clear();
        txtDescripcion.clear();
        txtPrecioVenta.clear();
        txtCostoProduccion.clear();
        txtStockActual.clear();
        txtStockMinimo.setText("5");
        chkTemporada.setSelected(true);
        nombreArchivoImagen = "";
        lblRutaImagen.setText("Ninguna imagen seleccionada");
        imgProducto.setImage(null);
        tablaProductos.getSelectionModel().clearSelection();
    }

    private Producto leerFormulario() {
        if (txtCodigo.getText().isBlank() || txtNombre.getText().isBlank()
                || cmbSubcategoria.getValue() == null || nombreArchivoImagen.isBlank()) {
            AlertasUI.advertencia("Campos incompletos", "Completa código, nombre, subcategoría y selecciona una imagen.");
            return null;
        }
        try {
            Producto p = new Producto();
            p.setCodigo(txtCodigo.getText().trim());
            p.setNombre(txtNombre.getText().trim());
            p.setIdSubcategoria(cmbSubcategoria.getValue().getId());
            p.setDescripcion(txtDescripcion.getText().trim());
            p.setPrecioVenta(Double.parseDouble(txtPrecioVenta.getText().trim()));
            p.setCostoProduccion(Double.parseDouble(txtCostoProduccion.getText().trim()));
            p.setStockActual(Integer.parseInt(txtStockActual.getText().trim()));
            p.setStockMinimo(Integer.parseInt(txtStockMinimo.getText().trim()));
            p.setEsTemporada(chkTemporada.isSelected());
            p.setRutaImagen(nombreArchivoImagen);
            return p;
        } catch (NumberFormatException e) {
            AlertasUI.advertencia("Formato inválido", "Verifica que precio, costo y stock sean números válidos.");
            return null;
        }
    }
}