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
import com.ProyectoFinalDAM.biblioteca.utiles.TipoUsuario;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;

@Controller
public class RegistrarUsuarioController implements Initializable {

	@FXML
	private TextField txtNombre;
	@FXML
	private TextField txtApellido;
	@FXML
	private TextField txtCorreo;
	@FXML
	private PasswordField txtPassword;
	@FXML
	private PasswordField txtPasswordC;
	@FXML
	private ImageView imgPassword;
	@FXML
	private ImageView imgPasswordC;
	@FXML
	private Label txtP;
	@FXML
	private Label txtPC;

	@Autowired
	private UsuarioServicio us;

	private String estiloBase = "-fx-font-size: 14px; " + "-fx-background-color: #ffffff; " + "-fx-border-radius: 5px; "
			+ "-fx-border-color: #ddd; " + "-fx-padding: 10px 15px; " + "-fx-min-width: 250px; "
			+ "-fx-pref-width: 250px;";

	@Lazy
	@Autowired
	private StageManager stageManager;

	private boolean vistaP;
	private boolean vistaPC;

	@Override
	public void initialize(URL location, ResourceBundle resources) {

		txtP.setVisible(false);
		txtPC.setVisible(false);

		txtCorreo.textProperty().addListener((observable, oldValue, newValue) -> {
			if (newValue.isEmpty()) {
				txtCorreo.setStyle(estiloBase);
				return;
			}
			if (!newValue.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
				txtCorreo.setStyle(estiloBase.replace("-fx-border-color: #ddd;", "-fx-border-color: red;"));
			} else {
				txtCorreo.setStyle(estiloBase);
			}
		});

		txtPassword.textProperty().addListener((observable, oldValue, newValue) -> {
			if (newValue.isEmpty()) {
				imgPassword.setStyle(estiloBase);
				return;
			}
			int criteriosCumplidos = 0;
			if (newValue.matches(".*[a-z].*"))
				criteriosCumplidos++;
			if (newValue.matches(".*[A-Z].*"))
				criteriosCumplidos++;
			if (newValue.matches(".*\\d.*"))
				criteriosCumplidos++;
			if (newValue.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*"))
				criteriosCumplidos++;

			boolean longitudValida = newValue.length() >= 8;
			boolean seguridadValida = criteriosCumplidos >= 2;
			boolean sinEspacios = !newValue.contains(" ");
			if (longitudValida && seguridadValida && sinEspacios) {
				if (newValue.isEmpty()) {
					imgPasswordC.setStyle(estiloBase);
					return;
				}
				txtPassword.setStyle(estiloBase);
			} else {
				txtPassword.setStyle(estiloBase.replace("-fx-border-color: #ddd;", "-fx-border-color: red;"));
			}
			if (vistaP) {
				txtP.setText(newValue);
			}
		});
		txtPasswordC.textProperty().addListener((observable, oldValue, newValue) -> {
			if (!newValue.equals(txtPassword.getText())) {
				txtPasswordC.setStyle(estiloBase.replace("-fx-border-color: #ddd;", "-fx-border-color: red;"));
			} else {
				txtPasswordC.setStyle(estiloBase);
			}
			if (vistaPC) {
				txtPC.setText(newValue);
			}
		});
		imgPassword.setOnMouseClicked(e -> {
			vistaP = !vistaP;
			if (vistaP) {
				txtP.setText(txtPassword.getText());
				txtP.setVisible(true);
			} else {
				txtP.setText("");
				txtP.setVisible(false);
			}
		});
		imgPasswordC.setOnMouseClicked(e -> {
			vistaPC = !vistaPC;
			if (vistaPC) {
				txtPC.setText(txtPasswordC.getText());
				txtPC.setVisible(true);
			} else {
				txtPC.setText("");
				txtPC.setVisible(false);
			}
		});

	}

	public void crearUsuario() {
		if (validar()) {
			if (mostrarAlertaConfirmacion("Confirmar registro", "¿Deseas registrar el usuario?")) {
				Usuario usuario = new Usuario();
				registrarUsuario(usuario);
				txtNombre.clear();
				txtApellido.clear();
				txtCorreo.clear();
				txtPassword.clear();
				txtPasswordC.clear();
			}
		}
	}

	public void cerrarRegistro() {
		stageManager.closeModal();
	}

	private void registrarUsuario(Usuario usuario) {
		usuario.setNombre(txtNombre.getText());
		usuario.setApellido(txtApellido.getText());
		usuario.setCorreoElectronico(txtCorreo.getText());
		usuario.setContrasenia(txtPassword.getText());
		usuario.setTipoUsuario(TipoUsuario.LECTOR);
		us.guardar(usuario);
	}

	private boolean validar() {
		Usuario usuario = new Usuario();
		String nombre = txtNombre.getText();
		String apellido = txtApellido.getText();
		String correo = txtCorreo.getText();
		String password = txtPassword.getText();
		String passwordC = txtPasswordC.getText();

		if (nombre.isEmpty()) {
			mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "Debe introducir su nombre");
			return false;
		}

		if (apellido.isEmpty()) {
			mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "Debe introducir sus apellidos");
			return false;
		}

		if (correo.isEmpty() || !correo.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
			mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "El formato del correo electrónico es incorrecto");
			return false;
		}

		if (us.encontrarPorCorreoElectronico(correo) != null) {
			mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "Usuario Existenete");
			return false;
		}

		if (password.isEmpty() || password.contains(" ")) {
			mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "La contraseña no puede estar vacía ni contener espacios");
			return false;
		}

		int criteriosCumplidos = 0;
		if (password.matches(".*[a-z].*"))
			criteriosCumplidos++;
		if (password.matches(".*[A-Z].*"))
			criteriosCumplidos++;
		if (password.matches(".*\\d.*"))
			criteriosCumplidos++;
		if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*"))
			criteriosCumplidos++;

		if (password.length() < 8 || criteriosCumplidos < 2) {
			mostrarAlertaGeneral(AlertType.ERROR, "ERROR:",
					"La contraseña debe tener al menos 8 caracteres y cumplir mínimo 2 criterios de seguridad (mayúscula, minúscula, número, símbolo)");
			return false;
		}

		if (!passwordC.equals(password)) {
			mostrarAlertaGeneral(AlertType.ERROR, "ERROR:", "Las contraseñas no coinciden");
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
