package com.jorgegaro.clinica.modelo.entidades;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Especialidad médica de un cirujano, con su id y su nombre. Son 8 fijas, las
 * mete el script SQL.
 */
@Entity
@Table(name = "especialidad")
public class Especialidad {

	@Id
	private Integer id;

	@Column(name = "nombre", nullable = false, unique = true, length = 50)
	private String nombre;

	protected Especialidad() {
	}

	public Especialidad(int id, String nombre) {
		this.id = id;
		this.nombre = nombre;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	// Dos especialidades son la misma si tienen el mismo id
	@Override
	public boolean equals(Object o) {
		return o instanceof Especialidad e && Objects.equals(id, e.id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return nombre;
	}

}
