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
import com.ProyectoFinalDAM.biblioteca.vista.FxmlView;

import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

@Controller
public class MenuAdministradorController implements Initializable {

	@FXML
	private VBox menuLateral;
	@FXML
	private Button btnMenu;
	@FXML
	private Label nombre;
	@FXML
	private Button btnCerrarMenu;
	@FXML
	private Button btnDarBaja;
	@FXML
	private Button btnModificarUsuarios;
	@FXML
	private Button btnCrearUsuario;
	@FXML
	private Button btnBorrarLibro;
	@FXML
	private Button btnModificarLibro;
	@FXML
	private Button btnRegistrarLibro;
	@FXML
	private Button btnCerrarSesion;
	@FXML
	private Button btnCerrarApp;

	@Autowired
	private UsuarioServicio us;

	@Lazy
	@Autowired
	private StageManager stageManager;

	private boolean menuVisible = false;
	private Usuario usuario = new Usuario();

	@Override
	public void initialize(URL location, ResourceBundle resources) {

		usuario = us.encontrarPorId(Sesion.getId());
		nombre.setText(usuario.getNombre());

		menuLateral.setVisible(false);
		menuLateral.setTranslateX(-250);

		btnMenu.setOnAction(e -> toggleMenu());
		btnCerrarMenu.setOnAction(e -> toggleMenu());

		btnRegistrarLibro.setOnAction(e -> {
			toggleMenu();
			stageManager.showModal(FxmlView.REGISTRO_LIBRO);
		});

		btnBorrarLibro.setOnAction(e -> {
			toggleMenu();
			stageManager.showModal(FxmlView.BORRAR_LIBRO);
		});

		btnModificarLibro.setOnAction(e -> {
			toggleMenu();
			stageManager.showModal(FxmlView.MODIFICAR_LIBRO);
		});

		
		btnCerrarApp.setOnAction(e -> javafx.application.Platform.exit());

		menuLateral.sceneProperty().addListener((obs, oldScene, newScene) -> {
			if (newScene != null) {
				menuLateral.prefHeightProperty().bind(newScene.heightProperty());
			}
		});
		btnCrearUsuario.setOnAction(e -> {
		    toggleMenu();
		    stageManager.showModal(FxmlView.CREAR_USUARIO);
		});

		btnModificarUsuarios.setOnAction(e -> {
		    toggleMenu();
		    stageManager.showModal(FxmlView.MODIFICAR_USUARIO);
		});

		btnDarBaja.setOnAction(e -> {
		    toggleMenu();
		    stageManager.showModal(FxmlView.DAR_DE_BAJA);
		});	

	}

	@FXML
	public void abrirRegistroLibro() {
		stageManager.showModal(FxmlView.REGISTRO_LIBRO);
	}

	@FXML
	public void cerrarSesion() {
		stageManager.switchScene(FxmlView.LOGIN);
	}

	private void toggleMenu() {

		TranslateTransition transition = new TranslateTransition(Duration.millis(250), menuLateral);

		if (!menuVisible) {
			menuLateral.setTranslateX(-250);
			menuLateral.setVisible(true);
			transition.setToX(0);
		} else {
			transition.setToX(-250);
			transition.setOnFinished(event -> menuLateral.setVisible(false));
		}

		transition.play();
		menuVisible = !menuVisible;

	}

}