package com.ProyectoFinalDAM.biblioteca.configuracion;

import static org.slf4j.LoggerFactory.getLogger;

import java.util.Objects;

import org.slf4j.Logger;

import com.ProyectoFinalDAM.biblioteca.vista.FxmlView;

import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.image.Image;

public class StageManager {

	private static final Logger LOG = getLogger(StageManager.class);
	private final Stage primaryStage;
	private final SpringFXMLLoader springFXMLLoader;
	private Stage currentModalStage;

	public StageManager(SpringFXMLLoader springFXMLLoader, Stage stage) {
		this.springFXMLLoader = springFXMLLoader;
		this.primaryStage = stage;
	}

	public void switchScene(final FxmlView view) {
		Parent viewRootNodeHierarchy = loadViewNodeHierarchy(view.getFxmlFile());
		show(viewRootNodeHierarchy, view.getTitle());
	}

	private void show(final Parent rootnode, String title) {
		Scene scene = prepareScene(rootnode);
		primaryStage.setTitle(title);
		primaryStage.setScene(scene);
		primaryStage.sizeToScene();
		primaryStage.centerOnScreen();
		primaryStage.setResizable(false);
		primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/imagenes/libro.png")));
		System.out.println("Icono: " + StageManager.class.getResource("/imagenes/libro.png"));

		try {
			
			primaryStage.show();
		} catch (Exception exception) {
			logAndExit("Unable to show scene for title" + title, exception);
		}
	}

	private Scene prepareScene(Parent rootnode) {
		Scene scene = primaryStage.getScene();

		if (scene == null) {
			scene = new Scene(rootnode);
		}
		scene.setRoot(rootnode);
		return scene;
	}

	private Parent loadViewNodeHierarchy(String fxmlFilePath) {
		Parent rootNode = null;
		try {
			rootNode = springFXMLLoader.load(fxmlFilePath);
			Objects.requireNonNull(rootNode, "A Root FXML node must not be null");
		} catch (Exception exception) {
			logAndExit("Unable to load FXML view" + fxmlFilePath, exception);
		}
		return rootNode;
	}

	private void logAndExit(String errorMsg, Exception exception) {
		LOG.error(errorMsg, exception, exception.getCause());
		Platform.exit();
	}

	public void showModal(FxmlView view) {
		Parent rootNode = loadViewNodeHierarchy(view.getFxmlFile());
		showModal(rootNode, view.getTitle());
	}

	private void showModal(Parent rootNode, String title) {
		try {
			currentModalStage = new Stage();
			Stage modalStage = currentModalStage;
			modalStage.initModality(Modality.APPLICATION_MODAL);
			modalStage.initOwner(primaryStage);
			modalStage.setTitle(title);
			modalStage.setResizable(false);
			modalStage.getIcons().add(new Image(getClass().getResourceAsStream("/imagenes/libro.png")));

			Scene scene = new Scene(rootNode);
			modalStage.setScene(scene);
			modalStage.sizeToScene();
			modalStage.centerOnScreen();

			modalStage.showAndWait();
		} catch (Exception exception) {
			logAndExit("Unable to show modal for title: " + title, exception);
		}
	}

	public void closeModal() {
		if (currentModalStage != null) {
			currentModalStage.close();
			currentModalStage = null;
		} else {
			LOG.warn("No modal stage to close.");
		}
	}

}
