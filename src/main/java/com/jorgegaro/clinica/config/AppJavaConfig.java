package com.jorgegaro.clinica.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

import javafx.stage.Stage;

/**
 * Configuración de Spring: crea el StageManager cuando ya existe la ventana.
 */
@Configuration
public class AppJavaConfig {

	@Autowired
	private SpringFXMLLoader springFXMLLoader;

	@Bean
	@Lazy // Se crea despues de arrancar Spring, cuando JavaFX ya tiene la ventana
	public StageManager stageManager(Stage stage) {
		return new StageManager(springFXMLLoader, stage);
	}

}
