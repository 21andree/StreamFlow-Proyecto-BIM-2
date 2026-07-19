package com.streamflow.controlador;

import java.util.List;

import com.streamflow.dao.IContenidoDAO;
import com.streamflow.modelo.Contenido;

/**
 * Controlador del catálogo de contenidos. Intermediario entre la vista Swing
 * y el acceso a datos. La vista nunca habla con el DAO directamente.
 */
public class ContenidoController {

    private final IContenidoDAO contenidoDAO;

    public ContenidoController(IContenidoDAO contenidoDAO) {
        this.contenidoDAO = contenidoDAO;
    }

    public List<Contenido> listarContenidos() {
        return contenidoDAO.listarTodos();
    }

    public Contenido guardar(Contenido contenido) {
        return contenidoDAO.guardar(contenido);
    }

    public void actualizar(Contenido contenido) {
        contenidoDAO.actualizar(contenido);
    }

    public void eliminar(int id) {
        contenidoDAO.eliminar(id);
    }

    /** Usado por el buscador con autocompletado (coincidencia parcial). */
    public List<Contenido> buscarPorTitulo(String texto) {
        return contenidoDAO.buscarPorTituloParcial(texto);
    }
}
