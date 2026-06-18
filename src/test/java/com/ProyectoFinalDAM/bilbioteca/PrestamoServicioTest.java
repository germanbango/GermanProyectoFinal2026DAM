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
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ProyectoFinalDAM.biblioteca.modelo.Prestamo;
import com.ProyectoFinalDAM.biblioteca.modelo.Usuario;
import com.ProyectoFinalDAM.biblioteca.repositorios.PrestamoRepositorio;
import com.ProyectoFinalDAM.biblioteca.servicio.PrestamoServicio;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests de PrestamoServicio")
class PrestamoServicioTest {

    @Mock
    private PrestamoRepositorio prestamoRepositorio;

    @InjectMocks
    private PrestamoServicio prestamoServicio;

    private Prestamo prestamo;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("German");
        usuario.setApellido("Gonzalez");

        prestamo = new Prestamo();
        prestamo.setId(1L);
        prestamo.setFechaPrestamo(LocalDate.now());
        prestamo.setFechaDevolucion(LocalDate.now().plusDays(15));
        prestamo.setProrrogado(false);
        prestamo.setUsuario(usuario);
    }


    @Test
    @DisplayName("guardar() persiste el préstamo y devuelve el objeto guardado")
    void guardar_persisteYDevuelve() {
        when(prestamoRepositorio.save(prestamo)).thenReturn(prestamo);

        Prestamo resultado = prestamoServicio.guardar(prestamo);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        verify(prestamoRepositorio, times(1)).save(prestamo);
    }


    @Test
    @DisplayName("encontrarPorId() devuelve el préstamo cuando existe")
    void encontrarPorId_existente() {
        when(prestamoRepositorio.findById(1L)).thenReturn(Optional.of(prestamo));

        Prestamo resultado = prestamoServicio.encontrarPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
    }


    @Test
    @DisplayName("encontrarPorUsuario() devuelve la lista de préstamos del usuario")
    void encontrarPorUsuario_devuelveLista() {
        when(prestamoRepositorio.findByUsuarioId(1L)).thenReturn(List.of(prestamo));

        List<Prestamo> resultado = prestamoServicio.encontrarPorUsuario(1L);

        assertEquals(1, resultado.size());
        assertEquals(1L, resultado.get(0).getId());
    }

    @Test
    @DisplayName("encontrarPorUsuario() devuelve lista vacía cuando no hay préstamos")
    void encontrarPorUsuario_sinPrestamos() {
        when(prestamoRepositorio.findByUsuarioId(99L)).thenReturn(Collections.emptyList());

        List<Prestamo> resultado = prestamoServicio.encontrarPorUsuario(99L);

        assertTrue(resultado.isEmpty());
    }


    @Test
    @DisplayName("tieneRetraso() devuelve true cuando la fecha de devolución está vencida")
    void tieneRetraso_fechaVencida() {
        prestamo.setFechaDevolucion(LocalDate.now().minusDays(1));
        when(prestamoRepositorio.findByUsuarioId(1L)).thenReturn(List.of(prestamo));

        assertTrue(prestamoServicio.tieneRetraso(1L));
    }

    @Test
    @DisplayName("tieneRetraso() devuelve false cuando todos los préstamos están en plazo")
    void tieneRetraso_sinRetraso() {
        prestamo.setFechaDevolucion(LocalDate.now().plusDays(5));
        when(prestamoRepositorio.findByUsuarioId(1L)).thenReturn(List.of(prestamo));

        assertFalse(prestamoServicio.tieneRetraso(1L));
    }

    @Test
    @DisplayName("tieneRetraso() devuelve false cuando el usuario no tiene préstamos")
    void tieneRetraso_sinPrestamos() {
        when(prestamoRepositorio.findByUsuarioId(1L)).thenReturn(Collections.emptyList());

        assertFalse(prestamoServicio.tieneRetraso(1L));
    }


    @Test
    @DisplayName("prorrogar() suma 15 días a la fecha de devolución y marca prorrogado=true")
    void prorrogar_actualizaFechaYProrrogado() {
        LocalDate fechaOriginal = prestamo.getFechaDevolucion();
        when(prestamoRepositorio.findById(1L)).thenReturn(Optional.of(prestamo));
        when(prestamoRepositorio.save(prestamo)).thenReturn(prestamo);

        boolean resultado = prestamoServicio.prorrogar(1L);

        assertTrue(resultado);
        assertTrue(prestamo.isProrrogado());
        assertEquals(fechaOriginal.plusDays(15), prestamo.getFechaDevolucion());
        verify(prestamoRepositorio, times(1)).save(prestamo);
    }


    @Test
    @DisplayName("borrar() llama a delete del repositorio una sola vez")
    void borrar_llamaDelete() {
        doNothing().when(prestamoRepositorio).delete(prestamo);

        prestamoServicio.borrar(prestamo);

        verify(prestamoRepositorio, times(1)).delete(prestamo);
    }
}