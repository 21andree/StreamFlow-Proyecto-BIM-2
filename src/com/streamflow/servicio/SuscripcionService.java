package com.streamflow.servicio;

import com.streamflow.dao.IUsuarioDAO;
import com.streamflow.modelo.Calidad;
import com.streamflow.modelo.Usuario;

/**
 * Lógica de negocio de las suscripciones.
 *
 * <p>Depende de la <b>interfaz</b> {@link IUsuarioDAO}, no de su implementación
 * concreta (DIP): se le inyecta por constructor.</p>
 */
public class SuscripcionService {

    private final IUsuarioDAO usuarioDAO;

    public SuscripcionService(IUsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    /**
     * Costo mensual del usuario según su plan.
     *
     * <p>Fíjate que NO hay ningún {@code switch} ni {@code if} por plan: el
     * precio lo aporta el propio enum {@link Calidad}. Ese es el beneficio de
     * OCP: agregar un plan nuevo no cambia este método.</p>
     */
    public double calcularCostoMensual(Usuario usuario) {
        return usuario.getPlan().getPrecio();
    }

    /**
     * Cambia el plan del usuario y lo persiste. El nuevo costo no se guarda:
     * se reflejará automáticamente la próxima vez que se calcule.
     */
    public void cambiarPlan(Usuario usuario, Calidad nuevoPlan) {
        usuario.setPlan(nuevoPlan);
        usuarioDAO.actualizar(usuario);
    }
}
