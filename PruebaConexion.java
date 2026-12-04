
package principal;

import conexion.Conexion;
import java.sql.Connection;

public class PruebaConexion {

    public static void main(String[] args) {
      

        Connection cn = Conexion.conectar();

        if (cn != null) {
            System.out.println("SMARTMARKET ESTA CONECTADO A SQL SERVER.");

            try {
                cn.close();
                System.out.println("Conexion cerrada correctamente.");
            } catch (Exception e) {
                System.out.println("Error al cerrar: " + e.getMessage());
            }

        } else {
            System.out.println("NO SE PUDO CONECTAR A SMARTMARKET.");
        }
    }
}
