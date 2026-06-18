	package com.ProyectoFinalDAM.biblioteca.controlador;
	
	import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Controller;

import com.ProyectoFinalDAM.biblioteca.configuracion.StageManager;
import com.ProyectoFinalDAM.biblioteca.modelo.Usuario;
import com.ProyectoFinalDAM.biblioteca.servicio.PrestamoServicio;
import com.ProyectoFinalDAM.biblioteca.servicio.UsuarioServicio;
import com.ProyectoFinalDAM.biblioteca.utiles.Sesion;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
	
	@Controller
	public class DarDeBajaUsuarioController implements Initializable {
	
		@FXML
		private TableView<Usuario> tablaUsuarios;
		@FXML
		private TableColumn<Usuario, String> columnaCorreo;
		@FXML
		private TableColumn<Usuario, String> columnaRol;
		@FXML
		private Label lblNombre;
		@FXML
		private Label lblApellido;
		@FXML
		private Label lblCorreo;
		@FXML
		private Label lblRol;
		@FXML
		private Button cerrarBtn;
	
		@Autowired
		private UsuarioServicio usuarioServicio;
		
		@Autowired
		private PrestamoServicio prestamoServicio;
	
		@Lazy
		@Autowired
		private StageManager stageManager;
	
		private Usuario usuarioSeleccionado = null;
	
		@Override
		public void initialize(URL location, ResourceBundle resources) {
	
			columnaCorreo.setCellValueFactory(new PropertyValueFactory<>("correoElectronico"));
			columnaRol.setCellValueFactory(new PropertyValueFactory<>("tipoUsuario"));
	
			cargarUsuarios();
	
			tablaUsuarios.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
				if (newVal != null) {
					usuarioSeleccionado = newVal;
					lblNombre.setText(newVal.getNombre());
					lblApellido.setText(newVal.getApellido());
					lblCorreo.setText(newVal.getCorreoElectronico());
					lblRol.setText(newVal.getTipoUsuario().toString());
				}
			});
	
		}
	
		private void cargarUsuarios() {
	
			tablaUsuarios.setItems(
				FXCollections.observableArrayList(
					usuarioServicio.encontrarTodos().stream()
						.filter(u -> !u.getId().equals(Sesion.getId()))
						.toList()
				)
			);
	
		}
	
		@FXML
		public void BorrarUsuarios() {
	
			if (usuarioSeleccionado == null) {
				mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "Debe seleccionar un usuario de la tabla");
				return;
			}
	
			 boolean tienePrestamos = !prestamoServicio
			            .encontrarPorUsuario(usuarioSeleccionado.getId())
			            .isEmpty();

			    if (tienePrestamos) {
			        mostrarAlertaGeneral(AlertType.ERROR,
			                "ERROR:",
			                "No se puede dar de baja a \"" + usuarioSeleccionado.getNombre() + " "
			                        + usuarioSeleccionado.getApellido()
			                        + "\" porque tiene préstamos activos.\nDebe devolver todos los libros antes de poder ser eliminado.");
			        return;
			    }
			
			if (!mostrarAlertaConfirmacion("Confirmar baja",
					"¿Deseas dar de baja al usuario \"" + usuarioSeleccionado.getNombre() + " "
							+ usuarioSeleccionado.getApellido() + "\"?")) {
				return;
			}
	
			usuarioServicio.borrar(usuarioSeleccionado);
	
			mostrarAlertaGeneral(AlertType.INFORMATION, "Información", "Usuario dado de baja correctamente");
	
			limpiarDetalles();
			cargarUsuarios();
	
		}
	
		@FXML
		public void Cerrar() {
	
			stageManager.closeModal();
	
		}
	
		private void limpiarDetalles() {
	
			usuarioSeleccionado = null;
			lblNombre.setText("");
			lblApellido.setText("");
			lblCorreo.setText("");
			lblRol.setText("");
			tablaUsuarios.getSelectionModel().clearSelection();
	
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