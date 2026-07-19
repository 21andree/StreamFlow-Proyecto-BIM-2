package com.streamflow.controlador;

import java.util.List;

import com.streamflow.dao.IUsuarioDAO;
import com.streamflow.modelo.Contenido;
import com.streamflow.modelo.Genero;
import com.streamflow.modelo.Usuario;
import com.streamflow.servicio.RecomendacionService;

/**
 * Controlador de la pestaña de recomendaciones.
 */
public class RecomendacionController {

    private final RecomendacionService recomendacionService;
    private final IUsuarioDAO usuarioDAO;

    public RecomendacionController(RecomendacionService recomendacionService,
                                   IUsuarioDAO usuarioDAO) {
        this.recomendacionService = recomendacionService;
        this.usuarioDAO = usuarioDAO;
    }

    public List<Usuario> listarUsuarios() {
        return usuarioDAO.listarTodos();
    }

    public List<Contenido> recomendarPara(Usuario usuario) {
        return recomendacionService.recomendarPara(usuario);
    }

    public List<Genero> generosDominantes(Usuario usuario) {
        return recomendacionService.generosDominantes(usuario);
    }
}
