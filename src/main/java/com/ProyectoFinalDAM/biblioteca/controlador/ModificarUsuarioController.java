package com.ProyectoFinalDAM.biblioteca.controlador;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.ProyectoFinalDAM.biblioteca.modelo.Usuario;
import com.ProyectoFinalDAM.biblioteca.servicio.UsuarioServicio;
import com.ProyectoFinalDAM.biblioteca.utiles.Sesion;
import com.ProyectoFinalDAM.biblioteca.utiles.TipoUsuario;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

@Controller
public class ModificarUsuarioController implements Initializable {

	@FXML private TableView<Usuario>           tablaUsuarios;
	@FXML private TableColumn<Usuario, String> columnaCorreo;
	@FXML private TableColumn<Usuario, String> columnaRol;
	@FXML private TextField                    txtNombre;
	@FXML private TextField                    txtApellido;
	@FXML private TextField                    txtCorreo;
	@FXML private PasswordField                txtPassword;
	@FXML private ImageView                    imgOjoPassword;
	@FXML private Label                        lblMostrarPassword;
	@FXML private ComboBox<TipoUsuario>        cmbRol;
	@FXML private Button                       cerrarBtn;

	@Autowired
	private UsuarioServicio usuarioServicio;


	private boolean vistaPassword = false;

	@Override
	public void initialize(URL location, ResourceBundle resources) {

		columnaCorreo.setCellValueFactory(
			data -> new SimpleStringProperty(data.getValue().getCorreoElectronico()));

		columnaRol.setCellValueFactory(
			data -> new SimpleStringProperty(data.getValue().getTipoUsuario().name()));

		cmbRol.setItems(FXCollections.observableArrayList(TipoUsuario.values()));

		cargarUsuarios();

		tablaUsuarios.getSelectionModel().selectedItemProperty()
			.addListener((obs, anterior, seleccionado) -> {
				if (seleccionado != null) rellenarFormulario(seleccionado);
			});

		lblMostrarPassword.setVisible(false);


		txtCorreo.textProperty().addListener((obs, oldVal, newVal) -> {
		    if (newVal.isEmpty()) {
		        txtCorreo.setStyle("");
		        return;
		    }
		    if (!newVal.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
		        txtCorreo.setStyle("-fx-border-color: red;");
		    } else {
		        txtCorreo.setStyle("");
		    }
		});

		txtPassword.textProperty().addListener((obs, oldVal, newVal) -> {
		    if (newVal.isEmpty()) {
		        txtPassword.setStyle("");
		        if (vistaPassword) lblMostrarPassword.setText("");
		        return;
		    }
		    int criterios = 0;
		    if (newVal.matches(".*[a-z].*")) criterios++;
		    if (newVal.matches(".*[A-Z].*")) criterios++;
		    if (newVal.matches(".*\\d.*"))   criterios++;
		    if (newVal.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) criterios++;

		    boolean valida = newVal.length() >= 8 && criterios >= 2 && !newVal.contains(" ");
		    txtPassword.setStyle(valida ? "" : "-fx-border-color: red;");

		    if (vistaPassword) lblMostrarPassword.setText(newVal);
		});
		// Ojo contraseña
		imgOjoPassword.setOnMouseClicked(e -> {
			vistaPassword = !vistaPassword;
			if (vistaPassword) {
				lblMostrarPassword.setText(txtPassword.getText());
				lblMostrarPassword.setVisible(true);
			} else {
				lblMostrarPassword.setText("");
				lblMostrarPassword.setVisible(false);
			}
		});
	}

	private void cargarUsuarios() {
		List<Usuario> usuarios = usuarioServicio.encontrarTodos();
		tablaUsuarios.setItems(FXCollections.observableArrayList(usuarios));
	}

	private void rellenarFormulario(Usuario usuario) {
		txtNombre.setText(usuario.getNombre());
		txtApellido.setText(usuario.getApellido());
		txtCorreo.setText(usuario.getCorreoElectronico());
		txtPassword.clear();
		lblMostrarPassword.setText("");
		lblMostrarPassword.setVisible(false);
		vistaPassword = false;
		cmbRol.setValue(usuario.getTipoUsuario());
	}

