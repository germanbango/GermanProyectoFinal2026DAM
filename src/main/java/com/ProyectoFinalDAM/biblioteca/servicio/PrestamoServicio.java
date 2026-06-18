package com.ProyectoFinalDAM.biblioteca.servicio;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ProyectoFinalDAM.biblioteca.modelo.Prestamo;
import com.ProyectoFinalDAM.biblioteca.repositorios.PrestamoRepositorio;

@Service
public class PrestamoServicio {

    @Autowired
    private PrestamoRepositorio prestamoRepositorio;

    public Prestamo guardar(Prestamo entity) { return prestamoRepositorio.save(entity); }
    public Prestamo actualizar(Prestamo entity) { return prestamoRepositorio.save(entity); }
    public void borrar(Prestamo entity) { prestamoRepositorio.delete(entity); }
    public void borrarPorId(Long id) { prestamoRepositorio.deleteById(id); }
    public void borrarPorLote(List<Prestamo> prestamos) { prestamoRepositorio.deleteAll(prestamos); }
    public Prestamo encontrarPorId(Long id) { return prestamoRepositorio.findById(id).get(); }
    public List<Prestamo> encontrarTodos() { return prestamoRepositorio.findAll(); }

    public List<Prestamo> encontrarPorUsuario(Long usuarioId) {
        return prestamoRepositorio.findByUsuarioId(usuarioId);
    }

    // Comprueba si el usuario tiene algún préstamo vencido
    public boolean tieneRetraso(Long usuarioId) {
        List<Prestamo> prestamos = prestamoRepositorio.findByUsuarioId(usuarioId);
        return prestamos.stream()
                .anyMatch(p -> p.getFechaDevolucion().isBefore(LocalDate.now()));
    }

    public boolean prorrogar(Long prestamoId) {
        Prestamo prestamo = prestamoRepositorio.findById(prestamoId).get();
        prestamo.setFechaDevolucion(prestamo.getFechaDevolucion().plusDays(15));
        prestamo.setProrrogado(true);
        prestamoRepositorio.save(prestamo);
        return true;
    }
}