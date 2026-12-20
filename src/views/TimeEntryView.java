package views;

import controllers.PayrollController;
import controllers.PayrollController.PayStub;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import models.DataStore;
import models.Employee;
import models.SessionManager;
import models.TimeEntry;
import models.DatabaseManager;

public class TimeEntryView
{
    private final PayrollController payrollController = new PayrollController();

    public Scene createScene(Stage stage)
    {
        Employee user = SessionManager.getInstance().getCurrentUser();
        TimeEntry entry = DataStore.getInstance().getOrCreateTimeEntry(user);
        boolean isSalary = "Salary".equalsIgnoreCase(user.getPayType());

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f4f6f9;");

        // Top Header
        VBox topBox = new VBox(8);
        Label title = new Label("Weekly Time Card and Paycheck Estimator");
        title.setFont(Font.font("System", FontWeight.BOLD, 18));
        title.setTextFill(Color.web("#1e293b"));

        Label infoLabel = new Label("Employee: " + user.getFirstName() + " " + user.getLastName()
                + " (" + user.getEmployeeId() + ") | Pay Type: " + user.getPayType());
        infoLabel.setTextFill(Color.web("#2563eb"));

        topBox.getChildren().addAll(title, infoLabel, new Separator());
        root.setTop(topBox);

        // Weekly timecard with paycheck preview
        VBox centerBox = new VBox(15);
        centerBox.setPadding(new Insets(15, 0, 15, 0));

        String[] dayNames = { "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun" };
        TextField[] dayFields = new TextField[7];
        GridPane daysGrid = new GridPane();
        daysGrid.setHgap(10);
        daysGrid.setVgap(6);

        double[] savedHours = entry.getDailyHours();
        for (int i = 0; i < 7; i++)
        {
            Label dayLbl = new Label(dayNames[i]);
            dayLbl.setFont(Font.font("System", FontWeight.BOLD, 12));
            TextField tf = new TextField(String.format("%.1f", savedHours[i]));
            tf.setPrefWidth(62);

            // Lock daily hours if employee is salaray or if Admin locked time cards
            if (isSalary || entry.isLocked())
            {
                tf.setEditable(false);
                tf.setStyle("-fx-background-color: #e2e8f0;");
            }
            // Builds row, col grid layout.
            dayFields[i] = tf;
            daysGrid.add(dayLbl, i, 0);
            daysGrid.add(tf, i, 1);
        }

        // PTO input
        Label ptoLbl = new Label("PTO Hrs");
        ptoLbl.setFont(Font.font("System", FontWeight.BOLD, 12));
        TextField ptoField = new TextField(String.format("%.1f", entry.getPtoHours()));
        ptoField.setPrefWidth(65);
        if (entry.isLocked())
        {
            ptoField.setEditable(false);
            ptoField.setStyle("-fx-background-color: #e2e8f0;");
        }
        // PTO label gets added at the end of the timecard.
        daysGrid.add(ptoLbl, 7, 0);
        daysGrid.add(ptoField, 7, 1);

        Label ruleHint = new Label(isSalary
                ? "Salaried employees default to 8.0 hrs Mon-Fri. Enter any PTO hours above."
                : "Daily hours over 8.0 and all Saturday hours calculate at 1.5x.");
        ruleHint.setTextFill(Color.web("#64748b"));

        // Paystub break down
        TextArea stubArea = new TextArea();
        stubArea.setEditable(false);
        stubArea.setPrefRowCount(10);
        stubArea.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 12px;");
        stubArea.setText("Click 'Calculate and Save Time Card' to preview your itemized paycheck.");

        centerBox.getChildren().addAll(daysGrid, ruleHint, stubArea);
        root.setCenter(centerBox);

        // Bottom buttons and status
        VBox bottomBox = new VBox(10);
        Label feedbackLabel = new Label(entry.isLocked()
                ? "LOCKED: Payroll has been processed for this period."
                : "Ready.");
        feedbackLabel.setTextFill(entry.isLocked() ? Color.web("#dc2626") : Color.web("#334155"));

        HBox buttons = new HBox(12);
        Button calcSaveBtn = new Button("Save Time Card");
        calcSaveBtn.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");
        calcSaveBtn.setDisable(entry.isLocked());

        Button backBtn = new Button("Back to Portal");
        buttons.getChildren().addAll(calcSaveBtn, backBtn);

        bottomBox.getChildren().addAll(new Separator(), buttons, feedbackLabel);
        root.setBottom(bottomBox);

        calcSaveBtn.setOnAction(e ->
        {
            try
            {
                double[] parsedDays = new double[7];
                for (int i = 0; i < 7; i++)
                {
                    parsedDays[i] = Double.parseDouble(dayFields[i].getText().trim());
                }
                double parsedPto = Double.parseDouble(ptoField.getText().trim());

                String err = payrollController.validateHours(parsedDays, parsedPto);
                if (err != null)
                {
                    feedbackLabel.setTextFill(Color.web("#dc2626"));
                    feedbackLabel.setText(err);
                    return;
                }

                entry.setDailyHours(parsedDays);
                entry.setPtoHours(parsedPto);

                DatabaseManager.saveOrUpdateTimeEntry(entry);

                PayStub stub = payrollController.calculatePayStub(user, entry);
                stubArea.setText(String.format(
                        "================ ESTIMATED PAY STUB ================\n" +
                                "Regular Hours:        %6.1f hrs  ($%8.2f)\n" +
                                "Overtime Hours (1.5x):%6.1f hrs  ($%8.2f)\n" +
                                "Gross Pay:           $%8.2f\n" +
                                "Medical (%-6s):    -$%8.2f\n" +
                                "Dependent Stipend:   +$%8.2f  (%d dependents)\n" +
                                "Taxable Income:      $%8.2f\n" +
                                "----------------------------------------------------\n" +
                                "State Tax (3.15%%):   -$%8.2f\n" +
                                "Federal Tax (7.65%%): -$%8.2f\n" +
                                "Social Sec (6.20%%):  -$%8.2f\n" +
                                "Medicare (1.45%%):    -$%8.2f\n" +
                                "====================================================\n" +
                                "ESTIMATED NET PAY:   $%8.2f",
                        stub.regularHours, stub.regularPay,
                        stub.overtimeHours, stub.overtimePay,
                        stub.grossPay,
                        user.getMedicalCoverage(), stub.medicalDeduction,
                        stub.dependentStipend, user.getDependents(),
                        stub.taxableIncome, stub.stateTax, stub.federalTax,
                        stub.socialSecurity, stub.medicare, stub.netPay));

                feedbackLabel.setTextFill(Color.web("#16a34a"));
                feedbackLabel.setText("Time card saved.");
            }
            catch (NumberFormatException ex)
            {
                feedbackLabel.setTextFill(Color.web("#dc2626"));
                feedbackLabel.setText("Please use numerical values to input hours (e.g. 0.0, 8.0, 6.5...");
            }
        });

        backBtn.setOnAction(e -> stage.setScene(new EmployeeDashboardView().createScene(stage)));

        return new Scene(root, 620, 490);
    }
}
