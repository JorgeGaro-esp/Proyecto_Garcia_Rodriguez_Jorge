package com.jorgegaro.clinica.modelo.entidades;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

/**
 * Empleado de la clínica. Es la clase padre de Secretario, Enfermero y
 * Cirujano y guarda los datos que tienen en común.
 *
 * JPA: tabla "empleado" + una tabla por cada tipo (JOINED). La columna "tipo"
 * dice de qué clase es cada empleado.
 */
@Entity
@Table(name = "empleado")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "tipo", discriminatorType = DiscriminatorType.STRING)
public abstract class Empleado {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	protected Long id;

	@Column(name = "nombre", nullable = false, length = 60)
	protected String nombre;

	@Column(name = "apellidos", nullable = false, length = 100)
	protected String apellidos;

	@Column(name = "telefono", nullable = false, length = 20)
	protected String telefono;

	@Column(name = "email", nullable = false, length = 100)
	protected String email;

	@Column(name = "nif", nullable = false, unique = true, length = 12)
	protected String nif;

	@Column(name = "direccion", nullable = false, length = 150)
	protected String direccion;

	@Column(name = "usuario", nullable = false, unique = true, length = 50)
	protected String usuario;

	@Column(name = "password", nullable = false, length = 100)
	protected String password;

	// JPA necesita un constructor vacio
	protected Empleado() {
	}

	// El id lo genera la BD: para un empleado nuevo se pasa null
	public Empleado(Long id, String nombre, String apellidos, String telefono, String email, String nif,
			String direccion, String usuario, String password) {
		this.id = id;
		this.nombre = nombre;
		this.apellidos = apellidos;
		this.telefono = telefono;
		this.email = email;
		this.nif = nif;
		this.direccion = direccion;
		this.usuario = usuario;
		this.password = password;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getApellidos() {
		return apellidos;
	}

	public void setApellidos(String apellidos) {
		this.apellidos = apellidos;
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

	public String getNif() {
		return nif;
	}

	public void setNif(String nif) {
		this.nif = nif;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public String getUsuario() {
		return usuario;
	}

	public void setUsuario(String usuario) {
		this.usuario = usuario;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

}
