
package interfaces;

public final class PagoYape extends PagoDigital {

    @Override
    public String getNombre() {
        return "Yape";
    }

    @Override
    public String procesar(double monto) {
        return "Pago realizado mediante Yape: S/ "
                + String.format("%.2f", monto);
    }
}
