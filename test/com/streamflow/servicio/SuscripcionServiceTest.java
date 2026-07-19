package com.streamflow.servicio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.streamflow.dao.ConexionBD;
import com.streamflow.dao.IUsuarioDAO;
import com.streamflow.dao.UsuarioDAOSQLite;
import com.streamflow.modelo.Calidad;
import com.streamflow.modelo.Usuario;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Pruebas de FACTURACIÓN ({@link SuscripcionService}).
 */
public class SuscripcionServiceTest {

    private static final double DELTA = 0.001; // tolerancia al comparar decimales

    private ConexionBD conexion;
    private IUsuarioDAO usuarioDAO;
    private SuscripcionService servicio;

    @BeforeEach
    public void preparar() {
        conexion = ConexionBD.enMemoria();
        conexion.inicializarEsquema();
        usuarioDAO = new UsuarioDAOSQLite(conexion);
        servicio = new SuscripcionService(usuarioDAO);
    }

    /** El costo mensual coincide con el precio de cada plan. */
    @Test
    public void costoSegunPlan() {
        assertEquals(15.99, servicio.calcularCostoMensual(
                new Usuario(0, "A", "a@mail.com", Calidad.CUATRO_K)), DELTA);
        assertEquals(10.99, servicio.calcularCostoMensual(
                new Usuario(0, "B", "b@mail.com", Calidad.HD)), DELTA);
        assertEquals(7.99, servicio.calcularCostoMensual(
                new Usuario(0, "C", "c@mail.com", Calidad.SD)), DELTA);
    }

    /** Cambiar de plan actualiza el costo calculado y lo persiste. */
    @Test
    public void cambiarPlanActualizaCosto() {
        Usuario usuario = usuarioDAO.guardar(
                new Usuario(0, "Ana", "ana@mail.com", Calidad.SD));
        assertEquals(7.99, servicio.calcularCostoMensual(usuario), DELTA);

        servicio.cambiarPlan(usuario, Calidad.CUATRO_K);

        // El objeto en memoria refleja el nuevo costo...
        assertEquals(15.99, servicio.calcularCostoMensual(usuario), DELTA);
        // ...y también quedó persistido en la BD.
        assertEquals(Calidad.CUATRO_K, usuarioDAO.buscarPorId(usuario.getId()).get().getPlan());
    }
}
