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
import javax.swing.JComponent;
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

    private static final int TAM_IMAGEN = 128;

    private PersonajeDAO personajeDAO = new PersonajeDAO();
    private Personaje personaje; // null si es un personaje nuevo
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

    public boolean isGuardado() {
        return guardado; // B2: si es true hay que recargar las tablas
    }

    private void initComponentes() {
        txtNombre = new JTextField(15);

        // las clases se cargan cada vez que se abre el dialogo,
        // asi salen las que se hayan añadido en Catalogos
        cmbClase = new JComboBox<>();
        for (Clase c : new ClaseDAO().listar()) {
            cmbClase.addItem(c);
        }

        spnNivel = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));

        lblFuerza = new JLabel();
        lblAgilidad = new JLabel();
        lblInteligencia = new JLabel();
        sldFuerza = crearSlider(lblFuerza, "Fuerza");
        sldAgilidad = crearSlider(lblAgilidad, "Agilidad");
        sldInteligencia = crearSlider(lblInteligencia, "Inteligencia");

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
        lblImagen.setPreferredSize(new Dimension(TAM_IMAGEN, TAM_IMAGEN));
        lblImagen.setBorder(BorderFactory.createEtchedBorder());

        JButton btnElegirImagen = new JButton("Elegir imagen...");
        btnElegirImagen.addActionListener(e -> elegirImagen());

        JPanel panelImagen = new JPanel(new BorderLayout(5, 5));
        panelImagen.add(lblImagen, BorderLayout.CENTER);
        panelImagen.add(btnElegirImagen, BorderLayout.SOUTH);

        lblError = new JLabel(" ");
        lblError.setForeground(Color.RED);

        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.addActionListener(e -> guardar());
        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnGuardar);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);

        JPanel panelSur = new JPanel(new BorderLayout());
        panelSur.add(lblError, BorderLayout.NORTH);
        panelSur.add(panelBotones, BorderLayout.SOUTH);

        JPanel contenido = new JPanel(new BorderLayout(10, 10));
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contenido.add(panelDatos, BorderLayout.CENTER);
        contenido.add(panelImagen, BorderLayout.EAST);
        contenido.add(panelSur, BorderLayout.SOUTH);
        setContentPane(contenido);
    }

    private JSlider crearSlider(JLabel etiqueta, String texto) {
        JSlider slider = new JSlider(1, 20, 10);
        slider.setMajorTickSpacing(5);
        slider.setMinorTickSpacing(1);
        slider.setPaintTicks(true);
        etiqueta.setText(texto + ": " + slider.getValue());
        slider.addChangeListener(e -> etiqueta.setText(texto + ": " + slider.getValue()));
        return slider;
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
        if (rutaAvatar != null && !rutaAvatar.isEmpty()) {
            mostrarImagen(rutaAvatar);
        }
    }

    private void elegirImagen() {
        JFileChooser selector = new JFileChooser();
        selector.setAcceptAllFileFilterUsed(false);
        selector.setFileFilter(new FileNameExtensionFilter("Imágenes (png, jpg, gif)", "png", "jpg", "jpeg", "gif"));
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File archivo = selector.getSelectedFile();
            if (mostrarImagen(archivo.getAbsolutePath())) {
                rutaAvatar = archivo.getAbsolutePath();
            } else {
                Mensajes.error(this, "No se ha podido abrir la imagen");
            }
        }
    }

    private boolean mostrarImagen(String ruta) {
        ImageIcon icono = new ImageIcon(ruta);
        int ancho = icono.getIconWidth();
        int alto = icono.getIconHeight();
        if (ancho <= 0 || alto <= 0) {
            lblImagen.setIcon(null);
            lblImagen.setText("No se encuentra");
            return false;
        }
        // la escalo para que quepa en el cuadro sin que se deforme
        double escala = Math.min((double) TAM_IMAGEN / ancho, (double) TAM_IMAGEN / alto);
        Image imagen = icono.getImage().getScaledInstance((int) (ancho * escala), (int) (alto * escala), Image.SCALE_SMOOTH);
        lblImagen.setIcon(new ImageIcon(imagen));
        lblImagen.setText("");
        return true;
    }

    private boolean validarDatos() {
        limpiarErrores();

        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            return mostrarError(txtNombre, "El nombre es obligatorio");
        }
        if (!nombre.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ' -]+")) {
            return mostrarError(txtNombre, "El nombre solo puede tener letras, espacios, guiones y apóstrofes");
        }
        if (personajeDAO.existeNombre(nombre, getIdPersonaje())) {
            return mostrarError(txtNombre, "Ya hay un personaje con ese nombre");
        }
        if (cmbClase.getSelectedItem() == null) {
            return mostrarError(cmbClase, "Tienes que elegir una clase");
        }
        return true;
    }

    private boolean mostrarError(JComponent campo, String mensaje) {
        campo.putClientProperty("JComponent.outline", "error");
        campo.requestFocus();
        lblError.setText(mensaje);
        return false;
    }

    private void limpiarErrores() {
        txtNombre.putClientProperty("JComponent.outline", null);
        cmbClase.putClientProperty("JComponent.outline", null);
        lblError.setText(" ");
    }

    private void guardar() {
        if (!validarDatos()) {
            return;
        }

        Personaje p = new Personaje();
        p.setId(getIdPersonaje());
        p.setNombre(txtNombre.getText().trim());
        p.setClaseId(((Clase) cmbClase.getSelectedItem()).getId());
        p.setNivel((Integer) spnNivel.getValue());
        p.setFuerza(sldFuerza.getValue());
        p.setAgilidad(sldAgilidad.getValue());
        p.setInteligencia(sldInteligencia.getValue());
        p.setAvatar(rutaAvatar);

        // al editar, bajar la fuerza o el nivel puede romper las reglas del peso o de las habilidades
        String problema = personajeDAO.validar(p);
        if (problema != null) {
            Mensajes.aviso(this, problema);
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

    private int getIdPersonaje() {
        if (personaje == null) {
            return 0;
        }
        return personaje.getId();
    }
}
