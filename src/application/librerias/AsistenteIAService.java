package application.librerias;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.*;
import java.time.Duration;
import application.modelo.Conexion_SQL;

public class AsistenteIAService {

    private Conexion_SQL crearConexion() {
        return new Conexion_SQL(
            "localhost\\SQLEXPRESS;encrypt=true;trustServerCertificate=true",
            "ReposteriaPOS",
            "sa",
            "12345"
        );
    }

    public String obtenerResumenContextoSQL() {
        StringBuilder sb = new StringBuilder();
        Conexion_SQL db = crearConexion();
        Connection conn = db.getConexion();
        if (conn == null) return "Sin conexión a SQL Server.";

        try {
            // 1. Ventas y saldos del día
            String sqlHoy = """
                SELECT COUNT(*) AS num_ventas,
                       ISNULL(SUM(total), 0) AS total_hoy,
                       ISNULL(SUM(saldo_pendiente), 0) AS por_cobrar
                FROM Ventas
                WHERE CAST(fecha_venta AS DATE) = CAST(GETDATE() AS DATE)
                  AND estado NOT IN ('DEVUELTA_TOTAL')
            """;
            try (PreparedStatement ps = conn.prepareStatement(sqlHoy);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    sb.append(String.format("• Ventas de hoy: %d pedidos/tickets ($%.2f) | Por cobrar: $%.2f\n",
                        rs.getInt("num_ventas"), rs.getDouble("total_hoy"), rs.getDouble("por_cobrar")));
                }
            }

            // 2. Productos con stock bajo o agotado
            String sqlStock = """
                SELECT nombre, stock_actual, stock_minimo
                FROM Productos
                WHERE activo = 1 AND stock_actual <= stock_minimo
                ORDER BY stock_actual ASC
            """;
            sb.append("• Alertas de stock crítico: ");
            try (PreparedStatement ps = conn.prepareStatement(sqlStock);
                 ResultSet rs = ps.executeQuery()) {
                StringBuilder bajos = new StringBuilder();
                while (rs.next()) {
                    if (bajos.length() > 0) bajos.append(", ");
                    bajos.append(rs.getString("nombre"))
                         .append(" (").append(rs.getInt("stock_actual"))
                         .append("/").append(rs.getInt("stock_minimo")).append(")");
                }
                sb.append(bajos.length() > 0 ? bajos : "Inventario en niveles óptimos.").append("\n");
            }

            // 3. Top 3 postres más vendidos
            String sqlTop = """
                SELECT TOP 3 p.nombre, SUM(d.cantidad) AS total_uds
                FROM DetalleVentas d
                INNER JOIN Ventas v ON d.id_venta = v.id_venta
                INNER JOIN Productos p ON d.id_producto = p.id_producto
                WHERE v.estado NOT IN ('DEVUELTA_TOTAL')
                GROUP BY p.nombre
                ORDER BY total_uds DESC
            """;
            sb.append("• Top 3 postres estrella: ");
            try (PreparedStatement ps = conn.prepareStatement(sqlTop);
                 ResultSet rs = ps.executeQuery()) {
                StringBuilder tops = new StringBuilder();
                while (rs.next()) {
                    if (tops.length() > 0) tops.append(", ");
                    tops.append(rs.getString("nombre")).append(" (").append(rs.getInt("total_uds")).append(" uds.)");
                }
                sb.append(tops.length() > 0 ? tops : "Aún sin ventas registradas.").append("\n");
            }

            // 4. Devoluciones y mermas registradas
            String sqlDev = """
                SELECT COUNT(*) AS total_devs, ISNULL(SUM(monto_devuelto), 0) AS reembolsado
                FROM Devoluciones
            """;
            try (PreparedStatement ps = conn.prepareStatement(sqlDev);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    sb.append(String.format("• Historial devoluciones: %d registradas ($%.2f reembolsado)",
                        rs.getInt("total_devs"), rs.getDouble("reembolsado")));
                }
            }

        } catch (SQLException e) {
            sb.append("Error consultando métricas: ").append(e.getMessage());
        } finally {
            db.cerrarConexion();
        }
        return sb.toString();
    }

    public String responderConsulta(String preguntaUsuario) {
        String contextoSQL = obtenerResumenContextoSQL();

        // Intenta conectar primero con Ollama local si está activo
        String respuestaOllama = consultarOllamaLocal(preguntaUsuario, contextoSQL);
        if (respuestaOllama != null && !respuestaOllama.isBlank()) {
            return respuestaOllama;
        }

        // Respuesta inteligente local basada en los datos en vivo de SQL Server
        String p = preguntaUsuario.toLowerCase();
        if (p.contains("stock") || p.contains("hornear") || p.contains("inventario") || p.contains("falta") || p.contains("produccion")) {
            return "Plan Sugerido de Horneado e Inventario:\n\n" + contextoSQL +
                   "\n\nRecomendación: Prioriza producir los postres con stock crítico antes de tomar nuevos pedidos personalizados sobre agenda.";
        } else if (p.contains("venta") || p.contains("ganancia") || p.contains("cobrar") || p.contains("hoy") || p.contains("anticipo")) {
            return "Corte Inteligente de Ventas y Anticipos:\n\n" + contextoSQL +
                   "\n\nRecomendación: Verifica los pedidos con saldo pendiente antes de su entrega para asegurar el cobro completo en mostrador.";
        } else if (p.contains("promo") || p.contains("combo") || p.contains("vender") || p.contains("marketing")) {
            return "Estrategia Comercial Sugerida:\n\n" + contextoSQL +
                   "\n\nIdea de promoción: Crea una 'Caja Browctory Mix' combinando tu postre #1 en ventas con piezas individuales de inventario disponible para aumentar el ticket promedio.";
        }

        return "Diagnóstico Actual de Kelly's Browctory:\n\n" + contextoSQL +
               "\n\nPuedes consultarme sobre:\n" +
               "1. Plan de horneado y productos con stock bajo.\n" +
               "2. Corte de ventas del día y saldos pendientes.\n" +
               "3. Ideas de combos o promociones según tus postres más vendidos.";
    }

    private String consultarOllamaLocal(String pregunta, String contexto) {
        try {
            String prompt = "Eres el asistente inteligente de la repostería artesanal Kelly's Browctory. "
                          + "Responde en español, de forma cálida, breve y accionable usando estos datos reales de la base de datos:\n"
                          + contexto + "\nConsulta de la repostera: " + pregunta;
            String jsonBody = "{\"model\":\"llama3.2\",\"prompt\":" + escaparJson(prompt) + ",\"stream\":false}";

            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:11434/api/generate"))
                .timeout(Duration.ofSeconds(8))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                String body = response.body();
                int idx = body.indexOf("\"response\":\"");
                if (idx != -1) {
                    int start = idx + 12;
                    int end = body.indexOf("\",\"done\"", start);
                    if (end > start) {
                        return body.substring(start, end)
                            .replace("\\n", "\n")
                            .replace("\\\"", "\"");
                    }
                }
            }
        } catch (Exception ignored) {
            // Si Ollama no está abierto en la laptop, responde sin latencia con el motor SQL local
        }
        return null;
    }

    private String escaparJson(String texto) {
        return "\"" + texto.replace("\\", "\\\\")
                           .replace("\"", "\\\"")
                           .replace("\n", "\\n")
                           .replace("\r", "") + "\"";

}}
