
package dao;

import conexion.Conexion;
import modelo.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

    // Obtener el ID de una categoría.
    // Si no existe, la registra automáticamente.
    private int obtenerIdCategoria(Connection cn, String nombre)
            throws SQLException {

        String consulta = "SELECT idCategoria FROM Categoria WHERE nombre = ?";

        try (PreparedStatement ps = cn.prepareStatement(consulta)) {
            ps.setString(1, nombre);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("idCategoria");
                }
            }
        }

        String insertar = "INSERT INTO Categoria(nombre) "
                        + "OUTPUT INSERTED.idCategoria VALUES(?)";

        try (PreparedStatement ps = cn.prepareStatement(insertar)) {
            ps.setString(1, nombre);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("No se pudo obtener la categoría.");
    }

    // Registrar producto
    public boolean registrar(Producto p) throws SQLException {

        String sql = "INSERT INTO Producto "
                   + "(codigo, nombre, idCategoria, precio, stock) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection cn = Conexion.conectar()) {

            if (cn == null) {
                throw new SQLException("No hay conexión con la base de datos.");
            }

            int idCategoria = obtenerIdCategoria(cn, p.getCategoria());

            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, p.getCodigo());
                ps.setString(2, p.getNombre());
                ps.setInt(3, idCategoria);
                ps.setDouble(4, p.getPrecio());
                ps.setInt(5, p.getStock());

                return ps.executeUpdate() > 0;
            }
        }
    }

    // Listar todos los productos
    public List<Producto> listar() throws SQLException {

        List<Producto> lista = new ArrayList<>();

        String sql = "SELECT P.idProducto, P.codigo, P.nombre, "
                   + "C.nombre AS categoria, P.precio, P.stock "
                   + "FROM Producto P "
                   + "INNER JOIN Categoria C "
                   + "ON P.idCategoria = C.idCategoria "
                   + "ORDER BY P.idProducto";

        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Producto p = new Producto();

                p.setIdProducto(rs.getInt("idProducto"));
                p.setCodigo(rs.getString("codigo"));
                p.setNombre(rs.getString("nombre"));
                p.setCategoria(rs.getString("categoria"));
                p.setPrecio(rs.getDouble("precio"));
                p.setStock(rs.getInt("stock"));

                lista.add(p);
            }
        }

        return lista;
    }

    // Buscar producto por código o nombre
    public List<Producto> buscar(String texto) throws SQLException {

        List<Producto> lista = new ArrayList<>();

        String sql = "SELECT P.idProducto, P.codigo, P.nombre, "
                   + "C.nombre AS categoria, P.precio, P.stock "
                   + "FROM Producto P "
                   + "INNER JOIN Categoria C "
                   + "ON P.idCategoria = C.idCategoria "
                   + "WHERE P.codigo LIKE ? OR P.nombre LIKE ?";

        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, "%" + texto + "%");
            ps.setString(2, "%" + texto + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Producto p = new Producto();

                    p.setIdProducto(rs.getInt("idProducto"));
                    p.setCodigo(rs.getString("codigo"));
                    p.setNombre(rs.getString("nombre"));
                    p.setCategoria(rs.getString("categoria"));
                    p.setPrecio(rs.getDouble("precio"));
                    p.setStock(rs.getInt("stock"));

                    lista.add(p);
                }
            }
        }

        return lista;
    }

    // Modificar producto usando su código
    public boolean modificar(Producto p) throws SQLException {

        String sql = "UPDATE Producto SET nombre = ?, "
                   + "idCategoria = ?, precio = ?, stock = ? "
                   + "WHERE codigo = ?";

        try (Connection cn = Conexion.conectar()) {

            if (cn == null) {
                throw new SQLException("No hay conexión con la base de datos.");
            }

            int idCategoria = obtenerIdCategoria(cn, p.getCategoria());

            try (PreparedStatement ps = cn.prepareStatement(sql)) {

                ps.setString(1, p.getNombre());
                ps.setInt(2, idCategoria);
                ps.setDouble(3, p.getPrecio());
                ps.setInt(4, p.getStock());
                ps.setString(5, p.getCodigo());

                return ps.executeUpdate() > 0;
            }
        }
    }

    // Eliminar producto usando su código
    public boolean eliminar(String codigo) throws SQLException {

        String sql = "DELETE FROM Producto WHERE codigo = ?";

        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, codigo);

            return ps.executeUpdate() > 0;
        }
    }
}
