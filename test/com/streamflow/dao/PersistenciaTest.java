package com.streamflow.dao;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.streamflow.modelo.Calidad;
import com.streamflow.modelo.Contenido;
import com.streamflow.modelo.Documental;
import com.streamflow.modelo.Genero;
import com.streamflow.modelo.Pelicula;
import com.streamflow.modelo.Serie;
import com.streamflow.modelo.Usuario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de PERSISTENCIA (CRUD real sobre SQLite).
 *
 * <p>Cada test usa una base de datos <b>en memoria</b> nueva ({@code @BeforeEach}),
 * así los tests nunca tocan la base real y no dependen entre sí. Esto es posible
 * gracias al DIP: los DAOs reciben la conexión por constructor.</p>
 */
public class PersistenciaTest {

    private ConexionBD conexion;
    private IUsuarioDAO usuarioDAO;
    private IContenidoDAO contenidoDAO;
    private IFavoritoDAO favoritoDAO;

    @BeforeEach
    public void prepararBaseDeDatos() {
        conexion = ConexionBD.enMemoria();
        conexion.inicializarEsquema();
        usuarioDAO = new UsuarioDAOSQLite(conexion);
        contenidoDAO = new ContenidoDAOSQLite(conexion);
        favoritoDAO = new FavoritoDAOSQLite(conexion);
    }

    @AfterEach
    public void cerrarBaseDeDatos() {
        conexion.cerrar();
    }

    /** Guardar un usuario y recuperarlo por id devuelve los mismos datos. */
    @Test
    public void guardarYRecuperarUsuario() {
        Usuario nuevo = new Usuario(0, "Ana Pérez", "ana@mail.com", Calidad.HD);
        Usuario guardado = usuarioDAO.guardar(nuevo);

        assertTrue(guardado.getId() > 0, "La BD debe asignar un id");

        Optional<Usuario> recuperado = usuarioDAO.buscarPorId(guardado.getId());
        assertTrue(recuperado.isPresent());
        assertEquals("Ana Pérez", recuperado.get().getNombre());
        assertEquals("ana@mail.com", recuperado.get().getEmail());
        assertEquals(Calidad.HD, recuperado.get().getPlan());
    }

    /** Cada tipo de contenido vuelve de la BD como su subclase correcta. */
    @Test
    public void cadaContenidoVuelveConSuTipo() {
        contenidoDAO.guardar(new Pelicula(0, "Inception", Genero.CIENCIA_FICCION,
                2010, 148, "Sueños dentro de sueños.", "Christopher Nolan"));
        contenidoDAO.guardar(new Serie(0, "Dark", Genero.DRAMA,
                2017, 60, "Viajes en el tiempo.", 3, 26));
        contenidoDAO.guardar(new Documental(0, "Cosmos", Genero.DOCUMENTAL_NATURALEZA,
                1980, 60, "El universo.", "astronomía", "Carl Sagan"));

        List<Contenido> catalogo = contenidoDAO.listarTodos();
        assertEquals(3, catalogo.size());

        // Verificamos que la reconstrucción polimórfica funcionó (instanceof).
        assertTrue(catalogo.get(0) instanceof Pelicula);
        assertTrue(catalogo.get(1) instanceof Serie);
        assertTrue(catalogo.get(2) instanceof Documental);

        // Y que los atributos propios se guardaron y recuperaron bien.
        Serie serie = (Serie) catalogo.get(1);
        assertEquals(3, serie.getNumeroTemporadas());
        assertEquals(26, serie.getNumeroEpisodios());
        Documental doc = (Documental) catalogo.get(2);
        assertEquals("Carl Sagan", doc.getNarrador());
    }

    /** Actualizar y eliminar un contenido funcionan. */
    @Test
    public void actualizarYEliminar() {
        Contenido peli = contenidoDAO.guardar(new Pelicula(0, "Titulo viejo",
                Genero.ACCION, 2000, 100, "Sinopsis.", "Director X"));

        // Actualizar
        peli.setTitulo("Título nuevo");
        contenidoDAO.actualizar(peli);
        assertEquals("Título nuevo", contenidoDAO.buscarPorId(peli.getId()).get().getTitulo());

        // Eliminar
        contenidoDAO.eliminar(peli.getId());
        assertTrue(contenidoDAO.buscarPorId(peli.getId()).isEmpty());
    }

    /** Agregar y listar favoritos funciona (relación muchos-a-muchos). */
    @Test
    public void favoritosMuchosAMuchos() {
        Usuario usuario = usuarioDAO.guardar(
                new Usuario(0, "Luis", "luis@mail.com", Calidad.SD));
        Contenido peli = contenidoDAO.guardar(new Pelicula(0, "Matrix",
                Genero.CIENCIA_FICCION, 1999, 136, "La realidad no es real.", "Wachowski"));
        Contenido serie = contenidoDAO.guardar(new Serie(0, "Friends",
                Genero.COMEDIA, 1994, 22, "Seis amigos.", 10, 236));

        favoritoDAO.agregarFavorito(usuario.getId(), peli.getId());
        favoritoDAO.agregarFavorito(usuario.getId(), serie.getId());
        favoritoDAO.agregarFavorito(usuario.getId(), peli.getId()); // repetido: no duplica

        List<Contenido> favoritos = favoritoDAO.listarFavoritosDeUsuario(usuario.getId());
        assertEquals(2, favoritos.size());

        // Quitar uno
        favoritoDAO.eliminarFavorito(usuario.getId(), peli.getId());
        List<Contenido> tras = favoritoDAO.listarFavoritosDeUsuario(usuario.getId());
        assertEquals(1, tras.size());
        assertEquals("Friends", tras.get(0).getTitulo());
    }

    /** Buscar por título parcial es insensible a mayúsculas. */
    @Test
    public void busquedaParcialInsensible() {
        contenidoDAO.guardar(new Pelicula(0, "Matrix", Genero.CIENCIA_FICCION,
                1999, 136, "...", "Wachowski"));

        assertFalse(contenidoDAO.buscarPorTituloParcial("matri").isEmpty());
        assertFalse(contenidoDAO.buscarPorTituloParcial("MATRIX").isEmpty());
        assertFalse(contenidoDAO.buscarPorTituloParcial("atri").isEmpty());
        assertTrue(contenidoDAO.buscarPorTituloParcial("zzz").isEmpty());
    }
}
