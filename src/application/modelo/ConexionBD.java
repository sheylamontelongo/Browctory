package application.modelo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public abstract class ConexionBD {
    private static ConexionBD instanciaUnica;
    private Connection conexion;
    private String url;
    private String usuario;
    private String password;

    // Constructor privado para evitar instanciación externa
    public ConexionBD( String servidor, String baseDatos, String usuario, String password) {
        this.usuario = usuario;
        this.password = password;
        this.url = this.construirURL(servidor, baseDatos);
        conectar(); // Establecer la conexión al crear la instancia
    }

 protected abstract String construirURL( String servidor, String baseDatos);   
 
    // Método para establecer la conexión
    private void conectar() {
        try {
            conexion = DriverManager.getConnection(url, usuario, password);
            System.out.println("✅ Conexión establecida correctamente con " + url);
        } catch (SQLException e) {
            System.err.println("❌ Error al conectar a la BD: " + e.getMessage());
        }
    }

    // Método para obtener la conexión activa
    public Connection getConexion() {
        return conexion;
    }

    public void cerrarConexion() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
                System.out.println("✅ Conexión cerrada correctamente.");
                instanciaUnica = null; // Permitir crear nueva conexión en el futuro
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al cerrar la conexión: " + e.getMessage());
        }
    }
}