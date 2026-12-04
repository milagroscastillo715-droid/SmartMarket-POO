
package dao;

import conexion.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

public class HistorialVentaDAO {

    public DefaultTableModel listar(String busqueda) throws SQLException {

        DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"N.º Venta", "Fecha", "Cliente", "DNI",
                "Método de pago", "Total"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sql = "SELECT V.idVenta, V.fecha, "
                + "ISNULL(C.nombre, 'Consumidor final') AS cliente, "
                + "ISNULL(C.dni, '-') AS dni, "
                + "P.metodo, V.total "
                + "FROM Venta V "
                + "LEFT JOIN Cliente C ON V.idCliente = C.idCliente "
                + "LEFT JOIN Pago P ON V.idVenta = P.idVenta "
                + "WHERE CAST(V.idVenta AS VARCHAR(20)) LIKE ? "
                + "OR ISNULL(C.dni, '') LIKE ? "
                + "ORDER BY V.idVenta DESC";

        try (Connection cn = Conexion.conectar()) {

            if (cn == null) {
                throw new SQLException("No hay conexión con la base de datos.");
            }

            try (PreparedStatement ps = cn.prepareStatement(sql)) {

                String texto = "%" + busqueda + "%";
                ps.setString(1, texto);
                ps.setString(2, texto);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        modelo.addRow(new Object[]{
                            rs.getInt("idVenta"),
                            rs.getTimestamp("fecha"),
                            rs.getString("cliente"),
                            rs.getString("dni"),
                            rs.getString("metodo"),
                            rs.getDouble("total")
                        });
                    }
                }
            }
        }

        return modelo;
    }
}
