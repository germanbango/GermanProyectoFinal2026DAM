package com.ProyectoFinalDAM.biblioteca.controlador;

import java.net.URL;
import java.util.List;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

@Controller
public class BorrarLibroController implements Initializable {

	@FXML
	private TableView<Libro> tablaLibros;
	@FXML
	private TableColumn<Libro, String> columnaLibros;
	@FXML
	private Label lblTitulo;
	@FXML
	private Label lblAutor;
	@FXML
	private Label lblGenero;
	@FXML
	private Label lblAñopublicacion;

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

		columnaLibros.setCellValueFactory(new PropertyValueFactory<>("titulo"));

		cargarLibros();

		tablaLibros.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
			if (newVal != null) {
				libroSeleccionado = newVal;
				lblTitulo.setText(newVal.getTitulo());
				lblAutor.setText(newVal.getAutor());
				lblGenero.setText(newVal.getGenero());
				lblAñopublicacion.setText(String.valueOf(newVal.getFechaPublicacion().getYear()));
			}
		});

	}

	private void cargarLibros() {

		tablaLibros.setItems(
			FXCollections.observableArrayList(libroServicio.encontrarTodos())
		);

	}

	@FXML
	public void BorrarLibro() {

		if (libroSeleccionado == null) {
			mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "Debe seleccionar un libro de la tabla");
			return;
		}

		List<Ejemplar> ejemplares = ejemplarServicio.encontrarPorLibro(libroSeleccionado);

		boolean tienePrestamoActivo = ejemplares.stream()
			.anyMatch(e -> !e.isEstado());

		if (tienePrestamoActivo) {
			mostrarAlertaGeneral(AlertType.ERROR, "ERROR:",
				"No se puede borrar el libro porque tiene ejemplares en préstamo activo");
			return;
		}

		if (!mostrarAlertaConfirmacion("Confirmar borrado",
				"¿Deseas borrar el libro \"" + libroSeleccionado.getTitulo() + "\" y todos sus ejemplares?")) {
			return;
		}

		ejemplarServicio.borrarPorLote(ejemplares);
		libroServicio.borrar(libroSeleccionado);

		mostrarAlertaGeneral(AlertType.INFORMATION, "Información", "Libro borrado correctamente");

		limpiarDetalles();
		cargarLibros();

	}

	@FXML
	public void Cerrar() {

		stageManager.closeModal();

	}

	private void limpiarDetalles() {

		libroSeleccionado = null;
		lblTitulo.setText("");
		lblAutor.setText("");
		lblGenero.setText("");
		lblAñopublicacion.setText("");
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