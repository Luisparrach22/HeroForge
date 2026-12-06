package es.izquierdofp.heroforge.vista;

import java.awt.Component;
import javax.swing.JOptionPane;

public class Mensajes {

    // B2: usar esto en Eliminar (menu, tecla Supr y menu contextual)
    public static boolean confirmarBorrado(Component padre, String texto) {
        int respuesta = JOptionPane.showConfirmDialog(padre,
                "¿Seguro que quieres borrar " + texto + "?",
                "Confirmar borrado", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return respuesta == JOptionPane.YES_OPTION;
    }

    public static boolean confirmar(Component padre, String texto) {
        int respuesta = JOptionPane.showConfirmDialog(padre, texto, "Confirmar", JOptionPane.YES_NO_OPTION);
        return respuesta == JOptionPane.YES_OPTION;
    }

    public static void aviso(Component padre, String texto) {
        JOptionPane.showMessageDialog(padre, texto, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component padre, String texto) {
        JOptionPane.showMessageDialog(padre, texto, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
