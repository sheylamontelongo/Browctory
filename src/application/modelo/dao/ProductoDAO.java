package application.modelo.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import application.modelo.Conexion_SQL;
import application.modelo.entidades.Categoria;
import application.modelo.entidades.Producto;
import application.modelo.entidades.Subcategoria;

public class ProductoDAO implements IRepositorio<Producto> {

    private Conexion_SQL crearConexion() {
        return new Conexion_SQL(
            "localhost\\SQLEXPRESS;encrypt=true;trustServerCertificate=true",
            "ReposteriaPOS",
            "sa",
            "12345"
        );
    }

    @Override
    public boolean registrar(Producto p) {
        String sqlVerificarInactivo = "SELECT id_producto FROM Productos WHERE codigo = ? AND activo = 0";
        String sqlReactivar = """
            UPDATE Productos
            SET id_subcategoria = ?, nombre = ?, descripcion = ?, precio_venta = ?,
                costo_produccion = ?, stock_actual = ?, stock_minimo = ?,
                es_temporada = ?, ruta_imagen = ?, activo = 1
            WHERE id_producto = ?
        """;
        String sqlInsertar = """
            INSERT INTO Productos (id_subcategoria, codigo, nombre, descripcion, precio_venta,
                                   costo_produccion, stock_actual, stock_minimo, es_temporada, ruta_imagen, activo)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)
        """;

        Conexion_SQL db = crearConexion();
        Connection conn = db.getConexion();
        if (conn == null) return false;

        try {
            // 1. Si existe un producto inactivo con ese código, lo reactiva y actualiza
            try (PreparedStatement psCheck = conn.prepareStatement(sqlVerificarInactivo)) {
                psCheck.setString(1, p.getCodigo());
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next()) {
                        int idExistente = rs.getInt("id_producto");
                        try (PreparedStatement psUpd = conn.prepareStatement(sqlReactivar)) {
                            psUpd.setInt(1, p.getIdSubcategoria());
                            psUpd.setString(2, p.getNombre());
                            psUpd.setString(3, p.getDescripcion());
                            psUpd.setDouble(4, p.getPrecioVenta());
                            psUpd.setDouble(5, p.getCostoProduccion());
                            psUpd.setInt(6, p.getStockActual());
                            psUpd.setInt(7, p.getStockMinimo());
                            psUpd.setBoolean(8, p.isEsTemporada());
                            psUpd.setString(9, p.getRutaImagen());
                            psUpd.setInt(10, idExistente);
                            return psUpd.executeUpdate() > 0;
                        }
                    }
                }
            }

