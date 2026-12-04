
package interfaces;

public abstract non-sealed class PagoDigital implements MetodoPago {

    @Override
    public String getNombre() {
        return "Pago digital";
    }

    @Override
    public String procesar(double monto) {
        return "Pago digital por S/ " + String.format("%.2f", monto);
    }
}
