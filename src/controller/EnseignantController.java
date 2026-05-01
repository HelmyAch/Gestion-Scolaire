package controller;

import dao.EnseignantDAO;
import model.Enseignant;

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

/**
 * Gestion des enseignants (CRUD)
 */
public class EnseignantController {

    @FXML private TextField txtId, txtNom, txtPrenom, txtSpecialite, txtEmail, txtTelephone;

    @FXML private TableView<Enseignant> tableEnseignants;
    @FXML private TableColumn<Enseignant, Integer> colId;
    @FXML private TableColumn<Enseignant, String> colNom, colPrenom, colSpecialite, colEmail, colTelephone;

    private EnseignantDAO enseignantDAO;
    private final ObservableList<Enseignant> enseignantList = FXCollections.observableArrayList();

    private static final Pattern EMAIL_PATTERN  = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern PHONE8_PATTERN = Pattern.compile("^\\d{8}$");

    @FXML
    private void initialize() {
        enseignantDAO = new EnseignantDAO();
        configureTable();
        configureTextInputs();
        loadEnseignants();

        tableEnseignants.getSelectionModel().selectedItemProperty().addListener(
                (obs, o, n) -> showDetails(n)
        );
    }

    private void configureTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colSpecialite.setCellValueFactory(new PropertyValueFactory<>("specialite"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        tableEnseignants.setItems(enseignantList);
    }

    /** Limiter la saisie téléphone à 0..8 chiffres */
    private void configureTextInputs() {
        txtTelephone.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("\\d{0,8}") ? change : null));
        txtTelephone.setPromptText("8 chiffres (ex: 12345678)");
    }

    private void loadEnseignants() {
        try {
            enseignantList.clear();
            enseignantList.addAll(enseignantDAO.findAll());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", null, e.getMessage());
        }
    }

    private void showDetails(Enseignant e) {
        if (e == null) return;
        txtId.setText(String.valueOf(e.getId()));
        txtNom.setText(e.getNom());
        txtPrenom.setText(e.getPrenom());
        txtSpecialite.setText(e.getSpecialite());
        txtEmail.setText(e.getEmail());
        txtTelephone.setText(e.getTelephone() == null ? "" : e.getTelephone().replaceAll("\\D", ""));
    }

    @FXML
    private void handleAjouter() {
        if (!validateForm()) return;
        try {
            String phoneDigits = txtTelephone.getText().replaceAll("\\D", "");

            Enseignant e = new Enseignant(
                    txtNom.getText().trim(),
                    txtPrenom.getText().trim(),
                    txtSpecialite.getText().trim(),
                    txtEmail.getText().trim(),
                    phoneDigits
            );
            enseignantDAO.create(e);
            loadEnseignants();
            clearForm();
            showAlert(Alert.AlertType.INFORMATION, "Succès", null, "Enseignant ajouté avec succès !");
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Erreur", null, ex.getMessage());
        }
    }

    @FXML
    private void handleModifier() {
        Enseignant sel = tableEnseignants.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", null, "Sélectionnez un enseignant à modifier !");
            return;
        }
        if (!validateForm()) return;

        try {
            sel.setNom(txtNom.getText().trim());
            sel.setPrenom(txtPrenom.getText().trim());
            sel.setSpecialite(txtSpecialite.getText().trim());
            sel.setEmail(txtEmail.getText().trim());

            String phoneDigits = txtTelephone.getText().replaceAll("\\D", "");
            sel.setTelephone(phoneDigits);

            enseignantDAO.update(sel);
            loadEnseignants();
            showAlert(Alert.AlertType.INFORMATION, "Succès", null, "Enseignant modifié avec succès !");
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Erreur", null, ex.getMessage());
        }
    }

    @FXML
    private void handleSupprimer() {
        Enseignant sel = tableEnseignants.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", null, "Sélectionnez un enseignant à supprimer !");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer l'enseignant " + sel.getNom() + " " + sel.getPrenom() + " ?",
                ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                enseignantDAO.delete(sel.getId());
                loadEnseignants();
                clearForm();
                showAlert(Alert.AlertType.INFORMATION, "Succès", null, "Enseignant supprimé avec succès !");
            } catch (Exception ex) {
                showAlert(Alert.AlertType.ERROR, "Erreur", null, ex.getMessage());
            }
        }
    }

    @FXML private void handleActualiser() { loadEnseignants(); }
    @FXML private void handleVider()      { clearForm(); tableEnseignants.getSelectionModel().clearSelection(); }

    private boolean validateForm() {
        if (txtNom.getText().trim().isEmpty()
                || txtPrenom.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation", null, "Nom & Prénom sont obligatoires !");
            if (txtNom.getText().trim().isEmpty()) txtNom.requestFocus(); else txtPrenom.requestFocus();
            return false;
        }

        String email = txtEmail.getText().trim();
        if (!email.isEmpty() && !EMAIL_PATTERN.matcher(email).matches()) {
            txtEmail.requestFocus();
            showAlert(Alert.AlertType.WARNING, "Validation", null, "Format email invalide.");
            return false;
        }

        String digitsPhone = txtTelephone.getText().replaceAll("\\D", "");
        if (!PHONE8_PATTERN.matcher(digitsPhone).matches()) {
            txtTelephone.requestFocus();
            showAlert(Alert.AlertType.WARNING, "Validation", null, "Le numéro de téléphone doit contenir exactement 8 chiffres.");
            return false;
        }

        return true;
    }

    private void clearForm() {
        txtId.clear(); txtNom.clear(); txtPrenom.clear();
        txtSpecialite.clear(); txtEmail.clear(); txtTelephone.clear();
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
            showAlert(Alert.AlertType.ERROR, "Navigation", null, "Impossible de revenir au menu principal : " + e.getMessage());
        }
    }
}