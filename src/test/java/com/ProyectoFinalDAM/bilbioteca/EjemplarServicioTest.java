package com.ProyectoFinalDAM.bilbioteca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ProyectoFinalDAM.biblioteca.modelo.Ejemplar;
import com.ProyectoFinalDAM.biblioteca.modelo.Libro;
import com.ProyectoFinalDAM.biblioteca.repositorios.EjemplarRepositorio;
import com.ProyectoFinalDAM.biblioteca.servicio.EjemplarServicio;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests de EjemplarServicio")
class EjemplarServicioTest {

    @Mock
    private EjemplarRepositorio ejemplarRepositorio;

    @InjectMocks
    private EjemplarServicio ejemplarServicio;

    private Libro libro;
    private Ejemplar ejemplarDisponible;
    private Ejemplar ejemplarPrestado;

    @BeforeEach
    void setUp() {
        libro = new Libro();
        libro.setId(1L);
        libro.setTitulo("El Quijote");
        libro.setAutor("Cervantes");

        ejemplarDisponible = new Ejemplar();
        ejemplarDisponible.setId(1L);
        ejemplarDisponible.setEstado(true);
        ejemplarDisponible.setLibro(libro);

        ejemplarPrestado = new Ejemplar();
        ejemplarPrestado.setId(2L);
        ejemplarPrestado.setEstado(false);
        ejemplarPrestado.setLibro(libro);
    }


    @Test
    @DisplayName("encontrarPrimerEjemplarDisponible() devuelve el primer ejemplar disponible")
    void encontrarPrimero_hayDisponibles() {
        when(ejemplarRepositorio.findByLibroAndEstado(libro, true))
            .thenReturn(List.of(ejemplarDisponible));

        Ejemplar resultado = ejemplarServicio.encontrarPrimerEjemplarDisponible(libro);

        assertNotNull(resultado);
        assertTrue(resultado.isEstado());
        assertEquals(1L, resultado.getId());
    }

    @Test
    @DisplayName("encontrarPrimerEjemplarDisponible() devuelve null cuando no hay disponibles")
    void encontrarPrimero_sinDisponibles() {
        when(ejemplarRepositorio.findByLibroAndEstado(libro, true))
            .thenReturn(Collections.emptyList());

        Ejemplar resultado = ejemplarServicio.encontrarPrimerEjemplarDisponible(libro);

        assertNull(resultado);
    }


    @Test
    @DisplayName("encontrarPorLibro() devuelve todos los ejemplares del libro")
    void encontrarPorLibro_devuelveEjemplares() {
        when(ejemplarRepositorio.findByLibro(libro))
            .thenReturn(List.of(ejemplarDisponible, ejemplarPrestado));

        List<Ejemplar> resultado = ejemplarServicio.encontrarPorLibro(libro);

        assertEquals(2, resultado.size());
    }

    @Test
    @DisplayName("encontrarPorLibro() devuelve lista vacía cuando el libro no tiene ejemplares")
    void encontrarPorLibro_sinEjemplares() {
        when(ejemplarRepositorio.findByLibro(libro)).thenReturn(Collections.emptyList());

        List<Ejemplar> resultado = ejemplarServicio.encontrarPorLibro(libro);

        assertTrue(resultado.isEmpty());
    }


    @Test
    @DisplayName("encontrarPorUsuario() devuelve los ejemplares prestados al usuario")
    void encontrarPorUsuario_devuelveEjemplares() {
        when(ejemplarRepositorio.findByPrestamoUsuarioId(1L))
            .thenReturn(List.of(ejemplarPrestado));

        List<Ejemplar> resultado = ejemplarServicio.encontrarPorUsuario(1L);

        assertEquals(1, resultado.size());
        assertFalse(resultado.get(0).isEstado());
    }

    @Test
    @DisplayName("encontrarPorUsuario() devuelve lista vacía si el usuario no tiene préstamos")
    void encontrarPorUsuario_sinPrestamos() {
        when(ejemplarRepositorio.findByPrestamoUsuarioId(99L))
            .thenReturn(Collections.emptyList());

        List<Ejemplar> resultado = ejemplarServicio.encontrarPorUsuario(99L);

        assertTrue(resultado.isEmpty());
    }


    @Test
    @DisplayName("guardar() persiste el ejemplar y lo devuelve")
    void guardar_persisteYDevuelve() {
        when(ejemplarRepositorio.save(ejemplarDisponible)).thenReturn(ejemplarDisponible);

        Ejemplar resultado = ejemplarServicio.guaardar(ejemplarDisponible);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        verify(ejemplarRepositorio, times(1)).save(ejemplarDisponible);
    }

    @Test
    @DisplayName("borrarPorLote() llama a deleteAll con la lista de ejemplares")
    void borrarPorLote_llamaDeleteAll() {
        List<Ejemplar> lista = List.of(ejemplarDisponible, ejemplarPrestado);
        doNothing().when(ejemplarRepositorio).deleteAll(lista);

        ejemplarServicio.borrarPorLote(lista);

        verify(ejemplarRepositorio, times(1)).deleteAll(lista);
    }

    @Test
    @DisplayName("actualizar() persiste los cambios del ejemplar")
    void actualizar_guardaCambios() {
        ejemplarPrestado.setEstado(true);
        ejemplarPrestado.setPrestamo(null);
        when(ejemplarRepositorio.save(ejemplarPrestado)).thenReturn(ejemplarPrestado);

        Ejemplar resultado = ejemplarServicio.actualizar(ejemplarPrestado);

        assertTrue(resultado.isEstado());
        assertNull(resultado.getPrestamo());
    }
}