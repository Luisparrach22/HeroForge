package es.izquierdofp.heroforge.vista;

import es.izquierdofp.heroforge.dao.InventarioDAO;
import es.izquierdofp.heroforge.dao.ObjetoDAO;
import es.izquierdofp.heroforge.dao.PersonajeDAO;
import es.izquierdofp.heroforge.modelo.Inventario;
import es.izquierdofp.heroforge.modelo.Objeto;
import es.izquierdofp.heroforge.modelo.Personaje;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

public class DialogoInventario extends JDialog {

    private InventarioDAO inventarioDAO = new InventarioDAO();
    private Inventario inventario; // si es null es nuevo
    private boolean guardado = false;

    private JComboBox<Personaje> cmbPersonaje;
    private JComboBox<Objeto> cmbObjeto;
    private JSpinner spnCantidad;
    private JCheckBox chkEquipado;
    private JLabel lblError;

    public DialogoInventario(Window padre, Inventario inventario) {
        super(padre, ModalityType.APPLICATION_MODAL);
        this.inventario = inventario;

        if (inventario == null) {
            setTitle("Dar objeto a un personaje");
        } else {
            setTitle("Editar inventario");
        }

        initComponentes();

        if (inventario != null) {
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
        cmbPersonaje = new JComboBox<>();
        PersonajeDAO personajeDAO = new PersonajeDAO();
        for (Personaje p : personajeDAO.listar()) {
            cmbPersonaje.addItem(p);
        }

        cmbObjeto = new JComboBox<>();
        ObjetoDAO objetoDAO = new ObjetoDAO();
        for (Objeto o : objetoDAO.listar()) {
            cmbObjeto.addItem(o);
        }

        spnCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        chkEquipado = new JCheckBox("Equipado");

        JPanel panelDatos = new JPanel(new GridLayout(0, 2, 5, 5));
        panelDatos.add(new JLabel("Personaje:"));
        panelDatos.add(cmbPersonaje);
        panelDatos.add(new JLabel("Objeto:"));
        panelDatos.add(cmbObjeto);
        panelDatos.add(new JLabel("Cantidad:"));
        panelDatos.add(spnCantidad);
        panelDatos.add(new JLabel(""));
        panelDatos.add(chkEquipado);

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
        for (int i = 0; i < cmbPersonaje.getItemCount(); i++) {
            if (cmbPersonaje.getItemAt(i).getId() == inventario.getPersonajeId()) {
                cmbPersonaje.setSelectedIndex(i);
            }
        }
        for (int i = 0; i < cmbObjeto.getItemCount(); i++) {
            if (cmbObjeto.getItemAt(i).getId() == inventario.getObjetoId()) {
                cmbObjeto.setSelectedIndex(i);
            }
        }
        spnCantidad.setValue(inventario.getCantidad());
        chkEquipado.setSelected(inventario.isEquipado());
    }

    private void guardar() {
        lblError.setText(" ");

        if (cmbPersonaje.getSelectedItem() == null) {
            lblError.setText("Tienes que elegir un personaje");
            return;
        }
        if (cmbObjeto.getSelectedItem() == null) {
            lblError.setText("Tienes que elegir un objeto");
            return;
        }

        Personaje personaje = (Personaje) cmbPersonaje.getSelectedItem();
        Objeto objeto = (Objeto) cmbObjeto.getSelectedItem();

        Inventario inv = new Inventario();
        if (inventario != null) {
            inv.setId(inventario.getId());
        }
        inv.setPersonajeId(personaje.getId());
        inv.setObjetoId(objeto.getId());
        inv.setCantidad((Integer) spnCantidad.getValue());
        inv.setEquipado(chkEquipado.isSelected());

        // reglas del peso y del arma/armadura equipada
        String error = inventarioDAO.validar(inv);
        if (error != null) {
            Mensajes.aviso(this, error);
            return;
        }

        boolean ok;
        if (inventario == null) {
            ok = inventarioDAO.insertar(inv) > 0;
        } else {
            ok = inventarioDAO.actualizar(inv);
        }

        if (ok) {
            guardado = true;
            dispose();
        } else {
            Mensajes.error(this, "No se ha podido guardar");
        }
    }
}
