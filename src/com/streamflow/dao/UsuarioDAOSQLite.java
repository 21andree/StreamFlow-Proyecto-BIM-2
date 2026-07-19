package com.streamflow.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.streamflow.modelo.Calidad;
import com.streamflow.modelo.Usuario;

/**
 * Implementación SQLite de {@link IUsuarioDAO}. Es de las pocas clases del
 * proyecto que contienen SQL/JDBC.
 */
public class UsuarioDAOSQLite implements IUsuarioDAO {

    private final ConexionBD conexionBD;

    /** La conexión se inyecta por constructor (DIP): en tests se pasa una BD en memoria. */
    public UsuarioDAOSQLite(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    @Override
    public Usuario guardar(Usuario usuario) {
        String sql = "INSERT INTO usuarios(nombre, email, plan) VALUES(?, ?, ?)";
        Connection con = conexionBD.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getEmail());
            ps.setString(3, usuario.getPlan().name());  // guardamos el nombre del enum
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    usuario.setId(claves.getInt(1));  // la BD asignó el id
                }
            }
            return usuario;
        } catch (SQLException e) {
            throw new DAOException("Error al guardar el usuario", e);
        }
    }

    @Override
    public Optional<Usuario> buscarPorId(int id) {
        String sql = "SELECT * FROM usuarios WHERE id = ?";
        Connection con = conexionBD.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(construir(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DAOException("Error al buscar el usuario con id " + id, e);
        }
    }

    @Override
    public List<Usuario> listarTodos() {
        String sql = "SELECT * FROM usuarios ORDER BY id";
        Connection con = conexionBD.getConexion();
        List<Usuario> usuarios = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(construir(rs));
            }
            return usuarios;
        } catch (SQLException e) {
            throw new DAOException("Error al listar los usuarios", e);
        }
    }

    @Override
    public void actualizar(Usuario usuario) {
        String sql = "UPDATE usuarios SET nombre = ?, email = ?, plan = ? WHERE id = ?";
        Connection con = conexionBD.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getEmail());
            ps.setString(3, usuario.getPlan().name());
            ps.setInt(4, usuario.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Error al actualizar el usuario con id " + usuario.getId(), e);
        }
    }

    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM usuarios WHERE id = ?";
        Connection con = conexionBD.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Error al eliminar el usuario con id " + id, e);
        }
    }

    /** Convierte la fila actual del ResultSet en un objeto Usuario. */
    private Usuario construir(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("email"),
                Calidad.valueOf(rs.getString("plan"))  // texto del enum -> constante
        );
    }
}
