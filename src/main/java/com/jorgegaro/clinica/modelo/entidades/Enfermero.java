package com.jorgegaro.clinica.modelo.entidades;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

/**
 * Empleado de tipo enfermero. Además de los datos comunes, tiene su categoría
 * (A, B o C) (tabla "enfermero").
 */
@Entity
@Table(name = "enfermero")
@DiscriminatorValue("ENFERMERO")
@PrimaryKeyJoinColumn(name = "empleado_id")
public class Enfermero extends Empleado {

	@Column(name = "categoria", nullable = false, length = 1)
	private char categoria; // 'A', 'B' o 'C'

	protected Enfermero() {
	}

	public Enfermero(Long id, String nombre, String apellidos, String telefono, String email, String nif,
			String direccion, String usuario, String password, char categoria) {
		super(id, nombre, apellidos, telefono, email, nif, direccion, usuario, password);
		this.categoria = categoria;
	}

	public char getCategoria() {
		return categoria;
	}

	public void setCategoria(char categoria) {
		this.categoria = categoria;
	}

}
