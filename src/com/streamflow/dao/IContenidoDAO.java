package com.streamflow.dao;

import java.util.List;
import java.util.Optional;

import com.streamflow.modelo.Contenido;
import com.streamflow.modelo.Genero;

/**
 * Contrato de acceso a datos para el catálogo de {@link Contenido}.
 *
 * <p>Incluye búsquedas específicas necesarias para otras funciones:
 * {@link #buscarPorGenero(Genero)} para las recomendaciones y
 * {@link #buscarPorTituloParcial(String)} para el buscador con autocompletado.</p>
 */
public interface IContenidoDAO {

    /** Inserta el contenido y le asigna el id generado por la BD. */
    Contenido guardar(Contenido contenido);

    Optional<Contenido> buscarPorId(int id);

    List<Contenido> listarTodos();

    void actualizar(Contenido contenido);

    void eliminar(int id);

    /** Todos los contenidos de un género (base de las recomendaciones). */
    List<Contenido> buscarPorGenero(Genero genero);

    /** Contenidos cuyo título contiene el texto (sin distinguir mayúsculas). */
    List<Contenido> buscarPorTituloParcial(String texto);
}
