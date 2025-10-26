module com.quizapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens com.quizapp.controllers to javafx.fxml;
    opens com.quizapp to javafx.fxml;

    exports com.quizapp;
}