package cl.duoc.ludoteca.modelo;

import cl.duoc.ludoteca.excepcion.ValidacionException;
import java.time.LocalDate;

public class Videojuego extends Arriendo implements Renovable {
    private String consola;
    private String clasificacion;

    public Videojuego(String codigo, String tituloJuego, LocalDate fechaArriendo, int diasArriendo,
                      Estado estado, Socio socio, String consola, String clasificacion) {
        super(codigo, tituloJuego, fechaArriendo, diasArriendo, estado, socio);
        this.consola = consola;
        this.clasificacion = clasificacion;
    }

    /** $3.000 por día, más $1.000 por día si la consola es PS5 o Xbox. */
    @Override
    public double calcularCosto() {
        boolean recargo = "PS5".equals(consola) || "Xbox".equals(consola);
        double porDia = 3000 + (recargo ? 1000 : 0);
        return porDia * getDiasArriendo();
    }

    @Override
    public String getTipo() {
        return "Videojuego";
    }

    @Override
    public void renovar(int diasExtra) throws ValidacionException {
        if (diasExtra < 1 || getDiasArriendo() + diasExtra > MAX_DIAS) {
            throw new ValidacionException("No se puede renovar: el arriendo no puede superar " + MAX_DIAS
                    + " días en total (lleva " + getDiasArriendo() + ").");
        }
        setDiasArriendo(getDiasArriendo() + diasExtra);
    }

    public String getConsola() { return consola; }
    public void setConsola(String consola) { this.consola = consola; }
    public String getClasificacion() { return clasificacion; }
    public void setClasificacion(String clasificacion) { this.clasificacion = clasificacion; }
}
