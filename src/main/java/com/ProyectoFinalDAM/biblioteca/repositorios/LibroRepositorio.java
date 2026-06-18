package com.ProyectoFinalDAM.biblioteca.repositorios;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ProyectoFinalDAM.biblioteca.modelo.Libro;

public interface LibroRepositorio extends JpaRepository<Libro, Long> {

	boolean existsByTituloIgnoreCaseAndAutorIgnoreCase(String titulo, String autor);	
	Optional<Libro> findByTituloIgnoreCaseAndAutorIgnoreCase(String titulo, String autor);
	
}
