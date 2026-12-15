package com.jorgegaro.clinica.vista;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;

import com.jorgegaro.clinica.config.StageManager;
import com.jorgegaro.clinica.modelo.Sesion;

/**
 * Pantalla de login.
 */
@Controller
@Scope("prototype") // una pantalla nueva cada vez que se abre
public class Login {

	// Spring nos pasa lo que necesita la pantalla
	@Autowired
	private Sesion sesion;
	@Lazy
	@Autowired
	private StageManager stageManager;

	// Elementos de la pantalla (los ids del fxml)
	@FXML
	private TextField txtUsuario;
	@FXML
	private PasswordField txtPassword;
	@FXML
	private Label lblMensaje;

	// Boton "Entrar"
	@FXML
	private void entrar() {
		try {
			// Si las credenciales son correctas, mostramos el menu del perfil del usuario
			if (sesion.login(txtUsuario.getText().trim(), txtPassword.getText())) {
				stageManager.irAlMenu(sesion.getUsuarioActual().getPerfil());
			} else {
				lblMensaje.setText("Usuario o contraseña incorrectos.");
			}
		} catch (IllegalStateException | IllegalArgumentException e) {
			// Ya hay sesion iniciada o hay algun campo vacio
			lblMensaje.setText(e.getMessage());
		} catch (DataAccessException e) {
			lblMensaje.setText("Error de base de datos: " + e.getMostSpecificCause().getMessage());
		}
	}

	// Boton "Volver"
	@FXML
	private void volver() {
		stageManager.switchScene(FxmlView.MENU_INVITADO);
	}

}
