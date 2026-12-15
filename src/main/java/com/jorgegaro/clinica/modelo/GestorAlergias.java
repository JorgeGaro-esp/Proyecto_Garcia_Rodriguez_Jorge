package com.jorgegaro.clinica.modelo;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.jorgegaro.clinica.modelo.entidades.Alergia;

/**
 * Guarda y lee las alergias en ficheros, uno por alergia (alergia_id.dat). No
 * usa la base de datos. Spring lo crea y le pasa la carpeta que pone en
 * application.properties (alergias.fichero).
 */
@Component
public class GestorAlergias {

	// Carpeta donde estan los ficheros
	private final File carpeta;

	public GestorAlergias(@Value("${alergias.fichero:src/main/resources/alergias}") String rutaCarpeta) {
		this.carpeta = new File(rutaCarpeta.trim());
		if (!carpeta.exists()) {
			carpeta.mkdirs();
		}
	}

	// Fichero de una alergia
	private File ficheroDe(long id) {
		return new File(carpeta, "alergia_" + id + ".dat");
	}

	// Guarda (o sobrescribe) el fichero de una alergia
	public void guardar(Alergia a) throws IOException {
		try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ficheroDe(a.getId())))) {
			oos.writeObject(a);
		}
	}

	// Lee una alergia de un fichero
	private Alergia leer(File f) throws IOException, ClassNotFoundException {
		try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
			return (Alergia) ois.readObject();
		}
	}

	// Devuelve todas las alergias ordenadas por id
	public List<Alergia> listarTodas() {
		List<Alergia> lista = new ArrayList<>();
		File[] ficheros = carpeta.listFiles((d, n) -> n.endsWith(".dat"));
		if (ficheros == null)
			return lista;
		for (File f : ficheros) {
			try {
				lista.add(leer(f));
			} catch (IOException | ClassNotFoundException | ClassCastException e) {
				System.out.println("Aviso: no se pudo leer el fichero " + f.getName());
			}
		}
		lista.sort(Comparator.comparingLong(Alergia::getId));
		return lista;
	}

	// Id para una alergia nueva (el mayor + 1)
	public long siguienteId() {
		long max = 0;
		for (Alergia a : listarTodas()) {
			if (a.getId() > max)
				max = a.getId();
		}
		return max + 1;
	}

	// Busca una alergia por su id (null si no existe o esta dañada)
	public Alergia buscarPorId(long id) {
		File f = ficheroDe(id);
		if (!f.exists())
			return null;
		try {
			return leer(f);
		} catch (IOException | ClassNotFoundException | ClassCastException e) {
			System.out.println("Aviso: el fichero de la alergia está dañado.");
			return null;
		}
	}

}
