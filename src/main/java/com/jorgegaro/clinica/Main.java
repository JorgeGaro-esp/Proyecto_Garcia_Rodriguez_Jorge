package com.jorgegaro.clinica;

import javafx.application.Application;

/**
 * Arranca el programa. No hereda de Application para poder ejecutarse desde
 * Eclipse (Run As > Java Application) sin configurar los módulos de JavaFX.
 */
public class Main {

	public static void main(String[] args) {
		Application.launch(ClinicaApplication.class, args);
	}

}
