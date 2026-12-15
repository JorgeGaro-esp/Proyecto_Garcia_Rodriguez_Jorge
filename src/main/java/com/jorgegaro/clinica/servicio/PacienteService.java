package com.jorgegaro.clinica.servicio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.jorgegaro.clinica.modelo.entidades.Paciente;
import com.jorgegaro.clinica.repositorios.PacienteRepository;

/**
 * Servicio de los pacientes. Valida los datos y le pide al repositorio que los
 * guarde (el historial se guarda a la vez, por el cascade).
 */
@Service
public class PacienteService {

	private final PacienteRepository pacienteRepository;

	public PacienteService(PacienteRepository pacienteRepository) {
		this.pacienteRepository = pacienteRepository;
	}

	// Da de alta un paciente nuevo. Devuelve la lista de errores (vacia si ha ido
	// bien)
	public List<String> darDeAlta(Paciente paciente) {
		List<String> errores = new ArrayList<>();
		if (paciente == null) {
			errores.add("No se han recibido los datos del paciente.");
			return errores;
		}
		normalizar(paciente);
		validarDatos(paciente, errores);
		try {
			if (Validador.nifValido(paciente.getNif()) && pacienteRepository.existsByNif(paciente.getNif())) {
				errores.add("Ya existe un paciente con el NIF/NIE " + paciente.getNif() + ".");
			}
			if (errores.isEmpty()) {
				pacienteRepository.save(paciente);
			}
		} catch (DataAccessException e) {
			errores.add("Error de base de datos: " + e.getMostSpecificCause().getMessage());
		}
		return errores;
	}

	// Modifica un paciente que ya existe (y su historial)
	public List<String> modificar(Paciente paciente) {
		List<String> errores = new ArrayList<>();
		if (paciente == null) {
			errores.add("No se han recibido los datos del paciente.");
			return errores;
		}
		normalizar(paciente);
		validarDatos(paciente, errores);
		try {
			if (Validador.nifValido(paciente.getNif())
					&& pacienteRepository.existsByNifAndIdNot(paciente.getNif(), paciente.getId())) {
				errores.add("Ya existe otro paciente con el NIF/NIE " + paciente.getNif() + ".");
			}
			if (errores.isEmpty()) {
				pacienteRepository.save(paciente);
			}
		} catch (DataAccessException e) {
			errores.add("Error de base de datos: " + e.getMostSpecificCause().getMessage());
		}
		return errores;
	}

	public Optional<Paciente> buscarPorNif(String nif) {
		return pacienteRepository.findByNif(Validador.normalizarNif(nif));
	}

	// Los campos vacios no filtran (se pasan como null)
	public List<Paciente> buscar(String nombre, String telefono, String email, String nif) {
		return pacienteRepository.buscar(nuloSiVacio(nombre), nuloSiVacio(telefono), nuloSiVacio(email),
				nuloSiVacio(Validador.normalizarNif(nif)));
	}

	private String nuloSiVacio(String texto) {
		return Validador.vacio(texto) ? null : texto.trim();
	}

	private void validarDatos(Paciente p, List<String> errores) {
		if (Validador.vacio(p.getNombreP())) {
			errores.add("El nombre completo es obligatorio.");
		}
		LocalDate fecha = p.getFechaNacimiento();
		if (fecha == null) {
			errores.add("La fecha de nacimiento es obligatoria.");
		} else if (fecha.isAfter(LocalDate.now())) {
			errores.add("La fecha de nacimiento no puede ser futura.");
		}
		if (!Validador.telefonoValido(p.getTelefono())) {
			errores.add("El teléfono debe tener 9 dígitos.");
		}
		if (!Validador.emailValido(p.getEmail())) {
			errores.add("El email no tiene un formato válido.");
		}
		if (!Validador.nifValido(p.getNif())) {
			errores.add("El NIF/NIE no es válido.");
		}
		if (Validador.vacio(p.getDireccion())) {
			errores.add("La dirección es obligatoria.");
		}
	}

	private void normalizar(Paciente p) {
		p.setNombreP(Validador.recortar(p.getNombreP()));
		p.setTelefono(Validador.recortar(p.getTelefono()));
		p.setEmail(Validador.recortar(p.getEmail()));
		p.setDireccion(Validador.recortar(p.getDireccion()));
		p.setNif(Validador.normalizarNif(p.getNif()));
	}

}
