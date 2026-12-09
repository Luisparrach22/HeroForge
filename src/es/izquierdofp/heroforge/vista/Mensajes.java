package es.izquierdofp.heroforge.vista;

import java.awt.Component;
import javax.swing.JOptionPane;

public class Mensajes {

    // se usa al eliminar (menu, tecla Supr y menu contextual)
    public static boolean confirmarBorrado(Component padre, String texto) {
        int opcion = JOptionPane.showConfirmDialog(padre, "¿Seguro que quieres borrar " + texto + "?",
                "Confirmar borrado", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return opcion == JOptionPane.YES_OPTION;
    }

    public static boolean confirmar(Component padre, String texto) {
        int opcion = JOptionPane.showConfirmDialog(padre, texto, "Confirmar", JOptionPane.YES_NO_OPTION);
        return opcion == JOptionPane.YES_OPTION;
    }

    public static void aviso(Component padre, String texto) {
        JOptionPane.showMessageDialog(padre, texto, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component padre, String texto) {
        JOptionPane.showMessageDialog(padre, texto, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
