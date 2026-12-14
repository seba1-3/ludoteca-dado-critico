package cl.duoc.ludoteca.modelo;

import java.time.LocalDate;

/** No implementa Renovable: los juegos de rol no se renuevan. */
public class JuegoDeRol extends Arriendo {
    private String sistema;
    private int cantidadLibros;

    public JuegoDeRol(String codigo, String tituloJuego, LocalDate fechaArriendo, int diasArriendo,
                      Estado estado, Socio socio, String sistema, int cantidadLibros) {
        super(codigo, tituloJuego, fechaArriendo, diasArriendo, estado, socio);
        this.sistema = sistema;
        this.cantidadLibros = cantidadLibros;
    }

    /** $1.500 por día por cada libro. */
    @Override
    public double calcularCosto() {
        return 1500.0 * getDiasArriendo() * cantidadLibros;
    }

    @Override
    public String getTipo() {
        return "Juego de rol";
    }

    public String getSistema() { return sistema; }
    public void setSistema(String sistema) { this.sistema = sistema; }
    public int getCantidadLibros() { return cantidadLibros; }
    public void setCantidadLibros(int cantidadLibros) { this.cantidadLibros = cantidadLibros; }
}
