package controller;

import dao.EmploiTempsDAO;
import dao.GroupeDAO;
import dao.MatiereDAO;
import dao.EnseignantDAO;

import model.EmploiTemps;
import model.Groupe;
import model.Matiere;
import model.Enseignant;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;


public class EmploiTempsController {

    @FXML private TextField txtId, txtSalle, tfHeureDebut, tfHeureFin;
    @FXML private ComboBox<Groupe> cbGroupe;
    @FXML private ComboBox<Matiere> cbMatiere;
    @FXML private ComboBox<Enseignant> cbEnseignant;
    @FXML private ComboBox<String> cbJour;

    @FXML private TableView<EmploiTemps> tableEmplois;
    @FXML private TableColumn<EmploiTemps, Integer> colId;
    @FXML private TableColumn<EmploiTemps, String> colGroupe, colMatiere, colEnseignant, colJour, colSalle;
    @FXML private TableColumn<EmploiTemps, LocalTime> colHeureDebut, colHeureFin;

    private EmploiTempsDAO emploiDAO;
    private GroupeDAO groupeDAO;
    private MatiereDAO matiereDAO;
    private EnseignantDAO enseignantDAO;

    private final ObservableList<EmploiTemps> emploiList = FXCollections.observableArrayList();
    private final ObservableList<Groupe> groupeList = FXCollections.observableArrayList();
    private final ObservableList<Matiere> matiereList = FXCollections.observableArrayList();
    private final ObservableList<Enseignant> enseignantList = FXCollections.observableArrayList();

    private static final DateTimeFormatter HHMM = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    private void initialize() {
        emploiDAO = new EmploiTempsDAO();
        groupeDAO = new GroupeDAO();
        matiereDAO = new MatiereDAO();
        enseignantDAO = new EnseignantDAO();

        cbJour.setItems(FXCollections.observableArrayList("LUNDI","MARDI","MERCREDI","JEUDI","VENDREDI","SAMEDI"));

        configureTable();
        configureCombos();
        configureTimeInputs();

        loadRefs();
        loadEmplois();

        tableEmplois.getSelectionModel().selectedItemProperty().addListener(
                (obs, o, n) -> showDetails(n)
        );
    }

