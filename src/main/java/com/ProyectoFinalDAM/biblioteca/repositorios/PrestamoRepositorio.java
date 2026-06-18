package com.ProyectoFinalDAM.biblioteca.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ProyectoFinalDAM.biblioteca.modelo.Prestamo;

public interface PrestamoRepositorio extends JpaRepository<Prestamo, Long> {
	List<Prestamo> findByUsuarioId(Long usuarioId);

}
