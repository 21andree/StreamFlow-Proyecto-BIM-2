package com.streamflow.modelo;

/**
 * Serie: un contenido organizado en temporadas y episodios.
 */
public class Serie extends Contenido {

    /** Identificador de tipo usado en la columna {@code tipo} de la BD. */
    public static final String TIPO = "SERIE";

    /** Atributos propios de la serie. */
    private int numeroTemporadas;
    private int numeroEpisodios;

    public Serie(int id, String titulo, Genero genero, int anioPublicacion,
                 int duracionMinutos, String sinopsis,
                 int numeroTemporadas, int numeroEpisodios) {
        super(id, titulo, genero, anioPublicacion, duracionMinutos, sinopsis);
        this.numeroTemporadas = numeroTemporadas;
        this.numeroEpisodios = numeroEpisodios;
    }

    @Override
    public String reproducir() {
        return "▶ Reproduciendo serie: " + getTitulo()
                + " — T1:E1 de " + numeroEpisodios + " episodios";
    }

    @Override
    public String obtenerDetalles() {
        return "📺 SERIE: " + getTitulo()
                + " | Género: " + getGenero().getEtiqueta()
                + " | Año: " + getAnioPublicacion()
                + " | Temporadas: " + numeroTemporadas
                + " | Episodios: " + numeroEpisodios;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    public int getNumeroTemporadas() {
        return numeroTemporadas;
    }

    public void setNumeroTemporadas(int numeroTemporadas) {
        this.numeroTemporadas = numeroTemporadas;
    }

    public int getNumeroEpisodios() {
        return numeroEpisodios;
    }

    public void setNumeroEpisodios(int numeroEpisodios) {
        this.numeroEpisodios = numeroEpisodios;
    }
}
