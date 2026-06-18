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
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;

@Controller
public class RegistroLibroController implements Initializable {

	@FXML
	private TextField txtTitulo;
	@FXML
	private TextField txtAutor;
	@FXML
	private ComboBox<String> genero;
	@FXML
	private DatePicker fechaPublicacion;
	@FXML
	private Spinner<Integer> spinnerEjemplares;
	@FXML
	private Button btnSalir;

	@Autowired
	private LibroServicio libroServicio;
	@Autowired
	private EjemplarServicio ejemplarServicio;

	@Lazy
	@Autowired
	private StageManager stageManager;

	@Override
	public void initialize(URL location, ResourceBundle resources) {

		genero.setItems(FXCollections.observableArrayList("Ficción", "No Ficción", "Ciencia Ficción", "Fantasía",
				"Terror", "Romance", "Thriller", "Historia", "Biografía", "Ciencia", "Filosofía", "Poesía", "Infantil",
				"Otros"));

		spinnerEjemplares.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 99, 1));

		spinnerEjemplares.getEditor().textProperty().addListener((obs, oldValue, newValue) -> {
			if (!newValue.matches("\\d*")) {
				spinnerEjemplares.getEditor().setText(oldValue);
			}
		});

	}

	@FXML
	public void RegistrarLibro() {

		if (validar()) {
			if (mostrarAlertaConfirmacion("Confirmar registro", "¿Deseas registrar el libro?")) {

				Libro libro = new Libro();
				libro.setTitulo(txtTitulo.getText().trim());
				libro.setAutor(txtAutor.getText().trim());
				libro.setGenero(genero.getValue());
				libro.setFechaPublicacion(fechaPublicacion.getValue());

				Libro libroGuardado = libroServicio.guaardar(libro);

				int numEjemplares = spinnerEjemplares.getValue();
				for (int i = 0; i < numEjemplares; i++) {
					Ejemplar ejemplar = new Ejemplar();
					ejemplar.setLibro(libroGuardado);
					ejemplar.setEstado(true);
					ejemplarServicio.guaardar(ejemplar);
				}

				mostrarAlertaGeneral(AlertType.INFORMATION, "Información",
						"Libro registrado correctamente con " + numEjemplares + " ejemplar(es)");
				limpiarCampos();

			}
		}

	}

	@FXML
	public void Salir() {

		stageManager.closeModal();

	}

	private boolean validar() {

		String titulo = txtTitulo.getText().trim();
		String autor = txtAutor.getText().trim();
		String generoSeleccionado = genero.getValue();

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

		if (generoSeleccionado == null) {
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

		if (libroServicio.existeLibro(titulo, autor)) {
			mostrarAlertaGeneral(AlertType.ERROR, "ERROR", "Ya existe un libro con el mismo título y autor");
			return false;
		}

		try {
			spinnerEjemplares.commitValue();
			int num = spinnerEjemplares.getValue();
			if (num < 1 || num > 99) {
				mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "El número de ejemplares debe estar entre 1 y 99");
				return false;
			}
		} catch (Exception e) {
			mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "El número de ejemplares no es válido");
			return false;
		}

		return true;

	}

	private void limpiarCampos() {

		txtTitulo.clear();
		txtAutor.clear();
		genero.setValue(null);
		fechaPublicacion.setValue(null);
		spinnerEjemplares.getValueFactory().setValue(1);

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