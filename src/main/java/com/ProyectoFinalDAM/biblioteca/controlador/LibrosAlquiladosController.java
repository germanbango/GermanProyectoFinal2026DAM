package com.ProyectoFinalDAM.biblioteca.controlador;

import com.ProyectoFinalDAM.biblioteca.modelo.Ejemplar;
import com.ProyectoFinalDAM.biblioteca.modelo.Prestamo;
import com.ProyectoFinalDAM.biblioteca.servicio.EjemplarServicio;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LibrosAlquiladosController {

    @FXML private TableView<Ejemplar>           tablaPrestamos;
    @FXML private TableColumn<Ejemplar, String> columnaTitulo;
    @FXML private TableColumn<Ejemplar, String> columnaLector;
    @FXML private TableColumn<Ejemplar, String> columnaFecha;

    @Autowired private EjemplarServicio ejemplarServicio;

    @FXML
    public void initialize() {

        columnaTitulo.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getLibro().getTitulo()));

        columnaLector.setCellValueFactory(data -> {
            Prestamo p = data.getValue().getPrestamo();
            if (p != null && p.getUsuario() != null) {
                return new SimpleStringProperty(
                    p.getUsuario().getNombre() + " " + p.getUsuario().getApellido());
            }
            return new SimpleStringProperty("—");
        });

        columnaFecha.setCellValueFactory(data -> {
            Prestamo p = data.getValue().getPrestamo();
            if (p != null && p.getFechaDevolucion() != null) {
                return new SimpleStringProperty(p.getFechaDevolucion().toString());
            }
            return new SimpleStringProperty("—");
        });

        cargarDatos();
    }

    private void cargarDatos() {
        List<Ejemplar> ejemplares = ejemplarServicio.encontrarTodos()
                .stream()
                .filter(e -> !e.isEstado() && e.getPrestamo() != null)
                .toList();
        tablaPrestamos.setItems(FXCollections.observableArrayList(ejemplares));
    }

    @FXML
    private void cerrar() {
        Stage stage = (Stage) tablaPrestamos.getScene().getWindow();
        stage.close();
    }
}