/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package es.izquierdofp.heroforge.vista;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Insets;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import es.izquierdofp.heroforge.modelo.PersonajeTableModel;
import javax.swing.ImageIcon;
import es.izquierdofp.heroforge.modelo.Personaje;
import java.awt.BorderLayout;
import java.util.ArrayList;
import es.izquierdofp.heroforge.modelo.Habilidad;
import es.izquierdofp.heroforge.modelo.HabilidadTableModel;
import es.izquierdofp.heroforge.modelo.Objeto;
import es.izquierdofp.heroforge.modelo.ObjetoTableModel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Toolkit;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import javax.swing.ButtonGroup;
import javax.swing.JFileChooser;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.filechooser.FileNameExtensionFilter;
/**
 *
 * @author 2DAM
 */
public class VentanaPrincipal extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VentanaPrincipal.class.getName());
    private final PersonajeTableModel modeloPersonajes = new PersonajeTableModel();
    private final DetallePersonajePanel detallePersonaje = new DetallePersonajePanel();
    
    private final ObjetoTableModel modeloObjetos = new ObjetoTableModel();
    private final HabilidadTableModel modeloHabilidades = new HabilidadTableModel(this::nombrePersonaje);

    private final DetalleObjetoPanel detalleObjeto = new DetalleObjetoPanel();
    private final DetalleHabilidadPanel detalleHabilidad = new DetalleHabilidadPanel();

    private final JTable tablaHabilidades = new JTable();
    private final JPanel panelHabilidad = new JPanel();
    
    private final JButton botonAnadirObjeto = new JButton();
    private final JButton botonEditarObjeto = new JButton();
    private final JButton botonBorrarObjeto = new JButton();
    private final JButton botonAnadirHabilidad = new JButton();
    private final JButton botonEditarHabilidad = new JButton();
    private final JButton botonBorrarHabilidad = new JButton();
    
    private final JPopupMenu menuContextual = new JPopupMenu();
    
    private static final int TAM_BOTON = 32;
    /**
     * Creates new form VentanaPrincipal
     */
    public VentanaPrincipal() {
        
    initComponents();
    configurarBotonesPersonaje();
    tablaPersonajes.setModel(modeloPersonajes);
    tablaPersonajes.setAutoCreateRowSorter(true);
    configurarPanelPersonaje();
    configurarPestanaObjetos();    
    configurarPestanaHabilidades();
    configurarMenus();
    configurarMenuContextual();    
    
    
    //datos de prueba
    modeloPersonajes.setPersonajes(java.util.List.of(
    new Personaje(1, "Thorin", 1, 5, 16, 10, 8),
    new Personaje(2, "Paquita", 2, 3, 8, 15, 14)
    ));
    modeloObjetos.setObjetos(java.util.List.of(
        new Objeto(1, "Espada larga", "Arma", 2, 5, 3, 0, 0),
        new Objeto(2, "Capa élfica", "Armadura", 3, 2, 0, 4, 1),
        new Objeto(3, "Bastón arcano", "Arma", 4, 3, 0, 0, 5)
    ));
    modeloHabilidades.setHabilidades(java.util.List.of(
        new Habilidad(1, 1, "Golpe fuerte", 2, "Ataque cuerpo a cuerpo."),
        new Habilidad(2, 2, "Bola de fuego", 3, "Daño de área a distancia.")
    ));
    
    
    }
    private JPanel crearColumnaBotones(JButton anadir, JButton editar, JButton borrar) {
    estilizarBoton(anadir, "addIcon24.png", "Añadir");
    estilizarBoton(editar, "editIcon24.png", "Editar");
    estilizarBoton(borrar, "deleteIcon24.png", "Borrar");

    JPanel columna = new JPanel();
    columna.setLayout(new BoxLayout(columna, BoxLayout.Y_AXIS));
    columna.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    columna.add(anadir);
    columna.add(Box.createVerticalStrut(5));
    columna.add(editar);
    columna.add(Box.createVerticalStrut(5));
    columna.add(borrar);
    columna.add(Box.createVerticalGlue());
    return columna;
}

    private void configurarPestanaObjetos() {
        tablaObjetos.setModel(modeloObjetos);
        tablaObjetos.setAutoCreateRowSorter(true);

        JPanel izquierda = new JPanel(new BorderLayout());
        izquierda.add(crearColumnaBotones(botonAnadirObjeto, botonEditarObjeto, botonBorrarObjeto),
                BorderLayout.WEST);
        izquierda.add(jScrollPane4, BorderLayout.CENTER);
        pestanaObjeto.setLeftComponent(izquierda);

        panelObjeto.setLayout(new BorderLayout());
        panelObjeto.add(detalleObjeto, BorderLayout.CENTER);

        tablaObjetos.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int fila = tablaObjetos.getSelectedRow();
            if (fila == -1) {
                detalleObjeto.limpiar();
                return;
            }
            int filaModelo = tablaObjetos.convertRowIndexToModel(fila);
            detalleObjeto.mostrarObjeto(modeloObjetos.getObjeto(filaModelo));
        });
    }
    
    private enum Entidad { PERSONAJE, OBJETO, HABILIDAD }

