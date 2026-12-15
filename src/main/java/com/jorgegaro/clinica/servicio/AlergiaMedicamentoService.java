package com.jorgegaro.clinica.servicio;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.jorgegaro.clinica.modelo.GestorAlergias;
import com.jorgegaro.clinica.modelo.entidades.Alergia;
import com.jorgegaro.clinica.modelo.entidades.Medicamento;

/**
 * Servicio de las alergias y medicamentos. Valida los datos y los guarda
 * con GestorAlergias.
 */
@Service
public class AlergiaMedicamentoService {

	// Maximo de caracteres de los textos
	private static final int MAX_TEXTO = 100;

	// Gestor que usamos para leer y guardar los ficheros
	private final GestorAlergias gestorAlergias;

	// Constructor
	public AlergiaMedicamentoService(GestorAlergias gestorAlergias) {
		// Spring nos pasa el GestorAlergias (ya sabe la carpeta de los ficheros)
		this.gestorAlergias = gestorAlergias;
	}

	// Valida y guarda una alergia nueva con su medicamento. Devuelve la lista
	// de errores (vacia si todo ha ido bien)
	public List<String> altaAlergia(String nombreAlergia, String nombreMed, String principioActivo, String dosisTexto) {
		// Aqui vamos guardando todos los errores que encontremos
		List<String> errores = new ArrayList<>();
		nombreAlergia = Validador.recortar(nombreAlergia);
		nombreMed = Validador.recortar(nombreMed);
		principioActivo = Validador.recortar(principioActivo);

		validarTexto("nombre de la alergia", nombreAlergia, errores);
		validarTexto("nombre del medicamento", nombreMed, errores);
		validarTexto("principio activo", principioActivo, errores);
		double dosis = validarDosis(dosisTexto, errores);

		// Si hay algun error, se paraliza el registro
		if (errores.isEmpty()) {
			try {
				long id = gestorAlergias.siguienteId(); // idAlergia = idMedicamento
				Medicamento medicamento = new Medicamento(id, nombreMed, principioActivo, dosis);
				gestorAlergias.guardar(new Alergia(id, nombreAlergia, medicamento));
			} catch (IOException e) {
				errores.add("No se pudo guardar el fichero de la alergia: " + e.getMessage());
			}
		}

		return errores;
	}

	// Edita una alergia (y su medicamento). Los ids no se tocan. Un campo
	// vacio significa "dejar el valor actual". Devuelve la lista de errores
	public List<String> modificarAlergia(long id, String nombreAlergia, String nombreMed, String principioActivo,
			String dosisTexto) {
		List<String> errores = new ArrayList<>();

		if (id <= 0) {
			errores.add("Id no válido.");
			return errores;
		}
		Alergia alergia = gestorAlergias.buscarPorId(id);
		if (alergia == null) {
			errores.add("No existe ninguna alergia con id " + id + " (o su fichero está dañado).");
			return errores;
		}
		Medicamento medicamento = alergia.getMedicamento();

		// Si el campo esta vacio nos quedamos con el valor que ya tenia
		nombreAlergia = Validador.vacio(nombreAlergia) ? alergia.getNombreA() : Validador.recortar(nombreAlergia);
		nombreMed = Validador.vacio(nombreMed) ? medicamento.getNombreM() : Validador.recortar(nombreMed);
		principioActivo = Validador.vacio(principioActivo) ? medicamento.getPrincipioActivo() : Validador.recortar(principioActivo);

		validarTexto("nombre de la alergia", nombreAlergia, errores);
		validarTexto("nombre del medicamento", nombreMed, errores);
		validarTexto("principio activo", principioActivo, errores);
		double dosis = medicamento.getDosisMax();
		if (!Validador.vacio(dosisTexto)) {
			dosis = validarDosis(dosisTexto, errores);
		}

		// Los cambios se aplican solo si todo es correcto
		if (errores.isEmpty()) {
			try {
				alergia.setNombreA(nombreAlergia);
				medicamento.setNombreM(nombreMed);
				medicamento.setPrincipioActivo(principioActivo);
				medicamento.setDosisMax(dosis);
				gestorAlergias.guardar(alergia);
			} catch (IOException e) {
				errores.add("No se pudo actualizar el fichero de la alergia: " + e.getMessage());
			}
		}

		return errores;
	}

	// Devuelve todas las alergias guardadas (ordenadas por id)
	public List<Alergia> listarAlergias() {
		return gestorAlergias.listarTodas();
	}

	// Busca una alergia por su id (null si no existe)
	public Alergia buscarAlergia(long id) {
		return gestorAlergias.buscarPorId(id);
	}

	// Metodos propios
	// Un texto no puede estar vacio, ni llevar '|', ni pasar de 100 caracteres
	private void validarTexto(String campo, String valor, List<String> errores) {
		if (Validador.vacio(valor)) {
			errores.add("El " + campo + " no puede estar vacío.");
		} else if (valor.contains("|")) {
			errores.add("El " + campo + " no puede llevar el carácter '|'.");
		} else if (valor.length() > MAX_TEXTO) {
			errores.add("El " + campo + " es demasiado largo (máx. " + MAX_TEXTO + " caracteres).");
		}
	}

	// La dosis maxima tiene que ser un numero mayor que 0 (en miligramos). Si no
	// es valida, añade el error y devuelve 0
	private double validarDosis(String dosisTexto, List<String> errores) {
		if (Validador.vacio(dosisTexto)) {
			errores.add("La dosis máxima es obligatoria.");
			return 0;
		}
		try {
			// Permitimos la coma como separador de decimales
			double dosis = Double.parseDouble(dosisTexto.trim().replace(',', '.'));
			if (!(dosis > 0) || Double.isInfinite(dosis)) {
				errores.add("La dosis máxima debe ser mayor que 0.");
				return 0;
			}
			return dosis;
		} catch (NumberFormatException e) {
			errores.add("La dosis máxima debe ser un número.");
			return 0;
		}
	}

}
