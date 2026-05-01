package controller;

import dao.MatiereDAO;
import model.Matiere;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.Optional;
import java.util.regex.Pattern;


public class MatiereController {

    @FXML private TextField txtId, txtNom;
    @FXML private Spinner<Integer> spCoefficient, spVolumeHoraire;

    @FXML private TableView<Matiere> tableMatieres;
    @FXML private TableColumn<Matiere, Integer> colId, colCoefficient, colVolumeHoraire;
    @FXML private TableColumn<Matiere, String> colNom;

    private MatiereDAO matiereDAO;
    private final ObservableList<Matiere> matiereList = FXCollections.observableArrayList();

    private static final Pattern NAME_PATTERN = Pattern.compile("[\\p{L}\\p{Nd} .'-]{0,100}");

    @FXML
    private void initialize() {
        matiereDAO = new MatiereDAO();

        spCoefficient.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 1));
        spVolumeHoraire.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 1000, 0));
        spCoefficient.setEditable(true);
        spVolumeHoraire.setEditable(true);

        spCoefficient.getEditor().setTextFormatter(new TextFormatter<>(c ->
                c.getControlNewText().matches("\\d{0,3}") ? c : null));
        spVolumeHoraire.getEditor().setTextFormatter(new TextFormatter<>(c ->
                c.getControlNewText().matches("\\d{0,4}") ? c : null));

        txtNom.setTextFormatter(new TextFormatter<>(change ->
                NAME_PATTERN.matcher(change.getControlNewText()).matches() ? change : null));

        configureTable();
        loadMatieres();

        tableMatieres.getSelectionModel().selectedItemProperty().addListener(
                (obs, o, n) -> showDetails(n)
        );
    }

    private void configureTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colCoefficient.setCellValueFactory(new PropertyValueFactory<>("coefficient"));
        colVolumeHoraire.setCellValueFactory(new PropertyValueFactory<>("volumeHoraire"));
        tableMatieres.setItems(matiereList);
    }

    private void loadMatieres() {
        try {
            matiereList.clear();
            matiereList.addAll(matiereDAO.findAll());
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", null, e.getMessage());
        }
    }

    private void showDetails(Matiere m) {
        if (m == null) return;
        txtId.setText(String.valueOf(m.getId()));
        txtNom.setText(m.getNom());
        spCoefficient.getValueFactory().setValue(m.getCoefficient());
        spVolumeHoraire.getValueFactory().setValue(m.getVolumeHoraire() != null ? m.getVolumeHoraire() : 0);
    }

    @FXML
    private void handleAjouter() {
        if (!validateForm()) return;
        try {
            Matiere m = new Matiere();
            m.setNom(txtNom.getText().trim());
            m.setCoefficient(spinnerInt(spCoefficient, 1));
            m.setVolumeHoraire(spinnerInt(spVolumeHoraire, 0));

            matiereDAO.create(m);
            loadMatieres();
            clearForm();
            showAlert(Alert.AlertType.INFORMATION, "Succès", null, "Matière ajoutée avec succès !");
        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", null, ex.getMessage());
        }
    }

    @FXML
    private void handleModifier() {
        Matiere sel = tableMatieres.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", null, "Sélectionnez une matière à modifier !");
            return;
        }
        if (!validateForm()) return;

        try {
            sel.setNom(txtNom.getText().trim());
            sel.setCoefficient(spinnerInt(spCoefficient, 1));
            sel.setVolumeHoraire(spinnerInt(spVolumeHoraire, 0));

            matiereDAO.update(sel);
            loadMatieres();
            showAlert(Alert.AlertType.INFORMATION, "Succès", null, "Matière modifiée avec succès !");
        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", null, ex.getMessage());
        }
    }

    @FXML
    private void handleSupprimer() {
        Matiere sel = tableMatieres.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", null, "Sélectionnez une matière à supprimer !");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer la matière " + sel.getNom() + " ?",
                ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                matiereDAO.delete(sel.getId());
                loadMatieres();
                clearForm();
                showAlert(Alert.AlertType.INFORMATION, "Succès", null, "Matière supprimée avec succès !");
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Erreur", null, ex.getMessage());
            }
        }
    }

    @FXML private void handleActualiser() { loadMatieres(); }
    @FXML private void handleVider()      { clearForm(); tableMatieres.getSelectionModel().clearSelection(); }

    private boolean validateForm() {
        if (txtNom.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation", null, "Le nom est obligatoire.");
            txtNom.requestFocus();
            return false;
        }
        return true;
    }

    private Integer spinnerInt(Spinner<Integer> sp, int defaultVal) {
        try {
            sp.commitValue();
            Integer v = sp.getValue();
            return v != null ? v : defaultVal;
        } catch (Exception e) {
            return defaultVal;
        }
    }

    private void clearForm() {
        txtId.clear();
        txtNom.clear();
        spCoefficient.getValueFactory().setValue(1);
        spVolumeHoraire.getValueFactory().setValue(0);
    }

    private void showAlert(Alert.AlertType t, String title, String header, String content) {
        Alert a = new Alert(t);
        a.setTitle(title);
        a.setHeaderText(header);
        a.setContentText(content);
        a.showAndWait();
    }


    @FXML
    private void handleRetour(javafx.event.ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/HomeView.fxml"));
            Parent home = loader.load();

            Parent root = ((Node) event.getSource()).getScene().getRoot();

            if (root instanceof javafx.scene.layout.BorderPane borderPane) {
                borderPane.setCenter(home);
            } else {
                ((Node) event.getSource()).getScene().setRoot(home);
            }
        } catch (java.io.IOException io) {
            io.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Navigation", null, "HomeView.fxml introuvable ou invalide.");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Navigation", null,
                    "Impossible de revenir au menu principal : " + e.getMessage());
        }
    }
}