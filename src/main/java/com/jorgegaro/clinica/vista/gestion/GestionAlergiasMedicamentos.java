package com.jorgegaro.clinica.vista.gestion;

import java.util.List;
import java.util.Optional;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;

import com.jorgegaro.clinica.config.StageManager;
import com.jorgegaro.clinica.modelo.Sesion;
import com.jorgegaro.clinica.modelo.entidades.Alergia;
import com.jorgegaro.clinica.modelo.entidades.Medicamento;
import com.jorgegaro.clinica.servicio.AlergiaMedicamentoService;
import com.jorgegaro.clinica.vista.FxmlView;

/**
 * Pantalla para ver, crear y editar alergias y medicamentos.
 */
@Controller
@Scope("prototype") // una pantalla nueva cada vez que se abre
public class GestionAlergiasMedicamentos {

	// Spring nos pasa lo que necesita la pantalla
	@Autowired
	private Sesion sesion;
	@Autowired
	private AlergiaMedicamentoService alergiaMedicamentoService;
	@Lazy
	@Autowired
	private StageManager stageManager;

	// Elementos de la pantalla (los ids del fxml)
	@FXML
	private TextField txtId;
	@FXML
	private TextField txtNombreAlergia;
	@FXML
	private TextField txtNombreMedicamento;
	@FXML
	private TextField txtPrincipioActivo;
	@FXML
	private TextField txtDosisMax;
	@FXML
	private TextArea txtLista;
	@FXML
	private Label lblMensaje;

	// Se ejecuta al abrir la pantalla: mostramos lo que hay guardado
	@FXML
	private void initialize() {
		refrescar();
	}

	// Boton "Nueva alergia"
	@FXML
	private void guardarNueva() {
		if (!confirmar("¿Confirmar la creación?")) {
			lblMensaje.setText("Operación cancelada.");
			return;
		}
		List<String> errores = alergiaMedicamentoService.altaAlergia(txtNombreAlergia.getText(),
				txtNombreMedicamento.getText(), txtPrincipioActivo.getText(), txtDosisMax.getText());
		if (errores.isEmpty()) {
			limpiar();
			refrescar();
			lblMensaje.setText("Alergia creada correctamente.");
		} else {
			lblMensaje.setText(String.join("\n", errores));
		}
	}

	// Boton "Editar alergia": los campos vacios mantienen el valor actual
	@FXML
	private void editar() {
		long id;
		try {
			id = Long.parseLong(txtId.getText().trim());
		} catch (NumberFormatException e) {
			lblMensaje.setText("Escriba el id de la alergia a editar (un número).");
			return;
		}
		if (!confirmar("¿Guardar los cambios?")) {
			lblMensaje.setText("Edición cancelada.");
			return;
		}
		List<String> errores = alergiaMedicamentoService.modificarAlergia(id, txtNombreAlergia.getText(),
				txtNombreMedicamento.getText(), txtPrincipioActivo.getText(), txtDosisMax.getText());
		if (errores.isEmpty()) {
			limpiar();
			refrescar();
			lblMensaje.setText("Alergia actualizada correctamente.");
		} else {
			lblMensaje.setText(String.join("\n", errores));
		}
	}

	// Boton "Volver": volvemos al menu del perfil del usuario
	@FXML
	private void volver() {
		stageManager.irAlMenu(sesion.getUsuarioActual().getPerfil());
	}

	// Metodos propios
	// Pregunta si/no al usuario con una ventana de confirmacion
	private boolean confirmar(String mensaje) {
		Optional<ButtonType> respuesta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.YES, ButtonType.NO)
				.showAndWait();
		return respuesta.isPresent() && respuesta.get() == ButtonType.YES;
	}

	// Vacia los campos de texto
	private void limpiar() {
		txtId.clear();
		txtNombreAlergia.clear();
		txtNombreMedicamento.clear();
		txtPrincipioActivo.clear();
		txtDosisMax.clear();
	}

	// Vuelve a leer los ficheros y actualiza la lista de pantalla
	private void refrescar() {
		List<Alergia> alergias = alergiaMedicamentoService.listarAlergias();
		StringBuilder texto = new StringBuilder("ALERGIAS REGISTRADAS (" + alergias.size() + ")\n");
		for (Alergia a : alergias) {
			Medicamento m = a.getMedicamento();
			texto.append("\nAlergia nº ").append(a.getId()).append("\n  Nombre: ").append(a.getNombreA());
			if (m != null) {
				texto.append("\n  Medicamento: ").append(m.getNombreM()).append("\n    Principio activo: ")
						.append(m.getPrincipioActivo()).append("\n    Dosis máx. diaria: ").append(m.getDosisMax())
						.append(" mg");
			}
			texto.append("\n");
		}
		if (alergias.isEmpty()) {
			texto.append("\n  (no hay ninguna)\n");
		}
		txtLista.setText(texto.toString());
	}

}
