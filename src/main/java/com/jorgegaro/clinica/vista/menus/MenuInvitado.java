package com.jorgegaro.clinica.vista.menus;

import javafx.application.Platform;
import javafx.fxml.FXML;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;

import com.jorgegaro.clinica.config.StageManager;
import com.jorgegaro.clinica.vista.FxmlView;

/**
 * Menú del Invitado: solo puede iniciar sesión o salir.
 */
@Controller
@Scope("prototype") // una pantalla nueva cada vez que se abre
public class MenuInvitado {

	// Spring nos pasa lo que necesita la pantalla
	@Lazy
	@Autowired
	private StageManager stageManager;

	// Boton "Iniciar sesion"
	@FXML
	private void iniciarSesion() {
		stageManager.switchScene(FxmlView.LOGIN);
	}

	// Boton "Salir"
	@FXML
	private void salir() {
		Platform.exit();
	}

}
