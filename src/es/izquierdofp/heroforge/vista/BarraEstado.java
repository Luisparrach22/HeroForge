package es.izquierdofp.heroforge.vista;

import es.izquierdofp.heroforge.dao.EstadisticasDAO;
import es.izquierdofp.heroforge.dao.HabilidadDAO;
import es.izquierdofp.heroforge.dao.ObjetoDAO;
import es.izquierdofp.heroforge.dao.PersonajeDAO;
import es.izquierdofp.heroforge.modelo.Personaje;
import java.awt.BorderLayout;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;               

public class BarraEstado extends JPanel {

    private PersonajeDAO personajeDAO = new PersonajeDAO();
    private ObjetoDAO objetoDAO = new ObjetoDAO();
    private HabilidadDAO habilidadDAO = new HabilidadDAO();
    private EstadisticasDAO estadisticasDAO = new EstadisticasDAO();
    
    private JLabel lblEstado = new JLabel();
    private JLabel lblHora = new JLabel();
    private final DateTimeFormatter formato = DateTimeFormatter.ofPattern("HH:mm:ss");
    private final Timer reloj;

    public void mensaje(String texto) {
    lblEstado.setText(texto);
    }
    
    public BarraEstado() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        add(lblEstado, BorderLayout.WEST);
        add(lblHora, BorderLayout.EAST);

        lblHora.setText(LocalTime.now().format(formato));
        reloj = new Timer(1000, e -> lblHora.setText(LocalTime.now().format(formato)));
        reloj.start();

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
