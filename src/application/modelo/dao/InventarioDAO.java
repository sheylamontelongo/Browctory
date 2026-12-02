package application.modelo.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import application.modelo.Conexion_SQL;
import application.modelo.entidades.MovimientoInventario;
import application.modelo.entidades.Producto;

public class InventarioDAO {

    private Conexion_SQL crearConexion() {
        return new Conexion_SQL(
            "localhost\\SQLEXPRESS;encrypt=true;trustServerCertificate=true",
            "ReposteriaPOS",
            "sa",
            "12345"
        );
    }

    /**
     * Registra el movimiento en MovimientosInventario y actualiza stock_actual en Productos
     * dentro de una misma transacción.
     */
    public boolean registrarMovimiento(int idProducto, int idUsuario, String tipo, int cantidadInput, String motivo) {
        String sqlStock = "SELECT stock_actual FROM Productos WHERE id_producto = ?";
        String sqlInsertMov = """
            INSERT INTO MovimientosInventario
            (id_producto, id_usuario, tipo_movimiento, cantidad, motivo, fecha_movimiento)
            VALUES (?, ?, ?, ?, ?, GETDATE())
        """;
        String sqlUpdateProd = "UPDATE Productos SET stock_actual = ? WHERE id_producto = ?";

        Conexion_SQL db = crearConexion();
        Connection conn = db.getConexion();
        if (conn == null) return false;

        try {
            conn.setAutoCommit(false);

            int stockAnterior = 0;
            try (PreparedStatement psStock = conn.prepareStatement(sqlStock)) {
                psStock.setInt(1, idProducto);
                try (ResultSet rs = psStock.executeQuery()) {
                    if (rs.next()) {
                        stockAnterior = rs.getInt("stock_actual");
                    } else {
                        conn.rollback();
                        return false;
                    }
                }
            }

            int stockNuevo;
            int cantidadRegistrar;

            switch (tipo) {
                case "ENTRADA", "DEVOLUCION" -> {
                    cantidadRegistrar = cantidadInput;
                    stockNuevo = stockAnterior + cantidadInput;
                }
                case "SALIDA", "VENTA" -> {
                    if (stockAnterior < cantidadInput) {
                        conn.rollback();
                        return false;
                    }
                    cantidadRegistrar = cantidadInput;
                    stockNuevo = stockAnterior - cantidadInput;
                }
                case "AJUSTE" -> {
                    // En ajuste físico, cantidadInput es el nuevo conteo real
                    stockNuevo = cantidadInput;
                    cantidadRegistrar = stockNuevo - stockAnterior; // Puede ser positivo o negativo
                }
                default -> {
                    conn.rollback();
                    return false;
                }
            }

            try (PreparedStatement psMov = conn.prepareStatement(sqlInsertMov)) {
                psMov.setInt(1, idProducto);
                psMov.setInt(2, idUsuario);
                psMov.setString(3, tipo);
                psMov.setInt(4, cantidadRegistrar);
                psMov.setString(5, motivo);
                psMov.executeUpdate();
            }

            try (PreparedStatement psUpd = conn.prepareStatement(sqlUpdateProd)) {
                psUpd.setInt(1, stockNuevo);
                psUpd.setInt(2, idProducto);
                psUpd.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ignored) {}
            System.err.println("Error al registrar movimiento de inventario: " + e.getMessage());
            return false;
        } finally {
            db.cerrarConexion();
        }
    }

    /**
     * Sobrecarga rápida usando el usuario administrador por defecto (id_usuario = 1)
     * mientras conectamos el inicio de sesión.
     */
    public boolean registrarMovimiento(int idProducto, String tipo, int cantidadInput, String motivo) {
        return registrarMovimiento(idProducto, 1, tipo, cantidadInput, motivo);
    }

    public List<MovimientoInventario> listarHistorial() {
        List<MovimientoInventario> lista = new ArrayList<>();
        String sql = """
            SELECT TOP 100
                m.id_movimiento,
                m.id_producto,
                m.id_usuario,
                u.nombre AS usuario,
                p.codigo,
                p.nombre AS producto,
                p.stock_actual,
                m.tipo_movimiento,
                m.cantidad,
                m.motivo,
                m.fecha_movimiento
            FROM MovimientosInventario m
            INNER JOIN Productos p ON m.id_producto = p.id_producto
            INNER JOIN Usuarios u ON m.id_usuario = u.id_usuario
            ORDER BY m.fecha_movimiento DESC
        """;
        Conexion_SQL db = crearConexion();
        try (PreparedStatement ps = db.getConexion().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                MovimientoInventario m = new MovimientoInventario();
                m.setId(rs.getInt("id_movimiento"));
                m.setIdProducto(rs.getInt("id_producto"));
                m.setIdUsuario(rs.getInt("id_usuario"));
                m.setNombreUsuario(rs.getString("usuario"));
                m.setCodigoProducto(rs.getString("codigo"));
                m.setNombreProducto(rs.getString("producto"));
                m.setTipoMovimiento(rs.getString("tipo_movimiento"));
                m.setCantidad(rs.getInt("cantidad"));
                m.setMotivo(rs.getString("motivo"));

                Timestamp ts = rs.getTimestamp("fecha_movimiento");
                if (ts != null) {
                    m.setFechaMovimiento(ts.toLocalDateTime());
                }
                lista.add(m);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar historial de inventario: " + e.getMessage());
        } finally {
            db.cerrarConexion();
        }
        return lista;
    }

    public List<Producto> listarProductosConStockBajo() {
        return new ProductoDAO().listarTodos().stream()
            .filter(p -> p.getStockActual() <= p.getStockMinimo())
            .toList();
    }
}