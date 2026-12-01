package com.brasaorder.dao;

import com.brasaorder.config.ConexionBD;
import com.brasaorder.model.DetallePedido;
import com.brasaorder.model.Pedido;
import com.brasaorder.model.RankingProducto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Acceso a datos de Pedidos y DetallePedidos, con persistencia transaccional. */
public class PedidoDAO {

    /**
     * Inserta el pedido y sus detalles en una sola transacción:
     * setAutoCommit(false) -> INSERT pedido -> ID autogenerado -> INSERT por lotes de detalles
     * -> commit(); ante cualquier error ejecuta rollback().
     *
     * @return el ID autogenerado del pedido
     */
    public int insertar(Pedido pedido) throws SQLException {
        if (pedido.getDetalles().isEmpty()) {
            throw new IllegalStateException("No se puede registrar un pedido sin detalles.");
        }
        pedido.recalcular();

        final String sqlPedido =
                "INSERT INTO Pedidos (fecha_hora, estado, observaciones, subtotal, igv, total) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";
        final String sqlDetalle =
                "INSERT INTO DetallePedidos (id_pedido, id_producto, cantidad, precio_unitario) "
                        + "VALUES (?, ?, ?, ?)";

        Connection con = ConexionBD.getInstancia().getConexion();
        boolean autoCommitPrevio = con.getAutoCommit();
        try {
            con.setAutoCommit(false);

            int idPedido = -1;
            try (PreparedStatement ps = con.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS)) {
                ps.setTimestamp(1, Timestamp.valueOf(pedido.getFechaHora()));
                ps.setString(2, pedido.getEstado());
                ps.setString(3, pedido.getObservaciones());
                ps.setBigDecimal(4, java.math.BigDecimal.valueOf(pedido.getSubtotal()));
                ps.setBigDecimal(5, java.math.BigDecimal.valueOf(pedido.getIgv()));
                ps.setBigDecimal(6, java.math.BigDecimal.valueOf(pedido.getTotal()));
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("No se pudo insertar el pedido.");
                }
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (claves.next()) {
                        idPedido = claves.getInt(1);
                    } else {
                        throw new SQLException("No se obtuvo el ID autogenerado del pedido.");
                    }
                }
            }

            try (PreparedStatement psDetalle = con.prepareStatement(sqlDetalle)) {
                for (DetallePedido d : pedido.getDetalles()) {
                    psDetalle.setInt(1, idPedido);
                    psDetalle.setInt(2, d.getIdProducto());
                    psDetalle.setInt(3, d.getCantidad());
                    psDetalle.setBigDecimal(4, java.math.BigDecimal.valueOf(d.getPrecioUnitario()));
                    psDetalle.addBatch();
                }
                psDetalle.executeBatch();
            }

            con.commit();
            pedido.setId(idPedido);
            return idPedido;
        } catch (SQLException e) {
            try {
                con.rollback();
            } catch (SQLException errorRollback) {
                e.addSuppressed(errorRollback);
            }
            throw e;
        } finally {
            try {
                con.setAutoCommit(autoCommitPrevio);
            } catch (SQLException errorRestaurar) {
                System.err.println("No se pudo restaurar el autocommit: " + errorRestaurar.getMessage());
            }
        }
    }

    /** Lista los pedidos de un estado (con sus detalles), del más antiguo al más reciente. */
    public List<Pedido> listarPorEstado(String estado) throws SQLException {
        final String sql =
                "SELECT p.id_pedido, p.fecha_hora, p.estado, p.observaciones, "
                        + "d.id_producto, pr.nombre, d.cantidad, d.precio_unitario "
                        + "FROM Pedidos p "
                        + "JOIN DetallePedidos d ON d.id_pedido = p.id_pedido "
                        + "JOIN Productos pr ON pr.id_producto = d.id_producto "
                        + "WHERE p.estado = ? "
                        + "ORDER BY p.fecha_hora ASC, p.id_pedido ASC, d.id_detalle ASC";

        Connection con = ConexionBD.getInstancia().getConexion();
        Map<Integer, Pedido> pedidos = new LinkedHashMap<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idPedido = rs.getInt("id_pedido");
                    Pedido pedido = pedidos.get(idPedido);
                    if (pedido == null) {
                        pedido = new Pedido();
                        pedido.setId(idPedido);
                        pedido.setFechaHora(rs.getTimestamp("fecha_hora").toLocalDateTime());
                        pedido.setEstado(rs.getString("estado"));
                        pedido.setObservaciones(rs.getString("observaciones"));
                        pedidos.put(idPedido, pedido);
                    }
                    pedido.getDetalles().add(new DetallePedido(
                            rs.getInt("id_producto"),
                            rs.getString("nombre"),
                            rs.getInt("cantidad"),
                            rs.getBigDecimal("precio_unitario").doubleValue()));
                }
            }
        }
        return new ArrayList<>(pedidos.values());
    }

    /** Actualiza el estado de un pedido. Devuelve true si se modificó una fila. */
    public boolean actualizarEstado(int idPedido, String nuevoEstado) throws SQLException {
        if (!Pedido.esEstadoValido(nuevoEstado)) {
            throw new IllegalArgumentException("Estado de pedido no válido: " + nuevoEstado);
        }
        final String sql = "UPDATE Pedidos SET estado = ? WHERE id_pedido = ?";
        Connection con = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, idPedido);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Ranking de productos más vendidos desde la fecha indicada, de mayor a menor demanda.
     * Los ingresos se expresan sin IGV (suma de cantidad x precio unitario).
     */
    public List<RankingProducto> obtenerRankingDesde(LocalDateTime desde) throws SQLException {
        final String sql =
                "SELECT pr.nombre, SUM(d.cantidad) AS total_cantidad, "
                        + "SUM(d.cantidad * d.precio_unitario) AS ingresos "
                        + "FROM DetallePedidos d "
                        + "JOIN Pedidos p ON p.id_pedido = d.id_pedido "
                        + "JOIN Productos pr ON pr.id_producto = d.id_producto "
                        + "WHERE p.fecha_hora >= ? "
                        + "GROUP BY pr.id_producto, pr.nombre "
                        + "ORDER BY total_cantidad DESC, pr.nombre ASC";

        Connection con = ConexionBD.getInstancia().getConexion();
        List<RankingProducto> ranking = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(desde));
            try (ResultSet rs = ps.executeQuery()) {
                int posicion = 1;
                while (rs.next()) {
                    ranking.add(new RankingProducto(
                            posicion++,
                            rs.getString("nombre"),
                            rs.getInt("total_cantidad"),
                            rs.getBigDecimal("ingresos").doubleValue()));
                }
            }
        }
        return ranking;
    }
}
