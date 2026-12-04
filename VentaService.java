
package servicio;

import dao.VentaDAO;
import modelo.ItemVenta;
import java.sql.SQLException;
import java.util.List;

public class VentaService {

    private final VentaDAO ventaDAO;

    public VentaService() {
        this.ventaDAO = new VentaDAO();
    }

    public int registrarVenta(List<ItemVenta> carrito,
                              String dniCliente,
                              int idUsuario,
                              String metodoPago) throws SQLException {

        if (carrito == null || carrito.isEmpty()) {
            throw new IllegalArgumentException(
                "La venta debe contener al menos un producto."
            );
        }

        if (idUsuario <= 0) {
            throw new IllegalArgumentException(
                "El usuario no es válido."
            );
        }

        if (metodoPago == null || metodoPago.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Debe seleccionar un método de pago."
            );
        }

        for (ItemVenta item : carrito) {
            if (item == null || item.getProducto() == null) {
                throw new IllegalArgumentException(
                    "Hay un producto inválido en el carrito."
                );
            }

            if (item.getCantidad() <= 0) {
                throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero."
                );
            }

            if (item.getProducto().getPrecio() <= 0) {
                throw new IllegalArgumentException(
                    "El precio del producto no es válido."
                );
            }
        }

        return ventaDAO.registrarVenta(
            carrito, dniCliente, idUsuario, metodoPago
        );
    }

    public double calcularTotal(List<ItemVenta> carrito) {

        if (carrito == null) {
            return 0;
        }

        return carrito.stream()
                .mapToDouble(ItemVenta::getSubtotal)
                .sum();
    }
}
