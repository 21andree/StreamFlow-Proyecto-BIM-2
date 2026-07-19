package com.streamflow.controlador;

import java.util.List;

import com.streamflow.dao.IContenidoDAO;
import com.streamflow.dao.IFavoritoDAO;
import com.streamflow.dao.IUsuarioDAO;
import com.streamflow.modelo.Calidad;
import com.streamflow.modelo.Contenido;
import com.streamflow.modelo.Usuario;
import com.streamflow.servicio.SuscripcionService;

/**
 * Controlador de usuarios: altas/bajas/ediciones, cambio de plan, cálculo de
 * costo (vía servicio) y gestión de favoritos.
 */
public class UsuarioController {

    private final IUsuarioDAO usuarioDAO;
    private final IFavoritoDAO favoritoDAO;
    private final IContenidoDAO contenidoDAO;
    private final SuscripcionService suscripcionService;

    public UsuarioController(IUsuarioDAO usuarioDAO, IFavoritoDAO favoritoDAO,
                             IContenidoDAO contenidoDAO, SuscripcionService suscripcionService) {
        this.usuarioDAO = usuarioDAO;
        this.favoritoDAO = favoritoDAO;
        this.contenidoDAO = contenidoDAO;
        this.suscripcionService = suscripcionService;
    }

    // ----- CRUD de usuarios -----

    public List<Usuario> listarUsuarios() {
        return usuarioDAO.listarTodos();
    }

    public Usuario agregar(String nombre, String email, Calidad plan) {
        return usuarioDAO.guardar(new Usuario(0, nombre, email, plan));
    }

    public void actualizar(Usuario usuario) {
        usuarioDAO.actualizar(usuario);
    }

    public void eliminar(int id) {
        usuarioDAO.eliminar(id);
    }

    // ----- Plan y costo (delegado al servicio) -----

    public void cambiarPlan(Usuario usuario, Calidad nuevoPlan) {
        suscripcionService.cambiarPlan(usuario, nuevoPlan);
    }

    /** El costo NUNCA se lee de la BD: siempre se calcula aquí en vivo. */
    public double calcularCosto(Usuario usuario) {
        return suscripcionService.calcularCostoMensual(usuario);
    }

    // ----- Favoritos -----

    public List<Contenido> listarFavoritos(int usuarioId) {
        return favoritoDAO.listarFavoritosDeUsuario(usuarioId);
    }

    public void agregarFavorito(int usuarioId, int contenidoId) {
        favoritoDAO.agregarFavorito(usuarioId, contenidoId);
    }

    public void quitarFavorito(int usuarioId, int contenidoId) {
        favoritoDAO.eliminarFavorito(usuarioId, contenidoId);
    }

    /** Para el buscador con autocompletado del diálogo de favoritos. */
    public List<Contenido> buscarContenidoPorTitulo(String texto) {
        return contenidoDAO.buscarPorTituloParcial(texto);
    }
}
