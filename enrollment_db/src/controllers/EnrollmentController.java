package controllers;

import dao.EnrollmentDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import models.Enrollment;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class EnrollmentController implements Initializable {

    // ─── FXML Fields ───────────────────────────────────────────────────
    @FXML private TextField  studentIdField;
    @FXML private TextField  courseIdField;
    @FXML private DatePicker enrollmentDatePicker;

    @FXML private TableView<Enrollment>             enrollmentTable;
    @FXML private TableColumn<Enrollment, Integer>  idCol;
    @FXML private TableColumn<Enrollment, String>   studentIdCol;
    @FXML private TableColumn<Enrollment, String>   courseIdCol;
    @FXML private TableColumn<Enrollment, LocalDate> dateCol;

    // ─── DAO & Data ────────────────────────────────────────────────────
    private final EnrollmentDAO            dao  = new EnrollmentDAO();
    private final ObservableList<Enrollment> data = FXCollections.observableArrayList();

    // ─── Initialize ────────────────────────────────────────────────────
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // Link columns to model fields
        idCol.setCellValueFactory(new PropertyValueFactory<>("enrollmentId"));
        studentIdCol.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        courseIdCol.setCellValueFactory(new PropertyValueFactory<>("courseId"));
        dateCol.setCellValueFactory(new PropertyValueFactory<>("enrollmentDate"));

        // Load data from DB
        loadTable();

        // Click on a row → fill the form
        enrollmentTable.getSelectionModel().selectedItemProperty()
            .addListener((obs, oldVal, selected) -> {
                if (selected != null) {
                    studentIdField.setText(selected.getStudentId());
                    courseIdField.setText(selected.getCourseId());
                    enrollmentDatePicker.setValue(selected.getEnrollmentDate());
                }
            });
    }

    // ─── Load Table ────────────────────────────────────────────────────
    private void loadTable() {
        data.clear();
        List<Enrollment> list = dao.getAllEnrollments();
        data.addAll(list);
        enrollmentTable.setItems(data);
    }

    // ─── Add ───────────────────────────────────────────────────────────
    @FXML
    private void handleAdd() {
        String    studentId = studentIdField.getText().trim();
        String    courseId  = courseIdField.getText().trim();
        LocalDate date      = enrollmentDatePicker.getValue();

        // Validation: empty fields
        if (studentId.isEmpty() || courseId.isEmpty() || date == null) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please fill in all fields.");
            return;
        }

        // Validation: duplicate
        if (dao.isDuplicate(studentId, courseId)) {
            showAlert(Alert.AlertType.ERROR, "Duplicate",
                      "This student is already enrolled in this course.");
            return;
        }

        Enrollment e = new Enrollment(studentId, courseId, date);
        if (dao.addEnrollment(e)) {
            showAlert(Alert.AlertType.INFORMATION, "Success", "Enrollment added successfully.");
            loadTable();
            handleClear();
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to add enrollment.");
        }
    }

    // ─── Update ────────────────────────────────────────────────────────
    @FXML
    private void handleUpdate() {
        Enrollment selected = enrollmentTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please select a row to update.");
            return;
        }

        String    studentId = studentIdField.getText().trim();
        String    courseId  = courseIdField.getText().trim();
        LocalDate date      = enrollmentDatePicker.getValue();

        if (studentId.isEmpty() || courseId.isEmpty() || date == null) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please fill in all fields.");
            return;
        }

        selected.setStudentId(studentId);
        selected.setCourseId(courseId);
        selected.setEnrollmentDate(date);

        if (dao.updateEnrollment(selected)) {
            showAlert(Alert.AlertType.INFORMATION, "Success", "Enrollment updated successfully.");
            loadTable();
            handleClear();
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to update enrollment.");
        }
    }

    // ─── Delete ────────────────────────────────────────────────────────
    @FXML
    private void handleDelete() {
        Enrollment selected = enrollmentTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please select a row to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to delete this enrollment?",
                ButtonType.OK, ButtonType.CANCEL);
        confirm.setTitle("Confirm Delete");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (dao.deleteEnrollment(selected.getEnrollmentId())) {
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Enrollment deleted.");
                    loadTable();
                    handleClear();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete enrollment.");
                }
            }
        });
    }

    // ─── Clear ─────────────────────────────────────────────────────────
    @FXML
    private void handleClear() {
        studentIdField.clear();
        courseIdField.clear();
        enrollmentDatePicker.setValue(null);
        enrollmentTable.getSelectionModel().clearSelection();
    }

    // ─── Helper: Show Alert ────────────────────────────────────────────
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}