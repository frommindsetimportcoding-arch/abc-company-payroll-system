package views;

import controllers.LoginController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import models.SessionManager;

public class LoginView
{
    private final LoginController controller = new LoginController();

    public Scene createScene(Stage stage)
    {
        VBox root = new VBox(15);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #f4f6f9;");

        Label titleLabel = new Label("ABC Company Payroll System");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        titleLabel.setTextFill(Color.web("#1e293b"));

        Label subtitleLabel = new Label("Sign in to access your portal");
        subtitleLabel.setTextFill(Color.web("#64748b"));

        // Role selection radio buttons
        ToggleGroup roleGroup = new ToggleGroup();
        RadioButton employeeRadio = new RadioButton("Employee");
        employeeRadio.setToggleGroup(roleGroup);
        employeeRadio.setSelected(true);

        RadioButton adminRadio = new RadioButton("Administrator");
        adminRadio.setToggleGroup(roleGroup);

        HBox roleBox = new HBox(20, employeeRadio, adminRadio);
        roleBox.setAlignment(Pos.CENTER);

        // Input fields
        TextField userField = new TextField();
        userField.setPromptText("Email (e.g. itsme@abccompany.com");
        userField.setMaxWidth(300);

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");
        passField.setMaxWidth(300);

        // Dynamic prompt injection conditional on role
        roleGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) ->
        {
            if (adminRadio.isSelected())
            {
                userField.setPromptText("Admin ID");
                passField.setPromptText("Password");
            }
            else
            {
                userField.setPromptText("Email (e.g. itsme@abccompany.com");
                passField.setPromptText("Password");
            }
            userField.clear();
            passField.clear();
        });

        Label feedbackLabel = new Label();
        feedbackLabel.setTextFill(Color.web("#dc2626"));

        Button loginButton = new Button("Sign In");
        loginButton.setPrefWidth(300);
        loginButton.setStyle(
                "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16;");

        loginButton.setOnAction(e ->
        {
            String userInput = userField.getText();
            String passInput = passField.getText();

            if (adminRadio.isSelected())
            {
                if (controller.authenticateAdmin(userInput, passInput))
                {
                    stage.setScene(new AdminDashboardView().createScene(stage));
                }
                else
                {
                    feedbackLabel.setTextFill(Color.web("#dc2626"));
                    feedbackLabel.setText("Incorrect user or password.");
                }
            }
            else
            {
                if (controller.authenticateEmployee(userInput, passInput))
                {
                    stage.setScene(new EmployeeDashboardView().createScene(stage));
                }
                else
                {
                    feedbackLabel.setTextFill(Color.web("#dc2626"));
                    feedbackLabel.setText("Incorrect user or password.");
                }
            }
        });

        root.getChildren().addAll(titleLabel, subtitleLabel, roleBox, userField, passField, loginButton, feedbackLabel);
        return new Scene(root, 450, 360);
    }
}
