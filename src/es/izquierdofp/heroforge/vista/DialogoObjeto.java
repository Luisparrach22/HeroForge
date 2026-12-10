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
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

public class DialogoObjeto extends JDialog {

    private ObjetoDAO objetoDAO = new ObjetoDAO();
    private Objeto objeto; // si es null es nuevo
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

    // si devuelve true hay que recargar las tablas
    public boolean isGuardado() {
        return guardado;
    }

    private void initComponentes() {
        txtNombre = new JTextField(15);

        String[] tipos = {"Arma", "Armadura", "Poción", "Amuleto"};
        cmbTipo = new JComboBox<>(tipos);

        cmbRareza = new JComboBox<>();
        RarezaDAO rarezaDAO = new RarezaDAO();
        for (Rareza r : rarezaDAO.listar()) {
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
        panel.add(panelSur, BorderLayout.SOUTH);
        setContentPane(panel);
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

    private void guardar() {
        lblError.setText(" ");

        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            lblError.setText("El nombre es obligatorio");
            txtNombre.requestFocus();
            return;
        }
        if (cmbRareza.getSelectedItem() == null) {
            lblError.setText("Tienes que elegir una rareza");
            return;
        }

        double peso;
        try {
            peso = Double.parseDouble(txtPeso.getText().trim());
        } catch (NumberFormatException ex) {
            lblError.setText("El peso tiene que ser un número");
            txtPeso.requestFocus();
            return;
        }
        if (peso < 0) {
            lblError.setText("El peso no puede ser negativo");
            txtPeso.requestFocus();
            return;
        }
        Rareza rareza = (Rareza) cmbRareza.getSelectedItem();

        Objeto o = new Objeto();
        if (objeto != null) {
            o.setId(objeto.getId());
        }
        o.setNombre(nombre);
        o.setTipo((String) cmbTipo.getSelectedItem());
        o.setRarezaId(rareza.getId());
        o.setPeso(peso);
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
}
