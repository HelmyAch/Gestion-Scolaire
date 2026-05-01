package controller;

import dao.EtudiantDAO;
import dao.GroupeDAO;
import model.Etudiant;
import model.Groupe;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

public class EtudiantController {


    @FXML private TextField txtId, txtNom, txtPrenom, txtEmail, txtTelephone;
    @FXML private DatePicker dpDateNaissance;
    @FXML private ComboBox<Groupe> cbGroupe;


    @FXML private TableView<Etudiant> tableEtudiants;
    @FXML private TableColumn<Etudiant, Integer> colId;
    @FXML private TableColumn<Etudiant, String> colNom, colPrenom, colEmail, colTelephone;
    @FXML private TableColumn<Etudiant, LocalDate> colDateNaissance;
    @FXML private TableColumn<Etudiant, String> colGroupe;

    private EtudiantDAO etudiantDAO;
    private GroupeDAO groupeDAO;

    private final ObservableList<Etudiant> etudiantList = FXCollections.observableArrayList();
    private final ObservableList<Groupe> groupeList = FXCollections.observableArrayList();
    private final Map<Integer, Groupe> groupesById = new HashMap<>();


    private static final Pattern NAME_PATTERN   = Pattern.compile("[\\p{L} .'-]{0,50}");
    private static final Pattern EMAIL_PATTERN  = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern PHONE8_PATTERN = Pattern.compile("^\\d{8}$");

