package com.jorgegaro.clinica.repositorios;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.jorgegaro.clinica.modelo.entidades.Paciente;

/**
 * Repositorio de los pacientes. Sustituye al antiguo PacienteDAO (y al
 * HistorialDAO: el historial se guarda solo junto al paciente).
 */
@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {

	// Busca un paciente por su NIF/NIE
	Optional<Paciente> findByNif(String nif);

	// Comprueba si ya existe un paciente con ese NIF
	boolean existsByNif(String nif);

	// Comprueba si otro paciente (con distinto id) ya tiene ese NIF
	boolean existsByNifAndIdNot(String nif, Long id);

	// Busca pacientes por nombre, telefono, email y/o NIF. Los campos que lleguen
	// a null no filtran. Es JPQL: se usan los nombres de las clases y atributos
	@Query("SELECT p FROM Paciente p WHERE "
			+ "(:nombre IS NULL OR p.nombreP LIKE CONCAT('%', :nombre, '%')) AND "
			+ "(:telefono IS NULL OR p.telefono LIKE CONCAT('%', :telefono, '%')) AND "
			+ "(:email IS NULL OR p.email LIKE CONCAT('%', :email, '%')) AND "
			+ "(:nif IS NULL OR p.nif LIKE CONCAT('%', :nif, '%')) "
			+ "ORDER BY p.nombreP")
	List<Paciente> buscar(@Param("nombre") String nombre, @Param("telefono") String telefono,
			@Param("email") String email, @Param("nif") String nif);

}
