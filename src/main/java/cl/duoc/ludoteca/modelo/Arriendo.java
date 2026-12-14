package cl.duoc.ludoteca.modelo;

import java.time.LocalDate;

public abstract class Arriendo {
    private String codigo;
    private String tituloJuego;
    private LocalDate fechaArriendo;
    private int diasArriendo;
    private Estado estado;
    private Socio socio;

    protected Arriendo(String codigo, String tituloJuego, LocalDate fechaArriendo,
                       int diasArriendo, Estado estado, Socio socio) {
        this.codigo = codigo;
        this.tituloJuego = tituloJuego;
        this.fechaArriendo = fechaArriendo;
        this.diasArriendo = diasArriendo;
        this.estado = estado;
        this.socio = socio;
    }

    /** Cada tipo calcula el costo con su propia regla (polimorfismo). */
    public abstract double calcularCosto();

    public abstract String getTipo();

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getTituloJuego() { return tituloJuego; }
    public void setTituloJuego(String tituloJuego) { this.tituloJuego = tituloJuego; }
    public LocalDate getFechaArriendo() { return fechaArriendo; }
    public void setFechaArriendo(LocalDate fechaArriendo) { this.fechaArriendo = fechaArriendo; }
    public int getDiasArriendo() { return diasArriendo; }
    public void setDiasArriendo(int diasArriendo) { this.diasArriendo = diasArriendo; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public Socio getSocio() { return socio; }
    public void setSocio(Socio socio) { this.socio = socio; }
}
