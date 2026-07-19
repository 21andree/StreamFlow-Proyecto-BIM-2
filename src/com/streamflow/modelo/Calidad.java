package com.streamflow.modelo;

/**
 * Plan de calidad de la suscripción. Es la pieza clave para cumplir OCP
 * en el cálculo del costo mensual.
 *
 * <p>Cada constante <b>lleva su propio precio adentro</b>. Así, calcular el
 * costo NO necesita ningún {@code switch} ni {@code if/else}: basta con
 * {@code usuario.getPlan().getPrecio()}. Si mañana se agrega un plan nuevo
 * (por ejemplo "8K"), solo se añade una constante aquí y el resto del
 * sistema sigue funcionando sin tocar una sola línea.</p>
 */
public enum Calidad {

    CUATRO_K("4K", 15.99),
    HD("HD", 10.99),
    SD("SD", 7.99);

    /** Nombre corto para mostrar en la interfaz ("4K", "HD", "SD"). */
    private final String etiqueta;

    /** Precio mensual en dólares asociado a este plan. */
    private final double precioMensual;

    Calidad(String etiqueta, double precioMensual) {
        this.etiqueta = etiqueta;
        this.precioMensual = precioMensual;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public double getPrecio() {
        return precioMensual;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