    private final DateTimeFormatter dpFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @FXML
    private void initialize() {
        System.out.println("[EtudiantController] initialize()");
        etudiantDAO = new EtudiantDAO();
        groupeDAO   = new GroupeDAO();


        configureTable();


        configureTextInputs();
        configureDatePicker();
        configureComboBoxGroupe();

        loadGroupes();
        loadEtudiants();

        tableEtudiants.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> showEtudiantDetails(newSel)
        );
    }

    private void configureTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colDateNaissance.setCellValueFactory(new PropertyValueFactory<>("dateNaissance"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));

        colGroupe.setCellValueFactory(cell -> {
            Integer gid = (cell.getValue() != null) ? cell.getValue().getGroupeId() : null;
            String lib = (gid != null && groupesById.containsKey(gid))
                    ? groupesById.get(gid).getNom()
                    : (gid == null ? "" : String.valueOf(gid));
            return new javafx.beans.property.SimpleStringProperty(lib);
        });

        tableEtudiants.setItems(etudiantList);
    }

    private void configureTextInputs() {
        txtNom.setTextFormatter(new TextFormatter<>(change ->
                NAME_PATTERN.matcher(change.getControlNewText()).matches() ? change : null));
        txtPrenom.setTextFormatter(new TextFormatter<>(change ->
                NAME_PATTERN.matcher(change.getControlNewText()).matches() ? change : null));

        txtTelephone.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("\\d{0,8}") ? change : null));
        txtTelephone.setPromptText("8 chiffres (ex: 12345678)");

        txtEmail.setPromptText("ex: prenom.nom@domaine.tld");
    }

    private void configureDatePicker() {
        dpDateNaissance.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(LocalDate date) {
                return date == null ? "" : dpFormatter.format(date);
            }
            @Override public LocalDate fromString(String s) {
                return (s == null || s.isBlank()) ? null : LocalDate.parse(s, dpFormatter);
            }
        });
    }

    private void configureComboBoxGroupe() {
        cbGroupe.setConverter(new StringConverter<>() {
            @Override public String toString(Groupe g) { return g == null ? "" : g.getNom(); }
            @Override public Groupe fromString(String s) { return cbGroupe.getSelectionModel().getSelectedItem(); }
        });

        cbGroupe.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Groupe item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNom());
            }
        });
        cbGroupe.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Groupe item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNom());
            }
        });
    }

    private void loadGroupes() {
        try {
            System.out.println("[EtudiantController] loadGroupes()");
            groupeList.clear();
            groupeList.addAll(groupeDAO.findAll());
            groupesById.clear();
            for (Groupe g : groupeList) groupesById.put(g.getId(), g);
            cbGroupe.setItems(groupeList);

            cbGroupe.setPromptText(groupeList.isEmpty()
                    ? "Aucun groupe — ajoutez un groupe d’abord"
                    : "Choisir un groupe");

            System.out.println("[EtudiantController] Groupes chargés: " + groupeList.size());
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Chargement des groupes", e.getMessage());
        }
    }

    private void loadEtudiants() {
        try {
            System.out.println("[EtudiantController] loadEtudiants()");
            etudiantList.clear();
            etudiantList.addAll(etudiantDAO.findAll());
            System.out.println("[EtudiantController] Etudiants chargés: " + etudiantList.size());
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Chargement des étudiants", e.getMessage());
        }
    }

    private void showEtudiantDetails(Etudiant e) {
        if (e == null) return;
        txtId.setText(String.valueOf(e.getId()));
        txtNom.setText(e.getNom());
        txtPrenom.setText(e.getPrenom());
        dpDateNaissance.setValue(e.getDateNaissance());
        txtEmail.setText(e.getEmail());

        String tel = e.getTelephone() == null ? "" : e.getTelephone().replaceAll("\\D", "");
        txtTelephone.setText(tel);

        Groupe g = groupesById.get(e.getGroupeId());
        cbGroupe.getSelectionModel().select(g);
    }

    @FXML
    private void handleAjouter() {
        if (!validateForm()) return;
        try {
            Groupe g = cbGroupe.getSelectionModel().getSelectedItem();
            if (g == null) {
                showAlert(Alert.AlertType.WARNING, "Validation", null, "Veuillez choisir un groupe !");
                return;
            }

            String phoneDigits = txtTelephone.getText().replaceAll("\\D", "");

            Etudiant e = new Etudiant(
                    txtNom.getText().trim(),
                    txtPrenom.getText().trim(),
                    dpDateNaissance.getValue(),
                    txtEmail.getText().trim(),
                    phoneDigits,
                    g.getId()
            );
            etudiantDAO.create(e);
            loadEtudiants();
            clearForm();
            showAlert(Alert.AlertType.INFORMATION, "Succès", null, "Étudiant ajouté avec succès !");
        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", null, ex.getMessage());
        }
    }

    @FXML
    private void handleModifier() {
        Etudiant sel = tableEtudiants.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", null, "Veuillez sélectionner un étudiant à modifier !");
            return;
        }
        if (!validateForm()) return;

        try {
            sel.setNom(txtNom.getText().trim());
            sel.setPrenom(txtPrenom.getText().trim());
            sel.setDateNaissance(dpDateNaissance.getValue());
            sel.setEmail(txtEmail.getText().trim());

            String phoneDigits = txtTelephone.getText().replaceAll("\\D", "");
            sel.setTelephone(phoneDigits);

            Groupe g = cbGroupe.getSelectionModel().getSelectedItem();
            sel.setGroupeId(g != null ? g.getId() : 0);

            etudiantDAO.update(sel);
            loadEtudiants();
            showAlert(Alert.AlertType.INFORMATION, "Succès", null, "Étudiant modifié avec succès !");
        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", null, ex.getMessage());
        }
    }

    @FXML
    private void handleSupprimer() {
        Etudiant sel = tableEtudiants.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", null, "Veuillez sélectionner un étudiant à supprimer !");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer l'étudiant " + sel.getNom() + " " + sel.getPrenom() + " ?",
                ButtonType.OK, ButtonType.CANCEL);
        confirm.setTitle("Confirmation de suppression");
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                etudiantDAO.delete(sel.getId());
                loadEtudiants();
                clearForm();
                showAlert(Alert.AlertType.INFORMATION, "Succès", null, "Étudiant supprimé avec succès !");
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Erreur", null, ex.getMessage());
            }
        }
    }

    @FXML private void handleActualiser() { loadGroupes(); loadEtudiants(); }
    @FXML private void handleVider()      { clearForm(); tableEtudiants.getSelectionModel().clearSelection(); }

    private boolean validateForm() {
        if (txtNom.getText().trim().isEmpty()
                || txtPrenom.getText().trim().isEmpty()
                || dpDateNaissance.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Validation", null, "Nom, Prénom et Date de naissance sont obligatoires.");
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
            showAlert(Alert.AlertType.WARNING, "Validation", null,
                    "Le numéro de téléphone doit contenir exactement 8 chiffres.");
            return false;
        }

        return true;
    }

    private void clearForm() {
        txtId.clear();
        txtNom.clear();
        txtPrenom.clear();
        dpDateNaissance.setValue(null);
        txtEmail.clear();
        txtTelephone.clear();
        cbGroupe.getSelectionModel().clearSelection();
    }

    private void showAlert(Alert.AlertType type, String title, String header, String content) {
        Alert a = new Alert(type);
        a.setTitle(title == null ? "" : title);
        a.setHeaderText(header);
        a.setContentText(content == null ? "" : content);
        a.showAndWait();
    }


    @FXML
    private void handleRetour() {
        try {
            Parent home = FXMLLoader.load(getClass().getResource("/view/HomeView.fxml"));
            BorderPane mainPane = (BorderPane) txtNom.getScene().getRoot();
            mainPane.setCenter(home);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Navigation", null, "Impossible de revenir au menu principal.");
        }
    }
}