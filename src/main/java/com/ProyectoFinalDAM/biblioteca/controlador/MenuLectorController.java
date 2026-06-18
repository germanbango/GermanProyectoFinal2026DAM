package com.ProyectoFinalDAM.biblioteca.controlador;

import java.net.URL;
import java.util.ResourceBundle;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Controller;

import com.ProyectoFinalDAM.biblioteca.configuracion.StageManager;
import com.ProyectoFinalDAM.biblioteca.modelo.Usuario;
import com.ProyectoFinalDAM.biblioteca.servicio.PrestamoServicio;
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
public class MenuLectorController implements Initializable {

    @FXML private VBox menuLateral;
    @FXML private Button btnMenu;
    @FXML private Label nombre;
    @FXML private Label lblRetraso;
    @FXML private Button btnModificarUsuario;
    @FXML private Button btnSolicitarPrestamo;
    @FXML private Button btnProrrogarPrestamo;
    @FXML private Button btnDevolverLibro;
    @FXML private Button btnCerrarSesion;
    @FXML private Button btnCerrarMenu;
    @FXML private Button btnCerrarApp;

    @Autowired
    private UsuarioServicio us;

    @Autowired
    private PrestamoServicio prestamoServicio;

    @Lazy
    @Autowired
    private StageManager stageManager;

    private Usuario usuario;
    private boolean menuVisible = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        usuario = us.encontrarPorId(Sesion.getId());
        nombre.setText(usuario.getNombre());

        if (prestamoServicio.tieneRetraso(Sesion.getId())) {
            lblRetraso.setVisible(true);
        }

        menuLateral.setVisible(false);
        menuLateral.setTranslateX(-250);

        btnMenu.setOnAction(e -> toggleMenu());
        btnCerrarMenu.setOnAction(e -> toggleMenu());

        btnSolicitarPrestamo.setOnAction(e -> {
            toggleMenu();
            stageManager.showModal(FxmlView.SOLICITAR_PRESTAMO);
            lblRetraso.setVisible(prestamoServicio.tieneRetraso(Sesion.getId()));
        });
        
        btnProrrogarPrestamo.setOnAction(e -> {
            toggleMenu();
            stageManager.showModal(FxmlView.PRORROGAR_PRESTAMO);
            lblRetraso.setVisible(prestamoServicio.tieneRetraso(Sesion.getId()));
        });

        btnDevolverLibro.setOnAction(e -> {
            toggleMenu();
            stageManager.showModal(FxmlView.DEVOLVER_LIBRO);
            lblRetraso.setVisible(prestamoServicio.tieneRetraso(Sesion.getId()));
        });

        btnCerrarApp.setOnAction(e -> javafx.application.Platform.exit());

        menuLateral.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                menuLateral.prefHeightProperty().bind(newScene.heightProperty());
            }
        });

        btnModificarUsuario.setOnAction(e -> {
            toggleMenu();
            stageManager.showModal(FxmlView.MODIFICAR_CLIENTE);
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