package cl.duoc.ludoteca.modelo;

import cl.duoc.ludoteca.excepcion.ValidacionException;

/** Contrato común de los arriendos que se pueden renovar. */
public interface Renovable {
    int MAX_DIAS = 14;

    void renovar(int diasExtra) throws ValidacionException;

    /** Sobrecarga: renueva un día. */
    default void renovar() throws ValidacionException {
        renovar(1);
    }
}
