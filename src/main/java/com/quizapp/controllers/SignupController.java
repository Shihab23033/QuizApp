
package com.quizapp.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
        import javafx.stage.Stage;
import com.quizapp.Main;
import com.quizapp.utils.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class SignupController {

    @FXML
    private TextField usernameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Button signupButton;

    @FXML
    private Button backButton;

    @FXML
    private Label messageLabel;

    @FXML
    void handleSignup(ActionEvent event) {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        // Validation
        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showAlert("Error", "All fields are required!", Alert.AlertType.ERROR);
            return;
        }

        if (!password.equals(confirmPassword)) {
            showAlert("Error", "Passwords do not match!", Alert.AlertType.ERROR);
            return;
        }

        if (!email.contains("@")) {
            showAlert("Error", "Invalid email format!", Alert.AlertType.ERROR);
            return;
        }

        // Database insertion
        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "INSERT INTO users (username, password, email) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, username);
            stmt.setString(2, password); // In production, use password hashing
            stmt.setString(3, email);

            int result = stmt.executeUpdate();
            if (result > 0) {
                showAlert("Success", "User registered successfully! Please login.", Alert.AlertType.INFORMATION);
                handleBack(event);
            }

        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate")) {
                showAlert("Error", "Username or email already exists!", Alert.AlertType.ERROR);
            } else {
                showAlert("Error", "Database error: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    void handleBack(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/welcome.fxml"));
            Stage stage = Main.getPrimaryStage();
            stage.setScene(new Scene(root, 800, 600));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}