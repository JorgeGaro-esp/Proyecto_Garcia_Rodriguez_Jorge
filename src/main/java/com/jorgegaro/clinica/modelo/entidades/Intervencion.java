package com.jorgegaro.clinica.modelo.entidades;

import java.time.LocalDateTime;

/**
 * Tipo de cita que guarda su duración en minutos.
 */
public class Intervencion extends Cita {

    // Atributos
    // Duracion de la intervencion en minutos
    private int minutos;

    // Constructores
    public Intervencion() {
    }

    public Intervencion(long id, LocalDateTime fechaYHora, int minutos) {
        // Los datos comunes de la cita los guarda la clase padre (Cita)
        super(id, fechaYHora);
        this.minutos = minutos;
    }

    // Getter y Setter
    public int getMinutos() {
        return minutos;
    }

    public void setMinutos(int minutos) {
        this.minutos = minutos;
    }

    // Metodos
    @Override
    public String toString() {
        return "Intervencion [id=" + getId() + ", fechaYHora=" + getFechaYHoraFormateada() + ", minutos=" + minutos
                + "]";
    }
}
