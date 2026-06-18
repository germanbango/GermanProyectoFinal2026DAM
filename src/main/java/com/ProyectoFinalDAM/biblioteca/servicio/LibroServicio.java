package com.ProyectoFinalDAM.biblioteca.servicio;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ProyectoFinalDAM.biblioteca.modelo.Libro;
import com.ProyectoFinalDAM.biblioteca.repositorios.LibroRepositorio;

@Service
public class LibroServicio {

	@Autowired
	private LibroRepositorio libroRepositorio;

	public Libro guaardar(Libro entity) {
		return libroRepositorio.save(entity);
	}

	public Libro actualizar(Libro entity) {
		return libroRepositorio.save(entity);
	}

	public void borrar(Libro entity) {
		libroRepositorio.delete(entity);
	}

	public void borrarPorId(Long id) {
		libroRepositorio.deleteById(id);
	}

	public void borrarPorLote(List<Libro> libros) {
		libroRepositorio.deleteAll(libros);
	}

	public Libro encontrarPorId(Long id) {
		return libroRepositorio.findById(id).get();
	}

	public List<Libro> encontrarTodos() {
		return libroRepositorio.findAll();
	}
	
	public boolean existeLibro(String titulo, String autor) {
	    return libroRepositorio.existsByTituloIgnoreCaseAndAutorIgnoreCase(titulo, autor);
	}
	
	public Libro encontrarPorTituloYAutor(String titulo, String autor) {
	    return libroRepositorio.findByTituloIgnoreCaseAndAutorIgnoreCase(titulo, autor)
	        .orElse(null);
	}

	
}
