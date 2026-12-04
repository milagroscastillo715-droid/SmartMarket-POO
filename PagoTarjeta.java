
package interfaces;

public final class PagoTarjeta extends PagoDigital {

    @Override
    public String getNombre() {
        return "Tarjeta";
    }

    @Override
    public String procesar(double monto) {
        return "Pago realizado mediante tarjeta: S/ "
                + String.format("%.2f", monto);
    }
}
