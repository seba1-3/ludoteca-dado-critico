package cl.duoc.ludoteca.dao;

import cl.duoc.ludoteca.excepcion.PersistenciaException;
import cl.duoc.ludoteca.modelo.Socio;
import java.util.List;

/** Contrato de acceso a datos de socios. */
public interface SocioDAO {
    void insertar(Socio socio) throws PersistenciaException;

    Socio buscarPorRut(String rut) throws PersistenciaException;

    List<Socio> listar() throws PersistenciaException;
}
