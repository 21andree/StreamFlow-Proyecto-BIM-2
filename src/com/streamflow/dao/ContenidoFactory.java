package com.streamflow.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.streamflow.modelo.Contenido;
import com.streamflow.modelo.Documental;
import com.streamflow.modelo.Genero;
import com.streamflow.modelo.Pelicula;
import com.streamflow.modelo.Serie;

/**
 * Traduce entre las filas de la tabla {@code contenidos} y los objetos del
 * modelo (Pelicula / Serie / Documental).
 *
 * <p><b>Por qué existe esta clase (justificación OCP):</b> al leer de la base
 * de datos con JDBC puro es inevitable mirar la columna {@code tipo} para
 * decidir qué subclase construir. Ese "switch por tipo" se concentra AQUÍ y en
 * ningún otro lado. Así, los DAOs, servicios y controladores nunca preguntan
 * por el tipo, y agregar mañana un {@code Podcast} solo obliga a tocar esta
 * clase (un caso más), no el resto del sistema.</p>
 *
 * <p>El mapeo de los atributos propios de cada subclase a las dos columnas
 * genéricas {@code atributo_extra_1} y {@code atributo_extra_2} también vive
 * aquí, en un solo sitio, para leer y escribir de forma coherente.</p>
 */
public class ContenidoFactory {

    /**
     * Construye el objeto de dominio correcto a partir de la fila actual del
     * {@link ResultSet}. Este es el único {@code switch} sobre el tipo.
     */
    public Contenido crearDesde(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String tipo = rs.getString("tipo");
        String titulo = rs.getString("titulo");
        Genero genero = Genero.valueOf(rs.getString("genero"));
        int anio = rs.getInt("anio");
        int duracion = rs.getInt("duracion_minutos");
        String sinopsis = rs.getString("sinopsis");
        String extra1 = rs.getString("atributo_extra_1");
        String extra2 = rs.getString("atributo_extra_2");

        return switch (tipo) {
            case Pelicula.TIPO ->
                new Pelicula(id, titulo, genero, anio, duracion, sinopsis, extra1);
            case Serie.TIPO ->
                new Serie(id, titulo, genero, anio, duracion, sinopsis,
                          aEntero(extra1), aEntero(extra2));
            case Documental.TIPO ->
                new Documental(id, titulo, genero, anio, duracion, sinopsis, extra1, extra2);
            default ->
                throw new DAOException("Tipo de contenido desconocido en la BD: " + tipo, null);
        };
    }

    /**
     * Valor que va en la columna {@code atributo_extra_1} según el tipo.
     * Se usa al guardar/actualizar. Es la otra cara del mapeo, también aislada aquí.
     */
    public String atributoExtra1(Contenido c) {
        if (c instanceof Pelicula p)   return p.getDirector();
        if (c instanceof Serie s)      return String.valueOf(s.getNumeroTemporadas());
        if (c instanceof Documental d) return d.getTema();
        throw new DAOException("Tipo de contenido no soportado: " + c.getClass().getSimpleName(), null);
    }

    /**
     * Valor que va en la columna {@code atributo_extra_2} según el tipo.
     * La Película no usa la segunda columna (queda vacía).
     */
    public String atributoExtra2(Contenido c) {
        if (c instanceof Pelicula)     return null;
        if (c instanceof Serie s)      return String.valueOf(s.getNumeroEpisodios());
        if (c instanceof Documental d) return d.getNarrador();
        throw new DAOException("Tipo de contenido no soportado: " + c.getClass().getSimpleName(), null);
    }

    /** Convierte texto a entero de forma segura (0 si viene vacío o nulo). */
    private int aEntero(String texto) {
        if (texto == null || texto.isBlank()) {
            return 0;
        }
        return Integer.parseInt(texto.trim());
    }
}
