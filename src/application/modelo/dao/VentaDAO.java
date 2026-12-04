package application.modelo.dao;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import application.modelo.Conexion_SQL;
import application.modelo.entidades.DetalleVenta;
import application.modelo.entidades.Venta;

public class VentaDAO {

    private Conexion_SQL crearConexion() {
        return new Conexion_SQL(
            "localhost\\SQLEXPRESS;encrypt=true;trustServerCertificate=true",
            "ReposteriaPOS",
            "sa",
            "12345"
        );
    }

    public String generarSiguienteFolio() {
        String prefijo = "KB-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd")) + "-";
        String sql = "SELECT COUNT(*) + 1 AS siguiente FROM Ventas WHERE folio LIKE ?";
        Conexion_SQL db = crearConexion();
        try (PreparedStatement ps = db.getConexion().prepareStatement(sql)) {
            ps.setString(1, prefijo + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return prefijo + String.format("%03d", rs.getInt("siguiente"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al generar folio: " + e.getMessage());
        } finally {
            db.cerrarConexion();
        }
        return prefijo + "001";
    }

    public boolean registrarVentaCompleta(Venta venta) {
        String sqlVenta = """
            INSERT INTO Ventas
            (folio, id_usuario, cliente_nombre, direccion_entrega, fecha_entrega, especificaciones,
             subtotal, impuestos, descuento, total, anticipo, estado, fecha_venta)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, GETDATE())
        """;
        String sqlDetalle = """
            INSERT INTO DetalleVentas (id_venta, id_producto, cantidad, precio_unitario, subtotal_linea)
            VALUES (?, ?, ?, ?, ?)
        """;
        String sqlDescontarStock = """
            UPDATE Productos SET stock_actual = stock_actual - ?
            WHERE id_producto = ? AND stock_actual >= ?
        """;
        String sqlMovimiento = """
            INSERT INTO MovimientosInventario (id_producto, id_usuario, tipo_movimiento, cantidad, motivo, fecha_movimiento)
            VALUES (?, ?, 'VENTA', ?, ?, GETDATE())
        """;

        Conexion_SQL db = crearConexion();
        Connection conn = db.getConexion();
        if (conn == null) return false;

        try {
            conn.setAutoCommit(false);

            int idVentaGenerado = 0;
            try (PreparedStatement psVenta = conn.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS)) {
                psVenta.setString(1, venta.getFolio());
                psVenta.setInt(2, venta.getIdUsuario());
                psVenta.setString(3, venta.getClienteNombre());
                psVenta.setString(4, venta.getDireccionEntrega());
                if (venta.getFechaEntrega() != null) {
                    psVenta.setTimestamp(5, Timestamp.valueOf(venta.getFechaEntrega()));
                } else {
                    psVenta.setNull(5, Types.TIMESTAMP);
                }
                psVenta.setString(6, venta.getEspecificaciones());
                psVenta.setDouble(7, venta.getSubtotal());
                psVenta.setDouble(8, venta.getImpuestos());
                psVenta.setDouble(9, venta.getDescuento());
                psVenta.setDouble(10, venta.getTotal());
                psVenta.setDouble(11, venta.getAnticipo());
                psVenta.setString(12, venta.getEstado());
                psVenta.executeUpdate();

                try (ResultSet keys = psVenta.getGeneratedKeys()) {
                    if (keys.next()) {
                        idVentaGenerado = keys.getInt(1);
                    } else {
                        conn.rollback();
                        return false;
                    }
                }
            }

            venta.setId(idVentaGenerado);

            for (DetalleVenta det : venta.getDetalles()) {
                // 1. Validar y descontar stock
                try (PreparedStatement psStock = conn.prepareStatement(sqlDescontarStock)) {
                    psStock.setInt(1, det.getCantidad());
                    psStock.setInt(2, det.getIdProducto());
                    psStock.setInt(3, det.getCantidad());
                    if (psStock.executeUpdate() == 0) {
                        conn.rollback();
                        return false; // Stock insuficiente
                    }
                }

                // 2. Insertar detalle de venta
                try (PreparedStatement psDet = conn.prepareStatement(sqlDetalle)) {
                    psDet.setInt(1, idVentaGenerado);
                    psDet.setInt(2, det.getIdProducto());
                    psDet.setInt(3, det.getCantidad());
                    psDet.setDouble(4, det.getPrecioUnitario());
                    psDet.setDouble(5, det.getSubtotalLinea());
                    psDet.executeUpdate();
                }

                // 3. Registrar salida en historial de inventario
                try (PreparedStatement psMov = conn.prepareStatement(sqlMovimiento)) {
                    psMov.setInt(1, det.getIdProducto());
                    psMov.setInt(2, venta.getIdUsuario());
                    psMov.setInt(3, det.getCantidad());
                    psMov.setString(4, "Venta folio " + venta.getFolio());
                    psMov.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ignored) {}
            System.err.println("Error al registrar venta: " + e.getMessage());
            return false;
        } finally {
            db.cerrarConexion();
        }
    }

    public List<Venta> listarVentasRecientes() {
        List<Venta> lista = new ArrayList<>();
        String sql = """
            SELECT TOP 100 v.*, u.nombre AS vendedor
            FROM Ventas v
            INNER JOIN Usuarios u ON v.id_usuario = u.id_usuario
            ORDER BY v.fecha_venta DESC
        """;
        Conexion_SQL db = crearConexion();
        try (PreparedStatement ps = db.getConexion().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearVenta(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar ventas: " + e.getMessage());
        } finally {
            db.cerrarConexion();
        }
        return lista;
    }

    public Venta buscarPorFolio(String folio) {
        String sql = """
            SELECT v.*, u.nombre AS vendedor
            FROM Ventas v
            INNER JOIN Usuarios u ON v.id_usuario = u.id_usuario
            WHERE v.folio = ?
        """;
        Conexion_SQL db = crearConexion();
        try (PreparedStatement ps = db.getConexion().prepareStatement(sql)) {
            ps.setString(1, folio.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Venta v = mapearVenta(rs);
                    v.setDetalles(listarDetallesDeVenta(v.getId()));
                    return v;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar venta por folio: " + e.getMessage());
        } finally {
            db.cerrarConexion();
        }
        return null;
    }

    public List<DetalleVenta> listarDetallesDeVenta(int idVenta) {
        List<DetalleVenta> detalles = new ArrayList<>();
        String sql = """
            SELECT d.*, p.codigo, p.nombre
            FROM DetalleVentas d
            INNER JOIN Productos p ON d.id_producto = p.id_producto
            WHERE d.id_venta = ?
        """;
        Conexion_SQL db = crearConexion();
        try (PreparedStatement ps = db.getConexion().prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetalleVenta d = new DetalleVenta();
                    d.setId(rs.getInt("id_detalle"));
                    d.setIdVenta(rs.getInt("id_venta"));
                    d.setIdProducto(rs.getInt("id_producto"));
                    d.setCodigoProducto(rs.getString("codigo"));
                    d.setNombreProducto(rs.getString("nombre"));
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setPrecioUnitario(rs.getDouble("precio_unitario"));
                    detalles.add(d);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar detalles de venta: " + e.getMessage());
        } finally {
            db.cerrarConexion();
        }
        return detalles;
    }

    private Venta mapearVenta(ResultSet rs) throws SQLException {
        Venta v = new Venta();
        v.setId(rs.getInt("id_venta"));
        v.setFolio(rs.getString("folio"));
        v.setIdUsuario(rs.getInt("id_usuario"));
        v.setNombreUsuario(rs.getString("vendedor"));
        v.setClienteNombre(rs.getString("cliente_nombre"));
        v.setDireccionEntrega(rs.getString("direccion_entrega"));
        Timestamp tsEntrega = rs.getTimestamp("fecha_entrega");
        if (tsEntrega != null) v.setFechaEntrega(tsEntrega.toLocalDateTime());
        v.setEspecificaciones(rs.getString("especificaciones"));
        v.setSubtotal(rs.getDouble("subtotal"));
        v.setImpuestos(rs.getDouble("impuestos"));
        v.setDescuento(rs.getDouble("descuento"));
        v.setTotal(rs.getDouble("total"));
        v.setAnticipo(rs.getDouble("anticipo"));
        v.setSaldoPendiente(rs.getDouble("saldo_pendiente"));
        v.setEstado(rs.getString("estado"));
        Timestamp tsVenta = rs.getTimestamp("fecha_venta");
        if (tsVenta != null) v.setFechaVenta(tsVenta.toLocalDateTime());
        return v;
    }
    
    public boolean liquidarPedido(String folio) {
        String sql = """
            UPDATE Ventas
            SET anticipo = total,
                estado = 'COMPLETADA'
            WHERE folio = ? AND estado = 'PENDIENTE_ENTREGA'
        """;
        Conexion_SQL db = crearConexion();
        try (PreparedStatement ps = db.getConexion().prepareStatement(sql)) {
            ps.setString(1, folio.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al liquidar pedido: " + e.getMessage());
            return false;
        } finally {
            db.cerrarConexion();
        }
    }
}