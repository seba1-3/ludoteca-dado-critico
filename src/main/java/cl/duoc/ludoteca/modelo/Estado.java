package cl.duoc.ludoteca.modelo;

public enum Estado {
    RESERVADO("Reservado"), EN_PRESTAMO("En préstamo"), DEVUELTO("Devuelto");

    private final String etiqueta;

    Estado(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
