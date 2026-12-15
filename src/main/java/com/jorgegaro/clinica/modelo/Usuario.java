package com.jorgegaro.clinica.modelo;

/**
 * Datos de quien tiene la sesión abierta: nombre de usuario, nombre de la
 * persona y perfil.
 */
public class Usuario {
	
	//Atributos y constantes
	
	// Son final: una vez creado el usuario sus datos no cambian
	private final String nombreUsuario;
	private final String nombrePersona;
	private final Perfil perfil;

	//Constructor
	public Usuario(String nombreUsuario, String nombrePersona, Perfil perfil) {
		this.nombreUsuario = nombreUsuario;
		this.nombrePersona = nombrePersona;
		this.perfil = perfil;
	}

	//Getters
	public String getNombreUsuario() {
		return nombreUsuario;
	}

	public String getNombrePersona() {
		return nombrePersona;
	}

	public Perfil getPerfil() {
		return perfil;
	}
}
