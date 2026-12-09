package es.izquierdofp.heroforge.vista;

import es.izquierdofp.heroforge.dao.EstadisticasDAO;
import es.izquierdofp.heroforge.dao.HabilidadDAO;
import es.izquierdofp.heroforge.dao.ObjetoDAO;
import es.izquierdofp.heroforge.dao.PersonajeDAO;
import es.izquierdofp.heroforge.modelo.Personaje;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class BarraEstado extends JPanel {

    private PersonajeDAO personajeDAO = new PersonajeDAO();
    private ObjetoDAO objetoDAO = new ObjetoDAO();
    private HabilidadDAO habilidadDAO = new HabilidadDAO();
    private EstadisticasDAO estadisticasDAO = new EstadisticasDAO();

    private JLabel lblEstado = new JLabel();

    public BarraEstado() {
        add(lblEstado);
        actualizar(null);
    }

    // personaje es el que esta seleccionado en la tabla, o null si no hay ninguno
    public void actualizar(Personaje personaje) {
        String texto = "Personajes: " + personajeDAO.contar()
                + "  |  Objetos: " + objetoDAO.contar()
                + "  |  Habilidades: " + habilidadDAO.contar();
        if (personaje != null) {
            texto += "  |  " + personaje.getNombre() + " lleva "
                    + estadisticasDAO.pesoTotal(personaje.getId()) + " kg";
        }
        lblEstado.setText(texto);
    }
}
