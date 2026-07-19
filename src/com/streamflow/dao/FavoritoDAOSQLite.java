package com.streamflow.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.streamflow.modelo.Contenido;

/**
 * Implementación SQLite de {@link IFavoritoDAO}. Gestiona la tabla intermedia
 * {@code favoritos} (relación muchos-a-muchos).
 */
public class FavoritoDAOSQLite implements IFavoritoDAO {

    private final ConexionBD conexionBD;
    private final ContenidoFactory factory = new ContenidoFactory();

    public FavoritoDAOSQLite(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    @Override
    public void agregarFavorito(int usuarioId, int contenidoId) {
        // INSERT OR IGNORE: si ya era favorito, no falla ni duplica (idempotente).
        String sql = "INSERT OR IGNORE INTO favoritos(usuario_id, contenido_id) VALUES(?, ?)";
        Connection con = conexionBD.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setInt(2, contenidoId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Error al agregar el favorito", e);
        }
    }

    @Override
    public void eliminarFavorito(int usuarioId, int contenidoId) {
        String sql = "DELETE FROM favoritos WHERE usuario_id = ? AND contenido_id = ?";
        Connection con = conexionBD.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setInt(2, contenidoId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Error al eliminar el favorito", e);
        }
    }

    @Override
    public List<Contenido> listarFavoritosDeUsuario(int usuarioId) {
        // JOIN con contenidos para traer el contenido completo de cada favorito.
        String sql = "SELECT c.* FROM contenidos c "
                + "JOIN favoritos f ON f.contenido_id = c.id "
                + "WHERE f.usuario_id = ? ORDER BY c.titulo";
        Connection con = conexionBD.getConexion();
        List<Contenido> favoritos = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    favoritos.add(factory.crearDesde(rs));  // mezcla polimórfica de tipos
                }
            }
            return favoritos;
        } catch (SQLException e) {
            throw new DAOException("Error al listar los favoritos del usuario " + usuarioId, e);
        }
    }
}
