package com.quizapp.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import com.quizapp.Main;
import com.quizapp.models.User;
import com.quizapp.utils.DatabaseConnection;
import com.quizapp.utils.SessionManager;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;

public class MainMenuController implements Initializable {

    @FXML
    private Label welcomeLabel;

    @FXML
    private Button takeQuizButton;

    @FXML
    private Button historyButton;

    @FXML
    private Button logoutButton;

    @FXML
    private TextArea historyTextArea;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            welcomeLabel.setText("Welcome, " + currentUser.getUsername() + "!");
        }
        historyTextArea.setVisible(false);
        historyTextArea.setManaged(false);
    }

    @FXML
    void handleTakeQuiz(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/quiz.fxml"));
            Stage stage = Main.getPrimaryStage();
            stage.setScene(new Scene(root, 800, 600));
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Failed to load quiz: " + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    void handleViewHistory(ActionEvent event) {
        if (!historyTextArea.isVisible()) {
            loadHistory();
            historyTextArea.setVisible(true);
            historyTextArea.setManaged(true);
            historyButton.setText("Hide History");
        } else {
            historyTextArea.setVisible(false);
            historyTextArea.setManaged(false);
            historyButton.setText("View History");
        }
    }

    private void loadHistory() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null) return;

        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "SELECT * FROM quiz_history WHERE user_id = ? ORDER BY quiz_date DESC";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, currentUser.getId());

            ResultSet rs = stmt.executeQuery();
            StringBuilder history = new StringBuilder("Quiz History:\n\n");

            if (!rs.isBeforeFirst()) {
                history.append("No quiz history found.");
            } else {
                while (rs.next()) {
                    history.append("Date: ").append(rs.getTimestamp("quiz_date"))
                            .append("\nScore: ").append(rs.getInt("score"))
                            .append("/").append(rs.getInt("total_questions"))
                            .append("\n\n");
                }
            }

            historyTextArea.setText(history.toString());

        } catch (Exception e) {
            historyTextArea.setText("Error loading history: " + e.getMessage());
        }
    }

    @FXML
    void handleLogout(ActionEvent event) {
        SessionManager.clearSession();
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/welcome.fxml"));
            Stage stage = Main.getPrimaryStage();
            stage.setScene(new Scene(root, 800, 600));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
