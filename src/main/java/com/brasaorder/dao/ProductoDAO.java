package com.brasaorder.dao;

import com.brasaorder.config.ConexionBD;
import com.brasaorder.model.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos de la tabla Productos (JDBC puro con PreparedStatement). */
public class ProductoDAO {

    private static final String SQL_BASE =
            "SELECT id_producto, nombre, categoria, precio, activo FROM Productos WHERE activo = 1";

    /** Lista todos los productos activos. */
    public List<Producto> listarActivos() throws SQLException {
        final String sql = SQL_BASE + " ORDER BY categoria, id_producto";
        Connection con = ConexionBD.getInstancia().getConexion();
        List<Producto> productos = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                productos.add(mapear(rs));
            }
        }
        return productos;
    }

    /** Lista los productos activos de una categoría (POLLOS, PARRILLAS, BEBIDAS_EXTRAS). */
    public List<Producto> listarActivosPorCategoria(String categoria) throws SQLException {
        final String sql = SQL_BASE + " AND categoria = ? ORDER BY id_producto";
        Connection con = ConexionBD.getInstancia().getConexion();
        List<Producto> productos = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, categoria);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    productos.add(mapear(rs));
                }
            }
        }
        return productos;
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        return new Producto(
                rs.getInt("id_producto"),
                rs.getString("nombre"),
                rs.getString("categoria"),
                rs.getBigDecimal("precio").doubleValue(),
                rs.getBoolean("activo"));
    }
}
