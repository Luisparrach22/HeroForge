package es.izquierdofp.heroforge.vista;

import es.izquierdofp.heroforge.dao.ClaseDAO;
import es.izquierdofp.heroforge.dao.PersonajeDAO;
import es.izquierdofp.heroforge.modelo.Clase;
import es.izquierdofp.heroforge.modelo.Personaje;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Window;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

public class DialogoPersonaje extends JDialog {

    private PersonajeDAO personajeDAO = new PersonajeDAO();
    private Personaje personaje; // si es null es nuevo
    private boolean guardado = false;

    private JTextField txtNombre;
    private JComboBox<Clase> cmbClase;
    private JSpinner spnNivel;
    private JSlider sldFuerza;
    private JSlider sldAgilidad;
    private JSlider sldInteligencia;
    private JLabel lblFuerza;
    private JLabel lblAgilidad;
    private JLabel lblInteligencia;
    private JLabel lblImagen;
    private JLabel lblError;

    private String rutaAvatar;

    public DialogoPersonaje(Window padre, Personaje personaje) {
        super(padre, ModalityType.APPLICATION_MODAL);
        this.personaje = personaje;

        if (personaje == null) {
            setTitle("Nuevo personaje");
        } else {
            setTitle("Editar personaje");
        }

        initComponentes();

        if (personaje != null) {
            cargarDatos();
        }

        pack();
        setLocationRelativeTo(padre);
    }

    // si devuelve true hay que recargar las tablas
    public boolean isGuardado() {
        return guardado;
    }

    private void initComponentes() {
        txtNombre = new JTextField(15);

        // cargo las clases cada vez que se abre para que salgan las nuevas de Catalogos
        cmbClase = new JComboBox<>();
        ClaseDAO claseDAO = new ClaseDAO();
        for (Clase c : claseDAO.listar()) {
            cmbClase.addItem(c);
        }

        spnNivel = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));

        lblFuerza = new JLabel("Fuerza: 10");
        lblAgilidad = new JLabel("Agilidad: 10");
        lblInteligencia = new JLabel("Inteligencia: 10");

        sldFuerza = new JSlider(1, 20, 10);
        sldFuerza.setMajorTickSpacing(5);
        sldFuerza.setMinorTickSpacing(1);
        sldFuerza.setPaintTicks(true);
        sldFuerza.addChangeListener(e -> lblFuerza.setText("Fuerza: " + sldFuerza.getValue()));

        sldAgilidad = new JSlider(1, 20, 10);
        sldAgilidad.setMajorTickSpacing(5);
        sldAgilidad.setMinorTickSpacing(1);
        sldAgilidad.setPaintTicks(true);
        sldAgilidad.addChangeListener(e -> lblAgilidad.setText("Agilidad: " + sldAgilidad.getValue()));

        sldInteligencia = new JSlider(1, 20, 10);
        sldInteligencia.setMajorTickSpacing(5);
        sldInteligencia.setMinorTickSpacing(1);
        sldInteligencia.setPaintTicks(true);
        sldInteligencia.addChangeListener(e -> lblInteligencia.setText("Inteligencia: " + sldInteligencia.getValue()));

        JPanel panelDatos = new JPanel(new GridLayout(0, 2, 5, 5));
        panelDatos.add(new JLabel("Nombre:"));
        panelDatos.add(txtNombre);
        panelDatos.add(new JLabel("Clase:"));
        panelDatos.add(cmbClase);
        panelDatos.add(new JLabel("Nivel:"));
        panelDatos.add(spnNivel);
        panelDatos.add(lblFuerza);
        panelDatos.add(sldFuerza);
        panelDatos.add(lblAgilidad);
        panelDatos.add(sldAgilidad);
        panelDatos.add(lblInteligencia);
        panelDatos.add(sldInteligencia);

        lblImagen = new JLabel("Sin imagen", SwingConstants.CENTER);
        lblImagen.setPreferredSize(new Dimension(128, 128));
        lblImagen.setBorder(BorderFactory.createEtchedBorder());

        JButton btnImagen = new JButton("Elegir imagen...");
        btnImagen.addActionListener(e -> elegirImagen());

        JPanel panelImagen = new JPanel(new BorderLayout(5, 5));
        panelImagen.add(lblImagen, BorderLayout.CENTER);
        panelImagen.add(btnImagen, BorderLayout.SOUTH);

        lblError = new JLabel(" ");
        lblError.setForeground(Color.RED);

        JButton btnGuardar = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");
        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnGuardar);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);

        JPanel panelSur = new JPanel(new BorderLayout());
        panelSur.add(lblError, BorderLayout.NORTH);
        panelSur.add(panelBotones, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(panelDatos, BorderLayout.CENTER);
        panel.add(panelImagen, BorderLayout.EAST);
        panel.add(panelSur, BorderLayout.SOUTH);
        setContentPane(panel);
    }

    private void cargarDatos() {
        txtNombre.setText(personaje.getNombre());
        for (int i = 0; i < cmbClase.getItemCount(); i++) {
            if (cmbClase.getItemAt(i).getId() == personaje.getClaseId()) {
                cmbClase.setSelectedIndex(i);
            }
        }
        spnNivel.setValue(personaje.getNivel());
        sldFuerza.setValue(personaje.getFuerza());
        sldAgilidad.setValue(personaje.getAgilidad());
        sldInteligencia.setValue(personaje.getInteligencia());

        rutaAvatar = personaje.getAvatar();
        if (rutaAvatar != null) {
            mostrarImagen(rutaAvatar);
        }
    }

    private void elegirImagen() {
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new FileNameExtensionFilter("Imágenes", "png", "jpg", "jpeg", "gif"));

        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File archivo = selector.getSelectedFile();
            rutaAvatar = archivo.getAbsolutePath();
            mostrarImagen(rutaAvatar);
        }
    }

    private void mostrarImagen(String ruta) {
        ImageIcon icono = new ImageIcon(ruta);
        Image imagen = icono.getImage().getScaledInstance(128, 128, Image.SCALE_SMOOTH);
        lblImagen.setIcon(new ImageIcon(imagen));
        lblImagen.setText("");
    }

    private void guardar() {
        lblError.setText(" ");

        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            lblError.setText("El nombre es obligatorio");
            txtNombre.requestFocus();
            return;
        }
        if (cmbClase.getSelectedItem() == null) {
            lblError.setText("Tienes que elegir una clase");
            return;
        }

        Clase clase = (Clase) cmbClase.getSelectedItem();

        Personaje p = new Personaje();
        if (personaje != null) {
            p.setId(personaje.getId());
        }
        p.setNombre(nombre);
        p.setClaseId(clase.getId());
        p.setNivel((Integer) spnNivel.getValue());
        p.setFuerza(sldFuerza.getValue());
        p.setAgilidad(sldAgilidad.getValue());
        p.setInteligencia(sldInteligencia.getValue());
        p.setAvatar(rutaAvatar);

        // si se baja la fuerza o el nivel puede que ya no cumpla las reglas
        String error = personajeDAO.validar(p);
        if (error != null) {
            Mensajes.aviso(this, error);
            return;
        }

        boolean ok;
        if (personaje == null) {
            ok = personajeDAO.insertar(p) > 0;
        } else {
            ok = personajeDAO.actualizar(p);
        }

        if (ok) {
            guardado = true;
            dispose();
        } else {
            Mensajes.error(this, "No se ha podido guardar el personaje");
        }
    }
}
