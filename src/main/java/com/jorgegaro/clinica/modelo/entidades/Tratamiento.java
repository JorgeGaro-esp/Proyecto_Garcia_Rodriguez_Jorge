package com.jorgegaro.clinica.modelo.entidades;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Tratamiento de un paciente, con nombre, fecha de inicio y consentimiento. Se
 * hace en varias citas.
 */
public class Tratamiento {

    // Atributos
    private Long id;
    // Nombre descriptivo del tratamiento
    private String nombreT;
    private LocalDate fechaInicio;
    // Indica si el paciente da su consentimiento para recibir el tratamiento
    private boolean consentimiento;
    // Paciente al que pertenece el tratamiento
    private Paciente paciente;
    // Citas en las que se va desarrollando el tratamiento
    private List<Cita> citas = new ArrayList<>();

    // Constructores
    public Tratamiento() {
    }

    public Tratamiento(long id, String nombreT, LocalDate fechaInicio, boolean consentimiento) {
        this.id = id;
        this.nombreT = nombreT;
        this.fechaInicio = fechaInicio;
        this.consentimiento = consentimiento;
    }

    // Getters y Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNombreT() {
        return nombreT;
    }

    public void setNombreT(String nombreT) {
        this.nombreT = nombreT;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public boolean isConsentimiento() {
        return consentimiento;
    }

    public void setConsentimiento(boolean consentimiento) {
        this.consentimiento = consentimiento;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    // Ademas de cambiar el paciente, mantiene sincronizadas las listas de tratamientos
    // de los pacientes (relacion bidireccional)
    public void setPaciente(Paciente nuevo) {
        // Si es el mismo paciente no hacemos nada (asi evitamos un bucle infinito)
        if (this.paciente == nuevo) {
            return;
        }
        // Guardamos el paciente anterior para poder quitarle el tratamiento
        Paciente anterior = this.paciente;
        this.paciente = nuevo;
        // Quitamos el tratamiento de la lista del paciente anterior
        if (anterior != null) {
            anterior.getTratamientos().remove(this);
        }
        // Agregamos el tratamiento a la lista del nuevo paciente, si todavia no estaba
        if (nuevo != null && !nuevo.getTratamientos().contains(this)) {
            nuevo.getTratamientos().add(this);
        }
    }

    public List<Cita> getCitas() {
        return citas;
    }

    public void setCitas(List<Cita> citas) {
        this.citas = citas;
    }

 
    // Agrega una cita al tratamiento y le indica a la cita cual es su tratamiento
    public void agregarCita(Cita cita) {
        // Solo la agregamos si todavia no esta
        if (!citas.contains(cita)) {
            citas.add(cita);
        }
        // Actualizamos el tratamiento de la cita
        cita.setTratamiento(this);
    }

    // Quita la cita del tratamiento
    public void eliminarCita(Cita cita) {
        // Si estaba en la lista, tambien le quitamos el tratamiento a la cita
        if (citas.remove(cita)) {
            cita.setTratamiento(null);
        }
    }

    @Override
    public String toString() {
        return "Tratamiento [id=" + id + ", nombreT=" + nombreT + ", fechaInicio=" + fechaInicio
                + ", consentimiento=" + consentimiento + ", citas=" + citas + "]";
    }
}
