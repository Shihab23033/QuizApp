package com.quizapp.models;

import java.util.List;

public class QuizResult {
    private int totalQuestions;
    private int correctAnswers;
    private double percentage;
    private List<Question> questions;

    public QuizResult(List<Question> questions) {
        this.questions = questions;
        this.totalQuestions = questions.size();
        this.correctAnswers = (int) questions.stream().filter(Question::isCorrect).count();
        this.percentage = (double) correctAnswers / totalQuestions * 100;
    }

    // Getters
    public int getTotalQuestions() {
        return totalQuestions;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public double getPercentage() {
        return percentage;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public String getGrade() {
        if (percentage >= 80) return "Excellent!";
        else if (percentage >= 60) return "Good!";
        else if (percentage >= 40) return "Average";
        else return "Need Improvement";
    }
}