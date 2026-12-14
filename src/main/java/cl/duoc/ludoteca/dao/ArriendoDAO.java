package cl.duoc.ludoteca.dao;

import cl.duoc.ludoteca.excepcion.PersistenciaException;
import cl.duoc.ludoteca.modelo.Arriendo;
import java.util.List;

/** Contrato de acceso a datos de arriendos. */
public interface ArriendoDAO {
    void insertar(Arriendo arriendo) throws PersistenciaException;

    void actualizar(Arriendo arriendo) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    List<Arriendo> listar() throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;

    int contarPorSocio(String rut) throws PersistenciaException;

    int contarNoDevueltosPorTipo(String tipo) throws PersistenciaException;
}
