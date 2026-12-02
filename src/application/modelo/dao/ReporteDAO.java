package application.modelo.dao;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import application.modelo.Conexion_SQL;
import application.modelo.entidades.FilaReporte;

public class ReporteDAO {

    private Conexion_SQL crearConexion() {
        return new Conexion_SQL(
            "localhost\\SQLEXPRESS;encrypt=true;trustServerCertificate=true",
            "ReposteriaPOS",
            "sa",
            "12345"
        );
    }

    public List<FilaReporte> reporteVentasPorFecha(LocalDate inicio, LocalDate fin) {
        List<FilaReporte> lista = new ArrayList<>();
        String sql = """
            SELECT folio, cliente_nombre, estado, fecha_venta, total, anticipo
            FROM Ventas
            WHERE CAST(fecha_venta AS DATE) BETWEEN ? AND ?
              AND estado NOT IN ('DEVUELTA_TOTAL')
            ORDER BY fecha_venta DESC
        """;
        Conexion_SQL db = crearConexion();
        try (PreparedStatement ps = db.getConexion().prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(inicio));
            ps.setDate(2, Date.valueOf(fin));
            try (ResultSet rs = ps.executeQuery()) {
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("fecha_venta");
                    String fechaStr = ts != null ? ts.toLocalDateTime().format(fmt) : "";
                    double total = rs.getDouble("total");
                    double anticipo = rs.getDouble("anticipo");
                    String infoPago = String.format("Anticipo: $%.2f (%s)", anticipo, rs.getString("estado"));

                    lista.add(new FilaReporte(
                        rs.getString("folio"),
                        rs.getString("cliente_nombre"),
                        fechaStr,
                        infoPago,
                        total
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en reporte de ventas: " + e.getMessage());
        } finally {
            db.cerrarConexion();
        }
        return lista;
    }

    public List<FilaReporte> reporteProductosMasVendidos(LocalDate inicio, LocalDate fin) {
        List<FilaReporte> lista = new ArrayList<>();
        String sql = """
            SELECT
                p.codigo,
                p.nombre,
                c.nombre AS categoria,
                SUM(d.cantidad) AS piezas_vendidas,
                SUM(d.subtotal_linea) AS ingreso_total
            FROM DetalleVentas d
            INNER JOIN Ventas v ON d.id_venta = v.id_venta
            INNER JOIN Productos p ON d.id_producto = p.id_producto
            INNER JOIN Subcategorias s ON p.id_subcategoria = s.id_subcategoria
            INNER JOIN Categorias c ON s.id_categoria = c.id_categoria
            WHERE CAST(v.fecha_venta AS DATE) BETWEEN ? AND ?
              AND v.estado NOT IN ('DEVUELTA_TOTAL')
            GROUP BY p.codigo, p.nombre, c.nombre
            ORDER BY piezas_vendidas DESC, ingreso_total DESC
        """;
        Conexion_SQL db = crearConexion();
        try (PreparedStatement ps = db.getConexion().prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(inicio));
            ps.setDate(2, Date.valueOf(fin));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new FilaReporte(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("categoria"),
                        rs.getInt("piezas_vendidas") + " uds. vendidas",
                        rs.getDouble("ingreso_total")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en reporte productos más vendidos: " + e.getMessage());
        } finally {
            db.cerrarConexion();
        }
        return lista;
    }

    public List<FilaReporte> reporteInventarioActual() {
        List<FilaReporte> lista = new ArrayList<>();
        String sql = """
            SELECT
                p.codigo,
                p.nombre,
                c.nombre + ' - ' + s.nombre AS clasificacion,
                p.stock_actual,
                p.stock_minimo,
                (p.stock_actual * p.costo_produccion) AS valor_inventario
            FROM Productos p
            INNER JOIN Subcategorias s ON p.id_subcategoria = s.id_subcategoria
            INNER JOIN Categorias c ON s.id_categoria = c.id_categoria
            WHERE p.activo = 1
            ORDER BY p.stock_actual ASC
        """;
        Conexion_SQL db = crearConexion();
        try (PreparedStatement ps = db.getConexion().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int actual = rs.getInt("stock_actual");
                int minimo = rs.getInt("stock_minimo");
                String estado = actual <= minimo ? "CRÍTICO (" + actual + "/" + minimo + ")" : "Óptimo (" + actual + " uds.)";

                lista.add(new FilaReporte(
                    rs.getString("codigo"),
                    rs.getString("nombre"),
                    rs.getString("clasificacion"),
                    estado,
                    rs.getDouble("valor_inventario")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error en reporte de inventario: " + e.getMessage());
        } finally {
            db.cerrarConexion();
        }
        return lista;
    }
}