
package dao;

import conexion.Conexion;
import modelo.ItemVenta;
import modelo.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.List;

public class VentaDAO {

    public int registrarVenta(List<ItemVenta> carrito,
                              String dniCliente,
                              int idUsuario,
                              String metodoPago) throws SQLException {

        String sqlCliente = "SELECT idCliente FROM Cliente WHERE dni = ?";
        String sqlVenta = "INSERT INTO Venta (idCliente, idUsuario, total) VALUES (?, ?, ?)";
        String sqlDetalle = "INSERT INTO DetalleVenta "
                + "(idVenta, idProducto, cantidad, precioUnitario, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";
        String sqlStock = "UPDATE Producto SET stock = stock - ? "
                + "WHERE idProducto = ? AND stock >= ?";
        String sqlPago = "INSERT INTO Pago (idVenta, metodo, monto) VALUES (?, ?, ?)";

        try (Connection cn = Conexion.conectar()) {

            if (cn == null) {
                throw new SQLException("No hay conexión con la base de datos.");
            }

            cn.setAutoCommit(false);

            try {
                Integer idCliente = null;

                if (dniCliente != null && !dniCliente.trim().isEmpty()) {
                    try (PreparedStatement ps = cn.prepareStatement(sqlCliente)) {
                        ps.setString(1, dniCliente.trim());

                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                idCliente = rs.getInt("idCliente");
                            } else {
                                throw new SQLException("El DNI del cliente no existe.");
                            }
                        }
                    }
                }

                double total = 0;

                for (ItemVenta item : carrito) {
                    total += item.getSubtotal();
                }

                int idVenta;

                try (PreparedStatement ps = cn.prepareStatement(
                        sqlVenta, Statement.RETURN_GENERATED_KEYS)) {

                    if (idCliente == null) {
                        ps.setNull(1, java.sql.Types.INTEGER);
                    } else {
                        ps.setInt(1, idCliente);
                    }

                    ps.setInt(2, idUsuario);
                    ps.setDouble(3, total);
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            idVenta = rs.getInt(1);
                        } else {
                            throw new SQLException("No se pudo obtener el número de venta.");
                        }
                    }
                }

                try (PreparedStatement psDetalle = cn.prepareStatement(sqlDetalle);
                     PreparedStatement psStockUpdate = cn.prepareStatement(sqlStock)) {

                    for (ItemVenta item : carrito) {
                        Producto p = item.getProducto();
                        int cantidad = item.getCantidad();

                        psStockUpdate.setInt(1, cantidad);
                        psStockUpdate.setInt(2, p.getIdProducto());
                        psStockUpdate.setInt(3, cantidad);

                        if (psStockUpdate.executeUpdate() == 0) {
                            throw new SQLException(
                                "Stock insuficiente para el producto: " + p.getNombre());
                        }

                        psDetalle.setInt(1, idVenta);
                        psDetalle.setInt(2, p.getIdProducto());
                        psDetalle.setInt(3, cantidad);
                        psDetalle.setDouble(4, p.getPrecio());
                        psDetalle.setDouble(5, item.getSubtotal());
                        psDetalle.executeUpdate();
                    }
                }

                try (PreparedStatement ps = cn.prepareStatement(sqlPago)) {
                    ps.setInt(1, idVenta);
                    ps.setString(2, metodoPago);
                    ps.setDouble(3, total);
                    ps.executeUpdate();
                }

                cn.commit();
                return idVenta;

            } catch (SQLException e) {
                cn.rollback();
                throw e;

            } finally {
                cn.setAutoCommit(true);
            }
        }
    }
}
