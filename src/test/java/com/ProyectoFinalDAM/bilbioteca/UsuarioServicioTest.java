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

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ProyectoFinalDAM.biblioteca.modelo.Usuario;
import com.ProyectoFinalDAM.biblioteca.repositorios.UsuarioRepositorio;
import com.ProyectoFinalDAM.biblioteca.servicio.UsuarioServicio;
import com.ProyectoFinalDAM.biblioteca.utiles.TipoUsuario;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests de UsuarioServicio")
class UsuarioServicioTest {

    @Mock
    private UsuarioRepositorio usuarioRepositorio;

    @InjectMocks
    private UsuarioServicio usuarioServicio;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("German");
        usuario.setApellido("Gonzalez");
        usuario.setCorreoElectronico("german@test.com");
        usuario.setContrasenia("Test1234!");
        usuario.setTipoUsuario(TipoUsuario.LECTOR);
    }

    @Test
    @DisplayName("guardar() persiste el usuario y lo devuelve")
    void guardar_persisteYDevuelve() {
        when(usuarioRepositorio.save(usuario)).thenReturn(usuario);

        Usuario resultado = usuarioServicio.guardar(usuario);

        assertNotNull(resultado);
        assertEquals("german@test.com", resultado.getCorreoElectronico());
        verify(usuarioRepositorio, times(1)).save(usuario);
    }


    @Test
    @DisplayName("encontrarPorId() devuelve el usuario cuando existe")
    void encontrarPorId_existente() {
        when(usuarioRepositorio.findById(1L)).thenReturn(Optional.of(usuario));

        Usuario resultado = usuarioServicio.encontrarPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("German", resultado.getNombre());
    }


    @Test
    @DisplayName("encontrarPorCorreoElectronico() devuelve el usuario cuando el correo existe")
    void encontrarPorCorreo_existe() {
        when(usuarioRepositorio.findByCorreoElectronico("german@test.com")).thenReturn(usuario);

        Usuario resultado = usuarioServicio.encontrarPorCorreoElectronico("german@test.com");

        assertNotNull(resultado);
        assertEquals("german@test.com", resultado.getCorreoElectronico());
    }

    @Test
    @DisplayName("encontrarPorCorreoElectronico() devuelve null cuando el correo no existe")
    void encontrarPorCorreo_noExiste() {
        when(usuarioRepositorio.findByCorreoElectronico("noexiste@test.com")).thenReturn(null);

        Usuario resultado = usuarioServicio.encontrarPorCorreoElectronico("noexiste@test.com");

        assertNull(resultado);
    }


    @Test
    @DisplayName("encontrarTodos() devuelve la lista completa de usuarios")
    void encontrarTodos_devuelveLista() {
        when(usuarioRepositorio.findAll()).thenReturn(List.of(usuario));

        List<Usuario> resultado = usuarioServicio.encontrarTodos();

        assertEquals(1, resultado.size());
        assertEquals("German", resultado.get(0).getNombre());
    }


    @Test
    @DisplayName("autenticar() devuelve true con credenciales correctas")
    void autenticar_credencialesCorrectas() {
        when(usuarioRepositorio.findByCorreoElectronico("german@test.com")).thenReturn(usuario);

        boolean resultado = usuarioServicio.autenticar("german@test.com", "Test1234!");

        assertTrue(resultado);
    }

    @Test
    @DisplayName("autenticar() devuelve false con contraseña incorrecta")
    void autenticar_passwordIncorrecta() {
        when(usuarioRepositorio.findByCorreoElectronico("german@test.com")).thenReturn(usuario);

        boolean resultado = usuarioServicio.autenticar("german@test.com", "WrongPass");

        assertFalse(resultado);
    }

    @Test
    @DisplayName("autenticar() devuelve false cuando el correo no existe")
    void autenticar_correoNoExiste() {
        when(usuarioRepositorio.findByCorreoElectronico("noexiste@test.com")).thenReturn(null);

        boolean resultado = usuarioServicio.autenticar("noexiste@test.com", "Test1234!");

        assertFalse(resultado);
    }


    @Test
    @DisplayName("borrar() llama a delete del repositorio una sola vez")
    void borrar_llamaDelete() {
        doNothing().when(usuarioRepositorio).delete(usuario);

        usuarioServicio.borrar(usuario);

        verify(usuarioRepositorio, times(1)).delete(usuario);
    }

    @Test
    @DisplayName("actualizar() llama a save y devuelve el usuario actualizado")
    void actualizar_guardaCambios() {
        usuario.setNombre("GermanActualizado");
        when(usuarioRepositorio.save(usuario)).thenReturn(usuario);

        Usuario resultado = usuarioServicio.actualizar(usuario);

        assertEquals("GermanActualizado", resultado.getNombre());
        verify(usuarioRepositorio, times(1)).save(usuario);
    }
}