            // 2. Si no existía, hace el INSERT normal
            try (PreparedStatement psIns = conn.prepareStatement(sqlInsertar)) {
                psIns.setInt(1, p.getIdSubcategoria());
                psIns.setString(2, p.getCodigo());
                psIns.setString(3, p.getNombre());
                psIns.setString(4, p.getDescripcion());
                psIns.setDouble(5, p.getPrecioVenta());
                psIns.setDouble(6, p.getCostoProduccion());
                psIns.setInt(7, p.getStockActual());
                psIns.setInt(8, p.getStockMinimo());
                psIns.setBoolean(9, p.isEsTemporada());
                psIns.setString(10, p.getRutaImagen());
                return psIns.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al registrar producto: " + e.getMessage());
            return false;
        } finally {
            db.cerrarConexion();
        }
    }

    @Override
    public boolean actualizar(Producto p) {
        String sql = "UPDATE Productos SET codigo=?, id_subcategoria=?, nombre=?, descripcion=?, precio_venta=?, costo_produccion=?, stock_minimo=?, es_temporada=?, ruta_imagen=? WHERE id_producto=?";
        Conexion_SQL db = crearConexion();
        try (PreparedStatement ps = db.getConexion().prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setInt(2, p.getIdSubcategoria());
            ps.setString(3, p.getNombre());
            ps.setString(4, p.getDescripcion());
            ps.setDouble(5, p.getPrecioVenta());
            ps.setDouble(6, p.getCostoProduccion());
            ps.setInt(7, p.getStockMinimo());
            ps.setBoolean(8, p.isEsTemporada());
            ps.setString(9, p.getRutaImagen());
            ps.setInt(10, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar producto: " + e.getMessage());
            return false;
        } finally {
            db.cerrarConexion();
        }
    }

    @Override
    public boolean eliminarLogico(int id) {
        String sql = "UPDATE Productos SET activo = 0 WHERE id_producto = ?";
        Conexion_SQL db = crearConexion();
        try (PreparedStatement ps = db.getConexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error en baja lógica de producto: " + e.getMessage());
            return false;
        } finally {
            db.cerrarConexion();
        }
    }

    @Override
    public Producto buscarPorId(int id) {
        return listarTodos().stream().filter(p -> p.getId() == id).findFirst().orElse(null);
    }

    @Override
    public List<Producto> listarTodos() {
        List<Producto> lista = new ArrayList<>();
        String sql = """
            SELECT p.*, s.nombre AS subcategoria, c.nombre AS categoria
            FROM Productos p
            INNER JOIN Subcategorias s ON p.id_subcategoria = s.id_subcategoria
            INNER JOIN Categorias c ON s.id_categoria = c.id_categoria
            WHERE p.activo = 1
            ORDER BY p.nombre ASC
        """;
        Conexion_SQL db = crearConexion();
        try (PreparedStatement ps = db.getConexion().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Producto p = mapearProducto(rs);
                lista.add(p);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar productos: " + e.getMessage());
        } finally {
            db.cerrarConexion();
        }
        return lista;
    }

    public List<Producto> buscarPorNombreOCodigo(String filtro) {
        List<Producto> lista = new ArrayList<>();
        String sql = """
            SELECT p.*, s.nombre AS subcategoria, c.nombre AS categoria
            FROM Productos p
            INNER JOIN Subcategorias s ON p.id_subcategoria = s.id_subcategoria
            INNER JOIN Categorias c ON s.id_categoria = c.id_categoria
            WHERE p.activo = 1 AND (p.nombre LIKE ? OR p.codigo LIKE ?)
        """;
        Conexion_SQL db = crearConexion();
        try (PreparedStatement ps = db.getConexion().prepareStatement(sql)) {
            String patron = "%" + filtro + "%";
            ps.setString(1, patron);
            ps.setString(2, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearProducto(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar productos: " + e.getMessage());
        } finally {
            db.cerrarConexion();
        }
        return lista;
    }

    public List<Categoria> listarCategorias() {
        List<Categoria> lista = new ArrayList<>();
        String sql = "SELECT * FROM Categorias WHERE activo = 1 ORDER BY nombre";
        Conexion_SQL db = crearConexion();
        try (PreparedStatement ps = db.getConexion().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Categoria(rs.getInt("id_categoria"), rs.getString("nombre"), rs.getString("descripcion"), rs.getBoolean("activo")));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar categorías: " + e.getMessage());
        } finally {
            db.cerrarConexion();
        }
        return lista;
    }

    public List<Subcategoria> listarSubcategoriasPorCategoria(int idCategoria) {
        List<Subcategoria> lista = new ArrayList<>();
        String sql = "SELECT * FROM Subcategorias WHERE id_categoria = ? AND activo = 1 ORDER BY nombre";
        Conexion_SQL db = crearConexion();
        try (PreparedStatement ps = db.getConexion().prepareStatement(sql)) {
            ps.setInt(1, idCategoria);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Subcategoria(rs.getInt("id_subcategoria"), rs.getInt("id_categoria"), rs.getString("nombre"), rs.getString("descripcion"), rs.getBoolean("activo")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar subcategorías: " + e.getMessage());
        } finally {
            db.cerrarConexion();
        }
        return lista;
    }

    public boolean registrarCategoria(String nombre, String descripcion) {
        String sql = "INSERT INTO Categorias (nombre, descripcion, activo) VALUES (?, ?, 1)";
        Conexion_SQL db = crearConexion();
        try (PreparedStatement ps = db.getConexion().prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, descripcion);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al registrar categoría: " + e.getMessage());
            return false;
        } finally {
            db.cerrarConexion();
        }
    }

    public boolean registrarSubcategoria(int idCategoria, String nombre, String descripcion) {
        String sql = "INSERT INTO Subcategorias (id_categoria, nombre, descripcion, activo) VALUES (?, ?, ?, 1)";
        Conexion_SQL db = crearConexion();
        try (PreparedStatement ps = db.getConexion().prepareStatement(sql)) {
            ps.setInt(1, idCategoria);
            ps.setString(2, nombre);
            ps.setString(3, descripcion);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al registrar subcategoría: " + e.getMessage());
            return false;
        } finally {
            db.cerrarConexion();
        }
    }

    private Producto mapearProducto(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setId(rs.getInt("id_producto"));
        p.setCodigo(rs.getString("codigo"));
        p.setIdSubcategoria(rs.getInt("id_subcategoria"));
        p.setNombreSubcategoria(rs.getString("subcategoria"));
        p.setNombreCategoria(rs.getString("categoria"));
        p.setNombre(rs.getString("nombre"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setPrecioVenta(rs.getDouble("precio_venta"));
        p.setCostoProduccion(rs.getDouble("costo_produccion"));
        p.setStockActual(rs.getInt("stock_actual"));
        p.setStockMinimo(rs.getInt("stock_minimo"));
        p.setEsTemporada(rs.getBoolean("es_temporada"));
        p.setRutaImagen(rs.getString("ruta_imagen"));
        p.setActivo(rs.getBoolean("activo"));
        return p;
    }
    
    public boolean eliminarSubcategoria(int idSubcategoria) {
        String sqlVerificar = "SELECT COUNT(*) FROM Productos WHERE id_subcategoria = ? AND activo = 1";
        String sqlBaja = "UPDATE Subcategorias SET activo = 0 WHERE id_subcategoria = ?";

        Conexion_SQL db = crearConexion();
        Connection conn = db.getConexion();
        if (conn == null) return false;

        try {
            try (PreparedStatement psVer = conn.prepareStatement(sqlVerificar)) {
                psVer.setInt(1, idSubcategoria);
                try (ResultSet rs = psVer.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return false; 
                    }
                }
            }

            try (PreparedStatement psBaja = conn.prepareStatement(sqlBaja)) {
                psBaja.setInt(1, idSubcategoria);
                return psBaja.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al eliminar subcategoría: " + e.getMessage());
            return false;
        } finally {
            db.cerrarConexion();
        }
    }
}