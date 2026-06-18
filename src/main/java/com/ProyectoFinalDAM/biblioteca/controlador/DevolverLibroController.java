package com.ProyectoFinalDAM.biblioteca.controlador;

import com.ProyectoFinalDAM.biblioteca.modelo.Ejemplar;
import com.ProyectoFinalDAM.biblioteca.modelo.Prestamo;
import com.ProyectoFinalDAM.biblioteca.servicio.EjemplarServicio;
import com.ProyectoFinalDAM.biblioteca.servicio.PrestamoServicio;
import com.ProyectoFinalDAM.biblioteca.utiles.Sesion;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@Controller
public class DevolverLibroController implements Initializable {

    @FXML private TableView<Ejemplar>           tablaLibros;
    @FXML private TableColumn<Ejemplar, String> columnaLibros;

    @FXML private Label lblTitulo;
    @FXML private Label lblAutor;
    @FXML private Label lblGenero;
    @FXML private Label lblFechaDevolucion;

    @FXML private Button    cerrarBtn;

    @Autowired
    private PrestamoServicio prestamoServicio;

    @Autowired
    private EjemplarServicio ejemplarServicio;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        columnaLibros.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getLibro().getTitulo()));

        tablaLibros.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, seleccionado) -> {
                    if (seleccionado != null) {
                        mostrarDetalles(seleccionado);
                    } else {
                        limpiarDetalles();
                    }
                });
        
        cargarEjemplares();

    }

    private void cargarEjemplares() {
        List<Ejemplar> ejemplares = ejemplarServicio.encontrarPorUsuario(Sesion.getId());
        tablaLibros.setItems(FXCollections.observableArrayList(ejemplares));
        limpiarDetalles();
    }

    private void mostrarDetalles(Ejemplar e) {
        lblTitulo.setText(e.getLibro().getTitulo());
        lblAutor.setText(e.getLibro().getAutor());
        lblGenero.setText(e.getLibro().getGenero());
        lblFechaDevolucion.setText(e.getPrestamo().getFechaDevolucion().toString());
    }

    private void limpiarDetalles() {
        lblTitulo.setText("-");
        lblAutor.setText("-");
        lblGenero.setText("-");
        lblFechaDevolucion.setText("-");
    }


    @FXML
    private void DevovlerLibro() {
        Ejemplar seleccionado = tablaLibros.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING,
                    "Sin selección",
                    "Por favor, seleccione un libro de la tabla antes de devolver.");
            return;
        }

        Prestamo prestamo = seleccionado.getPrestamo();
        String titulo = seleccionado.getLibro().getTitulo();

        seleccionado.setPrestamo(null);
        seleccionado.setEstado(true);
        ejemplarServicio.actualizar(seleccionado);

        prestamoServicio.borrar(prestamo);

        mostrarAlerta(Alert.AlertType.INFORMATION,
                "Devolución registrada",
                "El libro «" + titulo + "» ha sido devuelto correctamente.");

        cargarEjemplares();
    }


    @FXML
    private void Cerrar() {
        Stage stage = (Stage) cerrarBtn.getScene().getWindow();
        stage.close();
    }


    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}