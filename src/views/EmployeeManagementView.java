package views;

import controllers.EmployeeController;
import java.time.LocalDate;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import models.DatabaseManager;
import models.Employee;
import models.SecurityUtil;

public class EmployeeManagementView
{
    private final EmployeeController controller = new EmployeeController();

    public Scene createScene(Stage stage)
    {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f4f6f9;");

        // Top Header & Search Bar
        VBox topBox = new VBox(10);
        Label title = new Label("Manage Employee Demographics");
        title.setFont(Font.font("System", FontWeight.BOLD, 18));
        title.setTextFill(Color.web("#1e293b"));

        HBox searchBar = new HBox(10);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        TextField searchField = new TextField();
        searchField.setPromptText("Enter Employee ID (e.g., EMP0001)");
        Button searchBtn = new Button("Search");
        Button clearBtn = new Button("New / Clear Form");
        searchBar.getChildren().addAll(new Label("Find ID:"), searchField, searchBtn, clearBtn);

        topBox.getChildren().addAll(title, searchBar, new Separator());
        root.setTop(topBox);

        // Center Form Grid
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(15, 0, 15, 0));

        TextField idField = new TextField(controller.generateNextEmployeeId());
        idField.setEditable(false);
        idField.setStyle("-fx-background-color: #e2e8f0;");

        TextField firstField = new TextField();
        TextField lastField = new TextField();
        TextField surnameField = new TextField();

        ComboBox<String> deptBox = new ComboBox<>();
        deptBox.getItems().addAll("IT", "HR", "Finance", "Operations", "Marketing", "Sales");
        deptBox.setValue("IT");

        TextField titleField = new TextField();

        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("Active", "Terminated");
        statusBox.setValue("Active");

        TextField dobField = new TextField();
        dobField.setPromptText("YYYY-MM-DD");

        ComboBox<String> genderBox = new ComboBox<>();
        genderBox.getItems().addAll("Male", "Female", "Other");
        genderBox.setValue("Male");

        ComboBox<String> payTypeBox = new ComboBox<>();
        payTypeBox.getItems().addAll("Hourly", "Salary");
        payTypeBox.setValue("Hourly");

        TextField emailField = new TextField();
        emailField.setPromptText("Auto-generated if blank");

        TextField addr1Field = new TextField();
        TextField addr2Field = new TextField();
        TextField cityField = new TextField();
        TextField stateField = new TextField("IN");
        TextField zipField = new TextField();

        // Populate Grid (4 columns: Label, Input, Label, Input)
        grid.add(new Label("Employee ID:"), 0, 0);
        grid.add(idField, 1, 0);
        grid.add(new Label("Status:"), 2, 0);
        grid.add(statusBox, 3, 0);

        grid.add(new Label("First Name*:"), 0, 1);
        grid.add(firstField, 1, 1);
        grid.add(new Label("Last Name*:"), 2, 1);
        grid.add(lastField, 3, 1);

        grid.add(new Label("Middle/Surname:"), 0, 2);
        grid.add(surnameField, 1, 2);
        grid.add(new Label("Gender:"), 2, 2);
        grid.add(genderBox, 3, 2);

        grid.add(new Label("Department*:"), 0, 3);
        grid.add(deptBox, 1, 3);
        grid.add(new Label("Job Title*:"), 2, 3);
        grid.add(titleField, 3, 3);

        grid.add(new Label("DOB (YYYY-MM-DD)*:"), 0, 4);
        grid.add(dobField, 1, 4);
        grid.add(new Label("Pay Type:"), 2, 4);
        grid.add(payTypeBox, 3, 4);

        grid.add(new Label("Company Email:"), 0, 5);
        grid.add(emailField, 1, 5);
        grid.add(new Label("Address Line 1*:"), 2, 5);
        grid.add(addr1Field, 3, 5);

        grid.add(new Label("Address Line 2:"), 0, 6);
        grid.add(addr2Field, 1, 6);
        grid.add(new Label("City*:"), 2, 6);
        grid.add(cityField, 3, 6);

        grid.add(new Label("State*:"), 0, 7);
        grid.add(stateField, 1, 7);
        grid.add(new Label("Zip Code*:"), 2, 7);
        grid.add(zipField, 3, 7);

        root.setCenter(grid);

        // Bottom controls and feedback
        VBox bottomBox = new VBox(10);
        Label feedbackLabel = new Label("Ready.");
        feedbackLabel.setTextFill(Color.web("#334155"));

        HBox actionButtons = new HBox(12);
        Button saveBtn = new Button("Save / Update Employee");
        saveBtn.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        Button deleteBtn = new Button("Delete Employee");
        deleteBtn.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white; -fx-font-weight: bold;");

        Button backBtn = new Button("Back to Dashboard");
        actionButtons.getChildren().addAll(saveBtn, deleteBtn, backBtn);

        bottomBox.getChildren().addAll(new Separator(), actionButtons, feedbackLabel);
        root.setBottom(bottomBox);

