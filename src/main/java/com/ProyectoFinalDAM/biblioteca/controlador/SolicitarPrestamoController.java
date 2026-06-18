package com.ProyectoFinalDAM.biblioteca.controlador;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Controller;

import com.ProyectoFinalDAM.biblioteca.configuracion.StageManager;
import com.ProyectoFinalDAM.biblioteca.modelo.Ejemplar;
import com.ProyectoFinalDAM.biblioteca.modelo.Libro;
import com.ProyectoFinalDAM.biblioteca.modelo.Prestamo;
import com.ProyectoFinalDAM.biblioteca.modelo.Usuario;
import com.ProyectoFinalDAM.biblioteca.servicio.EjemplarServicio;
import com.ProyectoFinalDAM.biblioteca.servicio.LibroServicio;
import com.ProyectoFinalDAM.biblioteca.servicio.PrestamoServicio;
import com.ProyectoFinalDAM.biblioteca.servicio.UsuarioServicio;
import com.ProyectoFinalDAM.biblioteca.utiles.Sesion;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

@Controller
public class SolicitarPrestamoController implements Initializable {

	@FXML
	private ComboBox<String> cmbTitulos;
	@FXML
	private Label autor;
	@FXML
	private Label genero;
	@FXML
	private Label añoPublicacion;
	@FXML
	private Label estado;
	@FXML
	private Label fechaDevolucion;

	@Autowired
	private LibroServicio libroServicio;
	@Autowired
	private EjemplarServicio ejemplarServicio;
	@Autowired
	private PrestamoServicio prestamoServicio;
	@Autowired
	private UsuarioServicio usuarioServicio;

	@Lazy
	@Autowired
	private StageManager stageManager;

	private List<Libro> libros;

	@Override
	public void initialize(URL location, ResourceBundle resources) {

		libros = libroServicio.encontrarTodos();

		List<String> titulos = libros.stream()
				.map(Libro::getTitulo)
				.toList();

		cmbTitulos.setItems(FXCollections.observableArrayList(titulos));

		cmbTitulos.setOnAction(e -> actualizarInfoLibro());

	}

	private void actualizarInfoLibro() {

		String tituloSeleccionado = cmbTitulos.getValue();

		if (tituloSeleccionado == null) {
			return;
		}

		Libro libro = libros.stream()
				.filter(l -> l.getTitulo().equals(tituloSeleccionado))
				.findFirst()
				.orElse(null);

		if (libro == null) {
			return;
		}

		autor.setText(libro.getAutor());
		genero.setText(libro.getGenero());
		añoPublicacion.setText(String.valueOf(libro.getFechaPublicacion().getYear()));

		Ejemplar ejemplarDisponible = ejemplarServicio.encontrarPrimerEjemplarDisponible(libro);

		if (ejemplarDisponible != null) {
			estado.setText("Disponible");
			estado.setStyle("-fx-text-fill: #4CAF50; -fx-font-weight: bold;");
			fechaDevolucion.setText(LocalDate.now().plusDays(15).toString());
		} else {
			estado.setText("No disponible");
			estado.setStyle("-fx-text-fill: #f44336; -fx-font-weight: bold;");
			fechaDevolucion.setText("-");
		}

	}

	@FXML
	public void GenerarPrestamo() {

	    if (prestamoServicio.tieneRetraso(Sesion.getId())) {
	        mostrarAlertaGeneral(AlertType.WARNING,
	                "Préstamo bloqueado",
	                "Tienes libros con devolución vencida.\nDevuélvelos antes de solicitar nuevos préstamos.");
	        return;
	    }

	    String tituloSeleccionado = cmbTitulos.getValue();

	    if (tituloSeleccionado == null) {
	        mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "Debe seleccionar un libro");
	        return;
	    }

	    Libro libro = libros.stream()
	            .filter(l -> l.getTitulo().equals(tituloSeleccionado))
	            .findFirst()
	            .orElse(null);

	    if (libro == null) {
	        mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "No se encontró el libro seleccionado");
	        return;
	    }

	    Ejemplar ejemplarDisponible = ejemplarServicio.encontrarPrimerEjemplarDisponible(libro);

	    if (ejemplarDisponible == null) {
	        mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "No hay ejemplares disponibles para este libro");
	        return;
	    }
	    
	    boolean yaLoTiene = ejemplarServicio.encontrarPorUsuario(Sesion.getId())
	            .stream()
	            .anyMatch(e -> e.getLibro().getId().equals(libro.getId()));

	    if (yaLoTiene) {
	        mostrarAlertaGeneral(AlertType.WARNING,
	                "Préstamo no permitido",
	                "Ya tienes un ejemplar de \"" + libro.getTitulo() + "\" en préstamo.\nDevuélvelo antes de volver a pedirlo.");
	        return;
	    }

	    if (!mostrarAlertaConfirmacion("Confirmar préstamo",
	            "¿Deseas solicitar el préstamo de \"" + libro.getTitulo() + "\"?\nFecha de devolución: "
	                    + LocalDate.now().plusDays(15))) {
	        return;
	    }

	    Usuario usuario = usuarioServicio.encontrarPorId(Sesion.getId());

	    Prestamo prestamo = new Prestamo();
	    prestamo.setFechaPrestamo(LocalDate.now());
	    prestamo.setFechaDevolucion(LocalDate.now().plusDays(15));
	    prestamo.setProrrogado(false);
	    prestamo.setUsuario(usuario);

	    Prestamo prestamoGuardado = prestamoServicio.guardar(prestamo);

	    ejemplarDisponible.setEstado(false);
	    ejemplarDisponible.setPrestamo(prestamoGuardado);
	    ejemplarServicio.guaardar(ejemplarDisponible);

	    mostrarAlertaGeneral(AlertType.INFORMATION, "Información",
	            "Préstamo realizado correctamente.\nFecha de devolución: " + prestamoGuardado.getFechaDevolucion());

	    actualizarInfoLibro();
	}
	@FXML
	public void cerrar() {

		stageManager.closeModal();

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