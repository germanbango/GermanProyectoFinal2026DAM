package com.ProyectoFinalDAM.biblioteca.controlador;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Controller;

import com.ProyectoFinalDAM.biblioteca.configuracion.StageManager;
import com.ProyectoFinalDAM.biblioteca.modelo.Ejemplar;
import com.ProyectoFinalDAM.biblioteca.modelo.Libro;
import com.ProyectoFinalDAM.biblioteca.servicio.EjemplarServicio;
import com.ProyectoFinalDAM.biblioteca.servicio.LibroServicio;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

@Controller
public class ModificarLibroController implements Initializable {

    @FXML
    private TableView<Libro> tablaLibros;
    @FXML
    private TableColumn<Libro, String> columnaLibros;
    @FXML
    private TextField txtTitulo;
    @FXML
    private TextField txtAutor;
    @FXML
    private ComboBox<String> cmbGenero;
    @FXML
    private DatePicker fechaPublicacion;
    @FXML
    private Spinner<Integer> spinnerEjemplares;

    @Autowired
    private LibroServicio libroServicio;
    @Autowired
    private EjemplarServicio ejemplarServicio;

    @Lazy
    @Autowired
    private StageManager stageManager;

    private Libro libroSeleccionado = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        cmbGenero.setItems(FXCollections.observableArrayList(
            "Ficción",
            "No Ficción",
            "Ciencia Ficción",
            "Fantasía",
            "Terror",
            "Romance",
            "Thriller",
            "Historia",
            "Biografía",
            "Ciencia",
            "Filosofía",
            "Poesía",
            "Infantil",
            "Otros"
        ));

        spinnerEjemplares.setValueFactory(
            new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 99, 0)
        );

        spinnerEjemplares.setEditable(true);
        spinnerEjemplares.getEditor().textProperty().addListener((obs, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                spinnerEjemplares.getEditor().setText(oldValue);
            }
        });

        columnaLibros.setCellValueFactory(new PropertyValueFactory<>("titulo"));

        cargarLibros();

        tablaLibros.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                libroSeleccionado = newVal;
                txtTitulo.setText(newVal.getTitulo());
                txtAutor.setText(newVal.getAutor());
                cmbGenero.setValue(newVal.getGenero());
                fechaPublicacion.setValue(newVal.getFechaPublicacion());
                spinnerEjemplares.getValueFactory().setValue(0);
            }
        });

    }

    private void cargarLibros() {

        tablaLibros.setItems(
            FXCollections.observableArrayList(libroServicio.encontrarTodos())
        );

    }

    @FXML
    public void ModificarLibro() {

        if (libroSeleccionado == null) {
            mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "Debe seleccionar un libro de la tabla");
            return;
        }

        if (!validar()) {
            return;
        }

        if (!mostrarAlertaConfirmacion("Confirmar modificación", "¿Deseas guardar los cambios en el libro?")) {
            return;
        }

        libroSeleccionado.setTitulo(txtTitulo.getText().trim());
        libroSeleccionado.setAutor(txtAutor.getText().trim());
        libroSeleccionado.setGenero(cmbGenero.getValue());
        libroSeleccionado.setFechaPublicacion(fechaPublicacion.getValue());

        libroServicio.actualizar(libroSeleccionado);

        try {
            spinnerEjemplares.commitValue();
        } catch (Exception e) {
            // valor ya válido por el listener
        }

        int numEjemplares = spinnerEjemplares.getValue();
        for (int i = 0; i < numEjemplares; i++) {
            Ejemplar ejemplar = new Ejemplar();
            ejemplar.setLibro(libroSeleccionado);
            ejemplar.setEstado(true);
            ejemplarServicio.guaardar(ejemplar);
        }

        mostrarAlertaGeneral(AlertType.INFORMATION, "Información",
            "Libro modificado correctamente" +
            (numEjemplares > 0 ? " y se añadieron " + numEjemplares + " ejemplar(es)" : ""));

        cargarLibros();
        limpiarCampos();

    }

    @FXML
    public void cerrar() {

        stageManager.closeModal();

    }

    private boolean validar() {

        String titulo = txtTitulo.getText().trim();
        String autor = txtAutor.getText().trim();

        if (titulo.isEmpty()) {
            mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "Debe introducir el título del libro");
            return false;
        }

        if (titulo.length() < 2) {
            mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "El título debe tener al menos 2 caracteres");
            return false;
        }

        if (autor.isEmpty()) {
            mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "Debe introducir el autor del libro");
            return false;
        }

        if (autor.length() < 2) {
            mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "El nombre del autor debe tener al menos 2 caracteres");
            return false;
        }

        if (cmbGenero.getValue() == null) {
            mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "Debe seleccionar un género");
            return false;
        }

        if (fechaPublicacion.getValue() == null) {
            mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "Debe seleccionar la fecha de publicación");
            return false;
        }

        if (fechaPublicacion.getValue().isAfter(java.time.LocalDate.now())) {
            mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "La fecha de publicación no puede ser futura");
            return false;
        }

        // Solo bloquea si existe OTRO libro distinto con el mismo título y autor
        if (libroServicio.existeLibro(titulo, autor)) {
            Libro existente = libroServicio.encontrarPorTituloYAutor(titulo, autor);
            if (existente != null && !existente.getId().equals(libroSeleccionado.getId())) {
                mostrarAlertaGeneral(AlertType.ERROR, "ERROR", "Ya existe un libro con el mismo título y autor");
                return false;
            }
        }

        try {
            spinnerEjemplares.commitValue();
            int num = spinnerEjemplares.getValue();
            if (num < 0 || num > 99) {
                mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "El número de ejemplares debe estar entre 0 y 99");
                return false;
            }
        } catch (Exception e) {
            mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "El número de ejemplares no es válido");
            return false;
        }

        return true;

    }

    private void limpiarCampos() {

        libroSeleccionado = null;
        txtTitulo.clear();
        txtAutor.clear();
        cmbGenero.setValue(null);
        fechaPublicacion.setValue(null);
        spinnerEjemplares.getValueFactory().setValue(0);
        tablaLibros.getSelectionModel().clearSelection();

    }

    private void mostrarAlertaGeneral(AlertType tipo, String titulo, String mensaje) {

        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();

    }

    private boolean mostrarAlertaConfirmacion(String titulo, String mensaje) {

        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);

        Optional<ButtonType> resultado = alert.showAndWait();
        return resultado.isPresent() && resultado.get() == ButtonType.OK;

    }

}