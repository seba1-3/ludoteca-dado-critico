package cl.duoc.ludoteca.excepcion;

/** Se lanza cuando falla una operación contra la base de datos. */
public class PersistenciaException extends Exception {
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
