package com.streamflow.modelo;

/**
 * Usuario de la plataforma StreamFlow.
 *
 * <p>Guarda su plan de calidad ({@link Calidad}), pero <b>no</b> guarda el
 * costo: el costo siempre se calcula en el servicio a partir del plan.</p>
 */
public class Usuario {

    private int id;              // 0 mientras no esté guardado; la BD lo asigna
    private String nombre;
    private String email;
    private Calidad plan;

    public Usuario(int id, String nombre, String email, Calidad plan) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.plan = plan;
    }

    public int getId() {
        return id;
    }

    /** La base de datos asigna el id tras insertar; por eso es modificable. */
    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Calidad getPlan() {
        return plan;
    }

    public void setPlan(Calidad plan) {
        this.plan = plan;
    }

    @Override
    public String toString() {
        return nombre + " (" + email + ")";
    }
}
