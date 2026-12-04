
package dao;

import conexion.Conexion;
import modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    // REGISTRAR CLIENTE
    public boolean registrar(Cliente c) throws SQLException {

        String sql = "INSERT INTO Cliente "
                   + "(dni, nombre, telefono, correo) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection cn = Conexion.conectar()) {

            if (cn == null) {
                throw new SQLException("No hay conexión con la base de datos.");
            }

            try (PreparedStatement ps = cn.prepareStatement(sql)) {

                ps.setString(1, c.getDni());
                ps.setString(2, c.getNombre());
                ps.setString(3, c.getTelefono());
                ps.setString(4, c.getCorreo());

                return ps.executeUpdate() > 0;
            }
        }
    }

    // LISTAR CLIENTES
    public List<Cliente> listar() throws SQLException {

        List<Cliente> lista = new ArrayList<>();

        String sql = "SELECT * FROM Cliente ORDER BY idCliente";

        try (Connection cn = Conexion.conectar()) {

            if (cn == null) {
                throw new SQLException("No hay conexión con la base de datos.");
            }

            try (PreparedStatement ps = cn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Cliente c = new Cliente();

                    c.setIdCliente(rs.getInt("idCliente"));
                    c.setDni(rs.getString("dni"));
                    c.setNombre(rs.getString("nombre"));
                    c.setTelefono(rs.getString("telefono"));
                    c.setCorreo(rs.getString("correo"));

                    lista.add(c);
                }
            }
        }

        return lista;
    }

    // BUSCAR CLIENTES POR DNI O NOMBRE
    public List<Cliente> buscar(String texto) throws SQLException {

        List<Cliente> lista = new ArrayList<>();

        String sql = "SELECT * FROM Cliente "
                   + "WHERE dni LIKE ? OR nombre LIKE ? "
                   + "ORDER BY idCliente";

        try (Connection cn = Conexion.conectar()) {

            if (cn == null) {
                throw new SQLException("No hay conexión con la base de datos.");
            }

            try (PreparedStatement ps = cn.prepareStatement(sql)) {

                ps.setString(1, "%" + texto + "%");
                ps.setString(2, "%" + texto + "%");

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        Cliente c = new Cliente();

                        c.setIdCliente(rs.getInt("idCliente"));
                        c.setDni(rs.getString("dni"));
                        c.setNombre(rs.getString("nombre"));
                        c.setTelefono(rs.getString("telefono"));
                        c.setCorreo(rs.getString("correo"));

                        lista.add(c);
                    }
                }
            }
        }

        return lista;
    }

    // MODIFICAR CLIENTE
    public boolean modificar(Cliente c) throws SQLException {

        String sql = "UPDATE Cliente SET nombre = ?, "
                   + "telefono = ?, correo = ? WHERE dni = ?";

        try (Connection cn = Conexion.conectar()) {

            if (cn == null) {
                throw new SQLException("No hay conexión con la base de datos.");
            }

            try (PreparedStatement ps = cn.prepareStatement(sql)) {

                ps.setString(1, c.getNombre());
                ps.setString(2, c.getTelefono());
                ps.setString(3, c.getCorreo());
                ps.setString(4, c.getDni());

                return ps.executeUpdate() > 0;
            }
        }
    }

    // ELIMINAR CLIENTe
    public boolean eliminar(String dni) throws SQLException {

        String sql = "DELETE FROM Cliente WHERE dni = ?";

        try (Connection cn = Conexion.conectar()) {

            if (cn == null) {
                throw new SQLException("No hay conexión con la base de datos.");
            }

            try (PreparedStatement ps = cn.prepareStatement(sql)) {

                ps.setString(1, dni);

                return ps.executeUpdate() > 0;
            }
        }
    }
}