    private void configureTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colGroupe.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue() != null && cell.getValue().getGroupe() != null
                        ? cell.getValue().getGroupe().getNom() : ""
        ));
        colMatiere.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue() != null && cell.getValue().getMatiere() != null
                        ? cell.getValue().getMatiere().getNom() : ""
        ));
        colEnseignant.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue() != null && cell.getValue().getEnseignant() != null
                        ? (cell.getValue().getEnseignant().getNom() + " " + cell.getValue().getEnseignant().getPrenom()) : ""
        ));
        colJour.setCellValueFactory(new PropertyValueFactory<>("jour"));
        colHeureDebut.setCellValueFactory(new PropertyValueFactory<>("heureDebut"));
        colHeureFin.setCellValueFactory(new PropertyValueFactory<>("heureFin"));
        colSalle.setCellValueFactory(new PropertyValueFactory<>("salle"));

        tableEmplois.setItems(emploiList);
    }

    private void configureCombos() {
        cbGroupe.setConverter(new StringConverter<>() {
            @Override public String toString(Groupe g) { return g == null ? "" : g.getNom(); }
            @Override public Groupe fromString(String s) { return cbGroupe.getSelectionModel().getSelectedItem(); }
        });
        cbMatiere.setConverter(new StringConverter<>() {
            @Override public String toString(Matiere m) { return m == null ? "" : m.getNom(); }
            @Override public Matiere fromString(String s) { return cbMatiere.getSelectionModel().getSelectedItem(); }
        });
        cbEnseignant.setConverter(new StringConverter<>() {
            @Override public String toString(Enseignant e) {
                return e == null ? "" : e.getNom() + " " + e.getPrenom();
            }
            @Override public Enseignant fromString(String s) { return cbEnseignant.getSelectionModel().getSelectedItem(); }
        });

        cbGroupe.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Groupe item, boolean empty) {
                super.updateItem(item, empty); setText(empty || item == null ? "" : item.getNom());
            }
        });
        cbGroupe.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Groupe item, boolean empty) {
                super.updateItem(item, empty); setText(empty || item == null ? "" : item.getNom());
            }
        });
        cbMatiere.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Matiere item, boolean empty) {
                super.updateItem(item, empty); setText(empty || item == null ? "" : item.getNom());
            }
        });
        cbMatiere.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Matiere item, boolean empty) {
                super.updateItem(item, empty); setText(empty || item == null ? "" : item.getNom());
            }
        });
        cbEnseignant.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Enseignant item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNom() + " " + item.getPrenom());
            }
        });
        cbEnseignant.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Enseignant item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNom() + " " + item.getPrenom());
            }
        });
    }

    private void configureTimeInputs() {
        tfHeureDebut.setTextFormatter(new TextFormatter<>(c ->
                c.getControlNewText().matches("^\\d{0,2}(:\\d{0,2})?$") ? c : null));
        tfHeureFin.setTextFormatter(new TextFormatter<>(c ->
                c.getControlNewText().matches("^\\d{0,2}(:\\d{0,2})?$") ? c : null));
        tfHeureDebut.setPromptText("08:30");
        tfHeureFin.setPromptText("10:00");
    }

    private void loadRefs() {
        try {
            groupeList.clear(); matiereList.clear(); enseignantList.clear();
            groupeList.addAll(groupeDAO.findAll());
            matiereList.addAll(matiereDAO.findAll());
            enseignantList.addAll(enseignantDAO.findAll());

            cbGroupe.setItems(groupeList);
            cbMatiere.setItems(matiereList);
            cbEnseignant.setItems(enseignantList);

            cbGroupe.setPromptText(groupeList.isEmpty() ? "Aucun groupe (créez d'abord)" : "Choisir un groupe");
            cbMatiere.setPromptText(matiereList.isEmpty() ? "Aucune matière" : "Choisir une matière");
            cbEnseignant.setPromptText(enseignantList.isEmpty() ? "Aucun enseignant" : "Choisir un enseignant");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", null, "Chargement des référentiels: " + e.getMessage());
        }
    }

    private void loadEmplois() {
        try {
            emploiList.clear();
            emploiList.addAll(emploiDAO.findAll());
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", null, e.getMessage());
        }
    }

    private void showDetails(EmploiTemps et) {
        if (et == null) return;
        txtId.setText(String.valueOf(et.getId()));
        cbGroupe.getSelectionModel().select(et.getGroupe());
        cbMatiere.getSelectionModel().select(et.getMatiere());
        cbEnseignant.getSelectionModel().select(et.getEnseignant());
        cbJour.getSelectionModel().select(et.getJour());
        tfHeureDebut.setText(et.getHeureDebut() != null ? et.getHeureDebut().format(HHMM) : "");
        tfHeureFin.setText(et.getHeureFin() != null ? et.getHeureFin().format(HHMM) : "");
        txtSalle.setText(et.getSalle());
    }

    @FXML
    private void handleAjouter() {
        if (!validateForm()) return;
        try {
            EmploiTemps et = new EmploiTemps();
            et.setGroupe(cbGroupe.getSelectionModel().getSelectedItem());
            et.setMatiere(cbMatiere.getSelectionModel().getSelectedItem());
            et.setEnseignant(cbEnseignant.getSelectionModel().getSelectedItem());
            et.setJour(cbJour.getSelectionModel().getSelectedItem());
            et.setHeureDebut(LocalTime.parse(tfHeureDebut.getText().trim(), HHMM));
            et.setHeureFin(LocalTime.parse(tfHeureFin.getText().trim(), HHMM));
            et.setSalle(txtSalle.getText().trim());

            emploiDAO.create(et);
            loadEmplois();
            clearForm();
            showAlert(Alert.AlertType.INFORMATION, "Succès", null, "Créneau ajouté avec succès !");
        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", null, ex.getMessage());
        }
    }

    @FXML
    private void handleModifier() {
        EmploiTemps sel = tableEmplois.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", null, "Sélectionnez un créneau à modifier !");
            return;
        }
        if (!validateForm()) return;

        try {
            sel.setGroupe(cbGroupe.getSelectionModel().getSelectedItem());
            sel.setMatiere(cbMatiere.getSelectionModel().getSelectedItem());
            sel.setEnseignant(cbEnseignant.getSelectionModel().getSelectedItem());
            sel.setJour(cbJour.getSelectionModel().getSelectedItem());
            sel.setHeureDebut(LocalTime.parse(tfHeureDebut.getText().trim(), HHMM));
            sel.setHeureFin(LocalTime.parse(tfHeureFin.getText().trim(), HHMM));
            sel.setSalle(txtSalle.getText().trim());

            emploiDAO.update(sel);
            loadEmplois();
            showAlert(Alert.AlertType.INFORMATION, "Succès", null, "Créneau modifié avec succès !");
        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", null, ex.getMessage());
        }
    }

    @FXML
    private void handleSupprimer() {
        EmploiTemps sel = tableEmplois.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", null, "Sélectionnez un créneau à supprimer !");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer le créneau du " + sel.getJour() + " (" + sel.getHeureDebut() + "-" + sel.getHeureFin() + ") ?",
                ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                emploiDAO.delete(sel.getId());
                loadEmplois();
                clearForm();
                showAlert(Alert.AlertType.INFORMATION, "Succès", null, "Créneau supprimé avec succès !");
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Erreur", null, ex.getMessage());
            }
        }
    }

    @FXML private void handleActualiser() { loadRefs(); loadEmplois(); }
    @FXML private void handleVider()      { clearForm(); tableEmplois.getSelectionModel().clearSelection(); }

    private boolean validateForm() {
        if (cbGroupe.getSelectionModel().isEmpty()
                || cbMatiere.getSelectionModel().isEmpty()
                || cbEnseignant.getSelectionModel().isEmpty()
                || cbJour.getSelectionModel().isEmpty()
                || tfHeureDebut.getText().trim().isEmpty()
                || tfHeureFin.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation", null, "Veuillez remplir tous les champs.");
            return false;
        }
        try {
            LocalTime deb = LocalTime.parse(tfHeureDebut.getText().trim(), HHMM);
            LocalTime fin = LocalTime.parse(tfHeureFin.getText().trim(), HHMM);
            if (!fin.isAfter(deb)) {
                showAlert(Alert.AlertType.WARNING, "Validation", null, "Heure fin doit être > heure début.");
                return false;
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.WARNING, "Validation", null, "Heures au format HH:mm (ex: 08:30).");
            return false;
        }
        return true;
    }

    private void clearForm() {
        txtId.clear();
        txtSalle.clear();
        tfHeureDebut.clear();
        tfHeureFin.clear();
        cbGroupe.getSelectionModel().clearSelection();
        cbMatiere.getSelectionModel().clearSelection();
        cbEnseignant.getSelectionModel().clearSelection();
        cbJour.getSelectionModel().clearSelection();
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
            showAlert(Alert.AlertType.ERROR, "Navigation", null, "Impossible de revenir au menu principal : " + e.getMessage());
        }
    }
}