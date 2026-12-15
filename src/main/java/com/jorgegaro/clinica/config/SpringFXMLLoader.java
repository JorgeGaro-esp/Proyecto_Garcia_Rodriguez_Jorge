package com.jorgegaro.clinica.config;

import java.io.IOException;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

/**
 * Carga los fxml dejando que Spring cree los controladores. Así los
 * controladores pueden recibir los servicios con @Autowired.
 */
@Component
public class SpringFXMLLoader {

	private final ApplicationContext context;

	public SpringFXMLLoader(ApplicationContext context) {
		this.context = context;
	}

	public Parent load(String fxmlPath) throws IOException {
		FXMLLoader loader = new FXMLLoader();
		// Spring es ahora quien crea el controlador del fxml
		loader.setControllerFactory(context::getBean);
		loader.setLocation(getClass().getResource(fxmlPath));
		return loader.load();
	}

}
