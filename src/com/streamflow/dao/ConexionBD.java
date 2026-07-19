package com.streamflow.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gestiona la conexión a la base de datos SQLite y la creación del esquema.
 *
 * <p>Mantiene <b>una sola conexión compartida</b>. En una app de escritorio de
 * un único administrador esto es suficiente y sencillo, y además permite usar
 * bases de datos en memoria ({@code jdbc:sqlite::memory:}) en las pruebas, que
 * viven solo mientras la conexión esté abierta.</p>
 *
 * <p>Se ofrecen dos fábricas estáticas para dejar claro el uso:
 * {@link #paraArchivo(String)} para la app real y {@link #enMemoria()} para los
 * tests. Gracias a esto, los DAOs reciben la conexión por constructor (DIP) y
 * en las pruebas se les pasa una BD aislada que nunca toca la real.</p>
 */
public class ConexionBD {

    private final String url;
    private Connection conexion;

    /** Constructor de bajo nivel; normalmente se usan las fábricas de abajo. */
    public ConexionBD(String url) {
        this.url = url;
    }

    /** Conexión a un archivo local, por ejemplo "streamflow.db". */
    public static ConexionBD paraArchivo(String rutaArchivo) {
        return new ConexionBD("jdbc:sqlite:" + rutaArchivo);
    }

    /** Conexión a una base de datos en memoria (ideal para pruebas). */
    public static ConexionBD enMemoria() {
        return new ConexionBD("jdbc:sqlite::memory:");
    }

    /**
     * Devuelve la conexión compartida, abriéndola la primera vez y activando
     * el respeto a las llaves foráneas (necesario para el ON DELETE CASCADE).
     */
    public Connection getConexion() {
        try {
            if (conexion == null || conexion.isClosed()) {
                conexion = DriverManager.getConnection(url);
                try (Statement st = conexion.createStatement()) {
                    // SQLite no respeta las FOREIGN KEY salvo que se active aquí.
                    st.execute("PRAGMA foreign_keys = ON");
                }
            }
            return conexion;
        } catch (SQLException e) {
            throw new DAOException("No se pudo abrir la conexión a la base de datos", e);
        }
    }

    /**
     * Crea las tres tablas si aún no existen. Es idempotente: se puede llamar
     * en cada arranque sin borrar datos.
     */
    public void inicializarEsquema() {
        String sqlUsuarios = """
            CREATE TABLE IF NOT EXISTS usuarios (
                id     INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                email  TEXT NOT NULL UNIQUE,
                plan   TEXT NOT NULL
            )
            """;

        String sqlContenidos = """
            CREATE TABLE IF NOT EXISTS contenidos (
                id               INTEGER PRIMARY KEY AUTOINCREMENT,
                tipo             TEXT NOT NULL,
                titulo           TEXT NOT NULL,
                genero           TEXT NOT NULL,
                anio             INTEGER,
                duracion_minutos INTEGER,
                sinopsis         TEXT,
                atributo_extra_1 TEXT,
                atributo_extra_2 TEXT
            )
            """;

        String sqlFavoritos = """
            CREATE TABLE IF NOT EXISTS favoritos (
                usuario_id   INTEGER NOT NULL,
                contenido_id INTEGER NOT NULL,
                PRIMARY KEY (usuario_id, contenido_id),
                FOREIGN KEY (usuario_id)   REFERENCES usuarios(id)   ON DELETE CASCADE,
                FOREIGN KEY (contenido_id) REFERENCES contenidos(id) ON DELETE CASCADE
            )
            """;

        try (Statement st = getConexion().createStatement()) {
            st.execute(sqlUsuarios);
            st.execute(sqlContenidos);
            st.execute(sqlFavoritos);
        } catch (SQLException e) {
            throw new DAOException("No se pudo inicializar el esquema de la base de datos", e);
        }
    }

    /** Cierra la conexión (útil al terminar la app o un test). */
    public void cerrar() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException e) {
            throw new DAOException("No se pudo cerrar la conexión", e);
        }
    }
}
