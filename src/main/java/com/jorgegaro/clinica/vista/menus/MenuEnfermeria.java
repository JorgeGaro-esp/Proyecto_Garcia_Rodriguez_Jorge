package com.jorgegaro.clinica.vista.menus;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;

import com.jorgegaro.clinica.config.StageManager;
import com.jorgegaro.clinica.modelo.Sesion;
import com.jorgegaro.clinica.vista.FxmlView;

/**
 * Menú de Enfermería: gestiona las alergias y los medicamentos.
 */
@Controller
@Scope("prototype") // una pantalla nueva cada vez que se abre
public class MenuEnfermeria {

	// Spring nos pasa lo que necesita la pantalla
	@Autowired
	private Sesion sesion;
	@Lazy
	@Autowired
	private StageManager stageManager;

	@FXML
	private Label lblBienvenida;

	// Se ejecuta al abrir la pantalla: mensaje de bienvenida
	@FXML
	private void initialize() {
		lblBienvenida.setText("Bienvenido/a " + sesion.getUsuarioActual().getNombrePersona());
	}

	@FXML
	private void gestionarAlergiasMedicamentos() {
		stageManager.switchScene(FxmlView.GESTION_ALERGIAS);
	}

	@FXML
	private void cerrarSesion() {
		sesion.logout();
		stageManager.switchScene(FxmlView.MENU_INVITADO);
	}

}
