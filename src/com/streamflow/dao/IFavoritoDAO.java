package com.streamflow.dao;

import java.util.List;

import com.streamflow.modelo.Contenido;

/**
 * Contrato de acceso a datos para la relación muchos-a-muchos entre usuarios
 * y contenidos (tabla {@code favoritos}).
 */
public interface IFavoritoDAO {

    /** Marca un contenido como favorito de un usuario (idempotente). */
    void agregarFavorito(int usuarioId, int contenidoId);

    void eliminarFavorito(int usuarioId, int contenidoId);

    /** Devuelve los contenidos favoritos del usuario (mezcla de tipos). */
    List<Contenido> listarFavoritosDeUsuario(int usuarioId);
}
