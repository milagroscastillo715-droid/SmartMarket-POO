
package interfaces;

public sealed interface MetodoPago
        permits PagoEfectivo, PagoDigital {

    String getNombre();

    String procesar(double monto);
}
