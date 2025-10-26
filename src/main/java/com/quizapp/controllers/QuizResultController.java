package com.quizapp.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import com.quizapp.Main;
import com.quizapp.models.Question;
import com.quizapp.models.QuizResult;

public class QuizResultController {

    @FXML private Label scoreLabel;
    @FXML private Label percentageLabel;
    @FXML private Label gradeLabel;
    @FXML private Label timeLabel;
    @FXML private VBox detailsBox;
    @FXML private Button backButton;
    @FXML private Button retryButton;

    private QuizResult quizResult;

    public void setQuizResult(QuizResult result, int timeSeconds) {
        this.quizResult = result;
        displayResults(timeSeconds);
    }

    private void displayResults(int timeSeconds) {
        // Display summary
        scoreLabel.setText(String.format("স্কোর: %d / %d",
                quizResult.getCorrectAnswers(),
                quizResult.getTotalQuestions()));

        percentageLabel.setText(String.format("শতাংশ: %.1f%%", quizResult.getPercentage()));

        gradeLabel.setText("গ্রেড: " + quizResult.getGrade());

        // Set grade color
        if (quizResult.getPercentage() >= 80) {
            gradeLabel.setTextFill(Color.GREEN);
        } else if (quizResult.getPercentage() >= 60) {
            gradeLabel.setTextFill(Color.ORANGE);
        } else {
            gradeLabel.setTextFill(Color.RED);
        }

        // Display time
        int mins = timeSeconds / 60;
        int secs = timeSeconds % 60;
        timeLabel.setText(String.format("সময় নিয়েছেন: %02d:%02d", mins, secs));

        // Display question-by-question feedback
        displayDetailedFeedback();
    }

    private void displayDetailedFeedback() {
        detailsBox.getChildren().clear();

        Label titleLabel = new Label("প্রশ্নভিত্তিক ফলাফল:");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
        detailsBox.getChildren().add(titleLabel);

        for (int i = 0; i < quizResult.getQuestions().size(); i++) {
            Question question = quizResult.getQuestions().get(i);

            VBox questionBox = new VBox(5);
            questionBox.setStyle("-fx-background-color: white; -fx-padding: 10; " +
                    "-fx-background-radius: 5; -fx-margin: 5;");

            // Question text
            Label qLabel = new Label("প্রশ্ন " + (i + 1) + ": " + question.getQuestionText());
            qLabel.setWrapText(true);
            qLabel.setStyle("-fx-font-weight: bold;");

            // User answer
            String userAnswerText = "আপনার উত্তর: ";
            if (question.getUserAnswer() > 0 && question.getUserAnswer() <= question.getOptions().size()) {
                userAnswerText += question.getOptions().get(question.getUserAnswer() - 1);
            } else {
                userAnswerText += "উত্তর দেননি";
            }
            Label userAnswerLabel = new Label(userAnswerText);

            // Correct answer
            Label correctAnswerLabel = new Label("সঠিক উত্তর: " +
                    question.getOptions().get(question.getCorrectOption() - 1));
            correctAnswerLabel.setStyle("-fx-text-fill: green;");

            // Result
            Label resultLabel = new Label(question.isCorrect() ? "✓ সঠিক" : "✗ ভুল");
            resultLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: " +
                    (question.isCorrect() ? "green" : "red"));

            questionBox.getChildren().addAll(qLabel, userAnswerLabel, correctAnswerLabel, resultLabel);
            detailsBox.getChildren().add(questionBox);
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/mainmenu.fxml"));
            Stage stage = Main.getPrimaryStage();
            stage.setScene(new Scene(root, 800, 600));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRetry(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/quiz.fxml"));
            Stage stage = Main.getPrimaryStage();
            stage.setScene(new Scene(root, 800, 600));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}