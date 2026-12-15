package com.jorgegaro.clinica.servicio;

/**
 * Métodos de validación que usan los servicios (teléfono, email, NIF...). Son
 * estáticos: no hace falta crear un objeto.
 */
public class Validador {

	// Letras que corresponden al resto de dividir el numero del NIF entre 23
	private static final String LETRAS_NIF = "TRWAGMYFPDXBNJZSQVHLCKE";

	// Esta clase solo tiene metodos estaticos: no se pueden crear objetos de ella
	private Validador() {
	}

	// Comprueba si un texto es null, esta vacio o solo tiene espacios
	public static boolean vacio(String texto) {
		return texto == null || texto.trim().isEmpty();
	}

	// Quita los espacios de los extremos, si el texto es null lo deja como null
	public static String recortar(String texto) {
		return texto == null ? null : texto.trim();
	}

	// Comprueba si un texto tiene algun espacio en blanco
	public static boolean contieneEspacios(String texto) {
		for (int i = 0; i < texto.length(); i++) {
			if (Character.isWhitespace(texto.charAt(i))) {
				return true;
			}
		}
		return false;
	}

	// El telefono tiene que tener 9 digitos
	public static boolean telefonoValido(String telefono) {
		return !vacio(telefono) && telefono.matches("\\d{9}");
	}

	// El email tiene que tener un formato valido (algo@dominio.ext)
	public static boolean emailValido(String email) {
		return !vacio(email) && email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
	}

	// Quita los espacios de los extremos y pone el NIF/NIE en mayusculas (null se queda en null)
	public static String normalizarNif(String nif) {
		return nif == null ? null : nif.trim().toUpperCase();
	}

	// NIF (8 numeros + letra) o NIE (X, Y o Z + 7 numeros + letra), comprobando la letra
	public static boolean nifValido(String nif) {
		if (vacio(nif)) {
			return false;
		}
		// Pasamos a mayusculas para poder comparar la letra
		String valor = nif.toUpperCase();
		String numero;
		// Si es un NIF nos quedamos con los 8 numeros
		if (valor.matches("\\d{8}[A-Z]")) {
			numero = valor.substring(0, 8);
		} else if (valor.matches("[XYZ]\\d{7}[A-Z]")) {
			// Si es un NIE cambiamos la letra del principio (X=0, Y=1, Z=2) por su numero
			numero = "XYZ".indexOf(valor.charAt(0)) + valor.substring(1, 8);
		} else {
			return false;
		}
		// La letra correcta es la que esta en la posicion (numero % 23) de LETRAS_NIF
		char letraEsperada = LETRAS_NIF.charAt(Integer.parseInt(numero) % 23);
		// Comparamos con la letra que ha escrito el usuario
		return valor.charAt(valor.length() - 1) == letraEsperada;
	}

}
