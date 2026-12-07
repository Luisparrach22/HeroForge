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
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

public class DialogoInventario extends JDialog {

    private InventarioDAO inventarioDAO = new InventarioDAO();
    private Inventario inventario; // null si es una fila nueva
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

    public boolean isGuardado() {
        return guardado; // B2: si es true hay que recargar las tablas
    }

    private void initComponentes() {
        cmbPersonaje = new JComboBox<>();
        for (Personaje p : new PersonajeDAO().listar()) {
            cmbPersonaje.addItem(p);
        }
        cmbObjeto = new JComboBox<>();
        for (Objeto o : new ObjetoDAO().listar()) {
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

    private boolean validarDatos() {
        cmbPersonaje.putClientProperty("JComponent.outline", null);
        cmbObjeto.putClientProperty("JComponent.outline", null);
        lblError.setText(" ");

        if (cmbPersonaje.getSelectedItem() == null) {
            return mostrarError(cmbPersonaje, "Tienes que elegir un personaje");
        }
        if (cmbObjeto.getSelectedItem() == null) {
            return mostrarError(cmbObjeto, "Tienes que elegir un objeto");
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

        Inventario i = new Inventario();
        if (inventario != null) {
            i.setId(inventario.getId());
        }
        i.setPersonajeId(((Personaje) cmbPersonaje.getSelectedItem()).getId());
        i.setObjetoId(((Objeto) cmbObjeto.getSelectedItem()).getId());
        i.setCantidad((Integer) spnCantidad.getValue());
        i.setEquipado(chkEquipado.isSelected());

        String problema = inventarioDAO.validar(i);
        if (problema != null) {
            Mensajes.aviso(this, problema);
            return;
        }

        boolean ok;
        if (inventario == null) {
            ok = inventarioDAO.insertar(i) > 0;
        } else {
            ok = inventarioDAO.actualizar(i);
        }

        if (ok) {
            guardado = true;
            dispose();
        } else {
            Mensajes.error(this, "No se ha podido guardar");
        }
    }
}
