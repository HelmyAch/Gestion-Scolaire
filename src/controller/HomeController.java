package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;


public class HomeController {

    @FXML private void goEtudiants()   { loadCenter("/view/EtudiantView.fxml"); }
    @FXML private void goEnseignants() { loadCenter("/view/EnseignantView.fxml"); }
    @FXML private void goMatieres()    { loadCenter("/view/MatiereView.fxml"); }
    @FXML private void goGroupes()     { loadCenter("/view/GroupeView.fxml"); }
    @FXML private void goEmploiTemps() { loadCenter("/view/EmploiTempsView.fxml"); }

    private void loadCenter(String fxmlPath) {
        try {
            Parent view = FXMLLoader.load(getClass().getResource(fxmlPath));
            BorderPane main = getMainBorderPane();
            if (main != null) main.setCenter(view);
        } catch (Exception e) {
            System.err.println("[Home] Erreur load " + fxmlPath + " : " + e.getMessage());
        }
    }

    private BorderPane getMainBorderPane() {
        return (BorderPane) javafx.stage.Stage.getWindows().stream()
                .filter(w -> w.isShowing())
                .findFirst()
                .map(w -> w.getScene().getRoot())
                .filter(r -> r instanceof BorderPane)
                .orElse(null);
    }
}
