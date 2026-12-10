package es.izquierdofp.heroforge;

import com.formdev.flatlaf.FlatLightLaf;
import es.izquierdofp.heroforge.datos.DatabaseManager;
import es.izquierdofp.heroforge.vista.VentanaPrincipal;

public class Main {

    public static void main(String[] args) {
        FlatLightLaf.setup();
        DatabaseManager.inicializar();
        java.awt.EventQueue.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}
