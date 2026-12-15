package com.jorgegaro.clinica.modelo.entidades;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

/**
 * Paciente de la clínica, con sus datos personales, su historial y sus
 * tratamientos. Al guardar el paciente se guarda también su historial
 * (cascade).
 */
@Entity
@Table(name = "paciente")
public class Paciente {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "nombre_completo", nullable = false, length = 160)
	private String nombreP;

	@Column(name = "fecha_nacimiento", nullable = false)
	private LocalDate fechaNacimiento;

	@Column(name = "telefono", nullable = false, length = 20)
	private String telefono;

	@Column(name = "email", nullable = false, length = 100)
	private String email;

	@Column(name = "direccion", nullable = false, length = 150)
	private String direccion;

	@Column(name = "nif", nullable = false, unique = true, length = 12)
	private String nif; // NIF/NIE

	// Un paciente tiene un historial. El que guarda la relacion es Historial
	// (columna paciente_id)
	@OneToOne(mappedBy = "paciente", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	private Historial historial;

	// Los tratamientos todavia no los usa ninguna pantalla: no se guardan con JPA
	@Transient
	private List<Tratamiento> tratamientos = new ArrayList<>();

	public Paciente() {
	}

	public Paciente(Long id, String nombreP, LocalDate fechaNacimiento, String telefono, String email,
			String direccion, String nif) {
		this.id = id;
		this.nombreP = nombreP;
		this.fechaNacimiento = fechaNacimiento;
		this.telefono = telefono;
		this.email = email;
		this.direccion = direccion;
		this.nif = nif;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNombreP() {
		return nombreP;
	}

	public void setNombreP(String nombreP) {
		this.nombreP = nombreP;
	}

	public LocalDate getFechaNacimiento() {
		return fechaNacimiento;
	}

	public void setFechaNacimiento(LocalDate fechaNacimiento) {
		this.fechaNacimiento = fechaNacimiento;
	}

	public String getTelefono() {
		return telefono;
	}

	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public String getNif() {
		return nif;
	}

	public void setNif(String nif) {
		this.nif = nif;
	}

	public Historial getHistorial() {
		return historial;
	}

	// Mantiene los dos lados de la relacion
	public void setHistorial(Historial historial) {
		if (this.historial == historial) {
			return;
		}
		Historial anterior = this.historial;
		this.historial = historial;
		if (anterior != null && anterior.getPaciente() == this) {
			anterior.setPaciente(null);
		}
		if (historial != null && historial.getPaciente() != this) {
			historial.setPaciente(this);
		}
	}

	public List<Tratamiento> getTratamientos() {
		return tratamientos;
	}

	public void setTratamientos(List<Tratamiento> tratamientos) {
		this.tratamientos = tratamientos;
	}

	public void agregarTratamiento(Tratamiento tratamiento) {
		if (!tratamientos.contains(tratamiento)) {
			tratamientos.add(tratamiento);
		}
		tratamiento.setPaciente(this);
	}

	public void eliminarTratamiento(Tratamiento tratamiento) {
		if (tratamientos.remove(tratamiento)) {
			tratamiento.setPaciente(null);
		}
	}

	@Override
	public String toString() {
		return "Paciente [id=" + id + ", nombreP=" + nombreP + ", fechaNacimiento=" + fechaNacimiento + ", telefono="
				+ telefono + ", email=" + email + ", direccion=" + direccion + ", nif=" + nif + "]";
	}

}
