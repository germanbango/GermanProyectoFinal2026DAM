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

@Controller
public class ProrrogarPrestamoController implements Initializable {

    @FXML private TableView<Ejemplar>           tablaPrestamos;
    @FXML private TableColumn<Ejemplar, String> columnaTitulo;

    @FXML private Label lblTitulo;
    @FXML private Label lblAutor;
    @FXML private Label lblFechaActual;
    @FXML private Label lblFechaNueva;
    @FXML private Label lblEstadoProrrogado;

    @FXML private Button    cerrarBtn;

    @Autowired
    private PrestamoServicio prestamoServicio;

    @Autowired
    private EjemplarServicio ejemplarServicio;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        columnaTitulo.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getLibro().getTitulo()));

        tablaPrestamos.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, seleccionado) -> {
                    if (seleccionado != null) mostrarDetalles(seleccionado);
                    else limpiarDetalles();
                });

        cargarEjemplares();
    }

    private void cargarEjemplares() {
        List<Ejemplar> ejemplares = ejemplarServicio.encontrarPorUsuario(Sesion.getId());
        tablaPrestamos.setItems(FXCollections.observableArrayList(ejemplares));
        limpiarDetalles();
    }

    private void mostrarDetalles(Ejemplar e) {

        Prestamo prestamo = e.getPrestamo();

        lblTitulo.setText(e.getLibro().getTitulo());
        lblAutor.setText(e.getLibro().getAutor());

        lblFechaActual.setText(prestamo.getFechaDevolucion().toString());

        if (prestamo.isProrrogado()) {
            lblFechaNueva.setText(prestamo.getFechaDevolucion().toString());
            lblEstadoProrrogado.setText("Ya prorrogado");
        } else {
            lblFechaNueva.setText(
                    prestamo.getFechaDevolucion().plusDays(15).toString()
            );
            lblEstadoProrrogado.setText("No prorrogado");
        }
    }
    private void limpiarDetalles() {
        lblTitulo.setText("-");
        lblAutor.setText("-");
        lblFechaActual.setText("-");
        lblFechaNueva.setText("-");
        lblEstadoProrrogado.setText("-");
        lblEstadoProrrogado.setStyle("");
    }

    @FXML
    private void prorrogar() {
        Ejemplar seleccionado = tablaPrestamos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección",
                    "Seleccione un préstamo de la tabla antes de prorrogar.");
            return;
        }

        Prestamo prestamo = seleccionado.getPrestamo();

        // Bloquear si el préstamo ya está prorrogado
        if (prestamo.isProrrogado()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Prórroga no permitida",
                    "Este préstamo ya ha sido prorrogado anteriormente.\nCada préstamo solo admite una prórroga.");
            return;
        }

        // Bloquear si la fecha de devolución ya ha vencido
        if (prestamo.getFechaDevolucion().isBefore(java.time.LocalDate.now())) {
            mostrarAlerta(Alert.AlertType.WARNING, "Prórroga no permitida",
                    "No se puede prorrogar un préstamo con la fecha de devolución vencida.\nDevuelve el libro antes de solicitar un nuevo préstamo.");
            return;
        }

        prestamoServicio.prorrogar(prestamo.getId());

        mostrarAlerta(Alert.AlertType.INFORMATION, "Prórroga aplicada",
                "La fecha de devolución se ha ampliado 15 días.\nNueva fecha: "
                + prestamo.getFechaDevolucion().plusDays(15));

        cargarEjemplares();
    }
    @FXML
    private void cerrar() {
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