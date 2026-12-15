package com.jorgegaro.clinica.servicio;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.jorgegaro.clinica.modelo.Perfil;
import com.jorgegaro.clinica.modelo.Usuario;
import com.jorgegaro.clinica.modelo.entidades.Cirujano;
import com.jorgegaro.clinica.modelo.entidades.Empleado;
import com.jorgegaro.clinica.modelo.entidades.Enfermero;
import com.jorgegaro.clinica.modelo.entidades.Secretario;
import com.jorgegaro.clinica.repositorios.EmpleadoRepository;

/**
 * Servicio del login. Comprueba usuario y contraseña: el admin está en
 * application.properties y el resto de empleados, en la BD.
 */
@Service
public class AutenticacionService {

	// Repositorio que usamos para buscar a los empleados en la base de datos
	private final EmpleadoRepository empleadoRepository;

	// Credenciales del administrador (Spring las lee de application.properties)
	private final String usuarioAdmin;
	private final String passwordAdmin;

	// Spring llama a este constructor y le pasa el repositorio y las propiedades
	public AutenticacionService(EmpleadoRepository empleadoRepository,
			@Value("${admin.usuario:admin}") String usuarioAdmin,
			@Value("${admin.password:admin}") String passwordAdmin) {
		this.empleadoRepository = empleadoRepository;
		this.usuarioAdmin = usuarioAdmin.trim();
		this.passwordAdmin = passwordAdmin;
	}

	// Comprueba si el usuario y la contraseña son correctos. Devuelve el Usuario si
	// lo son, si no, devuelve vacio
	public Optional<Usuario> verificar(String user, String pass) {
		// Primero miramos si son las credenciales del administrador
		if (usuarioAdmin.equals(user) && passwordAdmin.equals(pass)) {
			return Optional.of(new Usuario(usuarioAdmin, "Administrador General", Perfil.ADMIN));
		}

		// Si no, buscamos un empleado con ese usuario y contraseña en la base de datos
		Optional<Empleado> empleado = empleadoRepository.findByUsuarioAndPassword(user, pass);
		if (empleado.isEmpty()) {
			return Optional.empty();
		}
		Empleado e = empleado.get();

		// MySQL no distingue mayusculas de minusculas al comparar, asi que lo volvemos
		// a comprobar aqui para que "Clave" y "clave" no sean la misma contraseña
		if (!e.getUsuario().equals(user) || !e.getPassword().equals(pass)) {
			return Optional.empty();
		}

		// Creamos el usuario de la sesion con el perfil que le corresponde
		return Optional.of(new Usuario(e.getUsuario(), e.getNombre() + " " + e.getApellidos(), perfilDe(e)));
	}

	// Segun el tipo de empleado, le asignamos un perfil u otro
	private Perfil perfilDe(Empleado e) {
		if (e instanceof Secretario) {
			return Perfil.SECRETARIADO;
		}
		if (e instanceof Enfermero) {
			return Perfil.ENFERMERIA;
		}
		if (e instanceof Cirujano) {
			return Perfil.CIRUGIA;
		}
		throw new IllegalArgumentException("Tipo de empleado no soportado");
	}

}
