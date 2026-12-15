package com.jorgegaro.clinica.modelo.entidades;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Cita de un tratamiento, con fecha y hora. Es la clase padre de Revision e
 * Intervencion.
 */
public class Cita {

    // Atributos    
	private long id;
    private LocalDateTime fechaYHora;
    // Formato en el que se muestran la fecha y la hora de la cita
    public static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    // Tratamiento al que pertenece la cita
    private Tratamiento tratamiento;

    // Constructores
    public Cita() {
    }

    public Cita(long id, LocalDateTime fechaYHora) {
        this.id = id;
        this.fechaYHora = fechaYHora;
    }

    // Getters y Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public LocalDateTime getFechaYHora() {
        return fechaYHora;
    }

    public void setFechaYHora(LocalDateTime fechaYHora) {
        this.fechaYHora = fechaYHora;
    }

    public Tratamiento getTratamiento() {
        return tratamiento;
    }

    // Ademas de cambiar el tratamiento, mantiene sincronizadas las listas de citas
    // de los tratamientos (relacion bidireccional)
    public void setTratamiento(Tratamiento nuevo) {
        // Si es el mismo tratamiento no hacemos nada (asi evitamos un bucle infinito)
        if (this.tratamiento == nuevo) {
            return;
        }
        // Guardamos el tratamiento anterior para poder quitarle la cita
        Tratamiento anterior = this.tratamiento;
        this.tratamiento = nuevo;
        // Quitamos la cita de la lista del tratamiento anterior
        if (anterior != null) {
            anterior.getCitas().remove(this);
        }
        // Agregamos la cita a la lista del nuevo tratamiento, si todavia no estaba
        if (nuevo != null && !nuevo.getCitas().contains(this)) {
            nuevo.getCitas().add(this);
        }
    }

    // Metodos
    // Devuelve la fecha y hora de la cita como texto con el formato dd/MM/yyyy HH:mm
    public String getFechaYHoraFormateada() {
        return fechaYHora.format(FORMATO);
    }

    @Override
    public String toString() {
        return "Cita [id=" + id + ", fechaYHora=" + getFechaYHoraFormateada() + "]";
    }
}
