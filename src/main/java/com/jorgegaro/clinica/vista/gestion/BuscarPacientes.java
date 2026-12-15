package com.jorgegaro.clinica.vista.gestion;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;

import com.jorgegaro.clinica.config.StageManager;
import com.jorgegaro.clinica.modelo.Sesion;
import com.jorgegaro.clinica.modelo.entidades.Alergia;
import com.jorgegaro.clinica.modelo.entidades.Historial;
import com.jorgegaro.clinica.modelo.entidades.Paciente;
import com.jorgegaro.clinica.servicio.AlergiaMedicamentoService;
import com.jorgegaro.clinica.servicio.PacienteService;
import com.jorgegaro.clinica.vista.FxmlView;

/**
 * Pantalla para buscar pacientes por nombre, teléfono, email o NIF.
 */
@Controller
@Scope("prototype") // una pantalla nueva cada vez que se abre
public class BuscarPacientes {

	// Spring nos pasa lo que necesita la pantalla
	@Autowired
	private Sesion sesion;
	@Autowired
	private PacienteService pacienteService;
	@Autowired
	private AlergiaMedicamentoService alergiaMedicamentoService;
	@Lazy
	@Autowired
	private StageManager stageManager;

	// Elementos de la pantalla (los ids del fxml)
	@FXML
	private TextField txtNombre;
	@FXML
	private TextField txtTelefono;
	@FXML
	private TextField txtEmail;
	@FXML
	private TextField txtNif;
	@FXML
	private TextArea txtResultado;

	// Boton "Buscar"
	@FXML
	private void buscar() {
		try {
			// Los campos que esten vacios no se usan para filtrar
			List<Paciente> pacientes = pacienteService.buscar(txtNombre.getText(), txtTelefono.getText(),
					txtEmail.getText(), txtNif.getText());

			if (pacientes.isEmpty()) {
				txtResultado.setText("No se ha encontrado ningún paciente.");
				return;
			}

			// Segun vamos recibiendo pacientes los vamos escribiendo en el resultado
			StringBuilder texto = new StringBuilder("Pacientes encontrados: " + pacientes.size() + "\n\n");
			for (Paciente p : pacientes) {
				texto.append(textoDe(p)).append("\n");
			}
			txtResultado.setText(texto.toString());
		} catch (DataAccessException e) {
			txtResultado.setText("Error de base de datos: " + e.getMostSpecificCause().getMessage());
		}
	}

	// Boton "Limpiar"
	@FXML
	private void limpiar() {
		txtNombre.clear();
		txtTelefono.clear();
		txtEmail.clear();
		txtNif.clear();
		txtResultado.clear();
	}

	// Boton "Volver": volvemos al menu del perfil del usuario
	@FXML
	private void volver() {
		stageManager.irAlMenu(sesion.getUsuarioActual().getPerfil());
	}

	// Metodos propios
	// Devuelve los datos personales y el historial de un paciente en forma de texto
	private String textoDe(Paciente p) {
		DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		StringBuilder texto = new StringBuilder();
		texto.append("Paciente: ").append(p.getNombreP()).append("\n");
		texto.append("  NIF/NIE: ").append(p.getNif()).append("\n");
		texto.append("  Fecha de nacimiento: ").append(p.getFechaNacimiento().format(formato)).append("\n");
		texto.append("  Teléfono: ").append(p.getTelefono()).append("\n");
		texto.append("  Email: ").append(p.getEmail()).append("\n");
		texto.append("  Dirección: ").append(p.getDireccion()).append("\n");

		Historial historial = p.getHistorial();
		if (historial == null) {
			texto.append("  Historial: no tiene\n");
		} else {
			texto.append("  Historial nº ").append(historial.getNumeroHistoria()).append(": ")
					.append(historial.getDescripcion() == null ? "" : historial.getDescripcion()).append("\n");

			// El nombre de cada alergia esta en los ficheros, lo buscamos por su id
			List<String> alergias = new ArrayList<>();
			for (Long idAlergia : historial.getIdsAlergias()) {
				Alergia completa = alergiaMedicamentoService.buscarAlergia(idAlergia);
				if (completa == null) {
					alergias.add("alergia nº " + idAlergia + " (no se encuentra su fichero)");
				} else if (completa.getMedicamento() == null) {
					alergias.add(completa.getNombreA());
				} else {
					alergias.add(completa.getNombreA() + " (" + completa.getMedicamento().getNombreM() + ")");
				}
			}
			texto.append("  Alergias: ").append(alergias.isEmpty() ? "ninguna" : String.join(", ", alergias))
					.append("\n");
		}
		return texto.toString();
	}

}
