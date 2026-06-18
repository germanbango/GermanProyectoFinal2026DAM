package com.ProyectoFinalDAM.biblioteca.servicio;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ProyectoFinalDAM.biblioteca.modelo.Ejemplar;
import com.ProyectoFinalDAM.biblioteca.modelo.Libro;
import com.ProyectoFinalDAM.biblioteca.repositorios.EjemplarRepositorio;

@Service
public class EjemplarServicio {

	@Autowired
	private EjemplarRepositorio ejemplarRepositorio;

	public Ejemplar guaardar(Ejemplar entity) {
		return ejemplarRepositorio.save(entity);
	}

	public Ejemplar actualizar(Ejemplar entity) {
		return ejemplarRepositorio.save(entity);
	}

	public void borrar(Ejemplar entity) {
		ejemplarRepositorio.delete(entity);
	}

	public void borrarPorId(Long id) {
		ejemplarRepositorio.deleteById(id);
	}

	public void borrarPorLote(List<Ejemplar> ejemplares) {
		ejemplarRepositorio.deleteAll(ejemplares);
	}

	public Ejemplar encontrarPorId(Long id) {
		return ejemplarRepositorio.findById(id).get();
	}

	public List<Ejemplar> encontrarTodos() {
		return ejemplarRepositorio.findAll();
	}

	public List<Ejemplar> encontrarPorLibro(Libro libro) {
		return ejemplarRepositorio.findByLibro(libro);
	}

	public Ejemplar encontrarPrimerEjemplarDisponible(Libro libro) {
		List<Ejemplar> disponibles = ejemplarRepositorio.findByLibroAndEstado(libro, true);
		return disponibles.isEmpty() ? null : disponibles.get(0);
	}

	public List<Ejemplar> encontrarPorUsuario(Long usuarioId) {
	    return ejemplarRepositorio.findByPrestamoUsuarioId(usuarioId);
	}
	
}