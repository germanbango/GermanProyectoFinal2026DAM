package com.ProyectoFinalDAM.biblioteca.controlador;

import java.net.URL;
import java.util.ResourceBundle;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Controller;

import com.ProyectoFinalDAM.biblioteca.configuracion.StageManager;
import com.ProyectoFinalDAM.biblioteca.modelo.Usuario;
import com.ProyectoFinalDAM.biblioteca.servicio.UsuarioServicio;
import com.ProyectoFinalDAM.biblioteca.utiles.InformeJasper;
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
public class MenuBibliotecarioController implements Initializable {

    @FXML private VBox menuLateral;
    @FXML private Button btnMenu;
    @FXML private Label nombre;
    @FXML private Button btnCerrarMenu;
    @FXML private Button btnVerLibrosAlquilados;
    @FXML private Button btnGenerarInforme;
    @FXML private Button btnModificarUsuario;
    @FXML private Button btnCerrarSesion;
    @FXML private Button btnCerrarApp;

    @Autowired
    private UsuarioServicio us;

    @Lazy
    @Autowired
    private StageManager stageManager;

    @Autowired
    private InformeJasper informeJasper;
    
    private Usuario usuario = new Usuario();
    private boolean menuVisible = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        usuario = us.encontrarPorId(Sesion.getId());
        nombre.setText(usuario.getNombre());

        menuLateral.setVisible(false);
        menuLateral.setTranslateX(-250);

        btnMenu.setOnAction(e -> toggleMenu());
        btnCerrarMenu.setOnAction(e -> toggleMenu());

        btnModificarUsuario.setOnAction(e -> {
            toggleMenu();
            stageManager.showModal(FxmlView.MODIFICAR_CLIENTE);
        });
        btnVerLibrosAlquilados.setOnAction(e -> {
            toggleMenu();
            stageManager.showModal(FxmlView.VER_LIBROS_ALQUILADOS);
        });
        
        btnGenerarInforme.setOnAction(e -> {
            toggleMenu();
            informeJasper.mostrarInformeAlquileres();
        });
        btnCerrarApp.setOnAction(e -> javafx.application.Platform.exit());

        menuLateral.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                menuLateral.prefHeightProperty().bind(newScene.heightProperty());
            }
        });
    }

    @FXML
    public void cerrarSesion() {
        stageManager.switchScene(FxmlView.LOGIN);
    }

    private void toggleMenu() {
        if (menuLateral.getPrefHeight() == -1 || menuLateral.getPrefHeight() == 0) {
            if (menuLateral.getScene() != null) {
                menuLateral.prefHeightProperty().bind(menuLateral.getScene().heightProperty());
            }
        }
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