package es.izquierdofp.heroforge.vista;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.text.Normalizer;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;


public class RarezaCellRenderer extends DefaultTableCellRenderer {

    private static final Color COMUN = new Color(128, 128, 128);
    private static final Color RARA = new Color(30, 110, 230);
    private static final Color EPICA = new Color(155, 60, 210);
    private static final Color LEGENDARIA = new Color(240, 130, 20);

    private final IntFunction<String> rarezaDeFila; 
    private final IntPredicate negrita;             

    public RarezaCellRenderer(IntFunction<String> rarezaDeFila) {
        this(rarezaDeFila, null);
    }

    public RarezaCellRenderer(IntFunction<String> rarezaDeFila, IntPredicate negrita) {
        this.rarezaDeFila = rarezaDeFila;
        this.negrita = negrita;
    }

    @Override
    public Component getTableCellRendererComponent(JTable tabla, Object valor,
            boolean seleccionada, boolean foco, int fila, int columna) {
        super.getTableCellRendererComponent(tabla, valor, seleccionada, foco, fila, columna);

        setHorizontalAlignment(valor instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);

        int filaModelo = tabla.convertRowIndexToModel(fila);

        if (!seleccionada) {
            Color color = colorRareza(rarezaDeFila.apply(filaModelo));
            setForeground(color != null ? color : tabla.getForeground());
        }

        Font base = tabla.getFont();
        boolean enNegrita = negrita != null && negrita.test(filaModelo);
        setFont(enNegrita ? base.deriveFont(Font.BOLD) : base.deriveFont(Font.PLAIN));

        return this;
    }

    public static Color colorRareza(String nombre) {
        if (nombre == null) {
            return null;
        }
        String n = Normalizer.normalize(nombre, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").trim().toLowerCase();
        switch (n) {
            case "comun":
                return COMUN;
            case "rara":
                return RARA;
            case "epica":
                return EPICA;
            case "legendaria":
                return LEGENDARIA;
            default:
                return null;
        }
    }
}