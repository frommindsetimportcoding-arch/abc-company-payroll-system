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
import models.SessionManager;

public class AdminDashboardView
{

    public Scene createScene(Stage stage)
    {
        VBox root = new VBox(15);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #f4f6f9;");

        Label header = new Label("Administrator Dashboard");
        header.setFont(Font.font("System", FontWeight.BOLD, 20));
        header.setTextFill(Color.web("#1e293b"));

        Label subHeader = new Label("Logged in as: HR0001");
        subHeader.setTextFill(Color.web("#64748b"));

        Label statusMsg = new Label("Select a task below:");
        statusMsg.setTextFill(Color.web("#334155"));

        Button empBtn = createMenuButton("1. Manage Employee Demographics");
        Button salBtn = createMenuButton("2. Manage Salary and Benefits");
        Button payrollBtn = createMenuButton("3. Run Payroll and Export Reports");

        // Temporary placeholders until we build these screens in Weeks 5 & 7
        empBtn.setOnAction(e -> stage.setScene(new EmployeeManagementView().createScene(stage)));
        salBtn.setOnAction(e -> stage.setScene(new SalaryManagementView().createScene(stage)));
        payrollBtn.setOnAction(e -> stage.setScene(new PayrollBatchView().createScene(stage)));

        Button logoutBtn = new Button("Log Out");
        logoutBtn.setPrefWidth(280);
        logoutBtn.setStyle(
                "-fx-background-color: #dc2626; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16;");
        logoutBtn.setOnAction(e ->
        {
            SessionManager.getInstance().logout();
            stage.setScene(new LoginView().createScene(stage));
        });

        root.getChildren().addAll(header, subHeader, empBtn, salBtn, payrollBtn, logoutBtn, statusMsg);
        return new Scene(root, 480, 400);
    }

    private Button createMenuButton(String text)
    {
        Button btn = new Button(text);
        btn.setPrefWidth(280);
        btn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 16;");
        return btn;
    }
}
