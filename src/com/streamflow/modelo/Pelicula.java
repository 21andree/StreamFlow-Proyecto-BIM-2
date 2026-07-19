package com.streamflow.modelo;

/**
 * Película: un contenido con un único episodio y un director.
 */
public class Pelicula extends Contenido {

    /** Identificador de tipo usado en la columna {@code tipo} de la BD. */
    public static final String TIPO = "PELICULA";

    /** Atributo propio de la película. */
    private String director;

    public Pelicula(int id, String titulo, Genero genero, int anioPublicacion,
                    int duracionMinutos, String sinopsis, String director) {
        super(id, titulo, genero, anioPublicacion, duracionMinutos, sinopsis);
        this.director = director;
    }

    @Override
    public String reproducir() {
        return "▶ Reproduciendo película: " + getTitulo()
                + " (" + getAnioPublicacion() + ") — " + getDuracionMinutos() + " min";
    }

    @Override
    public String obtenerDetalles() {
        return "🎬 PELÍCULA: " + getTitulo()
                + " | Género: " + getGenero().getEtiqueta()
                + " | Año: " + getAnioPublicacion()
                + " | Duración: " + getDuracionMinutos() + " min"
                + " | Director: " + director;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }
}
