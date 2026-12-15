package com.jorgegaro.clinica.modelo;

/**
 * Los tipos de usuario del programa: Invitado, Secretariado, Enfermería,
 * Cirugía y Admin.
 */
public enum Perfil {
	// Perfiles que existen en el sistema
	INVITADO, SECRETARIADO, ENFERMERIA, CIRUGIA, ADMIN;

	//Metodos
	// Convierte un texto (por ejemplo el que viene de un fichero) en un Perfil
	public static Perfil desdeTexto(String t) {
		// Quitamos los espacios y pasamos a minusculas para comparar. El Invitado no aparece aqui porque nunca se guarda
		switch (t.trim().toLowerCase()) {
		case "secretariado":
			return SECRETARIADO;
		case "enfermeria":
			return ENFERMERIA;
		case "cirugia":
			return CIRUGIA;
		case "admin":
			return ADMIN;
		// Si el texto no es ningun perfil conocido lanzamos una excepcion
		default:
			throw new IllegalArgumentException("Perfil desconocido: " + t);
		}
	}
}
