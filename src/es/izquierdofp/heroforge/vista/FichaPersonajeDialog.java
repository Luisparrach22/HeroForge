/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.heroforge.vista;

import es.izquierdofp.heroforge.dao.EstadisticasDAO;
import es.izquierdofp.heroforge.dao.HabilidadDAO;
import es.izquierdofp.heroforge.dao.InventarioDAO;
import es.izquierdofp.heroforge.dao.ObjetoDAO;
import es.izquierdofp.heroforge.modelo.Habilidad;
import es.izquierdofp.heroforge.modelo.Inventario;
import es.izquierdofp.heroforge.modelo.Objeto;
import es.izquierdofp.heroforge.modelo.Personaje;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author 2DAM
 */
public class FichaPersonajeDialog extends JDialog {

    private static final int MAX_ATRIBUTO = 100;

    private final Personaje personaje;
    private final String nombreClase;
    private final int[] total;                 
    private final double peso;
    private final List<Habilidad> habilidades;
    private final List<Inventario> inventario;
    private final Map<Integer, Objeto> objetos = new HashMap<>();

    public FichaPersonajeDialog(Window padre, Personaje personaje, String nombreClase) {
        super(padre, "Ficha de " + personaje.getNombre(), ModalityType.APPLICATION_MODAL);
        this.personaje = personaje;
        this.nombreClase = nombreClase;

        EstadisticasDAO estadisticas = new EstadisticasDAO();
        this.total = estadisticas.atributosTotales(personaje.getId());
        this.peso = estadisticas.pesoTotal(personaje.getId());
        this.habilidades = new HabilidadDAO().listarPorPersonaje(personaje.getId());
        this.inventario = new InventarioDAO().listarPorPersonaje(personaje.getId());
        for (Objeto o : new ObjetoDAO().listar()) {
            objetos.put(o.getId(), o);
        }

        initComponentes();
        pack();
        setMinimumSize(new Dimension(560, 520));
        setLocationRelativeTo(padre);
    }


    private void initComponentes() {
        JPanel cabecera = new JPanel(new BorderLayout(15, 0));
        cabecera.add(crearAvatar(), BorderLayout.WEST);

        JPanel derecha = new JPanel(new GridLayout(0, 1, 0, 6));
        JLabel lblNombre = new JLabel(personaje.getNombre());
        lblNombre.setFont(lblNombre.getFont().deriveFont(java.awt.Font.BOLD, 20f));
        derecha.add(lblNombre);
        derecha.add(new JLabel(nombreClase + "  ·  Nivel " + personaje.getNivel()));
        derecha.add(crearBarra("Fuerza", personaje.getFuerza(), total[0]));
        derecha.add(crearBarra("Agilidad", personaje.getAgilidad(), total[1]));
        derecha.add(crearBarra("Inteligencia", personaje.getInteligencia(), total[2]));
        cabecera.add(derecha, BorderLayout.CENTER);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Habilidades (" + habilidades.size() + ")", crearTablaHabilidades());
        pestanas.addTab("Inventario (" + inventario.size() + ")", crearTablaInventario());

        JButton btnExportar = new JButton("Exportar a .txt");
        JButton btnCerrar = new JButton("Cerrar");
        btnExportar.addActionListener(e -> exportarTxt());
        btnCerrar.addActionListener(e -> dispose());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(btnExportar);
        botones.add(btnCerrar);

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.add(cabecera, BorderLayout.NORTH);
        panel.add(pestanas, BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);
        setContentPane(panel);
        getRootPane().setDefaultButton(btnCerrar);
    }

    private JLabel crearAvatar() {
        JLabel lbl = new JLabel("Sin avatar", SwingConstants.CENTER);
        lbl.setPreferredSize(new Dimension(150, 150));
        lbl.setBorder(BorderFactory.createLineBorder(java.awt.Color.GRAY));

        String ruta = personaje.getAvatar();
        if (ruta != null && new File(ruta).exists()) {
            ImageIcon icono = new ImageIcon(ruta);
            if (icono.getIconWidth() > 0) {
                Image img = icono.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
                lbl.setIcon(new ImageIcon(img));
                lbl.setText("");
            }
        }
        return lbl;
    }

    private JProgressBar crearBarra(String nombre, int base, int totalAtributo) {
        JProgressBar barra = new JProgressBar(0, Math.max(MAX_ATRIBUTO, totalAtributo));
        barra.setValue(totalAtributo);
        barra.setStringPainted(true);
        barra.setString(String.format("%s: %d  (base %d, bonus %+d)",
                nombre, totalAtributo, base, totalAtributo - base));
        return barra;
    }

