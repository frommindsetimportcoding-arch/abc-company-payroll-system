package views;

import controllers.SalaryController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import models.Employee;

public class SalaryManagementView
{
    private final SalaryController controller = new SalaryController();
    private Employee loadedEmployee = null;

    public Scene createScene(Stage stage)
    {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #f4f6f9;");

        // Top Header & Search Bar
        VBox topBox = new VBox(10);
        Label title = new Label("Manage Salary and Benefits");
        title.setFont(Font.font("System", FontWeight.BOLD, 18));
        title.setTextFill(Color.web("#1e293b"));

        HBox searchBar = new HBox(10);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        TextField searchField = new TextField();
        searchField.setPromptText("Enter Employee ID (e.g., EMP0002)");
        Button searchBtn = new Button("Load Employee");
        searchBar.getChildren().addAll(new Label("Employee ID:"), searchField, searchBtn);

        Label employeeSummary = new Label("Employee: None");
        employeeSummary.setFont(Font.font("System", FontWeight.BOLD, 13));
        employeeSummary.setTextFill(Color.web("#2563eb"));

        topBox.getChildren().addAll(title, searchBar, employeeSummary, new Separator());
        root.setTop(topBox);

        // Center Form Grid
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(14);
        grid.setPadding(new Insets(20, 0, 20, 0));

        ComboBox<String> payTypeBox = new ComboBox<>();
        payTypeBox.getItems().addAll("Hourly", "Salary");
        payTypeBox.setValue("Hourly");

        TextField basePayField = new TextField();
        basePayField.setPromptText("Hourly rate or annual salary");

        ToggleGroup medicalGroup = new ToggleGroup();
        RadioButton singleRadio = new RadioButton("Single ($50.00 / pay period)");
        singleRadio.setToggleGroup(medicalGroup);
        singleRadio.setSelected(true);

        RadioButton familyRadio = new RadioButton("Family ($100.00 / pay period)");
        familyRadio.setToggleGroup(medicalGroup);

        HBox medicalBox = new HBox(15, singleRadio, familyRadio);

        TextField dependentsField = new TextField("0");
        dependentsField.setMaxWidth(80);
        Label stipendHint = new Label("($45.00 stipend per dependent)");
        stipendHint.setTextFill(Color.web("#64748b"));
        HBox depBox = new HBox(10, dependentsField, stipendHint);
        depBox.setAlignment(Pos.CENTER_LEFT);

        grid.add(new Label("Compensation Type:"), 0, 0);
        grid.add(payTypeBox, 1, 0);
        grid.add(new Label("Base Rate / Salary ($):"), 0, 1);
        grid.add(basePayField, 1, 1);
        grid.add(new Label("Medical Coverage:"), 0, 2);
        grid.add(medicalBox, 1, 2);
        grid.add(new Label("Number of Dependents:"), 0, 3);
        grid.add(depBox, 1, 3);

        root.setCenter(grid);

        // Bottom Controls & Feedback
        VBox bottomBox = new VBox(10);
        Label feedbackLabel = new Label("Search for an Employee ID to configure pay and benefits.");
        feedbackLabel.setTextFill(Color.web("#334155"));

        HBox actionButtons = new HBox(12);
        Button saveBtn = new Button("Update Compensation");
        saveBtn.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        Button backBtn = new Button("Back to Dashboard");
        actionButtons.getChildren().addAll(saveBtn, backBtn);

        bottomBox.getChildren().addAll(new Separator(), actionButtons, feedbackLabel);
        root.setBottom(bottomBox);

        // Event Handlers
        searchBtn.setOnAction(e ->
        {
            Employee emp = controller.findById(searchField.getText());
            if (emp != null)
            {
                loadedEmployee = emp;
                employeeSummary.setText("Employee: " + emp.getFirstName() + " " + emp.getLastName()
                        + " | Dept: " + emp.getDepartment() + " | Status: " + emp.getStatus());

                payTypeBox.setValue(emp.getPayType());
                basePayField.setText(String.format("%.2f", emp.getBaseSalary()));

                if ("Family".equalsIgnoreCase(emp.getMedicalCoverage()))
                {
                    familyRadio.setSelected(true);
                }
                else
                {
                    singleRadio.setSelected(true);
                }
                dependentsField.setText(String.valueOf(emp.getDependents()));

                feedbackLabel.setTextFill(Color.web("#2563eb"));
                feedbackLabel.setText("Ready to update compensation for " + emp.getEmployeeId() + ".");
            }
            else
            {
                loadedEmployee = null;
                employeeSummary.setText("Employee: None");
                feedbackLabel.setTextFill(Color.web("#dc2626"));
                feedbackLabel.setText("Employee ID not found.");
            }
        });

        saveBtn.setOnAction(e ->
        {
            String medicalTier = familyRadio.isSelected() ? "Family" : "Single";
            String error = controller.updateCompensation(
                    loadedEmployee, payTypeBox.getValue(), basePayField.getText(),
                    medicalTier, dependentsField.getText());

            if (error != null)
            {
                feedbackLabel.setTextFill(Color.web("#dc2626"));
                feedbackLabel.setText(error);
            }
            else
            {
                double medDed = familyRadio.isSelected() ? 100.0 : 50.0;
                double stipend = loadedEmployee.getDependents() * 45.0;
                feedbackLabel.setTextFill(Color.web("#16a34a"));
                feedbackLabel.setText(String.format(
                        "%s set to %s ($%.2f) | Medical: -$%.2f | Stipend: +$%.2f",
                        loadedEmployee.getEmployeeId(), loadedEmployee.getPayType(),
                        loadedEmployee.getBaseSalary(), medDed, stipend));
            }
        });

        backBtn.setOnAction(e -> stage.setScene(new AdminDashboardView().createScene(stage)));

        return new Scene(root, 580, 400);
    }
}
