package com.jorgegaro.clinica.servicio;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.jorgegaro.clinica.modelo.entidades.Cirujano;
import com.jorgegaro.clinica.modelo.entidades.Empleado;
import com.jorgegaro.clinica.modelo.entidades.Enfermero;
import com.jorgegaro.clinica.modelo.entidades.Especialidad;
import com.jorgegaro.clinica.modelo.entidades.Secretario;
import com.jorgegaro.clinica.repositorios.EmpleadoRepository;
import com.jorgegaro.clinica.repositorios.EspecialidadRepository;

/**
 * Servicio de los empleados. Valida los datos y le pide al repositorio que los
 * guarde.
 */
@Service
public class EmpleadoService {

	private final EmpleadoRepository empleadoRepository;
	private final EspecialidadRepository especialidadRepository;

	// Nombre de usuario reservado para el administrador
	private final String usuarioAdmin;

	public EmpleadoService(EmpleadoRepository empleadoRepository, EspecialidadRepository especialidadRepository,
			@Value("${admin.usuario:admin}") String usuarioAdmin) {
		this.empleadoRepository = empleadoRepository;
		this.especialidadRepository = especialidadRepository;
		this.usuarioAdmin = usuarioAdmin.trim();
	}

	// Da de alta un empleado. Devuelve la lista de errores (vacia si ha ido bien)
	public List<String> darDeAlta(Empleado empleado) {
		List<String> errores = new ArrayList<>();
		if (empleado == null) {
			errores.add("No se han recibido los datos del empleado.");
			return errores;
		}
		normalizar(empleado);
		validarDatosComunes(empleado, errores);
		validarDatosPropios(empleado, errores);
		try {
			if (usuarioValido(empleado.getUsuario()) && empleadoRepository.existsByUsuario(empleado.getUsuario())) {
				errores.add("El nombre de usuario '" + empleado.getUsuario() + "' ya existe.");
			}
			if (Validador.nifValido(empleado.getNif()) && empleadoRepository.existsByNif(empleado.getNif())) {
				errores.add("Ya existe un empleado con el NIF/NIE " + empleado.getNif() + ".");
			}
			if (errores.isEmpty()) {
				// save hace el INSERT en empleado y en la tabla de su tipo
				empleadoRepository.save(empleado);
			}
		} catch (DataAccessException e) {
			errores.add("Error de base de datos: " + e.getMostSpecificCause().getMessage());
		}
		return errores;
	}

	private void validarDatosComunes(Empleado e, List<String> errores) {
		if (Validador.vacio(e.getNombre())) {
			errores.add("El nombre es obligatorio.");
		}
		if (Validador.vacio(e.getApellidos())) {
			errores.add("Los apellidos son obligatorios.");
		}
		if (!Validador.telefonoValido(e.getTelefono())) {
			errores.add("El teléfono debe tener 9 dígitos.");
		}
		if (!Validador.emailValido(e.getEmail())) {
			errores.add("El email no tiene un formato válido.");
		}
		if (!Validador.nifValido(e.getNif())) {
			errores.add("El NIF/NIE no es válido.");
		}
		if (Validador.vacio(e.getDireccion())) {
			errores.add("La dirección es obligatoria.");
		}
		if (!usuarioValido(e.getUsuario())) {
			errores.add("El nombre de usuario no puede estar vacío ni contener espacios.");
		} else if (e.getUsuario().equalsIgnoreCase(usuarioAdmin)) {
			errores.add("El nombre de usuario '" + usuarioAdmin + "' está reservado.");
		}
		if (Validador.vacio(e.getPassword()) || Validador.contieneEspacios(e.getPassword())) {
			errores.add("La contraseña no puede estar vacía ni contener espacios.");
		}
	}

	private void validarDatosPropios(Empleado e, List<String> errores) {
		if (e instanceof Secretario s) {
			if (s.getAniosExperiencia() < 0) {
				errores.add("Los años de experiencia no pueden ser negativos.");
			}
		} else if (e instanceof Enfermero en) {
			char c = en.getCategoria();
			if (c != 'A' && c != 'B' && c != 'C') {
				errores.add("La categoría debe ser A, B o C.");
			}
		} else if (e instanceof Cirujano c) {
			if (c.getEspecialidades().isEmpty()) {
				errores.add("Un cirujano debe tener al menos una especialidad.");
			}
			Set<Integer> vistas = new HashSet<>();
			for (Especialidad esp : c.getEspecialidades()) {
				if (!vistas.add(esp.getId())) {
					errores.add("La especialidad '" + esp.getNombre() + "' está repetida.");
				}
			}
		} else {
			errores.add("Tipo de empleado no soportado.");
		}
	}

	private boolean usuarioValido(String usuario) {
		return !Validador.vacio(usuario) && !Validador.contieneEspacios(usuario);
	}

	// Quita espacios sobrantes y pone el NIF en mayusculas
	private void normalizar(Empleado e) {
		e.setNombre(Validador.recortar(e.getNombre()));
		e.setApellidos(Validador.recortar(e.getApellidos()));
		e.setTelefono(Validador.recortar(e.getTelefono()));
		e.setEmail(Validador.recortar(e.getEmail()));
		e.setDireccion(Validador.recortar(e.getDireccion()));
		e.setUsuario(Validador.recortar(e.getUsuario()));
		e.setNif(Validador.normalizarNif(e.getNif()));
		if (e instanceof Enfermero en) {
			en.setCategoria(Character.toUpperCase(en.getCategoria()));
		}
	}

	// Las especialidades ordenadas por nombre
	public List<Especialidad> listarEspecialidades() {
		return especialidadRepository.findAllByOrderByNombreAsc();
	}

	public Optional<Empleado> buscarPorUsuario(String usuario) {
		return empleadoRepository.findByUsuario(usuario);
	}

}
