package com.ProyectoFinalDAM.biblioteca.controlador;

import java.net.URL;
import java.util.ResourceBundle;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Controller;

import com.ProyectoFinalDAM.biblioteca.configuracion.StageManager;
import com.ProyectoFinalDAM.biblioteca.modelo.Usuario;
import com.ProyectoFinalDAM.biblioteca.servicio.UsuarioServicio;
import com.ProyectoFinalDAM.biblioteca.utiles.Sesion;
import com.ProyectoFinalDAM.biblioteca.utiles.TipoUsuario;
import com.ProyectoFinalDAM.biblioteca.vista.FxmlView;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;

@Controller
public class LoginController implements Initializable {

	@FXML
	private TextField txtUsuario;
	@FXML
	private PasswordField txtPassword;
	@FXML
	private Button btnIniciarSesion;
	@FXML
	private ImageView imgPassword;
	@FXML
	private Label mostrarPassword;
	@FXML
	private ImageView imgAyuda;
	@Autowired
	private UsuarioServicio us;

	@Lazy
	@Autowired
	private StageManager stageManager;

	private boolean vista = false;

	private Usuario usuario = new Usuario();

	@Override
	public void initialize(URL location, ResourceBundle resources) {
		mostrarPassword.setVisible(false);
		txtPassword.textProperty().addListener((observable, oldValue, newValue) -> {
			if (vista) {
				mostrarPassword.setText(newValue);
			}
		});
		imgPassword.setOnMouseClicked(e -> {
			vista = !vista;
			if (vista) {
				mostrarPassword.setText(txtPassword.getText());
				mostrarPassword.setVisible(true);
			} else {
				mostrarPassword.setText("");
				mostrarPassword.setVisible(false);
			}
		});
	}

	public void abrirModalRegistro() {
		stageManager.showModal(FxmlView.REGISTRO);
	}

	public void login() {
		String correo = txtUsuario.getText().trim();
		String password = txtPassword.getText().trim();
		if (correo.isEmpty() || password.isEmpty()) {
			mostrarAlerta("Debe introducir usuario y contraseña");
			return;
		}
		if (us.autenticar(correo, password)) {
			usuario = us.encontrarPorCorreoElectronico(correo);
			Sesion.setId(usuario.getId());
			if (usuario.getTipoUsuario().equals(TipoUsuario.LECTOR)) {
				stageManager.switchScene(FxmlView.MENU_LECTOR);
			} else if (usuario.getTipoUsuario().equals(TipoUsuario.BIBLIOTECARIO)) {
				stageManager.switchScene(FxmlView.MENU_BIBLIOTECARIO);
			} else if (usuario.getTipoUsuario().equals(TipoUsuario.ADMINISTRADOR)) {
				stageManager.switchScene(FxmlView.MENU_ADMIN);
			}
		} else {
			mostrarAlerta("Credenciales incorrectas");
		}
	}

	private void mostrarAlerta(String mensaje) {
		Alert alert = new Alert(AlertType.ERROR);
		alert.setTitle("ERROR");
		alert.setHeaderText(null);
		alert.setContentText(mensaje);
		alert.showAndWait();
	}
}