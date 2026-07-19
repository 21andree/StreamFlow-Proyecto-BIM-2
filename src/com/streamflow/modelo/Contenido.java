package com.streamflow.modelo;

/**
 * Clase base abstracta de todo el catálogo de StreamFlow.
 *
 * <p>Reúne los atributos comunes a cualquier contenido (título, género, año...)
 * y define el <b>contrato polimórfico</b> que cada subclase debe cumplir a su
 * manera: {@link #reproducir()}, {@link #obtenerDetalles()} y {@link #getTipo()}.</p>
 *
 * <p>Es abstracta a propósito: no tiene sentido crear un "Contenido" genérico;
 * siempre será una Película, una Serie, un Documental, etc.</p>
 */
public abstract class Contenido {

    private int id;                 // 0 mientras no esté guardado; la BD lo asigna
    private String titulo;
    private Genero genero;
    private int anioPublicacion;
    private int duracionMinutos;
    private String sinopsis;

    /**
     * Constructor con los atributos comunes. Lo invocan las subclases con
     * {@code super(...)}.
     */
    protected Contenido(int id, String titulo, Genero genero,
                        int anioPublicacion, int duracionMinutos, String sinopsis) {
        this.id = id;
        this.titulo = titulo;
        this.genero = genero;
        this.anioPublicacion = anioPublicacion;
        this.duracionMinutos = duracionMinutos;
        this.sinopsis = sinopsis;
    }

    // ===================================================================
    //  MÉTODOS ABSTRACTOS (POLIMORFISMO)
    //  Cada subclase los implementa de forma distinta.
    // ===================================================================

    /**
     * Simula la reproducción del contenido devolviendo un texto descriptivo.
     * NO reproduce video real: solo demuestra polimorfismo.
     *
     * @return un mensaje distinto según el tipo concreto de contenido.
     */
    public abstract String reproducir();

    /**
     * Devuelve una descripción completa y específica del contenido,
     * incluyendo los atributos propios de cada subclase.
     */
    public abstract String obtenerDetalles();

    /**
     * Nombre del tipo de contenido ("PELICULA", "SERIE", "DOCUMENTAL").
     *
     * <p>Se usa al guardar en la base de datos (columna {@code tipo}). Al ser
     * polimórfico, <b>guardar no necesita ningún switch</b>: se llama
     * {@code contenido.getTipo()} y cada subclase se identifica sola.</p>
     */
    public abstract String getTipo();

    // ===================================================================
    //  GETTERS Y SETTERS DE LOS ATRIBUTOS COMUNES
    // ===================================================================

    public int getId() {
        return id;
    }

    /** La base de datos asigna el id tras insertar; por eso es modificable. */
    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Genero getGenero() {
        return genero;
    }

    public void setGenero(Genero genero) {
        this.genero = genero;
    }

    public int getAnioPublicacion() {
        return anioPublicacion;
    }

    public void setAnioPublicacion(int anioPublicacion) {
        this.anioPublicacion = anioPublicacion;
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(int duracionMinutos) {
        this.duracionMinutos = duracionMinutos;
    }

    public String getSinopsis() {
        return sinopsis;
    }

    public void setSinopsis(String sinopsis) {
        this.sinopsis = sinopsis;
    }

    /** En combos y listas simples se muestra el título. */
    @Override
    public String toString() {
        return titulo;
    }
}
