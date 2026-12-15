package com.jorgegaro.clinica.config;

import com.jorgegaro.clinica.modelo.Perfil;
import com.jorgegaro.clinica.vista.FxmlView;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * Cambia de pantalla en la ventana principal (sustituye a Entrada.cambiarPantalla).
 */
public class StageManager {

	private final Stage ventana;
	private final SpringFXMLLoader springFXMLLoader;

	public StageManager(SpringFXMLLoader springFXMLLoader, Stage ventana) {
		this.springFXMLLoader = springFXMLLoader;
		this.ventana = ventana;
	}

	// Carga el fxml de la pantalla y lo muestra en la ventana
	public void switchScene(FxmlView vista) {
		try {
			Parent raiz = springFXMLLoader.load(vista.getFxmlFile());
			ventana.setTitle(vista.getTitle());
			ventana.setScene(new Scene(raiz));
			ventana.sizeToScene();
			ventana.centerOnScreen();
			ventana.show();
		} catch (Exception e) {
			e.printStackTrace();
			new Alert(Alert.AlertType.ERROR, "No se pudo abrir la pantalla " + vista + ": " + e.getMessage())
					.showAndWait();
		}
	}

	// Muestra el menu que le corresponde a un perfil
	public void irAlMenu(Perfil perfil) {
		switch (perfil) {
		case SECRETARIADO:
			switchScene(FxmlView.MENU_SECRETARIADO);
			break;
		case ENFERMERIA:
			switchScene(FxmlView.MENU_ENFERMERIA);
			break;
		case CIRUGIA:
			switchScene(FxmlView.MENU_CIRUGIA);
			break;
		case ADMIN:
			switchScene(FxmlView.MENU_ADMIN);
			break;
		default:
			switchScene(FxmlView.MENU_INVITADO);
			break;
		}
	}

}
