package com.miproyecto.brickbreaker;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class App extends Application {

    // Constantes del juego
    public static final int WIDTH = 800;
    public static final int HEIGHT = 600;

    @Override
    public void start(Stage stage) {
        // Crear el panel principal del juego
        Pane root = new Pane();
        root.setStyle("-fx-background-color: #1a1a2e;");
        
        // Crear la escena
        Scene scene = new Scene(root, WIDTH, HEIGHT);
        
        // Crear el controlador del juego
        GameController gameController = new GameController(root, scene);
        gameController.iniciarJuego();
        
        // Configurar la ventana
        stage.setTitle("🎮 BrickBreaker - Simulador de Colisiones");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
        
        // Enfocar para capturar teclas
        root.requestFocus();
    }

    public static void main(String[] args) {
        launch(args);
    }
}