private Entidad entidadActiva() {
    Component c = pestanas.getSelectedComponent();
    if (c == pestanaPersonaje) {
        return Entidad.PERSONAJE;
    }
    if (c == pestanaObjeto) {
        return Entidad.OBJETO;
    }
    return Entidad.HABILIDAD;
}

private JTable tablaActiva() {
    switch (entidadActiva()) {
        case PERSONAJE:
            return tablaPersonajes;
        case OBJETO:
            return tablaObjetos;
        default:
            return tablaHabilidades;
    }
}

    private JMenuItem crearItem(String texto, ActionListener accion, KeyStroke atajo) {
        JMenuItem item = new JMenuItem(texto);
        item.addActionListener(accion);
        if (atajo != null) {
            item.setAccelerator(atajo);
        }
        return item;
    }

    private void configurarMenus() {
        int ctrl = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        JMenuBar barra = new JMenuBar();

        JMenu archivo = new JMenu("Archivo");
        archivo.setMnemonic(KeyEvent.VK_A);
        archivo.add(crearItem("Exportar CSV...", e -> exportarCsv(), null));
        archivo.addSeparator();
        archivo.add(crearItem("Salir", e -> salir(), KeyStroke.getKeyStroke(KeyEvent.VK_Q, ctrl)));
        barra.add(archivo);

        JMenu edicion = new JMenu("Edición");
        edicion.setMnemonic(KeyEvent.VK_E);
        edicion.add(crearItem("Nuevo", e -> accionNuevo(), KeyStroke.getKeyStroke(KeyEvent.VK_N, ctrl)));
        edicion.add(crearItem("Editar", e -> editarSeleccion(), KeyStroke.getKeyStroke(KeyEvent.VK_E, ctrl)));
        edicion.add(crearItem("Eliminar", e -> eliminarSeleccion(), KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0)));
        edicion.addSeparator();
        edicion.add(crearItem("Catálogos...", e -> abrirCatalogos(), null));
        barra.add(edicion);

        JMenu ver = new JMenu("Ver");
        ver.setMnemonic(KeyEvent.VK_V);
        JRadioButtonMenuItem claro = new JRadioButtonMenuItem("Tema claro", true);
        JRadioButtonMenuItem oscuro = new JRadioButtonMenuItem("Tema oscuro");
        claro.addActionListener(e -> cambiarTema(false));
        oscuro.addActionListener(e -> cambiarTema(true));
        ButtonGroup grupoTema = new ButtonGroup();
        grupoTema.add(claro);
        grupoTema.add(oscuro);
        ver.add(claro);
        ver.add(oscuro);
        barra.add(ver);

        JMenu ayuda = new JMenu("Ayuda");
        ayuda.setMnemonic(KeyEvent.VK_Y);
        ayuda.add(crearItem("Acerca de...", e -> mostrarAcercaDe(), null));
        barra.add(ayuda);

        setJMenuBar(barra); 

        botonAnadirObjeto.addActionListener(e -> accionNuevo());
        botonEditarObjeto.addActionListener(e -> editarSeleccion());
        botonBorrarObjeto.addActionListener(e -> eliminarSeleccion());
        botonAnadirHabilidad.addActionListener(e -> accionNuevo());
        botonEditarHabilidad.addActionListener(e -> editarSeleccion());
        botonBorrarHabilidad.addActionListener(e -> eliminarSeleccion());
    }
    private void accionNuevo() {
    // TODO: abrir el formulario de alta de la entidad activa
    pendiente("Nuevo: " + entidadActiva().name().toLowerCase());
}

    private void editarSeleccion() {
        JTable tabla = tablaActiva();
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            avisarSinSeleccion();
            return;
        }
        int filaModelo = tabla.convertRowIndexToModel(fila);
        // TODO abrir el formulario de edición del elemento en filaModelo
        pendiente("Editar: " + tabla.getValueAt(fila, 0));
    }

    private void eliminarSeleccion() {
        JTable tabla = tablaActiva();
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            avisarSinSeleccion();
            return;
        }
        int filaModelo = tabla.convertRowIndexToModel(fila);
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Eliminar \"" + tabla.getValueAt(fila, 0) + "\"?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        // TODO: borrar en SQLite el elemento de filaModelo y recargar la tabla
    }

    private void abrirCatalogos() {
        // TODO: diálogo para gestionar clases y rarezas
        pendiente("Catálogos");
    }

    private void avisarSinSeleccion() {
        JOptionPane.showMessageDialog(this, "Selecciona primero una fila de la tabla.",
                "Sin selección", JOptionPane.INFORMATION_MESSAGE);
    }

    //Aviso temporal hasta que tengamos los formularios y los DAOS!!
    private void pendiente(String texto) {
        JOptionPane.showMessageDialog(this, texto + "\n(pendiente de implementar)");
    }

    private void mostrarAcercaDe() {
        JOptionPane.showMessageDialog(this,
                "HERO FORGE\nGestión de personajes de rol\nLa Taberna del Dado",
                "Acerca de", JOptionPane.INFORMATION_MESSAGE);
    }

    private void salir() {
        dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING));
    }


    private void configurarPestanaHabilidades() {
        tablaHabilidades.setModel(modeloHabilidades);
        tablaHabilidades.setAutoCreateRowSorter(true);

        JPanel izquierda = new JPanel(new BorderLayout());
        izquierda.add(crearColumnaBotones(botonAnadirHabilidad, botonEditarHabilidad, botonBorrarHabilidad),
                BorderLayout.WEST);
        izquierda.add(new JScrollPane(tablaHabilidades), BorderLayout.CENTER);

        panelHabilidad.setLayout(new BorderLayout());
        panelHabilidad.add(detalleHabilidad, BorderLayout.CENTER);

        JSplitPane division = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                izquierda, new JScrollPane(panelHabilidad));
        division.setResizeWeight(0.5);
        pestanas.addTab("Habilidades", division);

        tablaHabilidades.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int fila = tablaHabilidades.getSelectedRow();
            if (fila == -1) {
                detalleHabilidad.limpiar();
                return;
            }
            int filaModelo = tablaHabilidades.convertRowIndexToModel(fila);
            Habilidad h = modeloHabilidades.getHabilidad(filaModelo);
            detalleHabilidad.mostrarHabilidad(h, nombrePersonaje(h.getPersonajeId()));
        });
    }

    private String nombrePersonaje(int personajeId) {
        for (int i = 0; i < modeloPersonajes.getRowCount(); i++) {
            Personaje p = modeloPersonajes.getPersonaje(i);
            if (p.getId() == personajeId) {
                return p.getNombre();
            }
        }
        return "?";
    }
    
    private void cambiarTema(boolean oscuro) {
    try {
        UIManager.setLookAndFeel(oscuro ? new FlatDarkLaf() : new FlatLightLaf());
        FlatLaf.updateUI();
        SwingUtilities.updateComponentTreeUI(menuContextual);
    } catch (UnsupportedLookAndFeelException ex) {
        logger.log(java.util.logging.Level.SEVERE, null, ex);
    }
}
    
    private void configurarPanelPersonaje() {
    panelPersonaje.setLayout(new BorderLayout());
    panelPersonaje.add(detallePersonaje, BorderLayout.CENTER);

    tablaPersonajes.getSelectionModel().addListSelectionListener(e -> {
        if (e.getValueIsAdjusting()) {
            return; 
        }
        int fila = tablaPersonajes.getSelectedRow();
        if (fila == -1) {
            detallePersonaje.limpiar();
            return;
        }
        
        int filaModelo = tablaPersonajes.convertRowIndexToModel(fila);
        Personaje p = modeloPersonajes.getPersonaje(filaModelo);

        
        detallePersonaje.mostrarPersonaje(p, new ArrayList<>(), new ArrayList<>());
        
        
    });
    
    
    
    
    }
    
    
    private void exportarCsv() {
    JTable tabla = tablaActiva();

    JFileChooser selector = new JFileChooser();
    selector.setFileFilter(new FileNameExtensionFilter("CSV (*.csv)", "csv"));
    selector.setSelectedFile(new File(entidadActiva().name().toLowerCase() + "s.csv"));
    if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
        return;
    }
    File archivo = selector.getSelectedFile();
    if (!archivo.getName().toLowerCase().endsWith(".csv")) {
        archivo = new File(archivo.getPath() + ".csv");
    }
    if (archivo.exists() && JOptionPane.showConfirmDialog(this,
            "El archivo ya existe. ¿Sobrescribir?", "Exportar CSV",
            JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
        return;
    }

    try (PrintWriter out = new PrintWriter(archivo, StandardCharsets.UTF_8)) {
        out.write('\uFEFF'); // BOM para que Excel detecte UTF-8

        StringBuilder linea = new StringBuilder();
        for (int c = 0; c < tabla.getColumnCount(); c++) {
            if (c > 0) {
                linea.append(';');
            }
            linea.append(escaparCsv(tabla.getColumnName(c)));
        }
        out.println(linea);

        for (int f = 0; f < tabla.getRowCount(); f++) {
            linea.setLength(0);
            for (int c = 0; c < tabla.getColumnCount(); c++) {
                if (c > 0) {
                    linea.append(';');
                }
                linea.append(escaparCsv(tabla.getValueAt(f, c)));
            }
            out.println(linea);
        }
    } catch (IOException ex) {
        JOptionPane.showMessageDialog(this, "No se pudo guardar el archivo:\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}

    private static String escaparCsv(Object valor) {
        String s = valor == null ? "" : valor.toString();
        if (s.contains(";") || s.contains("\"") || s.contains("\n")) {
            s = "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jList1 = new javax.swing.JList<>();
        panelSur = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        filler1 = new javax.swing.Box.Filler(new java.awt.Dimension(11, 0), new java.awt.Dimension(200, 0), new java.awt.Dimension(11, 32767));
        lblClub = new javax.swing.JLabel();
        pestanas = new javax.swing.JTabbedPane();
        pestanaPersonaje = new javax.swing.JSplitPane();
        jSplitPane1 = new javax.swing.JSplitPane();
        jScrollPane2 = new javax.swing.JScrollPane();
        tablaPersonajes = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        botonAnadirPersonaje = new javax.swing.JButton();
        botonEditarPersonaje = new javax.swing.JButton();
        botonBorrarPersonaje = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        panelPersonaje = new javax.swing.JPanel();
        pestanaObjeto = new javax.swing.JSplitPane();
        jScrollPane4 = new javax.swing.JScrollPane();
        tablaObjetos = new javax.swing.JTable();
        jScrollPane5 = new javax.swing.JScrollPane();
        panelObjeto = new javax.swing.JPanel();
        jMenuBar2 = new javax.swing.JMenuBar();
        jMenu3 = new javax.swing.JMenu();
        jMenu4 = new javax.swing.JMenu();

        jList1.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane1.setViewportView(jList1);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(51, 51, 51));

        panelSur.setMaximumSize(new java.awt.Dimension(40, 40));
        panelSur.setPreferredSize(new java.awt.Dimension(60, 30));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTitulo.setText("HERO FORGE");
        panelSur.add(lblTitulo);
        panelSur.add(filler1);

        lblClub.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblClub.setText("La Taberna del Dado");
        panelSur.add(lblClub);

        getContentPane().add(panelSur, java.awt.BorderLayout.PAGE_END);

        pestanaPersonaje.setResizeWeight(0.5);

        jScrollPane2.setMinimumSize(new java.awt.Dimension(200, 200));

        tablaPersonajes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {},
                {},
                {},
                {}
            },
            new String [] {

            }
        ));
        jScrollPane2.setViewportView(tablaPersonajes);

        jSplitPane1.setRightComponent(jScrollPane2);

        jPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 5, 5, 0));
        jPanel2.setAlignmentY(0.0F);
        jPanel2.setAutoscrolls(true);
        jPanel2.setMaximumSize(new java.awt.Dimension(30, 69));
        jPanel2.setMinimumSize(new java.awt.Dimension(30, 69));
        jPanel2.setPreferredSize(new java.awt.Dimension(20, 427));
        jPanel2.setLayout(new java.awt.GridLayout(3, 1, 5, 0));

        botonAnadirPersonaje.setText("+");
        botonAnadirPersonaje.setPreferredSize(new java.awt.Dimension(30, 30));
        botonAnadirPersonaje.addActionListener(this::botonAnadirPersonajeActionPerformed);
        jPanel2.add(botonAnadirPersonaje);

        botonEditarPersonaje.setText("+");
        botonEditarPersonaje.setPreferredSize(new java.awt.Dimension(30, 30));
        botonEditarPersonaje.addActionListener(this::botonEditarPersonajeActionPerformed);
        jPanel2.add(botonEditarPersonaje);

        botonBorrarPersonaje.setText("+");
        botonBorrarPersonaje.setMargin(new java.awt.Insets(0, 0, 0, 0));
        botonBorrarPersonaje.setMaximumSize(new java.awt.Dimension(30, 30));
        botonBorrarPersonaje.setMinimumSize(new java.awt.Dimension(30, 30));
        botonBorrarPersonaje.setPreferredSize(new java.awt.Dimension(30, 30));
        botonBorrarPersonaje.addActionListener(this::botonBorrarPersonajeActionPerformed);
        jPanel2.add(botonBorrarPersonaje);

        jSplitPane1.setLeftComponent(jPanel2);

        pestanaPersonaje.setLeftComponent(jSplitPane1);

        jScrollPane3.setMinimumSize(new java.awt.Dimension(200, 200));
        jScrollPane3.setViewportView(panelPersonaje);

        pestanaPersonaje.setRightComponent(jScrollPane3);

        pestanas.addTab("Personajes", pestanaPersonaje);

        jScrollPane4.setMinimumSize(new java.awt.Dimension(200, 200));

        tablaObjetos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane4.setViewportView(tablaObjetos);

        pestanaObjeto.setLeftComponent(jScrollPane4);

        jScrollPane5.setMinimumSize(new java.awt.Dimension(200, 200));

        javax.swing.GroupLayout panelObjetoLayout = new javax.swing.GroupLayout(panelObjeto);
        panelObjeto.setLayout(panelObjetoLayout);
        panelObjetoLayout.setHorizontalGroup(
            panelObjetoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 656, Short.MAX_VALUE)
        );
        panelObjetoLayout.setVerticalGroup(
            panelObjetoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 738, Short.MAX_VALUE)
        );

        jScrollPane5.setViewportView(panelObjeto);

        pestanaObjeto.setRightComponent(jScrollPane5);

        pestanas.addTab("Objetos", pestanaObjeto);

        getContentPane().add(pestanas, java.awt.BorderLayout.CENTER);
        pestanas.getAccessibleContext().setAccessibleName("Pestanas");
        pestanas.getAccessibleContext().setAccessibleDescription("");

        jMenu3.setText("File");
        jMenuBar2.add(jMenu3);

        jMenu4.setText("Edit");
        jMenuBar2.add(jMenu4);

        setJMenuBar(jMenuBar2);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void botonAnadirPersonajeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonAnadirPersonajeActionPerformed
        accionNuevo();
    }//GEN-LAST:event_botonAnadirPersonajeActionPerformed

    private void botonEditarPersonajeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonEditarPersonajeActionPerformed
        editarSeleccion();

    }//GEN-LAST:event_botonEditarPersonajeActionPerformed

    private void botonBorrarPersonajeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonBorrarPersonajeActionPerformed
        eliminarSeleccion();
    }//GEN-LAST:event_botonBorrarPersonajeActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
    private void configurarBotonesPersonaje() {
    
    jPanel2.removeAll();
    jPanel2.setLayout(new BoxLayout(jPanel2, BoxLayout.Y_AXIS));
    jPanel2.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    jPanel2.setPreferredSize(null);
    jPanel2.setMinimumSize(null);
    jPanel2.setMaximumSize(null);

    
    estilizarBoton(botonAnadirPersonaje, "addIcon24.png",        "Añadir personaje");
    estilizarBoton(botonEditarPersonaje, "editIcon24.png",   "Editar personaje");  
    estilizarBoton(botonBorrarPersonaje, "deleteIcon24.png",   "Borrar personaje");  

    
    jPanel2.add(botonAnadirPersonaje);
    jPanel2.add(Box.createVerticalStrut(5));
    jPanel2.add(botonEditarPersonaje);
    jPanel2.add(Box.createVerticalStrut(5));
    jPanel2.add(botonBorrarPersonaje);
    jPanel2.add(Box.createVerticalGlue()); 

    
    jSplitPane1.setDividerLocation(TAM_BOTON + 10);
    jSplitPane1.setResizeWeight(0.0);   
    jSplitPane1.setDividerSize(0);      
    jSplitPane1.setEnabled(false);      
}

