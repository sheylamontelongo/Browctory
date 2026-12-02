package application.librerias;

import java.awt.Color;
import java.awt.Desktop;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import application.modelo.entidades.FilaReporte;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.design.*;
import net.sf.jasperreports.engine.type.*;

public class GeneradorReportesPDF {

    private static final Color PLUM_WINE = new Color(74, 26, 51);
    private static final Color CRANBERRY = new Color(140, 29, 59);
    private static final Color BALLET_SLIPPER = new Color(244, 218, 218);

    public static File exportarReportePDF(
            String tituloReporte,
            String subtituloPeriodo,
            String[] encabezados,
            List<FilaReporte> datos,
            String etiquetaTotal,
            double montoTotal) throws Exception {

        Path carpeta = Paths.get("reportes_pdf");
        if (!Files.exists(carpeta)) {
            Files.createDirectories(carpeta);
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        File archivoSalida = carpeta.resolve("Reporte_Browctory_" + timestamp + ".pdf").toFile();

        JasperDesign design = new JasperDesign();
        design.setName("ReporteBrowctory");
        design.setPageWidth(595);  // A4
        design.setPageHeight(842);
        design.setColumnWidth(515);
        design.setColumnSpacing(0);
        design.setLeftMargin(40);
        design.setRightMargin(40);
        design.setTopMargin(35);
        design.setBottomMargin(35);

        // Registrar campos de FilaReporte
        agregarCampo(design, "col1", String.class);
        agregarCampo(design, "col2", String.class);
        agregarCampo(design, "col3", String.class);
        agregarCampo(design, "col4", String.class);
        agregarCampo(design, "valorNumerico", Double.class);

        // 1. BANDA DE TÍTULO
        JRDesignBand titleBand = new JRDesignBand();
        titleBand.setHeight(82);

        JRDesignRectangle banner = new JRDesignRectangle();
        banner.setX(0);
        banner.setY(0);
        banner.setWidth(515);
        banner.setHeight(72);
        banner.setBackcolor(PLUM_WINE);
        banner.setForecolor(PLUM_WINE);
        banner.setMode(ModeEnum.OPAQUE);
        titleBand.addElement(banner);

        titleBand.addElement(crearTextoEstatico("KELLY'S BROWCTORY • Bakery & Sweet Studio", 14, 10, 490, 22, 15f, true, Color.WHITE, HorizontalTextAlignEnum.LEFT));
        titleBand.addElement(crearTextoEstatico(tituloReporte, 14, 32, 490, 18, 11.5f, true, BALLET_SLIPPER, HorizontalTextAlignEnum.LEFT));
        titleBand.addElement(crearTextoEstatico(subtituloPeriodo, 14, 50, 490, 16, 9.5f, false, Color.WHITE, HorizontalTextAlignEnum.LEFT));
        design.setTitle(titleBand);

        // 2. ENCABEZADOS DE COLUMNAS
        JRDesignBand headerBand = new JRDesignBand();
        headerBand.setHeight(26);

        JRDesignRectangle headerBg = new JRDesignRectangle();
        headerBg.setX(0);
        headerBg.setY(0);
        headerBg.setWidth(515);
        headerBg.setHeight(24);
        headerBg.setBackcolor(CRANBERRY);
        headerBg.setForecolor(CRANBERRY);
        headerBg.setMode(ModeEnum.OPAQUE);
        headerBand.addElement(headerBg);

        headerBand.addElement(crearTextoEstatico(encabezados[0], 6, 4, 80, 16, 9.5f, true, Color.WHITE, HorizontalTextAlignEnum.LEFT));
        headerBand.addElement(crearTextoEstatico(encabezados[1], 90, 4, 140, 16, 9.5f, true, Color.WHITE, HorizontalTextAlignEnum.LEFT));
        headerBand.addElement(crearTextoEstatico(encabezados[2], 235, 4, 105, 16, 9.5f, true, Color.WHITE, HorizontalTextAlignEnum.LEFT));
        headerBand.addElement(crearTextoEstatico(encabezados[3], 345, 4, 95, 16, 9.5f, true, Color.WHITE, HorizontalTextAlignEnum.LEFT));
        headerBand.addElement(crearTextoEstatico(encabezados[4], 442, 4, 68, 16, 9.5f, true, Color.WHITE, HorizontalTextAlignEnum.RIGHT));
        design.setColumnHeader(headerBand);

        // 3. FILAS DE DETALLE
        JRDesignBand detailBand = new JRDesignBand();
        detailBand.setHeight(22);

        detailBand.addElement(crearCampoDinamico("$F{col1}", String.class, 6, 3, 80, 16, null, HorizontalTextAlignEnum.LEFT));
        detailBand.addElement(crearCampoDinamico("$F{col2}", String.class, 90, 3, 140, 16, null, HorizontalTextAlignEnum.LEFT));
        detailBand.addElement(crearCampoDinamico("$F{col3}", String.class, 235, 3, 105, 16, null, HorizontalTextAlignEnum.LEFT));
        detailBand.addElement(crearCampoDinamico("$F{col4}", String.class, 345, 3, 95, 16, null, HorizontalTextAlignEnum.LEFT));
        detailBand.addElement(crearCampoDinamico("$F{valorNumerico}", Double.class, 442, 3, 68, 16, "$#,##0.00", HorizontalTextAlignEnum.RIGHT));

        JRDesignLine linea = new JRDesignLine();
        linea.setX(0);
        linea.setY(20);
        linea.setWidth(515);
        linea.setHeight(0);
        linea.setForecolor(BALLET_SLIPPER);
        detailBand.addElement(linea);

        ((JRDesignSection) design.getDetailSection()).addBand(detailBand);

        // 4. PIE DE RESUMEN CON TOTAL
        JRDesignBand summaryBand = new JRDesignBand();
        summaryBand.setHeight(45);

        JRDesignRectangle totalBox = new JRDesignRectangle();
        totalBox.setX(280);
        totalBox.setY(10);
        totalBox.setWidth(235);
        totalBox.setHeight(26);
        totalBox.setBackcolor(BALLET_SLIPPER);
        totalBox.setForecolor(CRANBERRY);
        totalBox.setMode(ModeEnum.OPAQUE);
        summaryBand.addElement(totalBox);

        String textoFinal = etiquetaTotal + ":  $" + String.format("%,.2f", montoTotal);
        summaryBand.addElement(crearTextoEstatico(textoFinal, 288, 15, 220, 17, 10.5f, true, PLUM_WINE, HorizontalTextAlignEnum.RIGHT));
        design.setSummary(summaryBand);

        // Compilar, llenar y exportar a PDF
        JasperReport jasperReport = JasperCompileManager.compileReport(design);
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(datos);
        Map<String, Object> parametros = new HashMap<>();
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parametros, dataSource);

        JasperExportManager.exportReportToPdfFile(jasperPrint, archivoSalida.getAbsolutePath());

        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().open(archivoSalida);
        }
        return archivoSalida;
    }

    private static void agregarCampo(JasperDesign design, String nombre, Class<?> tipo) throws JRException {
        JRDesignField field = new JRDesignField();
        field.setName(nombre);
        field.setValueClass(tipo);
        design.addField(field);
    }

    private static JRDesignStaticText crearTextoEstatico(String texto, int x, int y, int w, int h, float size, boolean bold, Color color, HorizontalTextAlignEnum align) {
        JRDesignStaticText st = new JRDesignStaticText();
        st.setText(texto);
        st.setX(x);
        st.setY(y);
        st.setWidth(w);
        st.setHeight(h);
        st.setFontName("SansSerif");
        st.setFontSize(size);
        st.setBold(bold);
        st.setForecolor(color);
        st.setHorizontalTextAlign(align);
        return st;
    }

    private static JRDesignTextField crearCampoDinamico(String expresionTexto, Class<?> clase, int x, int y, int w, int h, String patron, HorizontalTextAlignEnum align) {
        JRDesignTextField tf = new JRDesignTextField();
        JRDesignExpression expr = new JRDesignExpression();
        expr.setText(expresionTexto);
        expr.setValueClass(clase);
        tf.setExpression(expr);
        tf.setX(x);
        tf.setY(y);
        tf.setWidth(w);
        tf.setHeight(h);
        tf.setFontName("SansSerif");
        tf.setFontSize(9f);
        tf.setForecolor(PLUM_WINE);
        tf.setHorizontalTextAlign(align);
        if (patron != null) tf.setPattern(patron);
        return tf;
    }
}