package com.ProyectoFinalDAM.biblioteca;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import com.ProyectoFinalDAM.biblioteca.configuracion.StageManager;
import com.ProyectoFinalDAM.biblioteca.vista.FxmlView;

import javafx.application.Application;
import javafx.stage.Stage;

@SpringBootApplication
public class BibliotecaApplication extends Application {

	protected ConfigurableApplicationContext springContext;
	protected StageManager stageManager;

	@Override
	public void init() {
		springContext = springBootApplicationContext();
	}

	public static void main(final String[] args) {
		System.setProperty("java.awt.headless", "false");
		launch(args);
	}

	@Override
	public void start(Stage primaryStage) {
		stageManager = springContext.getBean(StageManager.class, primaryStage);
		displayInitialScene();
	}

	protected void displayInitialScene() {
		stageManager.switchScene(FxmlView.LOGIN);
	}

	private ConfigurableApplicationContext springBootApplicationContext() {
		SpringApplicationBuilder builder = new SpringApplicationBuilder(BibliotecaApplication.class);
		String[] args = getParameters().getRaw().toArray(new String[0]);
		return builder.run(args);
	}
}