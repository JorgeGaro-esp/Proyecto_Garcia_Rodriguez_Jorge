package com.jorgegaro.clinica.modelo.entidades;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

/**
 * Empleado de tipo cirujano. Además de los datos de todo empleado, tiene sus
 * especialidades (tabla intermedia "cirujano_especialidad").
 */
@Entity
@Table(name = "cirujano")
@DiscriminatorValue("CIRUJANO")
@PrimaryKeyJoinColumn(name = "empleado_id")
public class Cirujano extends Empleado {

	@ManyToMany(fetch = FetchType.EAGER)
	@JoinTable(name = "cirujano_especialidad", joinColumns = @JoinColumn(name = "cirujano_id"), inverseJoinColumns = @JoinColumn(name = "especialidad_id"))
	@OrderBy("id")
	private List<Especialidad> especialidades = new ArrayList<>();

	protected Cirujano() {
	}

	public Cirujano(Long id, String nombre, String apellidos, String telefono, String email, String nif,
			String direccion, String usuario, String password) {
		super(id, nombre, apellidos, telefono, email, nif, direccion, usuario, password);
	}

	public List<Especialidad> getEspecialidades() {
		return especialidades;
	}

}
