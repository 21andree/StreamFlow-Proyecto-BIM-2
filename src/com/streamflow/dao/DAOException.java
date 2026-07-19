package com.streamflow.dao;

/**
 * Excepción propia de la capa de acceso a datos.
 *
 * <p>Envuelve las {@code SQLException} (que son "checked") en una excepción
 * no verificada. Así las interfaces DAO y las capas superiores (servicios,
 * controladores, vista) NO quedan atadas a JDBC ni obligadas a capturar
 * SQLException por todos lados. Esto refuerza la inversión de dependencias:
 * quien usa un DAO no sabe —ni le importa— que por dentro hay SQLite.</p>
 */
public class DAOException extends RuntimeException {

    public DAOException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
