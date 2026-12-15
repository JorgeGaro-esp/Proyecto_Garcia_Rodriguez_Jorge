package com.jorgegaro.clinica.repositorios;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jorgegaro.clinica.modelo.entidades.Empleado;

/**
 * Repositorio de los empleados. Sustituye al antiguo EmpleadoDAO: el CRUD
 * (save, findById, findAll, deleteById...) ya lo trae JpaRepository y Spring
 * crea las consultas a partir del nombre de cada metodo.
 */
@Repository
public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {

	// Comprueba si ya existe un empleado con ese nombre de usuario
	boolean existsByUsuario(String usuario);

	// Comprueba si ya existe un empleado con ese NIF
	boolean existsByNif(String nif);

	// Busca un empleado por usuario y contraseña (para el login)
	Optional<Empleado> findByUsuarioAndPassword(String usuario, String password);

	// Busca un empleado por su nombre de usuario
	Optional<Empleado> findByUsuario(String usuario);

}
