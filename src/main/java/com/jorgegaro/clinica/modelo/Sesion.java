package com.jorgegaro.clinica.modelo;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.jorgegaro.clinica.servicio.AutenticacionService;

/**
 * Guarda quién ha iniciado sesión. Al empezar y al cerrar sesión el usuario es
 * el Invitado. Spring crea una sola Sesion y se la pasa a todas las pantallas.
 */
@Component
public class Sesion {

	private final AutenticacionService autenticacion;

	// Usuario que se usa cuando no hay nadie con la sesion iniciada
	public static final Usuario INVITADO = new Usuario("", "Invitado", Perfil.INVITADO);

	private Usuario actual = INVITADO;

	public Sesion(AutenticacionService autenticacion) {
		this.autenticacion = autenticacion;
	}

	public Usuario getUsuarioActual() {
		return actual;
	}

	public boolean estaAutenticado() {
		return actual.getPerfil() != Perfil.INVITADO;
	}

	// Inicia sesion. Devuelve true si el usuario y la contraseña son correctos
	public boolean login(String user, String pass) {
		if (estaAutenticado())
			throw new IllegalStateException("Ya hay una sesión activa; cierre sesión primero.");
		if (user == null || user.trim().isEmpty() || pass == null || pass.trim().isEmpty())
			throw new IllegalArgumentException("Usuario y contraseña no pueden estar vacíos.");
		Optional<Usuario> u = autenticacion.verificar(user, pass);
		if (u.isPresent()) {
			actual = u.get();
		}
		return u.isPresent();
	}

	// Cierra la sesion: vuelve a ser el Invitado
	public void logout() {
		if (!estaAutenticado()) {
			System.out.println("No se puede hacer log-out a un usuario invitado");
		} else {
			System.out.println("Hasta luego " + actual.getNombrePersona());
			actual = Sesion.INVITADO;
		}
	}

}
