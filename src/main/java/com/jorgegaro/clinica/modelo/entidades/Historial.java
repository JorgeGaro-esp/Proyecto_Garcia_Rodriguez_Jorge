package com.jorgegaro.clinica.modelo.entidades;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * Historial de un paciente: número de historia, descripción y sus alergias.
 *
 * Las alergias están en ficheros, no en la BD. Por eso en la tabla
 * "historial_alergia" solo se guardan sus ids.
 */
@Entity
@Table(name = "historial")
public class Historial {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "num_historia")
	private Long numeroHistoria;

	@Column(name = "descripcion", columnDefinition = "TEXT")
	private String descripcion;

	@OneToOne
	@JoinColumn(name = "paciente_id", nullable = false, unique = true)
	private Paciente paciente;

	// Ids de las alergias del historial (tabla historial_alergia)
	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "historial_alergia", joinColumns = @JoinColumn(name = "historial_id"))
	@Column(name = "alergia_id")
	private List<Long> idsAlergias = new ArrayList<>();

	public Historial() {
	}

	public Historial(Long numeroHistoria, String descripcion) {
		this.numeroHistoria = numeroHistoria;
		this.descripcion = descripcion;
	}

	public Long getNumeroHistoria() {
		return numeroHistoria;
	}

	public void setNumeroHistoria(Long numeroHistoria) {
		this.numeroHistoria = numeroHistoria;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public Paciente getPaciente() {
		return paciente;
	}

	// Mantiene los dos lados de la relacion
	public void setPaciente(Paciente paciente) {
		if (this.paciente == paciente) {
			return;
		}
		Paciente anterior = this.paciente;
		this.paciente = paciente;
		if (anterior != null && anterior.getHistorial() == this) {
			anterior.setHistorial(null);
		}
		if (paciente != null && paciente.getHistorial() != this) {
			paciente.setHistorial(this);
		}
	}

	public List<Long> getIdsAlergias() {
		return idsAlergias;
	}

	public void setIdsAlergias(List<Long> idsAlergias) {
		this.idsAlergias = idsAlergias;
	}

	public void agregarAlergia(long idAlergia) {
		if (!idsAlergias.contains(idAlergia)) {
			idsAlergias.add(idAlergia);
		}
	}

	public void eliminarAlergia(long idAlergia) {
		idsAlergias.remove(Long.valueOf(idAlergia));
	}

	@Override
	public String toString() {
		return "Historial [numeroHistoria=" + numeroHistoria + ", descripcion=" + descripcion + ", alergias="
				+ idsAlergias + "]";
	}

}
