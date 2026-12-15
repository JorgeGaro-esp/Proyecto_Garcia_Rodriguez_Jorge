package com.jorgegaro.clinica.modelo.entidades;

import java.time.LocalDateTime;

/**
 * Tipo de cita en la que enfermería añade una anotación al informe del
 * tratamiento.
 */
public class Revision extends Cita {

    // Atributos
    // Anotacion sencilla que se agrega al informe en la revision
    private String anotacion;

    // Constructores
    public Revision() {
    }

    public Revision(long id, LocalDateTime fechaYHora, String anotacion) {
        // Los datos comunes de la cita los guarda la clase padre (Cita)
        super(id, fechaYHora);
        this.anotacion = anotacion;
    }

    // Getter y Setter
    public String getAnotacion() {
        return anotacion;
    }

    public void setAnotacion(String anotacion) {
        this.anotacion = anotacion;
    }

    // Metodos
    @Override
    public String toString() {
        return "Revision [id=" + getId() + ", fechaYHora=" + getFechaYHoraFormateada() + ", anotacion=" + anotacion
                + "]";
    }
}
