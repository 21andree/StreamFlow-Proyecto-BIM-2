package com.streamflow.dao;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Verifica el sembrado de datos de ejemplo ({@link DatosEjemplo}), que es el
 * código que se ejecuta la primera vez que se abre la aplicación.
 */
public class SembradoTest {

    private ConexionBD conexion;
    private DatosEjemplo sembrador;
    private IContenidoDAO contenidoDAO;
    private IUsuarioDAO usuarioDAO;

    @BeforeEach
    public void preparar() {
        conexion = ConexionBD.enMemoria();
        conexion.inicializarEsquema();
        usuarioDAO = new UsuarioDAOSQLite(conexion);
        contenidoDAO = new ContenidoDAOSQLite(conexion);
        IFavoritoDAO favoritoDAO = new FavoritoDAOSQLite(conexion);
        sembrador = new DatosEjemplo(usuarioDAO, contenidoDAO, favoritoDAO);
    }

    @AfterEach
    public void cerrar() {
        conexion.cerrar();
    }

    /** Sembrar puebla el catálogo y los usuarios de ejemplo. */
    @Test
    public void sembradoPuebla() {
        sembrador.sembrarSiVacio();
        assertEquals(8, contenidoDAO.listarTodos().size());
        assertEquals(3, usuarioDAO.listarTodos().size());
    }

    /** Sembrar dos veces no duplica datos (es idempotente). */
    @Test
    public void sembradoNoDuplica() {
        sembrador.sembrarSiVacio();
        sembrador.sembrarSiVacio(); // segunda vez: no debe agregar nada
        assertEquals(8, contenidoDAO.listarTodos().size());
        assertEquals(3, usuarioDAO.listarTodos().size());
    }
}
