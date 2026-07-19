package com.streamflow.modelo;

/**
 * Géneros de contenido disponibles en StreamFlow.
 *
 * <p>Cada constante lleva una {@code etiqueta} legible para mostrar en la
 * interfaz (por ejemplo "Ciencia ficción" en lugar de "CIENCIA_FICCION").
 * El género es la base del sistema de recomendaciones.</p>
 */
public enum Genero {

    ACCION("Acción"),
    COMEDIA("Comedia"),
    DRAMA("Drama"),
    TERROR("Terror"),
    CIENCIA_FICCION("Ciencia ficción"),
    ROMANCE("Romance"),
    AVENTURA("Aventura"),
    ANIMACION("Animación"),
    DOCUMENTAL_NATURALEZA("Documental - Naturaleza"),
    DOCUMENTAL_HISTORIA("Documental - Historia");

    /** Texto legible para mostrar al usuario. */
    private final String etiqueta;

    Genero(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * En los combos de Swing, se muestra la etiqueta bonita en vez del
     * nombre en mayúsculas de la constante.
     */
    @Override
    public String toString() {
        return etiqueta;
    }
}