    private JScrollPane crearTablaHabilidades() {
        DefaultTableModel modelo = modeloNoEditable("Habilidad", "Nivel", "Descripción");
        for (Habilidad h : habilidades) {
            modelo.addRow(new Object[]{h.getNombre(), h.getNivel(), h.getDescripcion()});
        }
        return new JScrollPane(new JTable(modelo));
    }

    private JScrollPane crearTablaInventario() {
        DefaultTableModel modelo = modeloNoEditable("Objeto", "Tipo", "Cantidad", "Equipado", "Peso", "Bonus F/A/I");
        for (Inventario i : inventario) {
            Objeto o = objetos.get(i.getObjetoId());
            if (o == null) {
                continue;
            }
            modelo.addRow(new Object[]{
                o.getNombre(), o.getTipo(), i.getCantidad(), i.isEquipado() ? "Sí" : "No",
                o.getPeso() * i.getCantidad() + " kg",
                o.getBonusFuerza() + " / " + o.getBonusAgilidad() + " / " + o.getBonusInteligencia()
            });
        }
        JTable tabla = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder(
                String.format("Peso: %.1f kg / %d kg", peso, personaje.getFuerza() * 5)));
        return scroll;
    }

    private static DefaultTableModel modeloNoEditable(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }


    private String generarTxt() {
        String sep = "========================================";
        StringBuilder sb = new StringBuilder();
        sb.append(sep).append("\n");
        sb.append("FICHA DE PERSONAJE\n");
        sb.append(sep).append("\n");
        sb.append("Nombre: ").append(personaje.getNombre()).append("\n");
        sb.append("Clase:  ").append(nombreClase).append("\n");
        sb.append("Nivel:  ").append(personaje.getNivel()).append("\n\n");

        sb.append("ATRIBUTOS (total = base + bonus)\n");
        sb.append(linea("Fuerza", personaje.getFuerza(), total[0]));
        sb.append(linea("Agilidad", personaje.getAgilidad(), total[1]));
        sb.append(linea("Inteligencia", personaje.getInteligencia(), total[2]));

        sb.append("\nHABILIDADES (").append(habilidades.size()).append(")\n");
        if (habilidades.isEmpty()) {
            sb.append("  (ninguna)\n");
        }
        for (Habilidad h : habilidades) {
            sb.append("  - ").append(h.getNombre()).append(" (nivel ").append(h.getNivel()).append(")");
            if (h.getDescripcion() != null && !h.getDescripcion().isEmpty()) {
                sb.append(": ").append(h.getDescripcion());
            }
            sb.append("\n");
        }

        sb.append("\nINVENTARIO (").append(inventario.size()).append(")\n");
        if (inventario.isEmpty()) {
            sb.append("  (vacio)\n");
        }
        for (Inventario i : inventario) {
            Objeto o = objetos.get(i.getObjetoId());
            if (o == null) {
                continue;
            }
            sb.append("  - ").append(o.getNombre()).append(" x").append(i.getCantidad())
              .append(" [").append(o.getTipo()).append("]")
              .append(i.isEquipado() ? " EQUIPADO" : "")
              .append(String.format(" | peso %.1f kg | bonus F%+d A%+d I%+d%n",
                      o.getPeso() * i.getCantidad(),
                      o.getBonusFuerza(), o.getBonusAgilidad(), o.getBonusInteligencia()));
        }
        sb.append(String.format("%nPeso total: %.1f kg de %d kg%n", peso, personaje.getFuerza() * 5));
        return sb.toString();
    }

    private String linea(String nombre, int base, int totalAtributo) {
        return String.format("  %-13s %3d  (base %d, bonus %+d)%n", nombre + ":", totalAtributo, base,
                totalAtributo - base);
    }

    private void exportarTxt() {
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new FileNameExtensionFilter("Texto (*.txt)", "txt"));
        selector.setSelectedFile(new File("ficha_" + personaje.getNombre().replaceAll("[^\\p{L}\\p{N}_-]", "_") + ".txt"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".txt")) {
            archivo = new File(archivo.getParentFile(), archivo.getName() + ".txt");
        }
        if (archivo.exists() && !Mensajes.confirmar(this, "El archivo ya existe. ¿Sobrescribir?")) {
            return;
        }

        try (PrintWriter pw = new PrintWriter(archivo, "UTF-8")) {
            pw.print(generarTxt());
            Mensajes.confirmar(this, "Ficha exportada correctamente.\n" + archivo.getAbsolutePath()
                    + "\n\n¿Cerrar la ficha?");
        } catch (IOException ex) {
            Mensajes.error(this, "No se ha podido exportar: " + ex.getMessage());
        }
    }
}