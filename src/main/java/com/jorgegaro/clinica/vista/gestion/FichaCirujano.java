package com.jorgegaro.clinica.vista.gestion;

import java.util.Optional;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;

import com.jorgegaro.clinica.config.StageManager;
import com.jorgegaro.clinica.modelo.Sesion;
import com.jorgegaro.clinica.modelo.entidades.Cirujano;
import com.jorgegaro.clinica.modelo.entidades.Empleado;
import com.jorgegaro.clinica.modelo.entidades.Especialidad;
import com.jorgegaro.clinica.servicio.EmpleadoService;
import com.jorgegaro.clinica.vista.FxmlView;

/**
 * Pantalla con la ficha del cirujano que ha iniciado sesión.
 */
@Controller
@Scope("prototype") // una pantalla nueva cada vez que se abre
public class FichaCirujano {

	// Spring nos pasa lo que necesita la pantalla
	@Autowired
	private Sesion sesion;
	@Autowired
	private EmpleadoService empleadoService;
	@Lazy
	@Autowired
	private StageManager stageManager;

	@FXML
	private TextArea txtFicha;

	// Se ejecuta al abrir la pantalla: buscamos al cirujano y escribimos su ficha
	@FXML
	private void initialize() {
		try {
			// Buscamos al empleado por el nombre de usuario con el que ha hecho login
			Optional<Empleado> empleado = empleadoService
					.buscarPorUsuario(sesion.getUsuarioActual().getNombreUsuario());

			if (empleado.isPresent() && empleado.get() instanceof Cirujano cirujano) {
				StringBuilder texto = new StringBuilder();
				texto.append("Nombre: ").append(cirujano.getNombre()).append(" ").append(cirujano.getApellidos())
						.append("\n");
				texto.append("NIF/NIE: ").append(cirujano.getNif()).append("\n");
				texto.append("Teléfono: ").append(cirujano.getTelefono()).append("\n");
				texto.append("Email: ").append(cirujano.getEmail()).append("\n");
				texto.append("Dirección: ").append(cirujano.getDireccion()).append("\n\n");
				texto.append("Especialidades:\n");
				for (Especialidad esp : cirujano.getEspecialidades()) {
					texto.append("  - ").append(esp.getNombre()).append("\n");
				}
				txtFicha.setText(texto.toString());
			} else {
				txtFicha.setText("No se ha encontrado la ficha del cirujano.");
			}
		} catch (DataAccessException e) {
			txtFicha.setText("Error de base de datos: " + e.getMostSpecificCause().getMessage());
		}
	}

	// Boton "Volver": volvemos al menu del perfil del usuario
	@FXML
	private void volver() {
		stageManager.irAlMenu(sesion.getUsuarioActual().getPerfil());
	}

}
