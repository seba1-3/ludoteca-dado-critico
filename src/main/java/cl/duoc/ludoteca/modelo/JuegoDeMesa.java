package cl.duoc.ludoteca.modelo;

import cl.duoc.ludoteca.excepcion.ValidacionException;
import java.time.LocalDate;

public class JuegoDeMesa extends Arriendo implements Renovable {
    private int cantidadJugadores;
    private int duracionMinutos;

    public JuegoDeMesa(String codigo, String tituloJuego, LocalDate fechaArriendo, int diasArriendo,
                       Estado estado, Socio socio, int cantidadJugadores, int duracionMinutos) {
        super(codigo, tituloJuego, fechaArriendo, diasArriendo, estado, socio);
        this.cantidadJugadores = cantidadJugadores;
        this.duracionMinutos = duracionMinutos;
    }

    /** $2.000 por día, más $500 por día si admite más de 6 jugadores. */
    @Override
    public double calcularCosto() {
        double porDia = 2000 + (cantidadJugadores > 6 ? 500 : 0);
        return porDia * getDiasArriendo();
    }

    @Override
    public String getTipo() {
        return "Juego de mesa";
    }

    @Override
    public void renovar(int diasExtra) throws ValidacionException {
        if (diasExtra < 1 || getDiasArriendo() + diasExtra > MAX_DIAS) {
            throw new ValidacionException("No se puede renovar: el arriendo no puede superar " + MAX_DIAS
                    + " días en total (lleva " + getDiasArriendo() + ").");
        }
        setDiasArriendo(getDiasArriendo() + diasExtra);
    }

    public int getCantidadJugadores() { return cantidadJugadores; }
    public void setCantidadJugadores(int cantidadJugadores) { this.cantidadJugadores = cantidadJugadores; }
    public int getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(int duracionMinutos) { this.duracionMinutos = duracionMinutos; }
}
