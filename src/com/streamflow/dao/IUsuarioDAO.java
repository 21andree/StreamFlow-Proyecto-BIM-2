package com.streamflow.dao;

import java.util.List;
import java.util.Optional;

import com.streamflow.modelo.Usuario;

/**
 * Contrato de acceso a datos para {@link Usuario} (CRUD completo).
 *
 * <p>Las capas superiores dependen de esta interfaz, no de la implementación
 * concreta SQLite (inversión de dependencias, DIP).</p>
 */
public interface IUsuarioDAO {

    /** Inserta el usuario y le asigna el id generado por la BD. */
    Usuario guardar(Usuario usuario);

    /** Busca por id; devuelve vacío si no existe. */
    Optional<Usuario> buscarPorId(int id);

    List<Usuario> listarTodos();

    void actualizar(Usuario usuario);

    void eliminar(int id);
}
