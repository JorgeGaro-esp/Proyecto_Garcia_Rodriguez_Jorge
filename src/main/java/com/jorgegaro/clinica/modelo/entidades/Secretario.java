package com.jorgegaro.clinica.modelo.entidades;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

/**
 * Empleado de tipo secretario. Además de los datos comunes, tiene sus años de
 * experiencia (tabla "secretario").
 */
@Entity
@Table(name = "secretario")
@DiscriminatorValue("SECRETARIO")
@PrimaryKeyJoinColumn(name = "empleado_id")
public class Secretario extends Empleado {

	@Column(name = "anios_experiencia", nullable = false)
	private int aniosExperiencia;

	protected Secretario() {
	}

	public Secretario(Long id, String nombre, String apellidos, String telefono, String email, String nif,
			String direccion, String usuario, String password, int aniosExperiencia) {
		super(id, nombre, apellidos, telefono, email, nif, direccion, usuario, password);
		this.aniosExperiencia = aniosExperiencia;
	}

	public int getAniosExperiencia() {
		return aniosExperiencia;
	}

	public void setAniosExperiencia(int aniosExperiencia) {
		this.aniosExperiencia = aniosExperiencia;
	}

}
