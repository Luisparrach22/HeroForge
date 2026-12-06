package es.izquierdofp.heroforge.vista;

import es.izquierdofp.heroforge.dao.ObjetoDAO;
import es.izquierdofp.heroforge.dao.RarezaDAO;
import es.izquierdofp.heroforge.modelo.Objeto;
import es.izquierdofp.heroforge.modelo.Rareza;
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
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

public class DialogoObjeto extends JDialog {

    private static final String[] TIPOS = {"Arma", "Armadura", "Poción", "Amuleto"};

    private ObjetoDAO objetoDAO = new ObjetoDAO();
    private Objeto objeto; // null si es un objeto nuevo
    private boolean guardado = false;

    private JTextField txtNombre;
    private JComboBox<String> cmbTipo;
    private JComboBox<Rareza> cmbRareza;
    private JTextField txtPeso;
    private JSpinner spnBonusFuerza;
    private JSpinner spnBonusAgilidad;
    private JSpinner spnBonusInteligencia;
    private JLabel lblError;

    public DialogoObjeto(Window padre, Objeto objeto) {
        super(padre, ModalityType.APPLICATION_MODAL);
        this.objeto = objeto;
        if (objeto == null) {
            setTitle("Nuevo objeto");
        } else {
            setTitle("Editar objeto");
        }
        initComponentes();
        if (objeto != null) {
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
        cmbTipo = new JComboBox<>(TIPOS);

        cmbRareza = new JComboBox<>();
        for (Rareza r : new RarezaDAO().listar()) {
            cmbRareza.addItem(r);
        }

        txtPeso = new JTextField("1");
        spnBonusFuerza = new JSpinner(new SpinnerNumberModel(0, -10, 10, 1));
        spnBonusAgilidad = new JSpinner(new SpinnerNumberModel(0, -10, 10, 1));
        spnBonusInteligencia = new JSpinner(new SpinnerNumberModel(0, -10, 10, 1));

        JPanel panelDatos = new JPanel(new GridLayout(0, 2, 5, 5));
        panelDatos.add(new JLabel("Nombre:"));
        panelDatos.add(txtNombre);
        panelDatos.add(new JLabel("Tipo:"));
        panelDatos.add(cmbTipo);
        panelDatos.add(new JLabel("Rareza:"));
        panelDatos.add(cmbRareza);
        panelDatos.add(new JLabel("Peso (kg):"));
        panelDatos.add(txtPeso);
        panelDatos.add(new JLabel("Bonus fuerza:"));
        panelDatos.add(spnBonusFuerza);
        panelDatos.add(new JLabel("Bonus agilidad:"));
        panelDatos.add(spnBonusAgilidad);
        panelDatos.add(new JLabel("Bonus inteligencia:"));
        panelDatos.add(spnBonusInteligencia);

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
        contenido.add(panelSur, BorderLayout.SOUTH);
        setContentPane(contenido);
    }

    private void cargarDatos() {
        txtNombre.setText(objeto.getNombre());
        cmbTipo.setSelectedItem(objeto.getTipo());
        for (int i = 0; i < cmbRareza.getItemCount(); i++) {
            if (cmbRareza.getItemAt(i).getId() == objeto.getRarezaId()) {
                cmbRareza.setSelectedIndex(i);
            }
        }
        txtPeso.setText(String.valueOf(objeto.getPeso()));
        spnBonusFuerza.setValue(objeto.getBonusFuerza());
        spnBonusAgilidad.setValue(objeto.getBonusAgilidad());
        spnBonusInteligencia.setValue(objeto.getBonusInteligencia());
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
        if (objetoDAO.existeNombre(nombre, getIdObjeto())) {
            return mostrarError(txtNombre, "Ya hay un objeto con ese nombre");
        }
        if (cmbRareza.getSelectedItem() == null) {
            return mostrarError(cmbRareza, "Tienes que elegir una rareza");
        }

        if (txtPeso.getText().trim().isEmpty()) {
            return mostrarError(txtPeso, "El peso es obligatorio");
        }
        double peso;
        try {
            peso = leerPeso();
        } catch (NumberFormatException ex) {
            return mostrarError(txtPeso, "El peso tiene que ser un número");
        }
        if (peso < 0) {
            return mostrarError(txtPeso, "El peso no puede ser negativo");
        }
        return true;
    }

    private double leerPeso() {
        return Double.parseDouble(txtPeso.getText().trim().replace(',', '.'));
    }

    private boolean mostrarError(JComponent campo, String mensaje) {
        campo.putClientProperty("JComponent.outline", "error");
        campo.requestFocus();
        lblError.setText(mensaje);
        return false;
    }

    private void limpiarErrores() {
        txtNombre.putClientProperty("JComponent.outline", null);
        cmbRareza.putClientProperty("JComponent.outline", null);
        txtPeso.putClientProperty("JComponent.outline", null);
        lblError.setText(" ");
    }

    private void guardar() {
        if (!validarDatos()) {
            return;
        }

        Objeto o = new Objeto();
        o.setId(getIdObjeto());
        o.setNombre(txtNombre.getText().trim());
        o.setTipo((String) cmbTipo.getSelectedItem());
        o.setRarezaId(((Rareza) cmbRareza.getSelectedItem()).getId());
        o.setPeso(leerPeso());
        o.setBonusFuerza((Integer) spnBonusFuerza.getValue());
        o.setBonusAgilidad((Integer) spnBonusAgilidad.getValue());
        o.setBonusInteligencia((Integer) spnBonusInteligencia.getValue());

        boolean ok;
        if (objeto == null) {
            ok = objetoDAO.insertar(o) > 0;
        } else {
            ok = objetoDAO.actualizar(o);
        }

        if (ok) {
            guardado = true;
            dispose();
        } else {
            Mensajes.error(this, "No se ha podido guardar el objeto");
        }
    }

    private int getIdObjeto() {
        if (objeto == null) {
            return 0;
        }
        return objeto.getId();
    }
}