        // --- Event Handlers ---
        searchBtn.setOnAction(e ->
        {
            Employee emp = controller.findById(searchField.getText());
            if (emp != null)
            {
                idField.setText(emp.getEmployeeId());
                firstField.setText(emp.getFirstName());
                lastField.setText(emp.getLastName());
                surnameField.setText(emp.getSurname());
                deptBox.setValue(emp.getDepartment());
                titleField.setText(emp.getJobTitle());
                statusBox.setValue(emp.getStatus());
                dobField.setText(emp.getDob());
                genderBox.setValue(emp.getGender());
                payTypeBox.setValue(emp.getPayType());
                emailField.setText(emp.getCompanyEmail());
                addr1Field.setText(emp.getAddressLine1());
                addr2Field.setText(emp.getAddressLine2());
                cityField.setText(emp.getCity());
                stateField.setText(emp.getState());
                zipField.setText(emp.getZip());
                feedbackLabel.setTextFill(Color.web("#2563eb"));
                feedbackLabel.setText("Loaded record for " + emp.getFirstName() + " " + emp.getLastName());
            }
            else
            {
                feedbackLabel.setTextFill(Color.web("#dc2626"));
                feedbackLabel.setText("Employee ID not found.");
            }
        });

        clearBtn.setOnAction(e ->
        {
            idField.setText(controller.generateNextEmployeeId());
            firstField.clear();
            lastField.clear();
            surnameField.clear();
            titleField.clear();
            dobField.clear();
            emailField.clear();
            addr1Field.clear();
            addr2Field.clear();
            cityField.clear();
            zipField.clear();
            stateField.setText("IN");
            statusBox.setValue("Active");
            feedbackLabel.setTextFill(Color.web("#334155"));
            feedbackLabel.setText("Form cleared for new employee entry.");
        });

        saveBtn.setOnAction(e ->
        {
            String error = controller.validateEmployeeData(
                    firstField.getText(), lastField.getText(), deptBox.getValue(),
                    titleField.getText(), dobField.getText(), addr1Field.getText(),
                    cityField.getText(), stateField.getText(), zipField.getText());

            if (error != null)
            {
                feedbackLabel.setTextFill(Color.web("#dc2626"));
                feedbackLabel.setText(error);
                return;
            }

            String email = emailField.getText().trim().isEmpty()
                    ? controller.generateCompanyEmail(firstField.getText(), lastField.getText())
                    : emailField.getText().trim();
            emailField.setText(email);

            Employee existing = controller.findById(idField.getText());
            if (existing != null)
            {
                // Update existing record
                existing.setFirstName(firstField.getText().trim());
                existing.setLastName(lastField.getText().trim());
                existing.setSurname(surnameField.getText().trim());
                existing.setDepartment(deptBox.getValue());
                existing.setJobTitle(titleField.getText().trim());
                existing.setStatus(statusBox.getValue());
                existing.setDob(dobField.getText().trim());
                existing.setGender(genderBox.getValue());
                existing.setPayType(payTypeBox.getValue());
                existing.setCompanyEmail(email);
                existing.setAddressLine1(addr1Field.getText().trim());
                existing.setAddressLine2(addr2Field.getText().trim());
                existing.setCity(cityField.getText().trim());
                existing.setState(stateField.getText().trim());
                existing.setZip(zipField.getText().trim());

                DatabaseManager.saveOrUpdateEmployee(existing);

                feedbackLabel.setTextFill(Color.web("#16a34a"));
                feedbackLabel.setText("Updated employee " + existing.getEmployeeId() + " successfully!");
            }
            else
            {
                // Add new record
                String cleanDobPass = dobField.getText().trim().replace("-", "");
                Employee newEmp = new Employee(
                        idField.getText(),
                        firstField.getText().trim(),
                        lastField.getText().trim(),
                        surnameField.getText().trim(),
                        deptBox.getValue(),
                        titleField.getText().trim(),
                        statusBox.getValue(),
                        dobField.getText().trim(),
                        genderBox.getValue(),
                        payTypeBox.getValue(),
                        email,
                        addr1Field.getText().trim(),
                        addr2Field.getText().trim(),
                        cityField.getText().trim(),
                        stateField.getText().trim(),
                        zipField.getText().trim(),
                        LocalDate.now().toString(),
                        0.0,
                        "Single",
                        0,
                        SecurityUtil.hashPassword(cleanDobPass));
                controller.addEmployee(newEmp);
                feedbackLabel.setTextFill(Color.web("#16a34a"));
                feedbackLabel.setText("Added new employee " + newEmp.getEmployeeId() + " (" + email + ")!");
            }
        });

        deleteBtn.setOnAction(e ->
        {
            if (controller.deleteEmployee(idField.getText()))
            {
                feedbackLabel.setTextFill(Color.web("#16a34a"));
                feedbackLabel.setText("Deleted employee " + idField.getText() + ".");
                clearBtn.fire();
            }
            else
            {
                feedbackLabel.setTextFill(Color.web("#dc2626"));
                feedbackLabel.setText("Cannot delete: Employee ID not saved yet.");
            }
        });

        backBtn.setOnAction(e -> stage.setScene(new AdminDashboardView().createScene(stage)));

        return new Scene(root, 680, 480);
    }
}
