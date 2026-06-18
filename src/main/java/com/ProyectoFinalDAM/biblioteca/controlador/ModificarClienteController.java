package com.ProyectoFinalDAM.biblioteca.controlador;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Controller;

import com.ProyectoFinalDAM.biblioteca.configuracion.StageManager;
import com.ProyectoFinalDAM.biblioteca.modelo.Usuario;
import com.ProyectoFinalDAM.biblioteca.servicio.UsuarioServicio;
import com.ProyectoFinalDAM.biblioteca.utiles.Sesion;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;

@Controller
public class ModificarClienteController implements Initializable {

	@FXML private TextField     txtNombre;
	@FXML private TextField     txtApellidos;
	@FXML private TextField     txtCorreo;
	@FXML private PasswordField txtContraseña;
	@FXML private ImageView     imgOjo;
	@FXML private Label         lblMostrarContraseña;
	@FXML private Button        cerrarBtn;

	@Autowired
	private UsuarioServicio usuarioServicio;

	@Lazy
	@Autowired
	private StageManager stageManager;

	private Usuario usuario;


	private boolean vistaContraseña = false;

	@Override
	public void initialize(URL location, ResourceBundle resources) {

		usuario = usuarioServicio.encontrarPorId(Sesion.getId());

		txtNombre.setText(usuario.getNombre());
		txtApellidos.setText(usuario.getApellido());
		txtCorreo.setText(usuario.getCorreoElectronico());
		txtContraseña.setText(usuario.getContrasenia());

		lblMostrarContraseña.setVisible(false);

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

		txtContraseña.textProperty().addListener((obs, oldVal, newVal) -> {
		    if (newVal.isEmpty()) {
		        txtContraseña.setStyle("");
		        if (vistaContraseña) lblMostrarContraseña.setText("");
		        return;
		    }
		    int criterios = 0;
		    if (newVal.matches(".*[a-z].*")) criterios++;
		    if (newVal.matches(".*[A-Z].*")) criterios++;
		    if (newVal.matches(".*\\d.*"))   criterios++;
		    if (newVal.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) criterios++;

		    boolean valida = newVal.length() >= 8 && criterios >= 2 && !newVal.contains(" ");
		    txtContraseña.setStyle(valida ? "" : "-fx-border-color: red;");

		    if (vistaContraseña) lblMostrarContraseña.setText(newVal);
		});
		imgOjo.setOnMouseClicked(e -> {
			vistaContraseña = !vistaContraseña;
			if (vistaContraseña) {
				lblMostrarContraseña.setText(txtContraseña.getText());
				lblMostrarContraseña.setVisible(true);
			} else {
				lblMostrarContraseña.setText("");
				lblMostrarContraseña.setVisible(false);
			}
		});
	}

	@FXML
	public void ModificarUsuario() {

		if (!validar()) return;

		if (!mostrarAlertaConfirmacion("Confirmar modificación", "¿Deseas guardar los cambios?")) return;

		usuario.setNombre(txtNombre.getText().trim());
		usuario.setApellido(txtApellidos.getText().trim());
		usuario.setCorreoElectronico(txtCorreo.getText().trim());
		usuario.setContrasenia(txtContraseña.getText().trim());

		usuarioServicio.actualizar(usuario);

		mostrarAlertaGeneral(AlertType.INFORMATION, "Información", "Usuario modificado correctamente");
	}

	@FXML
	public void Cerrar() {
		stageManager.closeModal();
	}

	private boolean validar() {

		String nombre      = txtNombre.getText().trim();
		String apellido    = txtApellidos.getText().trim();
		String correo      = txtCorreo.getText().trim();
		String contrasenia = txtContraseña.getText().trim();

		if (nombre.isEmpty()) {
			mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "Debe introducir el nombre");
			return false;
		}

		if (apellido.isEmpty()) {
			mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "Debe introducir los apellidos");
			return false;
		}

		if (correo.isEmpty() || !correo.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
			mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "El formato del correo electrónico es incorrecto");
			return false;
		}

		Usuario existente = usuarioServicio.encontrarPorCorreoElectronico(correo);
		if (existente != null && !existente.getId().equals(usuario.getId())) {
			mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "Ya existe un usuario con ese correo");
			return false;
		}

		if (contrasenia.isEmpty() || contrasenia.contains(" ")) {
			mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "La contraseña no puede estar vacía ni contener espacios");
			return false;
		}

		int criterios = 0;
		if (contrasenia.matches(".*[a-z].*")) criterios++;
		if (contrasenia.matches(".*[A-Z].*")) criterios++;
		if (contrasenia.matches(".*\\d.*"))   criterios++;
		if (contrasenia.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) criterios++;

		if (contrasenia.length() < 8 || criterios < 2) {
			mostrarAlertaGeneral(AlertType.ERROR, "ERROR:",
				"La contraseña debe tener al menos 8 caracteres y cumplir mínimo 2 criterios de seguridad (mayúscula, minúscula, número, símbolo)");
			return false;
		}

		return true;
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