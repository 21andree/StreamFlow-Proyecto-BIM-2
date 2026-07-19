package com.streamflow.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.streamflow.modelo.Contenido;
import com.streamflow.modelo.Genero;

/**
 * Implementación SQLite de {@link IContenidoDAO}.
 *
 * <p>Guardar es polimórfico: usa {@code contenido.getTipo()} y el
 * {@link ContenidoFactory} para las columnas extra, sin preguntar por el tipo
 * concreto. Leer delega en el factory la construcción de la subclase.</p>
 */
public class ContenidoDAOSQLite implements IContenidoDAO {

    private final ConexionBD conexionBD;
    private final ContenidoFactory factory = new ContenidoFactory();

    public ContenidoDAOSQLite(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    @Override
    public Contenido guardar(Contenido contenido) {
        String sql = "INSERT INTO contenidos"
                + "(tipo, titulo, genero, anio, duracion_minutos, sinopsis,"
                + " atributo_extra_1, atributo_extra_2) VALUES(?,?,?,?,?,?,?,?)";
        Connection con = conexionBD.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            rellenar(ps, contenido);
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    contenido.setId(claves.getInt(1));
                }
            }
            return contenido;
        } catch (SQLException e) {
            throw new DAOException("Error al guardar el contenido", e);
        }
    }

    @Override
    public Optional<Contenido> buscarPorId(int id) {
        String sql = "SELECT * FROM contenidos WHERE id = ?";
        Connection con = conexionBD.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(factory.crearDesde(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DAOException("Error al buscar el contenido con id " + id, e);
        }
    }

    @Override
    public List<Contenido> listarTodos() {
        String sql = "SELECT * FROM contenidos ORDER BY id";
        return consultarLista(sql, ps -> { });
    }

    @Override
    public void actualizar(Contenido contenido) {
        String sql = "UPDATE contenidos SET tipo = ?, titulo = ?, genero = ?, anio = ?,"
                + " duracion_minutos = ?, sinopsis = ?, atributo_extra_1 = ?,"
                + " atributo_extra_2 = ? WHERE id = ?";
        Connection con = conexionBD.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            rellenar(ps, contenido);
            ps.setInt(9, contenido.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Error al actualizar el contenido con id " + contenido.getId(), e);
        }
    }

    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM contenidos WHERE id = ?";
        Connection con = conexionBD.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Error al eliminar el contenido con id " + id, e);
        }
    }

    @Override
    public List<Contenido> buscarPorGenero(Genero genero) {
        String sql = "SELECT * FROM contenidos WHERE genero = ? ORDER BY id";
        return consultarLista(sql, ps -> ps.setString(1, genero.name()));
    }

    @Override
    public List<Contenido> buscarPorTituloParcial(String texto) {
        // LIKE con comodines %...% => coincidencias parciales.
        // En SQLite, LIKE no distingue mayúsculas de minúsculas (para letras ASCII).
        String sql = "SELECT * FROM contenidos WHERE titulo LIKE ? ORDER BY titulo";
        String patron = "%" + (texto == null ? "" : texto) + "%";
        return consultarLista(sql, ps -> ps.setString(1, patron));
    }

    // ===================================================================
    //  APOYOS PRIVADOS (para no repetir código JDBC)
    // ===================================================================

    /** Pequeña interfaz funcional para asignar los parámetros de un PreparedStatement. */
    @FunctionalInterface
    private interface Parametros {
        void aplicar(PreparedStatement ps) throws SQLException;
    }

    /** Ejecuta una consulta que devuelve varios contenidos y los construye. */
    private List<Contenido> consultarLista(String sql, Parametros parametros) {
        Connection con = conexionBD.getConexion();
        List<Contenido> lista = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            parametros.aplicar(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(factory.crearDesde(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new DAOException("Error al consultar contenidos", e);
        }
    }

    /** Rellena los 8 primeros parámetros comunes a INSERT y UPDATE. */
    private void rellenar(PreparedStatement ps, Contenido c) throws SQLException {
        ps.setString(1, c.getTipo());                 // polimórfico: sin switch
        ps.setString(2, c.getTitulo());
        ps.setString(3, c.getGenero().name());
        ps.setInt(4, c.getAnioPublicacion());
        ps.setInt(5, c.getDuracionMinutos());
        ps.setString(6, c.getSinopsis());
        ps.setString(7, factory.atributoExtra1(c));   // mapeo aislado en el factory
        ps.setString(8, factory.atributoExtra2(c));
    }
}
