package principal;

import vista.FrmLogin;

public class Main {

    public static void main(String[] args) {

        java.awt.EventQueue.invokeLater(() -> {

            FrmLogin ventana = new FrmLogin();

            ventana.setLocationRelativeTo(null);

            ventana.setVisible(true);

        });
    }
}