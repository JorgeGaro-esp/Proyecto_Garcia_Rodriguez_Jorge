package com.jorgegaro.clinica.vista.gestion;

import java.util.List;
import java.util.Optional;

import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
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
 * Pantalla para crear y modificar pacientes.
 */
@Controller
@Scope("prototype") // una pantalla nueva cada vez que se abre
public class GestionPacientes {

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
	private TextField txtNifBuscar;
	@FXML
	private TextField txtNombre;
	@FXML
	private DatePicker dpFechaNacimiento;
	@FXML
	private TextField txtTelefono;
	@FXML
	private TextField txtEmail;
	@FXML
	private TextField txtDireccion;
	@FXML
	private TextField txtNif;
	@FXML
	private TextArea txtDescripcion;
	@FXML
	private ListView<String> lstAlergias;
	@FXML
	private Label lblMensaje;

	// Paciente que hemos cargado para modificar (null si estamos creando uno nuevo)
	private Paciente pacienteCargado;

	// Se ejecuta al abrir la pantalla: rellenamos la lista con las alergias que hay
	@FXML
	private void initialize() {
		// El paciente puede tener varias alergias (o ninguna): dejamos elegir varias
		lstAlergias.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
		for (Alergia a : alergiaMedicamentoService.listarAlergias()) {
			// Cada alergia se muestra como "id - nombre (medicamento)"
			String medicamento = a.getMedicamento() == null ? "sin medicamento" : a.getMedicamento().getNombreM();
			lstAlergias.getItems().add(a.getId() + " - " + a.getNombreA() + " (" + medicamento + ")");
		}
	}

	// Boton "Cargar": busca un paciente por su NIF/NIE y rellena el formulario
	@FXML
	private void cargar() {
		try {
			Optional<Paciente> paciente = pacienteService.buscarPorNif(txtNifBuscar.getText());
			if (paciente.isEmpty()) {
				lblMensaje.setText("No existe ningún paciente con ese NIF/NIE.");
				return;
			}
			pacienteCargado = paciente.get();
			rellenarFormulario(pacienteCargado);
			lblMensaje.setText("Paciente cargado. Cambia los datos y pulsa 'Guardar cambios'.");
		} catch (DataAccessException e) {
			lblMensaje.setText("Error de base de datos: " + e.getMostSpecificCause().getMessage());
		}
	}

	// Boton "Guardar nuevo": da de alta un paciente nuevo (con su historial)
	@FXML
	private void guardarNuevo() {
		Paciente paciente = leerFormulario();
		// El servicio valida los datos y los guarda; nos devuelve la lista de errores
		List<String> errores = pacienteService.darDeAlta(paciente);
		if (errores.isEmpty()) {
			String mensaje = "Paciente dado de alta. Nº de historia: " + paciente.getHistorial().getNumeroHistoria();
			limpiar();
			lblMensaje.setText(mensaje);
		} else {
			lblMensaje.setText(String.join("\n", errores));
		}
	}

	// Boton "Guardar cambios": modifica el paciente que hemos cargado
	@FXML
	private void guardarCambios() {
		if (pacienteCargado == null) {
			lblMensaje.setText("Primero carga un paciente con su NIF/NIE.");
			return;
		}
		Paciente paciente = leerFormulario();
		// Le ponemos el id del paciente y el nº de historia que ya tenian
		paciente.setId(pacienteCargado.getId());
		if (pacienteCargado.getHistorial() != null) {
			paciente.getHistorial().setNumeroHistoria(pacienteCargado.getHistorial().getNumeroHistoria());
		}

		List<String> errores = pacienteService.modificar(paciente);
		if (errores.isEmpty()) {
			limpiar();
			lblMensaje.setText("Paciente modificado correctamente.");
		} else {
			lblMensaje.setText(String.join("\n", errores));
		}
	}

	// Boton "Limpiar"
	@FXML
	private void limpiar() {
		pacienteCargado = null;
		txtNifBuscar.clear();
		txtNombre.clear();
		dpFechaNacimiento.setValue(null);
		txtTelefono.clear();
		txtEmail.clear();
		txtDireccion.clear();
		txtNif.clear();
		txtDescripcion.clear();
		lstAlergias.getSelectionModel().clearSelection();
		lblMensaje.setText("");
	}

	// Boton "Volver": volvemos al menu del perfil del usuario
	@FXML
	private void volver() {
		stageManager.irAlMenu(sesion.getUsuarioActual().getPerfil());
	}

	// Metodos propios
	// Crea un Paciente (con su Historial y sus alergias) con lo que hay escrito en
	// el formulario
	private Paciente leerFormulario() {
		Paciente paciente = new Paciente();
		paciente.setNombreP(txtNombre.getText());
		paciente.setFechaNacimiento(dpFechaNacimiento.getValue());
		paciente.setTelefono(txtTelefono.getText());
		paciente.setEmail(txtEmail.getText());
		paciente.setDireccion(txtDireccion.getText());
		paciente.setNif(txtNif.getText());

		// El historial de un paciente: su descripcion y sus alergias
		Historial historial = new Historial();
		historial.setDescripcion(txtDescripcion.getText());
		for (String item : lstAlergias.getSelectionModel().getSelectedItems()) {
			// De cada alergia elegida solo nos hace falta el id (lo que hay antes del " - ")
			historial.agregarAlergia(Long.parseLong(item.split(" - ")[0]));
		}
		paciente.setHistorial(historial);
		return paciente;
	}

	// Pone en el formulario los datos de un paciente
	private void rellenarFormulario(Paciente paciente) {
		txtNombre.setText(paciente.getNombreP());
		dpFechaNacimiento.setValue(paciente.getFechaNacimiento());
		txtTelefono.setText(paciente.getTelefono());
		txtEmail.setText(paciente.getEmail());
		txtDireccion.setText(paciente.getDireccion());
		txtNif.setText(paciente.getNif());

		lstAlergias.getSelectionModel().clearSelection();
		Historial historial = paciente.getHistorial();
		if (historial == null) {
			txtDescripcion.clear();
			return;
		}
		txtDescripcion.setText(historial.getDescripcion());
		// Seleccionamos en la lista las alergias que ya tiene el paciente
		for (Long idAlergia : historial.getIdsAlergias()) {
			for (String item : lstAlergias.getItems()) {
				if (item.startsWith(idAlergia + " - ")) {
					lstAlergias.getSelectionModel().select(item);
				}
			}
		}
	}

}
