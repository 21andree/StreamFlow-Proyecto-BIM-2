package com.streamflow.modelo;

/**
 * Documental: un contenido informativo sobre un tema, con un narrador.
 */
public class Documental extends Contenido {

    /** Identificador de tipo usado en la columna {@code tipo} de la BD. */
    public static final String TIPO = "DOCUMENTAL";

    /** Atributos propios del documental. */
    private String tema;
    private String narrador;

    public Documental(int id, String titulo, Genero genero, int anioPublicacion,
                      int duracionMinutos, String sinopsis,
                      String tema, String narrador) {
        super(id, titulo, genero, anioPublicacion, duracionMinutos, sinopsis);
        this.tema = tema;
        this.narrador = narrador;
    }

    @Override
    public String reproducir() {
        return "▶ Reproduciendo documental: " + getTitulo()
                + " — Tema: " + tema;
    }

    @Override
    public String obtenerDetalles() {
        return "🎥 DOCUMENTAL: " + getTitulo()
                + " | Género: " + getGenero().getEtiqueta()
                + " | Año: " + getAnioPublicacion()
                + " | Tema: " + tema
                + " | Narrador: " + narrador;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    public String getTema() {
        return tema;
    }

    public void setTema(String tema) {
        this.tema = tema;
    }

    public String getNarrador() {
        return narrador;
    }

    public void setNarrador(String narrador) {
        this.narrador = narrador;
    }
}
