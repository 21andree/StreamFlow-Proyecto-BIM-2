package com.streamflow.dao;

import com.streamflow.modelo.Calidad;
import com.streamflow.modelo.Contenido;
import com.streamflow.modelo.Documental;
import com.streamflow.modelo.Genero;
import com.streamflow.modelo.Pelicula;
import com.streamflow.modelo.Serie;
import com.streamflow.modelo.Usuario;

/**
 * Carga un catálogo de ejemplo la primera vez que se abre la aplicación,
 * para que la interfaz se vea llena y sea fácil de demostrar.
 *
 * <p>Es seguro: solo siembra si la tabla de contenidos está vacía, así no
 * duplica datos en arranques posteriores.</p>
 */
public class DatosEjemplo {

    private final IUsuarioDAO usuarioDAO;
    private final IContenidoDAO contenidoDAO;
    private final IFavoritoDAO favoritoDAO;

    public DatosEjemplo(IUsuarioDAO usuarioDAO, IContenidoDAO contenidoDAO,
                        IFavoritoDAO favoritoDAO) {
        this.usuarioDAO = usuarioDAO;
        this.contenidoDAO = contenidoDAO;
        this.favoritoDAO = favoritoDAO;
    }

    /** Siembra datos solo si aún no hay contenidos. */
    public void sembrarSiVacio() {
        if (!contenidoDAO.listarTodos().isEmpty()) {
            return; // ya hay datos: no hacemos nada
        }
        sembrar();
    }

    private void sembrar() {
        // --- Contenidos: mezcla de tipos y géneros ---
        Contenido inception = contenidoDAO.guardar(new Pelicula(0, "Inception",
                Genero.CIENCIA_FICCION, 2010, 148,
                "Un ladrón roba secretos entrando en los sueños.", "Christopher Nolan"));
        Contenido madMax = contenidoDAO.guardar(new Pelicula(0, "Mad Max: Furia en la Carretera",
                Genero.ACCION, 2015, 120, "Persecuciones en un mundo postapocalíptico.", "George Miller"));
        contenidoDAO.guardar(new Pelicula(0, "El Padrino",
                Genero.DRAMA, 1972, 175, "El ascenso de una familia mafiosa.", "Francis Ford Coppola"));

        Contenido dark = contenidoDAO.guardar(new Serie(0, "Dark",
                Genero.CIENCIA_FICCION, 2017, 60, "Viajes en el tiempo en un pueblo alemán.", 3, 26));
        Contenido breakingBad = contenidoDAO.guardar(new Serie(0, "Breaking Bad",
                Genero.DRAMA, 2008, 47, "Un profesor de química fabrica metanfetamina.", 5, 62));
        contenidoDAO.guardar(new Serie(0, "The Office",
                Genero.COMEDIA, 2005, 22, "El día a día en una oficina de papel.", 9, 201));

        Contenido cosmos = contenidoDAO.guardar(new Documental(0, "Cosmos",
                Genero.DOCUMENTAL_NATURALEZA, 1980, 60, "Un viaje por el universo.",
                "astronomía", "Carl Sagan"));
        contenidoDAO.guardar(new Documental(0, "El Planeta Azul",
                Genero.DOCUMENTAL_NATURALEZA, 2001, 50, "La vida en los océanos.",
                "océanos", "David Attenborough"));

        // --- Usuarios ---
        Usuario ana = usuarioDAO.guardar(new Usuario(0, "Ana Torres", "ana@streamflow.com", Calidad.CUATRO_K));
        Usuario luis = usuarioDAO.guardar(new Usuario(0, "Luis Gómez", "luis@streamflow.com", Calidad.HD));
        usuarioDAO.guardar(new Usuario(0, "María Ruiz", "maria@streamflow.com", Calidad.SD));

        // --- Favoritos (para que las recomendaciones tengan de dónde partir) ---
        // Ana: mayoría CIENCIA_FICCION -> se le recomendará ese género.
        favoritoDAO.agregarFavorito(ana.getId(), inception.getId());
        favoritoDAO.agregarFavorito(ana.getId(), dark.getId());
        favoritoDAO.agregarFavorito(ana.getId(), cosmos.getId());
        // Luis: mezcla con dominante ACCIÓN/DRAMA.
        favoritoDAO.agregarFavorito(luis.getId(), madMax.getId());
        favoritoDAO.agregarFavorito(luis.getId(), breakingBad.getId());
    }
}