	@FXML
	private void ModificarUsuario() {

		Usuario seleccionado = tablaUsuarios.getSelectionModel().getSelectedItem();

		if (seleccionado == null) {
			mostrarAlerta(AlertType.WARNING, "Sin selección", "Seleccione un usuario antes de modificar.");
			return;
		}

		if (!validarCampos()) return;

		if (!mostrarConfirmacion("Confirmar modificación", "¿Deseas guardar los cambios?")) return;

		seleccionado.setNombre(txtNombre.getText().trim());
		seleccionado.setApellido(txtApellido.getText().trim());
		seleccionado.setCorreoElectronico(txtCorreo.getText().trim());
		seleccionado.setTipoUsuario(cmbRol.getValue());

		String nuevaContrasenia = txtPassword.getText().trim();
		if (!nuevaContrasenia.isEmpty()) {
			seleccionado.setContrasenia(nuevaContrasenia);
		}

		try {
			usuarioServicio.actualizar(seleccionado);
			mostrarAlerta(AlertType.INFORMATION, "Información", "Usuario modificado correctamente");
			cargarUsuarios();
			limpiarFormulario();
		} catch (Exception ex) {
			mostrarAlerta(AlertType.ERROR, "Error", "No se pudo modificar el usuario: " + ex.getMessage());
		}
	}

	@FXML
	private void cerrar() {
		Stage stage = (Stage) cerrarBtn.getScene().getWindow();
		stage.close();
	}

	private boolean validarCampos() {

		Usuario seleccionado = tablaUsuarios.getSelectionModel().getSelectedItem();

		String nombre      = txtNombre.getText().trim();
		String apellido    = txtApellido.getText().trim();
		String correo      = txtCorreo.getText().trim();
		String contrasenia = txtPassword.getText().trim();

		if (nombre.isEmpty()) {
			mostrarAlerta(AlertType.ERROR, "ERROR", "Debe introducir el nombre");
			return false;
		}

		if (apellido.isEmpty()) {
			mostrarAlerta(AlertType.ERROR, "ERROR", "Debe introducir los apellidos");
			return false;
		}

		if (correo.isEmpty() || !correo.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
			mostrarAlerta(AlertType.ERROR, "ERROR", "El formato del correo electrónico es incorrecto");
			return false;
		}

		Usuario existente = usuarioServicio.encontrarPorCorreoElectronico(correo);
		if (existente != null && !existente.getId().equals(seleccionado.getId())) {
			mostrarAlerta(AlertType.ERROR, "ERROR", "Ya existe un usuario con ese correo");
			return false;
		}

		if (!contrasenia.isEmpty()) {

			if (contrasenia.contains(" ")) {
				mostrarAlerta(AlertType.ERROR, "ERROR", "La contraseña no puede contener espacios");
				return false;
			}

			int criterios = 0;
			if (contrasenia.matches(".*[a-z].*")) criterios++;
			if (contrasenia.matches(".*[A-Z].*")) criterios++;
			if (contrasenia.matches(".*\\d.*"))   criterios++;
			if (contrasenia.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) criterios++;

			if (contrasenia.length() < 8 || criterios < 2) {
				mostrarAlerta(AlertType.ERROR, "ERROR",
					"La contraseña debe tener al menos 8 caracteres y cumplir mínimo 2 criterios de seguridad");
				return false;
			}
		}

		// Impedir que el admin en sesión se cambie su propio rol
		if (seleccionado.getId().equals(Sesion.getId())
				&& !cmbRol.getValue().equals(seleccionado.getTipoUsuario())) {
			mostrarAlerta(AlertType.ERROR, "ERROR", "No puedes cambiar tu propio rol");
			return false;
		}

		if (cmbRol.getValue() == null) {
			mostrarAlerta(AlertType.ERROR, "ERROR", "Debe seleccionar un rol");
			return false;
		}

		return true;
	}

	private void limpiarFormulario() {
		txtNombre.clear();
		txtApellido.clear();
		txtCorreo.clear();
		txtPassword.clear();
		lblMostrarPassword.setText("");
		lblMostrarPassword.setVisible(false);
		vistaPassword = false;
		cmbRol.setValue(null);
		tablaUsuarios.getSelectionModel().clearSelection();
	}

	private void mostrarAlerta(AlertType tipo, String titulo, String mensaje) {
		Alert alert = new Alert(tipo);
		alert.setTitle(titulo);
		alert.setHeaderText(null);
		alert.setContentText(mensaje);
		alert.showAndWait();
	}

	private boolean mostrarConfirmacion(String titulo, String mensaje) {
		Alert alert = new Alert(AlertType.CONFIRMATION);
		alert.setTitle(titulo);
		alert.setHeaderText(null);
		alert.setContentText(mensaje);
		Optional<ButtonType> resultado = alert.showAndWait();
		return resultado.isPresent() && resultado.get() == ButtonType.OK;
	}
}