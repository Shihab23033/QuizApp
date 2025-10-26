package com.quizapp.controllers;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;
import com.quizapp.Main;
import com.quizapp.models.Question;
import com.quizapp.models.QuizResult;
import com.quizapp.utils.DatabaseConnection;
import com.quizapp.utils.SessionManager;

import java.net.URL;
import java.sql.*;
import java.util.*;

public class QuizController implements Initializable {

    @FXML private Label questionNumberLabel;
    @FXML private Label questionLabel;
    @FXML private Label timerLabel;
    @FXML private Label feedbackLabel;

    @FXML private RadioButton option1;
    @FXML private RadioButton option2;
    @FXML private RadioButton option3;
    @FXML private RadioButton option4;

    @FXML private Button nextButton;
    @FXML private Button submitButton;
    @FXML private ProgressBar progressBar;

    private ToggleGroup optionsGroup;
    private List<Question> questions;
    private int currentQuestionIndex = 0;
    private Timeline timeline;
    private int timeSeconds = 0;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Create toggle group for radio buttons
        optionsGroup = new ToggleGroup();
        option1.setToggleGroup(optionsGroup);
        option2.setToggleGroup(optionsGroup);
        option3.setToggleGroup(optionsGroup);
        option4.setToggleGroup(optionsGroup);

        // Initialize UI elements
        submitButton.setVisible(false);
        feedbackLabel.setVisible(false);

        // Load questions
        loadQuestions();

        // Check if questions loaded successfully
        if (questions == null || questions.isEmpty()) {
            showAlert("Error", "No questions available in database!", Alert.AlertType.ERROR);
            handleBackToMenu();
            return;
        }

        // Start timer
        startTimer();

