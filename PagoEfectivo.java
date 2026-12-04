
package interfaces;

public final class PagoEfectivo implements MetodoPago {

    @Override
    public String getNombre() {
        return "Efectivo";
    }

    @Override
    public String procesar(double monto) {
        return "Pago en efectivo por S/ " + String.format("%.2f", monto);
    }
}
