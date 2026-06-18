package com.ProyectoFinalDAM.biblioteca.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ProyectoFinalDAM.biblioteca.modelo.Ejemplar;
import com.ProyectoFinalDAM.biblioteca.modelo.Libro;

@Repository
public interface EjemplarRepositorio extends JpaRepository<Ejemplar, Long> {

	List<Ejemplar> findByLibro(Libro libro);

	List<Ejemplar> findByLibroAndEstado(Libro libro, boolean estado);
	@Query("SELECT e FROM Ejemplar e JOIN e.prestamo p WHERE p.usuario.id = :usuarioId")
	List<Ejemplar> findByPrestamoUsuarioId(@Param("usuarioId") Long usuarioId);

}