package es.izquierdofp.heroforge.vista;

import es.izquierdofp.heroforge.dao.ClaseDAO;
import es.izquierdofp.heroforge.dao.RarezaDAO;
import es.izquierdofp.heroforge.modelo.Clase;
import es.izquierdofp.heroforge.modelo.Rareza;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

public class DialogoCatalogos extends JDialog {

    private ClaseDAO claseDAO = new ClaseDAO();
    private RarezaDAO rarezaDAO = new RarezaDAO();
    private boolean modificado = false;

    private DefaultListModel<Clase> modeloClases = new DefaultListModel<>();
    private DefaultListModel<Rareza> modeloRarezas = new DefaultListModel<>();
    private JList<Clase> listaClases = new JList<>(modeloClases);
    private JList<Rareza> listaRarezas = new JList<>(modeloRarezas);

    public DialogoCatalogos(Window padre) {
        super(padre, "Catálogos", ModalityType.APPLICATION_MODAL);
        initComponentes();
        cargarClases();
        cargarRarezas();
        setSize(520, 350);
        setLocationRelativeTo(padre);
    }

    // si devuelve true hay que recargar las tablas porque salen los nombres
    public boolean isModificado() {
        return modificado;
    }

    private void initComponentes() {
        listaClases.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaRarezas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // botones de clases
        JButton btnAnadirClase = new JButton("Añadir");
        JButton btnRenombrarClase = new JButton("Renombrar");
        JButton btnBorrarClase = new JButton("Borrar");
        btnAnadirClase.addActionListener(e -> anadirClase());
        btnRenombrarClase.addActionListener(e -> renombrarClase());
        btnBorrarClase.addActionListener(e -> borrarClase());

        JPanel botonesClases = new JPanel(new GridLayout(1, 3, 5, 5));
        botonesClases.add(btnAnadirClase);
        botonesClases.add(btnRenombrarClase);
        botonesClases.add(btnBorrarClase);

        // botones de rarezas
        JButton btnAnadirRareza = new JButton("Añadir");
        JButton btnRenombrarRareza = new JButton("Renombrar");
        JButton btnBorrarRareza = new JButton("Borrar");
        btnAnadirRareza.addActionListener(e -> anadirRareza());
        btnRenombrarRareza.addActionListener(e -> renombrarRareza());
        btnBorrarRareza.addActionListener(e -> borrarRareza());

        JPanel botonesRarezas = new JPanel(new GridLayout(1, 3, 5, 5));
        botonesRarezas.add(btnAnadirRareza);
        botonesRarezas.add(btnRenombrarRareza);
        botonesRarezas.add(btnBorrarRareza);

        JPanel panelClases = new JPanel(new BorderLayout(5, 5));
        panelClases.setBorder(BorderFactory.createTitledBorder("Clases"));
        panelClases.add(new JScrollPane(listaClases), BorderLayout.CENTER);
        panelClases.add(botonesClases, BorderLayout.SOUTH);

        JPanel panelRarezas = new JPanel(new BorderLayout(5, 5));
        panelRarezas.setBorder(BorderFactory.createTitledBorder("Rarezas"));
        panelRarezas.add(new JScrollPane(listaRarezas), BorderLayout.CENTER);
        panelRarezas.add(botonesRarezas, BorderLayout.SOUTH);

        JPanel panelListas = new JPanel(new GridLayout(1, 2, 10, 10));
        panelListas.add(panelClases);
        panelListas.add(panelRarezas);

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotones.add(btnCerrar);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(panelListas, BorderLayout.CENTER);
        panel.add(panelBotones, BorderLayout.SOUTH);
        setContentPane(panel);
    }

    private void cargarClases() {
        modeloClases.clear();
        for (Clase c : claseDAO.listar()) {
            modeloClases.addElement(c);
        }
    }

    private void cargarRarezas() {
        modeloRarezas.clear();
        for (Rareza r : rarezaDAO.listar()) {
            modeloRarezas.addElement(r);
        }
    }

    // pide un nombre con un JOptionPane, devuelve null si cancela o lo deja vacio
    private String pedirNombre(String mensaje, String valor) {
        String nombre = (String) JOptionPane.showInputDialog(this, mensaje, "Catálogos",
                JOptionPane.PLAIN_MESSAGE, null, null, valor);
        if (nombre == null || nombre.trim().isEmpty()) {
            return null;
        }
        return nombre.trim();
    }

    // clases

    private void anadirClase() {
        String nombre = pedirNombre("Nombre de la nueva clase:", "");
        if (nombre == null) {
            return;
        }
        if (claseDAO.insertar(new Clase(0, nombre)) > 0) {
            modificado = true;
        }
        cargarClases();
    }

    private void renombrarClase() {
        Clase clase = listaClases.getSelectedValue();
        if (clase == null) {
            Mensajes.aviso(this, "Selecciona una clase de la lista");
            return;
        }
        String nombre = pedirNombre("Nuevo nombre para " + clase.getNombre() + ":", clase.getNombre());
        if (nombre == null) {
            return;
        }
        if (claseDAO.actualizar(new Clase(clase.getId(), nombre))) {
            modificado = true;
        }
        cargarClases();
    }

    private void borrarClase() {
        Clase clase = listaClases.getSelectedValue();
        if (clase == null) {
            Mensajes.aviso(this, "Selecciona una clase de la lista");
            return;
        }
        int usos = claseDAO.contarUsos(clase.getId());
        if (usos > 0) {
            Mensajes.aviso(this, "No se puede borrar " + clase.getNombre() + " porque la usan " + usos + " personajes");
            return;
        }
        if (Mensajes.confirmarBorrado(this, "la clase " + clase.getNombre())) {
            if (claseDAO.eliminar(clase.getId())) {
                modificado = true;
            }
            cargarClases();
        }
    }

    // rarezas

    private void anadirRareza() {
        String nombre = pedirNombre("Nombre de la nueva rareza:", "");
        if (nombre == null) {
            return;
        }
        if (rarezaDAO.insertar(new Rareza(0, nombre)) > 0) {
            modificado = true;
        }
        cargarRarezas();
    }

    private void renombrarRareza() {
        Rareza rareza = listaRarezas.getSelectedValue();
        if (rareza == null) {
            Mensajes.aviso(this, "Selecciona una rareza de la lista");
            return;
        }
        String nombre = pedirNombre("Nuevo nombre para " + rareza.getNombre() + ":", rareza.getNombre());
        if (nombre == null) {
            return;
        }
        if (rarezaDAO.actualizar(new Rareza(rareza.getId(), nombre))) {
            modificado = true;
        }
        cargarRarezas();
    }

    private void borrarRareza() {
        Rareza rareza = listaRarezas.getSelectedValue();
        if (rareza == null) {
            Mensajes.aviso(this, "Selecciona una rareza de la lista");
            return;
        }
        int usos = rarezaDAO.contarUsos(rareza.getId());
        if (usos > 0) {
            Mensajes.aviso(this, "No se puede borrar " + rareza.getNombre() + " porque la usan " + usos + " objetos");
            return;
        }
        if (Mensajes.confirmarBorrado(this, "la rareza " + rareza.getNombre())) {
            if (rarezaDAO.eliminar(rareza.getId())) {
                modificado = true;
            }
            cargarRarezas();
        }
    }
}
