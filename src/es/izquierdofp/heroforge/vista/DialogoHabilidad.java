package es.izquierdofp.heroforge.vista;

import es.izquierdofp.heroforge.dao.HabilidadDAO;
import es.izquierdofp.heroforge.dao.PersonajeDAO;
import es.izquierdofp.heroforge.modelo.Habilidad;
import es.izquierdofp.heroforge.modelo.Personaje;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

public class DialogoHabilidad extends JDialog {

    private HabilidadDAO habilidadDAO = new HabilidadDAO();
    private Habilidad habilidad; // null si es una habilidad nueva
    private boolean guardado = false;

    private JComboBox<Personaje> cmbPersonaje;
    private JTextField txtNombre;
    private JSpinner spnNivel;
    private JTextArea txtDescripcion;
    private JLabel lblError;

    public DialogoHabilidad(Window padre, Habilidad habilidad) {
        super(padre, ModalityType.APPLICATION_MODAL);
        this.habilidad = habilidad;
        if (habilidad == null) {
            setTitle("Nueva habilidad");
        } else {
            setTitle("Editar habilidad");
        }
        initComponentes();
        if (habilidad != null) {
            cargarDatos();
        }
        pack();
        setLocationRelativeTo(padre);
    }

    public DialogoHabilidad(Window padre, int personajeId) {
        this(padre, null);
        for (int i = 0; i < cmbPersonaje.getItemCount(); i++) {
            if (cmbPersonaje.getItemAt(i).getId() == personajeId) {
                cmbPersonaje.setSelectedIndex(i);
            }
        }
    }

    public boolean isGuardado() {
        return guardado; // B2: si es true hay que recargar las tablas
    }

    private void initComponentes() {
        cmbPersonaje = new JComboBox<>();
        for (Personaje p : new PersonajeDAO().listar()) {
            cmbPersonaje.addItem(p);
        }
        txtNombre = new JTextField(15);
        spnNivel = new JSpinner(new SpinnerNumberModel(1, 1, 5, 1));
        txtDescripcion = new JTextArea(4, 15);
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);

        JPanel panelDatos = new JPanel(new GridLayout(0, 2, 5, 5));
        panelDatos.add(new JLabel("Personaje:"));
        panelDatos.add(cmbPersonaje);
        panelDatos.add(new JLabel("Nombre:"));
        panelDatos.add(txtNombre);
        panelDatos.add(new JLabel("Nivel (1-5):"));
        panelDatos.add(spnNivel);

        JPanel panelDescripcion = new JPanel(new BorderLayout(5, 5));
        panelDescripcion.add(new JLabel("Descripción:"), BorderLayout.NORTH);
        panelDescripcion.add(new JScrollPane(txtDescripcion), BorderLayout.CENTER);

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

        JPanel centro = new JPanel(new BorderLayout(5, 10));
        centro.add(panelDatos, BorderLayout.NORTH);
        centro.add(panelDescripcion, BorderLayout.CENTER);

        JPanel contenido = new JPanel(new BorderLayout(10, 10));
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contenido.add(centro, BorderLayout.CENTER);
        contenido.add(panelSur, BorderLayout.SOUTH);
        setContentPane(contenido);
    }

    private void cargarDatos() {
        for (int i = 0; i < cmbPersonaje.getItemCount(); i++) {
            if (cmbPersonaje.getItemAt(i).getId() == habilidad.getPersonajeId()) {
                cmbPersonaje.setSelectedIndex(i);
            }
        }
        txtNombre.setText(habilidad.getNombre());
        spnNivel.setValue(habilidad.getNivel());
        txtDescripcion.setText(habilidad.getDescripcion());
    }

    private boolean validarDatos() {
        cmbPersonaje.putClientProperty("JComponent.outline", null);
        txtNombre.putClientProperty("JComponent.outline", null);
        lblError.setText(" ");

        Personaje personaje = (Personaje) cmbPersonaje.getSelectedItem();
        if (personaje == null) {
            return mostrarError(cmbPersonaje, "Tienes que elegir un personaje");
        }
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            return mostrarError(txtNombre, "El nombre es obligatorio");
        }

        // las que ya tiene el personaje, sin contar la que se esta editando
        int otras = 0;
        for (Habilidad h : habilidadDAO.listarPorPersonaje(personaje.getId())) {
            if (h.getId() == getIdHabilidad()) {
                continue;
            }
            otras++;
            if (h.getNombre().equalsIgnoreCase(nombre)) {
                return mostrarError(txtNombre, personaje.getNombre() + " ya tiene una habilidad con ese nombre");
            }
        }
        if (otras + 1 > personaje.getNivel()) {
            return mostrarError(cmbPersonaje, personaje.getNombre() + " es de nivel " + personaje.getNivel()
                    + " y ya tiene " + otras + " habilidades: no puede tener más que su nivel");
        }
        return true;
    }

    private boolean mostrarError(JComponent campo, String mensaje) {
        campo.putClientProperty("JComponent.outline", "error");
        campo.requestFocus();
        lblError.setText(mensaje);
        return false;
    }

    private void guardar() {
        if (!validarDatos()) {
            return;
        }

        Habilidad h = new Habilidad();
        h.setId(getIdHabilidad());
        h.setPersonajeId(((Personaje) cmbPersonaje.getSelectedItem()).getId());
        h.setNombre(txtNombre.getText().trim());
        h.setNivel((Integer) spnNivel.getValue());
        h.setDescripcion(txtDescripcion.getText().trim());

        boolean ok;
        if (habilidad == null) {
            ok = habilidadDAO.insertar(h) > 0;
        } else {
            ok = habilidadDAO.actualizar(h);
        }

        if (ok) {
            guardado = true;
            dispose();
        } else {
            Mensajes.error(this, "No se ha podido guardar la habilidad");
        }
    }

    private int getIdHabilidad() {
        if (habilidad == null) {
            return 0;
        }
        return habilidad.getId();
    }
}
