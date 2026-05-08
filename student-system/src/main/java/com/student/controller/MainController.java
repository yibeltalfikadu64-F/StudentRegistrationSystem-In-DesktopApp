// File: src/main/java/com/student/controller/MainController.java
package com.student.controller;

import com.student.dao.StudentDAO;
import com.student.model.Student;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class MainController implements Initializable {
    
    @FXML private TableView<Student> studentTable;
    @FXML private TableColumn<Student, Integer> colId;
    @FXML private TableColumn<Student, String> colStudentId;
    @FXML private TableColumn<Student, String> colName;
    @FXML private TableColumn<Student, String> colEmail;
    @FXML private TableColumn<Student, String> colPhone;
    @FXML private TableColumn<Student, String> colCourse;
    @FXML private TableColumn<Student, Double> colGpa;
    
    @FXML private TextField txtStudentId;
    @FXML private TextField txtName;
    @FXML private TextField txtEmail;
    @FXML private TextField txtPhone;
    @FXML private ComboBox<String> cmbCourse;
    @FXML private DatePicker dpEnrollmentDate;
    @FXML private TextField txtGpa;
    @FXML private TextField txtSearch;
    
    @FXML private Button btnAdd;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;
    @FXML private Button btnClear;
    @FXML private Button btnSearch;
    @FXML private Button btnRefresh;
    
    private StudentDAO studentDAO;
    private ObservableList<Student> studentList;
    private Student selectedStudent;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        studentDAO = new StudentDAO();
        studentList = FXCollections.observableArrayList();
        
        initializeTable();
        loadCourses();
        loadStudents();
        setupTableSelection();
    }
    
    private void initializeTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colStudentId.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colCourse.setCellValueFactory(new PropertyValueFactory<>("course"));
        colGpa.setCellValueFactory(new PropertyValueFactory<>("gpa"));
        
        studentTable.setItems(studentList);
    }
    
    private void loadCourses() {
        cmbCourse.getItems().addAll(
            "Computer Science",
            "Information Technology",
            "Business Administration",
            "Engineering",
            "Mathematics",
            "Physics",
            "Chemistry",
            "Biology"
        );
    }
    
    private void loadStudents() {
        List<Student> students = studentDAO.getAllStudents();
        studentList.clear();
        studentList.addAll(students);
    }
    
    private void setupTableSelection() {
        studentTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedStudent = newSelection;
                displayStudentDetails(selectedStudent);
                btnUpdate.setDisable(false);
                btnDelete.setDisable(false);
                btnAdd.setDisable(true);
            } else {
                btnUpdate.setDisable(true);
                btnDelete.setDisable(true);
                btnAdd.setDisable(false);
            }
        });
    }
    
    private void displayStudentDetails(Student student) {
        txtStudentId.setText(student.getStudentId());
        txtName.setText(student.getName());
        txtEmail.setText(student.getEmail());
        txtPhone.setText(student.getPhone());
        cmbCourse.setValue(student.getCourse());
        dpEnrollmentDate.setValue(student.getEnrollmentDate());
        txtGpa.setText(String.valueOf(student.getGpa()));
    }
    
    private void clearForm() {
        txtStudentId.clear();
        txtName.clear();
        txtEmail.clear();
        txtPhone.clear();
        cmbCourse.setValue(null);
        dpEnrollmentDate.setValue(null);
        txtGpa.clear();
        txtSearch.clear();
        selectedStudent = null;
        studentTable.getSelectionModel().clearSelection();
        btnUpdate.setDisable(true);
        btnDelete.setDisable(true);
        btnAdd.setDisable(false);
    }
    
    private boolean validateInputs() {
        if (txtStudentId.getText().trim().isEmpty()) {
            showAlert("Error", "Student ID is required!", Alert.AlertType.ERROR);
            return false;
        }
        if (txtName.getText().trim().isEmpty()) {
            showAlert("Error", "Student Name is required!", Alert.AlertType.ERROR);
            return false;
        }
        if (txtEmail.getText().trim().isEmpty()) {
            showAlert("Error", "Email is required!", Alert.AlertType.ERROR);
            return false;
        }
        if (!txtEmail.getText().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            showAlert("Error", "Invalid email format!", Alert.AlertType.ERROR);
            return false;
        }
        if (txtPhone.getText().trim().isEmpty()) {
            showAlert("Error", "Phone number is required!", Alert.AlertType.ERROR);
            return false;
        }
        if (cmbCourse.getValue() == null) {
            showAlert("Error", "Please select a course!", Alert.AlertType.ERROR);
            return false;
        }
        if (dpEnrollmentDate.getValue() == null) {
            showAlert("Error", "Please select enrollment date!", Alert.AlertType.ERROR);
            return false;
        }
        if (txtGpa.getText().trim().isEmpty()) {
            showAlert("Error", "GPA is required!", Alert.AlertType.ERROR);
            return false;
        }
        
        try {
            double gpa = Double.parseDouble(txtGpa.getText());
            if (gpa < 0 || gpa > 4.0) {
                showAlert("Error", "GPA must be between 0.0 and 4.0!", Alert.AlertType.ERROR);
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Error", "Invalid GPA format!", Alert.AlertType.ERROR);
            return false;
        }
        
        return true;
    }
    
    @FXML
    private void handleAddStudent() {
        if (!validateInputs()) return;
        
        Student student = new Student();
        student.setStudentId(txtStudentId.getText());
        student.setName(txtName.getText());
        student.setEmail(txtEmail.getText());
        student.setPhone(txtPhone.getText());
        student.setCourse(cmbCourse.getValue());
        student.setEnrollmentDate(dpEnrollmentDate.getValue());
        student.setGpa(Double.parseDouble(txtGpa.getText()));
        
        if (studentDAO.addStudent(student)) {
            showAlert("Success", "Student added successfully!", Alert.AlertType.INFORMATION);
            loadStudents();
            clearForm();
        } else {
            showAlert("Error", "Failed to add student. Student ID or Email might already exist!", Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void handleUpdateStudent() {
        if (selectedStudent == null) {
            showAlert("Error", "No student selected!", Alert.AlertType.ERROR);
            return;
        }
        
        if (!validateInputs()) return;
        
        selectedStudent.setStudentId(txtStudentId.getText());
        selectedStudent.setName(txtName.getText());
        selectedStudent.setEmail(txtEmail.getText());
        selectedStudent.setPhone(txtPhone.getText());
        selectedStudent.setCourse(cmbCourse.getValue());
        selectedStudent.setEnrollmentDate(dpEnrollmentDate.getValue());
        selectedStudent.setGpa(Double.parseDouble(txtGpa.getText()));
        
        if (studentDAO.updateStudent(selectedStudent)) {
            showAlert("Success", "Student updated successfully!", Alert.AlertType.INFORMATION);
            loadStudents();
            clearForm();
        } else {
            showAlert("Error", "Failed to update student!", Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void handleDeleteStudent() {
        if (selectedStudent == null) {
            showAlert("Error", "No student selected!", Alert.AlertType.ERROR);
            return;
        }
        
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText("Delete Student");
        alert.setContentText("Are you sure you want to delete " + selectedStudent.getName() + "?");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.get() == ButtonType.OK) {
            if (studentDAO.deleteStudent(selectedStudent.getId())) {
                showAlert("Success", "Student deleted successfully!", Alert.AlertType.INFORMATION);
                loadStudents();
                clearForm();
            } else {
                showAlert("Error", "Failed to delete student!", Alert.AlertType.ERROR);
            }
        }
    }
    
    @FXML
    private void handleSearch() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            loadStudents();
        } else {
            List<Student> results = studentDAO.searchStudents(keyword);
            studentList.clear();
            studentList.addAll(results);
            if (results.isEmpty()) {
                showAlert("Info", "No students found!", Alert.AlertType.INFORMATION);
            }
        }
    }
    
    @FXML
    private void handleRefresh() {
        loadStudents();
        clearForm();
        showAlert("Info", "Data refreshed!", Alert.AlertType.INFORMATION);
    }
    
    @FXML
    private void handleClear() {
        clearForm();
    }
    
    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}