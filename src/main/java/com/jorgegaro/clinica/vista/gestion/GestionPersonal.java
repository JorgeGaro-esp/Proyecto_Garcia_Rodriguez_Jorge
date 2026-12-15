package com.jorgegaro.clinica.vista.gestion;

import java.util.List;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextField;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;

import com.jorgegaro.clinica.config.StageManager;
import com.jorgegaro.clinica.modelo.Sesion;
import com.jorgegaro.clinica.modelo.entidades.Cirujano;
import com.jorgegaro.clinica.modelo.entidades.Empleado;
import com.jorgegaro.clinica.modelo.entidades.Enfermero;
import com.jorgegaro.clinica.modelo.entidades.Especialidad;
import com.jorgegaro.clinica.modelo.entidades.Secretario;
import com.jorgegaro.clinica.servicio.EmpleadoService;
import com.jorgegaro.clinica.vista.FxmlView;

/**
 * Pantalla para dar de alta empleados.
 */
@Controller
@Scope("prototype") // una pantalla nueva cada vez que se abre
public class GestionPersonal {

	// Spring nos pasa lo que necesita la pantalla
	@Autowired
	private Sesion sesion;
	@Autowired
	private EmpleadoService empleadoService;
	@Lazy
	@Autowired
	private StageManager stageManager;

	// Elementos de la pantalla (los ids del fxml)
	@FXML
	private ComboBox<String> cmbTipo;
	@FXML
	private TextField txtNombre;
	@FXML
	private TextField txtApellidos;
	@FXML
	private TextField txtTelefono;
	@FXML
	private TextField txtEmail;
	@FXML
	private TextField txtNif;
	@FXML
	private TextField txtDireccion;
	@FXML
	private TextField txtUsuario;
	@FXML
	private PasswordField txtPassword;
	@FXML
	private TextField txtAnios;
	@FXML
	private ComboBox<String> cmbCategoria;
	@FXML
	private ListView<Especialidad> lstEspecialidades;
	@FXML
	private Label lblMensaje;

	// Se ejecuta al abrir la pantalla: rellenamos los desplegables y la lista
	@FXML
	private void initialize() {
		cmbTipo.getItems().addAll("Secretario", "Enfermero", "Cirujano");
		cmbCategoria.getItems().addAll("A", "B", "C");
		// Un cirujano puede tener varias especialidades: dejamos elegir varias
		lstEspecialidades.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
		try {
			lstEspecialidades.getItems().addAll(empleadoService.listarEspecialidades());
		} catch (DataAccessException e) {
			lblMensaje.setText("Error de base de datos: " + e.getMostSpecificCause().getMessage());
		}
	}

	// Boton "Guardar"
	@FXML
	private void guardar() {
		String tipo = cmbTipo.getValue();
		if (tipo == null) {
			lblMensaje.setText("Elige el tipo de empleado.");
			return;
		}

		// Datos comunes a todos los empleados (el id lo genera la BD, ponemos 0)
		String nombre = txtNombre.getText();
		String apellidos = txtApellidos.getText();
		String telefono = txtTelefono.getText();
		String email = txtEmail.getText();
		String nif = txtNif.getText();
		String direccion = txtDireccion.getText();
		String usuario = txtUsuario.getText();
		String password = txtPassword.getText();

		// Segun el tipo de empleado creamos un objeto u otro con sus datos propios
		Empleado empleado;
		if (tipo.equals("Secretario")) {
			int anios;
			try {
				anios = Integer.parseInt(txtAnios.getText().trim());
			} catch (NumberFormatException e) {
				lblMensaje.setText("Los años de experiencia deben ser un número entero.");
				return;
			}
			empleado = new Secretario(null, nombre, apellidos, telefono, email, nif, direccion, usuario, password, anios);
		} else if (tipo.equals("Enfermero")) {
			if (cmbCategoria.getValue() == null) {
				lblMensaje.setText("Elige la categoría del enfermero (A, B o C).");
				return;
			}
			empleado = new Enfermero(null, nombre, apellidos, telefono, email, nif, direccion, usuario, password,
					cmbCategoria.getValue().charAt(0));
		} else {
			Cirujano cirujano = new Cirujano(null, nombre, apellidos, telefono, email, nif, direccion, usuario, password);
			cirujano.getEspecialidades().addAll(lstEspecialidades.getSelectionModel().getSelectedItems());
			empleado = cirujano;
		}

		// El servicio valida los datos y los guarda; nos devuelve la lista de errores
		List<String> errores = empleadoService.darDeAlta(empleado);
		if (errores.isEmpty()) {
			limpiar();
			lblMensaje.setText("Empleado dado de alta correctamente.");
		} else {
			lblMensaje.setText(String.join("\n", errores));
		}
	}

	// Boton "Limpiar"
	@FXML
	private void limpiar() {
		cmbTipo.setValue(null);
		txtNombre.clear();
		txtApellidos.clear();
		txtTelefono.clear();
		txtEmail.clear();
		txtNif.clear();
		txtDireccion.clear();
		txtUsuario.clear();
		txtPassword.clear();
		txtAnios.clear();
		cmbCategoria.setValue(null);
		lstEspecialidades.getSelectionModel().clearSelection();
		lblMensaje.setText("");
	}

	// Boton "Volver": volvemos al menu del perfil del usuario
	@FXML
	private void volver() {
		stageManager.irAlMenu(sesion.getUsuarioActual().getPerfil());
	}

}
