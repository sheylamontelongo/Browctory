package application.controlador;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import application.librerias.AlertasUI;
import application.librerias.GeneradorReportesPDF;
import application.modelo.dao.ReporteDAO;
import application.modelo.entidades.FilaReporte;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class CReportes {

    @FXML private ComboBox<String> cmbTipoReporte;
    @FXML private DatePicker dpInicio, dpFin;
    @FXML private Label lblTituloKpi, lblMontoKpi, lblSubtituloTabla, lblConteoFilas;

    @FXML private TableView<FilaReporte> tablaReporte;
    @FXML private TableColumn<FilaReporte, String> col1, col2, col3, col4;
    @FXML private TableColumn<FilaReporte, Double> col5;

    private final ReporteDAO reporteDAO = new ReporteDAO();
    private List<FilaReporte> datosActuales = List.of();

    private static final String REP_VENTAS = "Ventas por Rango de Fechas";
    private static final String REP_TOP = "Productos Más Vendidos";
    private static final String REP_INVENTARIO = "Inventario y Stock Crítico";

    @FXML
    public void initialize() {
        cmbTipoReporte.setItems(FXCollections.observableArrayList(REP_VENTAS, REP_TOP, REP_INVENTARIO));
        cmbTipoReporte.setValue(REP_VENTAS);

        dpInicio.setValue(LocalDate.now().withDayOfMonth(1));
        dpFin.setValue(LocalDate.now());

        col1.setCellValueFactory(new PropertyValueFactory<>("col1"));
        col2.setCellValueFactory(new PropertyValueFactory<>("col2"));
        col3.setCellValueFactory(new PropertyValueFactory<>("col3"));
        col4.setCellValueFactory(new PropertyValueFactory<>("col4"));
        col5.setCellValueFactory(new PropertyValueFactory<>("valorNumerico"));

        generarVistaPrevia();
    }

    @FXML
    private void generarVistaPrevia() {
        String tipo = cmbTipoReporte.getValue();
        LocalDate inicio = dpInicio.getValue() != null ? dpInicio.getValue() : LocalDate.now().minusMonths(1);
        LocalDate fin = dpFin.getValue() != null ? dpFin.getValue() : LocalDate.now();

        boolean usarFechas = !REP_INVENTARIO.equals(tipo);
        dpInicio.setDisable(!usarFechas);
        dpFin.setDisable(!usarFechas);

        if (REP_VENTAS.equals(tipo)) {
            configurarEncabezados("Folio", "Cliente", "Fecha y Hora", "Detalle de Pago", "Total ($)");
            lblTituloKpi.setText("INGRESOS DEL PERIODO");
            datosActuales = reporteDAO.reporteVentasPorFecha(inicio, fin);
        } else if (REP_TOP.equals(tipo)) {
            configurarEncabezados("Código", "Postre / Producto", "Categoría", "Volumen Vendido", "Ingresos ($)");
            lblTituloKpi.setText("INGRESO POR PRODUCTOS");
            datosActuales = reporteDAO.reporteProductosMasVendidos(inicio, fin);
        } else {
            configurarEncabezados("Código", "Producto", "Categoría / Sabor", "Estado Stock", "Valor Costo ($)");
            lblTituloKpi.setText("VALOR DE INVENTARIO");
            datosActuales = reporteDAO.reporteInventarioActual();
        }

        tablaReporte.setItems(FXCollections.observableArrayList(datosActuales));
        lblSubtituloTabla.setText("Vista Previa: " + tipo);
        lblConteoFilas.setText(datosActuales.size() + " registros");

        double suma = datosActuales.stream().mapToDouble(FilaReporte::getValorNumerico).sum();
        lblMontoKpi.setText(String.format("$%,.2f", suma));
    }

    private void configurarEncabezados(String h1, String h2, String h3, String h4, String h5) {
        col1.setText(h1);
        col2.setText(h2);
        col3.setText(h3);
        col4.setText(h4);
        col5.setText(h5);
    }

    @FXML
    private void exportarPDF() {
        if (datosActuales.isEmpty()) {
            AlertasUI.advertencia("Sin datos", "No hay registros en la vista previa para exportar a PDF.");
            return;
        }

        String tipo = cmbTipoReporte.getValue();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String periodo = REP_INVENTARIO.equals(tipo)
            ? "Corte de existencias al " + LocalDate.now().format(fmt)
            : "Periodo consultado: " + dpInicio.getValue().format(fmt) + " al " + dpFin.getValue().format(fmt);

        String[] encabezados = { col1.getText(), col2.getText(), col3.getText(), col4.getText(), col5.getText() };
        double suma = datosActuales.stream().mapToDouble(FilaReporte::getValorNumerico).sum();

        try {
            File pdf = GeneradorReportesPDF.exportarReportePDF(
                tipo.toUpperCase(),
                periodo,
                encabezados,
                datosActuales,
                lblTituloKpi.getText(),
                suma
            );
            AlertasUI.info("PDF generado", "Reporte exportado correctamente en:\n" + pdf.getPath());
        } catch (Exception e) {
            e.printStackTrace();
            AlertasUI.error("Error al exportar PDF", "Verifica que las librerías de JasperReports estén agregadas en el Build Path:\n" + e.getMessage());
        }
    }
}