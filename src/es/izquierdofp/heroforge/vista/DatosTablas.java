package es.izquierdofp.heroforge.vista;

import es.izquierdofp.heroforge.dao.ClaseDAO;
import es.izquierdofp.heroforge.dao.HabilidadDAO;
import es.izquierdofp.heroforge.dao.InventarioDAO;
import es.izquierdofp.heroforge.dao.ObjetoDAO;
import es.izquierdofp.heroforge.dao.PersonajeDAO;
import es.izquierdofp.heroforge.dao.RarezaDAO;
import es.izquierdofp.heroforge.modelo.Clase;
import es.izquierdofp.heroforge.modelo.Habilidad;
import es.izquierdofp.heroforge.modelo.Inventario;
import es.izquierdofp.heroforge.modelo.Objeto;
import es.izquierdofp.heroforge.modelo.Personaje;
import es.izquierdofp.heroforge.modelo.Rareza;
import java.util.ArrayList;
import java.util.List;

public class DatosTablas {

    private HabilidadDAO habilidadDAO = new HabilidadDAO();
    private InventarioDAO inventarioDAO = new InventarioDAO();

    private List<Clase> clases = new ArrayList<>();
    private List<Rareza> rarezas = new ArrayList<>();
    private List<Personaje> personajes = new ArrayList<>();
    private List<Objeto> objetos = new ArrayList<>();

    public DatosTablas() {
        recargar();
    }

    public String rarezaDeObjeto(int objetoId) {
        for (Objeto o : objetos) {
            if (o.getId() == objetoId) {
                return nombreRareza(o.getRarezaId());
            }
        }
        return null;
    }
    public void recargar() {
        clases = new ClaseDAO().listar();
        rarezas = new RarezaDAO().listar();
        personajes = new PersonajeDAO().listar();
        objetos = new ObjetoDAO().listar();
    }

    public List<Personaje> getPersonajes() {
        return personajes;
    }

    public List<Objeto> getObjetos() {
        return objetos;
    }

    public List<Habilidad> getHabilidades(int personajeId) {
        return habilidadDAO.listarPorPersonaje(personajeId);
    }

    public List<Inventario> getInventario() {
        return inventarioDAO.listar();
    }

    public List<Inventario> getInventario(int personajeId) {
        return inventarioDAO.listarPorPersonaje(personajeId);
    }

    public String nombreClase(int id) {
        for (Clase c : clases) {
            if (c.getId() == id) {
                return c.getNombre();
            }
        }
        return "?";
    }

    public String nombreRareza(int id) {
        for (Rareza r : rarezas) {
            if (r.getId() == id) {
                return r.getNombre();
            }
        }
        return "?";
    }

    public String nombrePersonaje(int id) {
        for (Personaje p : personajes) {
            if (p.getId() == id) {
                return p.getNombre();
            }
        }
        return "?";
    }

    public String nombreObjeto(int id) {
        for (Objeto o : objetos) {
            if (o.getId() == id) {
                return o.getNombre();
            }
        }
        return "?";
    }
}
