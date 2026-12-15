package com.jorgegaro.clinica.vista;



/**
 * Todas las pantallas del programa: su fichero fxml y su título.
 */
public enum FxmlView {

	MENU_INVITADO("MenuInvitado", "Clínica"),
	LOGIN("Login", "Clínica - Iniciar sesión"),
	MENU_SECRETARIADO("MenuSecretariado", "Clínica - Secretariado"),
	MENU_ENFERMERIA("MenuEnfermeria", "Clínica - Enfermería"),
	MENU_CIRUGIA("MenuCirugia", "Clínica - Cirugía"),
	MENU_ADMIN("MenuAdmin", "Clínica - Administración"),
	GESTION_PERSONAL("GestionPersonal", "Clínica - Personal"),
	GESTION_PACIENTES("GestionPacientes", "Clínica - Pacientes"),
	BUSCAR_PACIENTES("BuscarPacientes", "Clínica - Buscar pacientes"),
	GESTION_ALERGIAS("GestionAlergiasMedicamentos", "Clínica - Alergias y medicamentos"),
	FICHA_CIRUJANO("FichaCirujano", "Clínica - Mi ficha");

	private final String fichero;
	private final String titulo;

	FxmlView(String fichero, String titulo) {
		this.fichero = fichero;
		this.titulo = titulo;
	}

	// Ruta del fxml dentro de src/main/resources
	public String getFxmlFile() {
		return "/fxml/" + fichero + ".fxml";
	}

	public String getTitle() {
		return titulo;
	}

}
