package application.modelo.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import application.modelo.Conexion_SQL;
import application.modelo.entidades.DetalleDevolucion;
import application.modelo.entidades.Devolucion;

public class DevolucionDAO {

    private Conexion_SQL crearConexion() {
        return new Conexion_SQL(
            "localhost\\SQLEXPRESS;encrypt=true;trustServerCertificate=true",
            "ReposteriaPOS",
            "sa",
            "12345"
        );
    }

    public boolean registrarDevolucionCompleta(Devolucion dev) {
        String sqlDev = """
            INSERT INTO Devoluciones
            (id_venta, id_usuario, tipo, motivo, monto_devuelto, anticipo_retenido, fecha_devolucion)
            VALUES (?, ?, ?, ?, ?, ?, GETDATE())
        """;
        String sqlDetalle = """
            INSERT INTO DetalleDevoluciones
            (id_devolucion, id_producto, cantidad_devuelta, monto_linea, reingresa_stock)
            VALUES (?, ?, ?, ?, ?)
        """;
        String sqlReingresarStock = "UPDATE Productos SET stock_actual = stock_actual + ? WHERE id_producto = ?";
        String sqlMovimiento = """
            INSERT INTO MovimientosInventario
            (id_producto, id_usuario, tipo_movimiento, cantidad, motivo, fecha_movimiento)
            VALUES (?, ?, 'DEVOLUCION', ?, ?, GETDATE())
        """;
        String sqlEstadoVenta = "UPDATE Ventas SET estado = ? WHERE id_venta = ?";

        Conexion_SQL db = crearConexion();
        Connection conn = db.getConexion();
        if (conn == null) return false;

        try {
            conn.setAutoCommit(false);

            int idDevGenerado = 0;
            try (PreparedStatement psDev = conn.prepareStatement(sqlDev, Statement.RETURN_GENERATED_KEYS)) {
                psDev.setInt(1, dev.getIdVenta());
                psDev.setInt(2, dev.getIdUsuario());
                psDev.setString(3, dev.getTipo());
                psDev.setString(4, dev.getMotivo());
                psDev.setDouble(5, dev.getMontoDevuelto());
                psDev.setDouble(6, dev.getAnticipoRetenido());
                psDev.executeUpdate();

                try (ResultSet keys = psDev.getGeneratedKeys()) {
                    if (keys.next()) {
                        idDevGenerado = keys.getInt(1);
                    } else {
                        conn.rollback();
                        return false;
                    }
                }
            }

            for (DetalleDevolucion det : dev.getDetalles()) {
                if (det.getCantidadDevuelta() <= 0) continue;

                try (PreparedStatement psDet = conn.prepareStatement(sqlDetalle)) {
                    psDet.setInt(1, idDevGenerado);
                    psDet.setInt(2, det.getIdProducto());
                    psDet.setInt(3, det.getCantidadDevuelta());
                    psDet.setDouble(4, det.getMontoLinea());
                    psDet.setBoolean(5, det.isReingresaStock());
                    psDet.executeUpdate();
                }

                if (det.isReingresaStock()) {
                    try (PreparedStatement psStock = conn.prepareStatement(sqlReingresarStock)) {
                        psStock.setInt(1, det.getCantidadDevuelta());
                        psStock.setInt(2, det.getIdProducto());
                        psStock.executeUpdate();
                    }
                }

                String notaMov = (det.isReingresaStock() ? "Reingreso stock" : "Merma perdida")
                    + " - Dev. venta " + dev.getFolioVenta();
                try (PreparedStatement psMov = conn.prepareStatement(sqlMovimiento)) {
                    psMov.setInt(1, det.getIdProducto());
                    psMov.setInt(2, dev.getIdUsuario());
                    psMov.setInt(3, det.getCantidadDevuelta());
                    psMov.setString(4, notaMov);
                    psMov.executeUpdate();
                }
            }

            String nuevoEstadoVenta = "TOTAL".equals(dev.getTipo()) ? "DEVUELTA_TOTAL" : "DEVUELTA_PARCIAL";
            try (PreparedStatement psVenta = conn.prepareStatement(sqlEstadoVenta)) {
                psVenta.setString(1, nuevoEstadoVenta);
                psVenta.setInt(2, dev.getIdVenta());
                psVenta.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ignored) {}
            System.err.println("Error al registrar devolución: " + e.getMessage());
            return false;
        } finally {
            db.cerrarConexion();
        }
    }

    public List<Devolucion> listarDevoluciones() {
        List<Devolucion> lista = new ArrayList<>();
        String sql = """
            SELECT TOP 100 d.*, v.folio, v.cliente_nombre, u.nombre AS responsable
            FROM Devoluciones d
            INNER JOIN Ventas v ON d.id_venta = v.id_venta
            INNER JOIN Usuarios u ON d.id_usuario = u.id_usuario
            ORDER BY d.fecha_devolucion DESC
        """;
        Conexion_SQL db = crearConexion();
        try (PreparedStatement ps = db.getConexion().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Devolucion d = new Devolucion();
                d.setId(rs.getInt("id_devolucion"));
                d.setIdVenta(rs.getInt("id_venta"));
                d.setFolioVenta(rs.getString("folio"));
                d.setClienteNombre(rs.getString("cliente_nombre"));
                d.setIdUsuario(rs.getInt("id_usuario"));
                d.setNombreUsuario(rs.getString("responsable"));
                d.setTipo(rs.getString("tipo"));
                d.setMotivo(rs.getString("motivo"));
                d.setMontoDevuelto(rs.getDouble("monto_devuelto"));
                d.setAnticipoRetenido(rs.getDouble("anticipo_retenido"));
                Timestamp ts = rs.getTimestamp("fecha_devolucion");
                if (ts != null) d.setFechaDevolucion(ts.toLocalDateTime());
                lista.add(d);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar devoluciones: " + e.getMessage());
        } finally {
            db.cerrarConexion();
        }
        return lista;
    }
}