package com.streamflow.servicio;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.streamflow.dao.ConexionBD;
import com.streamflow.dao.ContenidoDAOSQLite;
import com.streamflow.dao.FavoritoDAOSQLite;
import com.streamflow.dao.IContenidoDAO;
import com.streamflow.dao.IFavoritoDAO;
import com.streamflow.dao.IUsuarioDAO;
import com.streamflow.dao.UsuarioDAOSQLite;
import com.streamflow.modelo.Calidad;
import com.streamflow.modelo.Contenido;
import com.streamflow.modelo.Documental;
import com.streamflow.modelo.Genero;
import com.streamflow.modelo.Pelicula;
import com.streamflow.modelo.Serie;
import com.streamflow.modelo.Usuario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de RECOMENDACIÓN ({@link RecomendacionService}) y del comportamiento
 * polimórfico sobre una lista mixta de contenidos.
 */
public class RecomendacionServiceTest {

    private ConexionBD conexion;
    private IUsuarioDAO usuarioDAO;
    private IContenidoDAO contenidoDAO;
    private IFavoritoDAO favoritoDAO;
    private RecomendacionService servicio;

    @BeforeEach
    public void preparar() {
        conexion = ConexionBD.enMemoria();
        conexion.inicializarEsquema();
        usuarioDAO = new UsuarioDAOSQLite(conexion);
        contenidoDAO = new ContenidoDAOSQLite(conexion);
        favoritoDAO = new FavoritoDAOSQLite(conexion);
        servicio = new RecomendacionService(favoritoDAO, contenidoDAO);
    }

    /** Recomienda el género dominante (2 de ACCIÓN vs 1 de COMEDIA) y excluye favoritos. */
    @Test
    public void recomiendaPorGeneroDominante() {
        Usuario usuario = usuarioDAO.guardar(
                new Usuario(0, "Ana", "ana@mail.com", Calidad.HD));

        // Catálogo mixto (Película, Serie, Documental) -> demuestra LSP.
        Contenido accion1 = contenidoDAO.guardar(new Pelicula(0, "Rápido y Furioso",
                Genero.ACCION, 2001, 106, "Carreras.", "Rob Cohen"));
        Contenido accion2 = contenidoDAO.guardar(new Serie(0, "24",
                Genero.ACCION, 2001, 45, "Contrarreloj.", 9, 204));
        Contenido comedia1 = contenidoDAO.guardar(new Documental(0, "Comediantes",
                Genero.COMEDIA, 2015, 90, "El humor.", "el stand-up", "Jerry Seinfeld"));
        // Otro de ACCIÓN que NO está en favoritos: debe ser recomendado.
        Contenido accionNoFav = contenidoDAO.guardar(new Pelicula(0, "Mad Max",
                Genero.ACCION, 2015, 120, "Desierto.", "George Miller"));

        // Favoritos: 2 de ACCIÓN + 1 de COMEDIA -> dominante = ACCIÓN.
        favoritoDAO.agregarFavorito(usuario.getId(), accion1.getId());
        favoritoDAO.agregarFavorito(usuario.getId(), accion2.getId());
        favoritoDAO.agregarFavorito(usuario.getId(), comedia1.getId());

        assertEquals(List.of(Genero.ACCION), servicio.generosDominantes(usuario));

        List<Contenido> recomendados = servicio.recomendarPara(usuario);

        // Solo debe recomendar "Mad Max" (ACCIÓN y no favorito).
        assertEquals(1, recomendados.size());
        assertEquals(accionNoFav.getId(), recomendados.get(0).getId());
        assertEquals("Mad Max", recomendados.get(0).getTitulo());
    }

    /** En empate (1 ACCIÓN + 1 DRAMA), recomienda de AMBOS géneros. */
    @Test
    public void empateRecomiendaAmbosGeneros() {
        Usuario usuario = usuarioDAO.guardar(
                new Usuario(0, "Luis", "luis@mail.com", Calidad.HD));

        Contenido accionFav = contenidoDAO.guardar(new Pelicula(0, "Mad Max",
                Genero.ACCION, 2015, 120, "Desierto.", "George Miller"));
        Contenido dramaFav = contenidoDAO.guardar(new Serie(0, "Breaking Bad",
                Genero.DRAMA, 2008, 47, "Química.", 5, 62));
        // Contenidos NO favoritos, uno de cada género empatado.
        Contenido accionNueva = contenidoDAO.guardar(new Pelicula(0, "John Wick",
                Genero.ACCION, 2014, 101, "Venganza.", "Chad Stahelski"));
        Contenido dramaNueva = contenidoDAO.guardar(new Pelicula(0, "El Padrino",
                Genero.DRAMA, 1972, 175, "Mafia.", "Coppola"));

        favoritoDAO.agregarFavorito(usuario.getId(), accionFav.getId());
        favoritoDAO.agregarFavorito(usuario.getId(), dramaFav.getId());

        // Empate 1-1: se detectan AMBOS géneros (ordenados por el enum).
        assertEquals(List.of(Genero.ACCION, Genero.DRAMA), servicio.generosDominantes(usuario));

        List<Contenido> recomendados = servicio.recomendarPara(usuario);
        List<Integer> ids = recomendados.stream().map(Contenido::getId).toList();

        assertEquals(2, recomendados.size());
        assertTrue(ids.contains(accionNueva.getId()), "Debe recomendar la acción no favorita");
        assertTrue(ids.contains(dramaNueva.getId()), "Debe recomendar el drama no favorito");
    }

    /** Sin favoritos, devuelve los contenidos más recientes. */
    @Test
    public void sinFavoritosDevuelveRecientes() {
        Usuario usuario = usuarioDAO.guardar(
                new Usuario(0, "Nuevo", "nuevo@mail.com", Calidad.SD));
        contenidoDAO.guardar(new Pelicula(0, "Peli 1", Genero.DRAMA, 2020, 100, "...", "Dir"));
        contenidoDAO.guardar(new Pelicula(0, "Peli 2", Genero.DRAMA, 2021, 100, "...", "Dir"));

        List<Contenido> recomendados = servicio.recomendarPara(usuario);

        assertTrue(servicio.generosDominantes(usuario).isEmpty());
        assertEquals(2, recomendados.size());
        // El más reciente (mayor id) va primero.
        assertEquals("Peli 2", recomendados.get(0).getTitulo());
    }
}
