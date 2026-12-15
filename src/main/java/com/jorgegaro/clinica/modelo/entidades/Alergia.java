package com.jorgegaro.clinica.modelo.entidades;

import java.io.Serializable;

/**
 * Alergia de un historial, con su medicamento. No va a la BD: se guarda en un
 * fichero (por eso es Serializable). Los historiales solo guardan su id.
 */
public class Alergia implements Serializable {

	private static final long serialVersionUID = 1L;

	private long id;
	private String nombreA;
	private Medicamento medicamento;

	public Alergia() {
	}

	public Alergia(long id, String nombreA, Medicamento medicamento) {
		this.id = id;
		this.nombreA = nombreA;
		setMedicamento(medicamento);
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNombreA() {
		return nombreA;
	}

	public void setNombreA(String nombreA) {
		this.nombreA = nombreA;
	}

	public Medicamento getMedicamento() {
		return medicamento;
	}

	// Mantiene los dos lados de la relacion
	public void setMedicamento(Medicamento nuevo) {
		if (this.medicamento == nuevo) {
			return;
		}
		if (this.medicamento != null) {
			this.medicamento.getAlergias().remove(this);
		}
		this.medicamento = nuevo;
		if (nuevo != null && !nuevo.getAlergias().contains(this)) {
			nuevo.getAlergias().add(this);
		}
	}

	@Override
	public String toString() {
		return "Alergia [id=" + id + ", nombreA=" + nombreA + ", medicamento="
				+ (medicamento != null ? medicamento.getNombreM() : null) + "]";
	}

}
