package views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import models.Employee;
import models.SessionManager;

public class EmployeeDashboardView
{

    public Scene createScene(Stage stage)
    {
        Employee user = SessionManager.getInstance().getCurrentUser();
        String fullName = (user != null) ? user.getFirstName() + " " + user.getLastName() : "Employee";

        VBox root = new VBox(15);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #f4f6f9;");

        Label header = new Label("Employee Portal");
        header.setFont(Font.font("System", FontWeight.BOLD, 20));
        header.setTextFill(Color.web("#1e293b"));

        Label subHeader = new Label("Welcome, " + fullName + " (" + user.getPayType() + ")");
        subHeader.setTextFill(Color.web("#64748b"));

        Label statusMsg = new Label("Select an option below:");
        statusMsg.setTextFill(Color.web("#334155"));

        Button timeCardBtn = new Button("Weekly Time Card and Paycheck Estimator");
        timeCardBtn.setPrefWidth(280);
        timeCardBtn.setStyle(
                "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 16;");
        timeCardBtn.setOnAction(e -> stage.setScene(new TimeEntryView().createScene(stage)));

        Button logoutBtn = new Button("Log Out");
        logoutBtn.setPrefWidth(280);
        logoutBtn.setStyle(
                "-fx-background-color: #dc2626; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16;");
        logoutBtn.setOnAction(e ->
        {
            SessionManager.getInstance().logout();
            stage.setScene(new LoginView().createScene(stage));
        });

        root.getChildren().addAll(header, subHeader, timeCardBtn, logoutBtn, statusMsg);
        return new Scene(root, 480, 340);
    }
}
