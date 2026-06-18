package com.ProyectoFinalDAM.bilbioteca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ProyectoFinalDAM.biblioteca.modelo.Libro;
import com.ProyectoFinalDAM.biblioteca.repositorios.LibroRepositorio;
import com.ProyectoFinalDAM.biblioteca.servicio.LibroServicio;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests de LibroServicio")
class LibroServicioTest {

    @Mock
    private LibroRepositorio libroRepositorio;

    @InjectMocks
    private LibroServicio libroServicio;

    private Libro libro;

    @BeforeEach
    void setUp() {
        libro = new Libro();
        libro.setId(1L);
        libro.setTitulo("El Quijote");
        libro.setAutor("Cervantes");
        libro.setGenero("Ficción");
        libro.setFechaPublicacion(LocalDate.of(1605, 1, 16));
    }


    @Test
    @DisplayName("guardar() persiste el libro y lo devuelve")
    void guardar_persisteYDevuelve() {
        when(libroRepositorio.save(libro)).thenReturn(libro);

        Libro resultado = libroServicio.guaardar(libro);

        assertNotNull(resultado);
        assertEquals("El Quijote", resultado.getTitulo());
        verify(libroRepositorio, times(1)).save(libro);
    }


    @Test
    @DisplayName("encontrarPorId() devuelve el libro cuando existe")
    void encontrarPorId_existente() {
        when(libroRepositorio.findById(1L)).thenReturn(Optional.of(libro));

        Libro resultado = libroServicio.encontrarPorId(1L);

        assertNotNull(resultado);
        assertEquals("El Quijote", resultado.getTitulo());
    }


    @Test
    @DisplayName("encontrarTodos() devuelve la lista de libros")
    void encontrarTodos_devuelveLista() {
        when(libroRepositorio.findAll()).thenReturn(List.of(libro));

        List<Libro> resultado = libroServicio.encontrarTodos();

        assertEquals(1, resultado.size());
        assertEquals("El Quijote", resultado.get(0).getTitulo());
    }


    @Test
    @DisplayName("existeLibro() devuelve true cuando ya existe un libro con ese título y autor")
    void existeLibro_yaExiste() {
        when(libroRepositorio.existsByTituloIgnoreCaseAndAutorIgnoreCase("El Quijote", "Cervantes"))
            .thenReturn(true);

        assertTrue(libroServicio.existeLibro("El Quijote", "Cervantes"));
    }

    @Test
    @DisplayName("existeLibro() devuelve false cuando no existe ese libro")
    void existeLibro_noExiste() {
        when(libroRepositorio.existsByTituloIgnoreCaseAndAutorIgnoreCase("Libro Nuevo", "Autor Nuevo"))
            .thenReturn(false);

        assertFalse(libroServicio.existeLibro("Libro Nuevo", "Autor Nuevo"));
    }

    @Test
    @DisplayName("existeLibro() es case-insensitive para título y autor")
    void existeLibro_caseInsensitive() {
        when(libroRepositorio.existsByTituloIgnoreCaseAndAutorIgnoreCase("el quijote", "cervantes"))
            .thenReturn(true);

        assertTrue(libroServicio.existeLibro("el quijote", "cervantes"));
    }


    @Test
    @DisplayName("borrar() llama a delete del repositorio")
    void borrar_llamaDelete() {
        doNothing().when(libroRepositorio).delete(libro);

        libroServicio.borrar(libro);

        verify(libroRepositorio, times(1)).delete(libro);
    }


    @Test
    @DisplayName("actualizar() persiste los cambios y devuelve el libro actualizado")
    void actualizar_guardaCambios() {
        libro.setTitulo("El Quijote Edición Especial");
        when(libroRepositorio.save(libro)).thenReturn(libro);

        Libro resultado = libroServicio.actualizar(libro);

        assertEquals("El Quijote Edición Especial", resultado.getTitulo());
        verify(libroRepositorio, times(1)).save(libro);
    }
}