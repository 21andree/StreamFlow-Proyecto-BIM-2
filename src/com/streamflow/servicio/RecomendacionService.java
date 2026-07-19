package com.streamflow.servicio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.streamflow.dao.IContenidoDAO;
import com.streamflow.dao.IFavoritoDAO;
import com.streamflow.modelo.Contenido;
import com.streamflow.modelo.Genero;
import com.streamflow.modelo.Usuario;

/**
 * Genera recomendaciones de contenido para un usuario según sus favoritos.
 *
 * <p>Depende de las interfaces {@link IFavoritoDAO} e {@link IContenidoDAO}
 * (DIP). Trabaja de forma polimórfica: nunca distingue entre Película, Serie
 * o Documental (LSP), solo usa el género.</p>
 */
public class RecomendacionService {

    /** Cuántos contenidos recientes sugerir cuando el usuario no tiene favoritos. */
    private static final int MAX_RECIENTES = 5;

    private final IFavoritoDAO favoritoDAO;
    private final IContenidoDAO contenidoDAO;

    public RecomendacionService(IFavoritoDAO favoritoDAO, IContenidoDAO contenidoDAO) {
        this.favoritoDAO = favoritoDAO;
        this.contenidoDAO = contenidoDAO;
    }

    /**
     * Recomienda contenidos para el usuario:
     * <ol>
     *   <li>Toma sus favoritos y detecta el/los género(s) más frecuente(s).</li>
     *   <li>Devuelve contenidos de ese/esos género(s) que aún NO son favoritos
     *       (sin duplicados si un contenido cae en varios géneros dominantes).</li>
     *   <li>Si no tiene favoritos, devuelve los contenidos más recientes
     *       (decisión documentada: mejor sugerir algo que una lista vacía).</li>
     * </ol>
     *
     * <p>Cuando hay un empate de géneros (por ejemplo 1 favorito de ACCIÓN y 1
     * de DRAMA), se recomienda de <b>todos</b> los géneros empatados.</p>
     */
    public List<Contenido> recomendarPara(Usuario usuario) {
        List<Contenido> favoritos = favoritoDAO.listarFavoritosDeUsuario(usuario.getId());

        if (favoritos.isEmpty()) {
            return contenidosMasRecientes();
        }

        List<Genero> dominantes = generosMasFrecuentes(favoritos);

        // ids que el usuario ya tiene en favoritos, para no recomendarlos otra vez.
        Set<Integer> idsFavoritos = favoritos.stream()
                .map(Contenido::getId)
                .collect(Collectors.toSet());

        // Reunimos los contenidos de todos los géneros dominantes. Usamos un mapa
        // por id para evitar duplicados si un mismo contenido apareciera dos veces.
        Map<Integer, Contenido> recomendados = new LinkedHashMap<>();
        for (Genero genero : dominantes) {
            for (Contenido contenido : contenidoDAO.buscarPorGenero(genero)) {
                if (!idsFavoritos.contains(contenido.getId())) {
                    recomendados.putIfAbsent(contenido.getId(), contenido);
                }
            }
        }
        return new ArrayList<>(recomendados.values());
    }

    /**
     * Género(s) dominante(s) entre los favoritos del usuario. Útil para que la
     * vista muestre "Basado en tu gusto por: ACCIÓN, DRAMA". Lista vacía si el
     * usuario no tiene favoritos.
     */
    public List<Genero> generosDominantes(Usuario usuario) {
        List<Contenido> favoritos = favoritoDAO.listarFavoritosDeUsuario(usuario.getId());
        if (favoritos.isEmpty()) {
            return List.of();
        }
        return generosMasFrecuentes(favoritos);
    }

    // ===================================================================
    //  APOYOS PRIVADOS
    // ===================================================================

    /**
     * Devuelve todos los géneros que empatan en el conteo más alto dentro de la
     * lista. Normalmente será uno solo; en caso de empate, varios. El resultado
     * se ordena por el enum (determinista), no por el azar del mapa.
     */
    private List<Genero> generosMasFrecuentes(List<Contenido> contenidos) {
        Map<Genero, Long> conteo = contenidos.stream()
                .collect(Collectors.groupingBy(Contenido::getGenero, Collectors.counting()));

        long maximo = conteo.values().stream().max(Long::compare).orElse(0L);

        return conteo.entrySet().stream()
                .filter(entrada -> entrada.getValue() == maximo)
                .map(Map.Entry::getKey)
                .sorted() // Genero es enum: orden por declaración, resultado estable
                .collect(Collectors.toList());
    }

    /** Los últimos contenidos agregados al catálogo (mayor id = más reciente). */
    private List<Contenido> contenidosMasRecientes() {
        List<Contenido> todos = new ArrayList<>(contenidoDAO.listarTodos());
        Collections.reverse(todos); // listarTodos viene ordenado por id ascendente
        return todos.stream()
                .limit(MAX_RECIENTES)
                .collect(Collectors.toList());
    }
}
