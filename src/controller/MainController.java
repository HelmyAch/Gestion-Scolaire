package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;

public class MainController {

    @FXML private BorderPane mainPane;

    @FXML
    private void initialize() {
        loadCenter("/view/HomeView.fxml");
    }

    public void loadCenter(String fxmlPath) {
        try {
            Parent v = FXMLLoader.load(getClass().getResource(fxmlPath));
            mainPane.setCenter(v);
        } catch (Exception e) {
            System.err.println("[Main] Erreur loadCenter: " + e.getMessage());
        }
    }
}