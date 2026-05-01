package controller;

import dao.GroupeDAO;
import model.Groupe;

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


public class GroupeController {

    @FXML private TextField txtId, txtNom, txtNiveau;
    @FXML private Spinner<Integer> spEffectifMax;

    @FXML private TableView<Groupe> tableGroupes;
    @FXML private TableColumn<Groupe, Integer> colId, colEffectifMax;
    @FXML private TableColumn<Groupe, String> colNom, colNiveau;

    private GroupeDAO groupeDAO;
    private final ObservableList<Groupe> groupeList = FXCollections.observableArrayList();

    private static final Pattern NAME_PATTERN = Pattern.compile("[\\p{L}\\p{Nd} .'-]{0,100}");

    @FXML
    private void initialize() {
        groupeDAO = new GroupeDAO();

        spEffectifMax.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 1000, 0));
        spEffectifMax.setEditable(true);
        spEffectifMax.getEditor().setTextFormatter(new TextFormatter<>(c ->
                c.getControlNewText().matches("\\d{0,4}") ? c : null));

        txtNom.setTextFormatter(new TextFormatter<>(ch ->
                NAME_PATTERN.matcher(ch.getControlNewText()).matches() ? ch : null));
        txtNiveau.setTextFormatter(new TextFormatter<>(ch ->
                NAME_PATTERN.matcher(ch.getControlNewText()).matches() ? ch : null));

        configureTable();
        loadGroupes();

        tableGroupes.getSelectionModel().selectedItemProperty().addListener(
                (obs, o, n) -> showDetails(n)
        );
    }

    private void configureTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colEffectifMax.setCellValueFactory(new PropertyValueFactory<>("effectifMax"));
        colNiveau.setCellValueFactory(new PropertyValueFactory<>("niveau"));
        tableGroupes.setItems(groupeList);
    }

    private void loadGroupes() {
        try {
            groupeList.clear();
            groupeList.addAll(groupeDAO.findAll());
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", null, e.getMessage());
        }
    }

    private void showDetails(Groupe g) {
        if (g == null) return;
        txtId.setText(String.valueOf(g.getId()));
        txtNom.setText(g.getNom());
        spEffectifMax.getValueFactory().setValue(g.getEffectifMax() != null ? g.getEffectifMax() : 0);
        txtNiveau.setText(g.getNiveau());
    }

    @FXML
    private void handleAjouter() {
        if (!validateForm()) return;
        try {
            Groupe g = new Groupe();
            g.setNom(txtNom.getText().trim());
            g.setEffectifMax(spinnerInt(spEffectifMax, 0));
            g.setNiveau(txtNiveau.getText().trim());
            groupeDAO.create(g);
            loadGroupes();
            clearForm();
            showAlert(Alert.AlertType.INFORMATION, "Succès", null, "Groupe ajouté avec succès !");
        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", null, ex.getMessage());
        }
    }

    @FXML
    private void handleModifier() {
        Groupe sel = tableGroupes.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", null, "Sélectionnez un groupe à modifier !");
            return;
        }
        if (!validateForm()) return;

        try {
            sel.setNom(txtNom.getText().trim());
            sel.setEffectifMax(spinnerInt(spEffectifMax, 0));
            sel.setNiveau(txtNiveau.getText().trim());
            groupeDAO.update(sel);
            loadGroupes();
            showAlert(Alert.AlertType.INFORMATION, "Succès", null, "Groupe modifié avec succès !");
        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", null, ex.getMessage());
        }
    }

    @FXML
    private void handleSupprimer() {
        Groupe sel = tableGroupes.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", null, "Sélectionnez un groupe à supprimer !");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer le groupe " + sel.getNom() + " ?",
                ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                groupeDAO.delete(sel.getId());
                loadGroupes();
                clearForm();
                showAlert(Alert.AlertType.INFORMATION, "Succès", null, "Groupe supprimé avec succès !");
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Erreur", null, ex.getMessage());
            }
        }
    }

    @FXML private void handleActualiser() { loadGroupes(); }
    @FXML private void handleVider()      { clearForm(); tableGroupes.getSelectionModel().clearSelection(); }

    private boolean validateForm() {
        if (txtNom.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation", null, "Le nom du groupe est obligatoire.");
            txtNom.requestFocus();
            return false;
        }
        return true;
    }

    private Integer spinnerInt(Spinner<Integer> sp, int defaultVal) {
        try { sp.commitValue(); Integer v = sp.getValue(); return v != null ? v : defaultVal; }
        catch (Exception e) { return defaultVal; }
    }

    private void clearForm() {
        txtId.clear(); txtNom.clear(); txtNiveau.clear();
        spEffectifMax.getValueFactory().setValue(0);
    }

    private void showAlert(Alert.AlertType t, String title, String header, String content) {
        Alert a = new Alert(t); a.setTitle(title); a.setHeaderText(header); a.setContentText(content); a.showAndWait();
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