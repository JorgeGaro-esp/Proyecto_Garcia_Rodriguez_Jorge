package com.jorgegaro.clinica;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import com.jorgegaro.clinica.config.StageManager;
import com.jorgegaro.clinica.vista.FxmlView;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Aplicación JavaFX que arranca Spring Boot. Spring crea los repositorios,
 * servicios y controladores; JavaFX muestra la ventana.
 */
@SpringBootApplication
public class ClinicaApplication extends Application {

	private ConfigurableApplicationContext springContext;

	// Antes de abrir la ventana arrancamos Spring (conecta con la BD)
	@Override
	public void init() {
		String[] args = getParameters().getRaw().toArray(String[]::new);
		springContext = new SpringApplicationBuilder(ClinicaApplication.class).run(args);
	}

	// Se ejecuta al arrancar: mostramos el menu del invitado
	@Override
	public void start(Stage stage) {
		StageManager stageManager = springContext.getBean(StageManager.class, stage);
		stageManager.switchScene(FxmlView.MENU_INVITADO);
	}

	// Al cerrar el programa cerramos Spring (y con el, la conexion a la BD)
	@Override
	public void stop() {
		springContext.close();
	}

}
