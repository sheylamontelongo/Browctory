package application.librerias;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import javafx.scene.image.Image;
import javafx.stage.FileChooser;
import javafx.stage.Window;

public class GestorArchivos {

    public static final String CARPETA_IMAGENES = "imagenes_productos";

    public static String seleccionarYCopiarImagen(Window ventana) {
        new File(CARPETA_IMAGENES).mkdirs();
        FileChooser selector = new FileChooser();
        selector.setTitle("Seleccionar fotografía del producto");
        selector.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg")
        );

        File origen = selector.showOpenDialog(ventana);
        if (origen == null) return null;

        try {
            String nombreUnico = System.currentTimeMillis() + "_" + origen.getName();
            Path destino = Paths.get(CARPETA_IMAGENES, nombreUnico);
            Files.copy(origen.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
            return nombreUnico;
        } catch (IOException e) {
            AlertasUI.error("Error de archivo", "No se pudo guardar la imagen: " + e.getMessage());
            return null;
        }
    }

    public static Image cargarImagenProducto(String nombreArchivo) {
        if (nombreArchivo == null || nombreArchivo.isBlank()) return null;
        File archivo = new File(CARPETA_IMAGENES, nombreArchivo);
        return archivo.exists() ? new Image(archivo.toURI().toString()) : null;
    }
}