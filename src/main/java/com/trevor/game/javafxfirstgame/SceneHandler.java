package com.trevor.game.javafxfirstgame;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.layout.Region;

import java.io.IOException;

public class SceneHandler {
    private GameState currentState;
    private Stage stage;
    private Scene scene;

    public SceneHandler(Stage stage) {
        this.stage = stage;
        stage.setMinWidth(640);
        stage.setMinHeight(480);
    }
    public void setRoot(Parent root) {
        if (scene == null) {
            scene = new Scene(root, 800, 600);
            stage.setScene(scene);
            stage.show();
        } else {
            scene.setRoot(root);
        }
    }
    public void changeState(GameState newState) throws IOException {
        currentState = newState;
        switch (currentState) {
            case MENU -> showMenu();
            case IN_GAME -> showPlaying();
        }
    }

    private void showMenu() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("MenuScene.fxml"));
        Parent root = loader.load();
        MenuController controller = loader.getController();
        controller.setApp(this);
        setRoot(root);
    }
    private void showPlaying() throws IOException{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("GameScene.fxml"));
        Parent root = loader.load();
        GameController controller = loader.getController();
        controller.setSceneHandler(this);
        setRoot(root);
        ((Region) root).resize(scene.getWidth(), scene.getHeight());
        root.applyCss();
        root.layout();
        controller.onSceneEnter();
    }
}