private static final String RUTA_ICONOS = "/es/izquierdofp/heroforge/recursos/";

private void estilizarBoton(JButton boton, String archivoIcono, String tooltip) {
    Dimension d = new Dimension(TAM_BOTON, TAM_BOTON);

    java.net.URL url = getClass().getResource(RUTA_ICONOS + archivoIcono);
    if (url != null) {
        boton.setText("");
        boton.setIcon(new ImageIcon(url));
    } else {
        logger.warning("No se encuentra el icono: " + RUTA_ICONOS + archivoIcono);
        boton.setText(tooltip.substring(0, 1)); // letra de reserva
    }

    boton.setToolTipText(tooltip);
    boton.setMargin(new Insets(0, 0, 0, 0));
    boton.setFocusPainted(false);
    boton.setPreferredSize(d);
    boton.setMinimumSize(d);
    boton.setMaximumSize(d);
    boton.setAlignmentX(Component.CENTER_ALIGNMENT);
}

private void configurarMenuContextual() {
    menuContextual.add(crearItem("Editar", e -> editarSeleccion(), null));
    menuContextual.add(crearItem("Eliminar", e -> eliminarSeleccion(), null));

    MouseAdapter detector = new MouseAdapter() {
        @Override
        public void mousePressed(MouseEvent e) {
            mostrarMenu(e);
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            mostrarMenu(e); // en algunos sistemas el popup se dispara al soltar
        }

        private void mostrarMenu(MouseEvent e) {
            if (!e.isPopupTrigger()) {
                return;
            }
            JTable tabla = (JTable) e.getComponent();
            int fila = tabla.rowAtPoint(e.getPoint());
            if (fila == -1) {
                tabla.clearSelection();
                return;
            }
            tabla.setRowSelectionInterval(fila, fila); // la fila pulsada pasa a ser la seleccionada
            menuContextual.show(tabla, e.getX(), e.getY());
        }
    };

    tablaPersonajes.addMouseListener(detector);
    tablaObjetos.addMouseListener(detector);
    tablaHabilidades.addMouseListener(detector);
}





    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton botonAnadirPersonaje;
    private javax.swing.JButton botonBorrarPersonaje;
    private javax.swing.JButton botonEditarPersonaje;
    private javax.swing.Box.Filler filler1;
    private javax.swing.JList<String> jList1;
    private javax.swing.JMenu jMenu3;
    private javax.swing.JMenu jMenu4;
    private javax.swing.JMenuBar jMenuBar2;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JSplitPane jSplitPane1;
    private javax.swing.JLabel lblClub;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel panelObjeto;
    private javax.swing.JPanel panelPersonaje;
    private javax.swing.JPanel panelSur;
    private javax.swing.JSplitPane pestanaObjeto;
    private javax.swing.JSplitPane pestanaPersonaje;
    private javax.swing.JTabbedPane pestanas;
    private javax.swing.JTable tablaObjetos;
    private javax.swing.JTable tablaPersonajes;
    // End of variables declaration//GEN-END:variables
}
