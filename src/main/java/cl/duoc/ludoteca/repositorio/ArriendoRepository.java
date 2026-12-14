package cl.duoc.ludoteca.repositorio;

import cl.duoc.ludoteca.dao.ArriendoDAO;
import cl.duoc.ludoteca.dao.SocioDAO;
import cl.duoc.ludoteca.excepcion.PersistenciaException;
import cl.duoc.ludoteca.excepcion.ValidacionException;
import cl.duoc.ludoteca.modelo.Arriendo;
import cl.duoc.ludoteca.modelo.Renovable;
import cl.duoc.ludoteca.modelo.Socio;
import java.util.List;
import java.util.Map;

/** Centraliza las operaciones y reglas de negocio. El controlador solo habla con esta clase. */
public class ArriendoRepository {
    public static final int MAX_ARRIENDOS_POR_SOCIO = 4; // R2
    private static final Map<String, Integer> CAPACIDAD_POR_TIPO = Map.of( // R3
            "Juego de mesa", 8, "Videojuego", 5, "Juego de rol", 3);

    private final ArriendoDAO arriendoDAO;
    private final SocioDAO socioDAO;

    public ArriendoRepository(ArriendoDAO arriendoDAO, SocioDAO socioDAO) {
        this.arriendoDAO = arriendoDAO;
        this.socioDAO = socioDAO;
    }

    public List<Arriendo> listarArriendos() throws PersistenciaException {
        return arriendoDAO.listar();
    }

    public List<Socio> listarSocios() throws PersistenciaException {
        return socioDAO.listar();
    }

    public void registrar(Arriendo arriendo) throws ValidacionException, PersistenciaException {
        if (arriendoDAO.existeCodigo(arriendo.getCodigo())) {
            throw new ValidacionException("El código " + arriendo.getCodigo() + " ya está registrado.");
        }
        String rut = arriendo.getSocio().getRut();
        if (arriendoDAO.contarPorSocio(rut) >= MAX_ARRIENDOS_POR_SOCIO) {
            throw new ValidacionException("El socio " + rut + " ya tiene el máximo de "
                    + MAX_ARRIENDOS_POR_SOCIO + " arriendos permitidos.");
        }
        int capacidad = CAPACIDAD_POR_TIPO.get(arriendo.getTipo());
        if (arriendoDAO.contarNoDevueltosPorTipo(arriendo.getTipo()) >= capacidad) {
            throw new ValidacionException("Se alcanzó la capacidad máxima de " + capacidad
                    + " arriendos no devueltos para '" + arriendo.getTipo() + "'.");
        }
        Socio existente = socioDAO.buscarPorRut(rut);
        if (existente == null) {
            socioDAO.insertar(arriendo.getSocio());
        } else {
            arriendo.setSocio(existente);
        }
        arriendoDAO.insertar(arriendo);
    }

    public void actualizar(Arriendo arriendo) throws PersistenciaException {
        arriendoDAO.actualizar(arriendo);
    }

    public void eliminar(String codigo) throws PersistenciaException {
        arriendoDAO.eliminar(codigo);
    }

    /** Polimorfismo + interfaz: solo los arriendos Renovable aceptan renovación. */
    public void renovar(Arriendo arriendo, int dias) throws ValidacionException, PersistenciaException {
        if (!(arriendo instanceof Renovable renovable)) {
            throw new ValidacionException("Los arriendos de tipo '" + arriendo.getTipo() + "' no son renovables.");
        }
        renovable.renovar(dias);
        arriendoDAO.actualizar(arriendo);
    }
}
