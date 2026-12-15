package com.jorgegaro.clinica.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jorgegaro.clinica.modelo.entidades.Especialidad;

/**
 * Repositorio de las especialidades de los cirujanos.
 */
@Repository
public interface EspecialidadRepository extends JpaRepository<Especialidad, Integer> {

	// Las 8 especialidades ordenadas por nombre
	List<Especialidad> findAllByOrderByNombreAsc();

}