        // Display first question
        displayQuestion();
    }

    private void loadQuestions() {
        questions = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();

            if (conn == null) {
                showAlert("Database Error", "Cannot connect to database!", Alert.AlertType.ERROR);
                return;
            }

            // Get 5 random questions
            String query = "SELECT * FROM questions ORDER BY RAND() LIMIT 5";
            stmt = conn.prepareStatement(query);
            rs = stmt.executeQuery();

            while (rs.next()) {
                int questionId = rs.getInt("id");
                String questionText = rs.getString("question_text");
                int correctOption = rs.getInt("correct_option");

                // Load options for this question
                List<String> options = loadOptionsForQuestion(questionId);

                if (options.size() >= 4) {
                    questions.add(new Question(questionId, questionText, options, correctOption));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to load questions: " + e.getMessage(), Alert.AlertType.ERROR);
        } finally {
            // Close resources
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private List<String> loadOptionsForQuestion(int questionId) {
        List<String> options = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            String query = "SELECT option_text FROM options WHERE question_id = ? ORDER BY option_number";
            stmt = conn.prepareStatement(query);
            stmt.setInt(1, questionId);
            rs = stmt.executeQuery();

            while (rs.next()) {
                options.add(rs.getString("option_text"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return options;
    }

    private void displayQuestion() {
        if (currentQuestionIndex >= questions.size()) {
            showResults();
            return;
        }

        Question question = questions.get(currentQuestionIndex);

        // Update UI
        questionNumberLabel.setText("প্রশ্ন " + (currentQuestionIndex + 1) + " / " + questions.size());
        questionLabel.setText(question.getQuestionText());

        // Set options
        List<String> options = question.getOptions();
        if (options.size() >= 4) {
            option1.setText(options.get(0));
            option2.setText(options.get(1));
            option3.setText(options.get(2));
            option4.setText(options.get(3));
        }

        // Clear selection
        optionsGroup.selectToggle(null);

        // Update progress
        progressBar.setProgress((double) currentQuestionIndex / questions.size());

        // Reset feedback
        feedbackLabel.setVisible(false);
        resetOptionStyles();

        // Show/hide buttons
        if (currentQuestionIndex == questions.size() - 1) {
            nextButton.setVisible(false);
            submitButton.setVisible(true);
        } else {
            nextButton.setVisible(true);
            submitButton.setVisible(false);
        }
    }

    @FXML
    private void handleNext(ActionEvent event) {
        if (!saveAnswer()) {
            showAlert("Warning", "দয়া করে একটি উত্তর নির্বাচন করুন!", Alert.AlertType.WARNING);
            return;
        }

        showFeedback();

        // Disable next button temporarily
        nextButton.setDisable(true);

        // Wait 1.5 seconds then move to next question
        Timeline delay = new Timeline(new KeyFrame(Duration.seconds(1.5), e -> {
            currentQuestionIndex++;
            displayQuestion();
            nextButton.setDisable(false);
        }));
        delay.play();
    }

    @FXML
    private void handleSubmit(ActionEvent event) {
        if (!saveAnswer()) {
            showAlert("Warning", "দয়া করে একটি উত্তর নির্বাচন করুন!", Alert.AlertType.WARNING);
            return;
        }

        showFeedback();

        submitButton.setDisable(true);

        Timeline delay = new Timeline(new KeyFrame(Duration.seconds(1.5), e -> {
            showResults();
        }));
        delay.play();
    }

    private boolean saveAnswer() {
        RadioButton selected = (RadioButton) optionsGroup.getSelectedToggle();
        if (selected == null) {
            return false;
        }

        int answer = 0;
        if (selected == option1) answer = 1;
        else if (selected == option2) answer = 2;
        else if (selected == option3) answer = 3;
        else if (selected == option4) answer = 4;

        questions.get(currentQuestionIndex).setUserAnswer(answer);
        return true;
    }

    private void showFeedback() {
        Question question = questions.get(currentQuestionIndex);
        boolean isCorrect = question.isCorrect();

        feedbackLabel.setVisible(true);
        if (isCorrect) {
            feedbackLabel.setText("✓ সঠিক উত্তর!");
            feedbackLabel.setTextFill(Color.GREEN);
        } else {
            feedbackLabel.setText("✗ ভুল উত্তর! সঠিক উত্তর: " +
                    question.getOptions().get(question.getCorrectOption() - 1));
            feedbackLabel.setTextFill(Color.RED);
        }

        // Highlight correct answer
        highlightCorrectAnswer(question.getCorrectOption());

        // Disable options
        option1.setDisable(true);
        option2.setDisable(true);
        option3.setDisable(true);
        option4.setDisable(true);
    }

    private void highlightCorrectAnswer(int correctOption) {
        String correctStyle = "-fx-text-fill: green; -fx-font-weight: bold;";

        switch (correctOption) {
            case 1:
                option1.setStyle(correctStyle);
                break;
            case 2:
                option2.setStyle(correctStyle);
                break;
            case 3:
                option3.setStyle(correctStyle);
                break;
            case 4:
                option4.setStyle(correctStyle);
                break;
        }
    }

    private void resetOptionStyles() {
        option1.setStyle("");
        option2.setStyle("");
        option3.setStyle("");
        option4.setStyle("");
        option1.setDisable(false);
        option2.setDisable(false);
        option3.setDisable(false);
        option4.setDisable(false);
    }

    private void showResults() {
        if (timeline != null) {
            timeline.stop();
        }

        try {
            // Save to database
            saveQuizResult();

            // Load result view
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/quizresult.fxml"));
            Parent root = loader.load();

            // Pass data to result controller
            QuizResultController controller = loader.getController();
            controller.setQuizResult(new QuizResult(questions), timeSeconds);

            Stage stage = Main.getPrimaryStage();
            stage.setScene(new Scene(root, 800, 600));

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to show results: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void saveQuizResult() {
        if (SessionManager.getCurrentUser() == null) {
            return;
        }

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            String query = "INSERT INTO quiz_history (user_id, score, total_questions, details) VALUES (?, ?, ?, ?)";
            stmt = conn.prepareStatement(query);

            int correctAnswers = (int) questions.stream().filter(Question::isCorrect).count();
            StringBuilder details = new StringBuilder();

            for (int i = 0; i < questions.size(); i++) {
                Question q = questions.get(i);
                details.append("Q").append(i + 1).append(": ")
                        .append(q.isCorrect() ? "Correct" : "Wrong")
                        .append("; ");
            }

            stmt.setInt(1, SessionManager.getCurrentUser().getId());
            stmt.setInt(2, correctAnswers);
            stmt.setInt(3, questions.size());
            stmt.setString(4, details.toString());

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void startTimer() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            timeSeconds++;
            int mins = timeSeconds / 60;
            int secs = timeSeconds % 60;
            timerLabel.setText(String.format("সময়: %02d:%02d", mins, secs));
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void handleBackToMenu() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/mainmenu.fxml"));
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