package views;

import controllers.PayrollController;
import controllers.PayrollController.PayStub;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import models.DataStore;
import models.DatabaseManager;
import models.Employee;
import models.TimeEntry;

public class PayrollBatchView
{
    private final PayrollController payrollController = new PayrollController();
    private String lastGeneratedReport = "";

    public Scene createScene(Stage stage)
    {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f4f6f9;");

        // Top Header
        VBox topBox = new VBox(8);
        Label title = new Label("Batch Payroll Processing");
        title.setFont(Font.font("System", FontWeight.BOLD, 18));
        title.setTextFill(Color.web("#1e293b"));

        Label subtitle = new Label("Processes all active employees, locks time cards, and generates batch report.");
        subtitle.setTextFill(Color.web("#64748b"));

        topBox.getChildren().addAll(title, subtitle, new Separator());
        root.setTop(topBox);

        // Center TextArea previews report.
        TextArea reportArea = new TextArea();
        reportArea.setEditable(false);
        reportArea.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 12px;");
        reportArea.setText("Click 'Run Batch Payroll' to process the current pay period.");
        BorderPane.setMargin(reportArea, new Insets(15, 0, 15, 0));
        root.setCenter(reportArea);

        // Bottom action buttons :: Run Batch Payroll, Export report, unlock time cards.
        VBox bottomBox = new VBox(10);
        Label feedbackLabel = new Label("Ready.");
        feedbackLabel.setTextFill(Color.web("#334155"));

        HBox buttons = new HBox(12);
        Button runBtn = new Button("Run Batch Payroll");
        runBtn.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        Button exportBtn = new Button("Export Payroll Report");
        exportBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        exportBtn.setDisable(true);

        Button unlockBtn = new Button("Unlock Time Cards");
        Button backBtn = new Button("Back to Dashboard");

        buttons.getChildren().addAll(runBtn, exportBtn, unlockBtn, backBtn);
        bottomBox.getChildren().addAll(new Separator(), buttons, feedbackLabel);
        root.setBottom(bottomBox);

        // --- Event Handlers ---
        runBtn.setOnAction(e ->
        {
            StringBuilder sb = new StringBuilder();
            sb.append("================================================================================\n");
            sb.append("               ABC COMPANY - OFFICIAL PAYROLL BATCH REPORT\n");
            sb.append("               Run Date: ").append(LocalDate.now()).append(" | Approved By: HR0001\n");
            sb.append("================================================================================\n");
            sb.append(String.format("%-8s %-18s %-8s %10s %10s %10s %10s\n",
                    "ID", "Employee Name", "Type", "Gross", "PreTaxAdj", "Taxes", "Net Pay"));
            sb.append("--------------------------------------------------------------------------------\n");

            double totalGross = 0.0;
            double totalNet = 0.0;
            int processedCount = 0;

            for (Employee emp : DataStore.getInstance().getEmployees())
            {
                // Skip employees that are no longer in active state.
                if (!"Active".equalsIgnoreCase(emp.getStatus()))
                {
                    continue;
                }

                TimeEntry entry = DataStore.getInstance().getOrCreateTimeEntry(emp);
                entry.setLocked(true); // Lock time card so employee cannot edit after payroll runs

                DatabaseManager.saveOrUpdateTimeEntry(entry);

                PayStub stub = payrollController.calculatePayStub(emp, entry);
                double preTaxNetAdj = stub.dependentStipend - stub.medicalDeduction;
                double totalTaxes = stub.stateTax + stub.federalTax + stub.socialSecurity + stub.medicare;

                totalGross += stub.grossPay;
                totalNet += stub.netPay;
                processedCount++;

                String fullName = emp.getFirstName() + " " + emp.getLastName();
                sb.append(String.format("%-8s %-18s %-8s $%9.2f $%9.2f $%9.2f $%9.2f\n",
                        emp.getEmployeeId(), fullName, emp.getPayType(),
                        stub.grossPay, preTaxNetAdj, totalTaxes, stub.netPay));
            }

            sb.append("--------------------------------------------------------------------------------\n");
            sb.append(String.format("Active Employees Processed: %d\n", processedCount));
            sb.append(String.format("Total Company Gross Payroll: $%.2f\n", totalGross));
            sb.append(String.format("Total Company Net Payroll:   $%.2f\n", totalNet));
            sb.append("================================================================================\n");
            sb.append("HR Signature: ___________________________   Date: _______________\n");

            lastGeneratedReport = sb.toString();
            reportArea.setText(lastGeneratedReport);
            exportBtn.setDisable(false);

            feedbackLabel.setTextFill(Color.web("#16a34a"));
            feedbackLabel.setText("Batch complete - Processed: " + processedCount);
        });

        exportBtn.setOnAction(e ->
        {
            String fileName = "payroll_report_" + LocalDate.now() + ".txt";
            try (PrintWriter out = new PrintWriter(new FileWriter(fileName)))
            {
                out.print(lastGeneratedReport);
                feedbackLabel.setTextFill(Color.web("#2563eb"));
                feedbackLabel.setText("Export successful: " + fileName);
            }
            catch (IOException ex)
            {
                feedbackLabel.setTextFill(Color.web("#dc2626"));
                feedbackLabel.setText("Error writing report file: " + ex.getMessage());
            }
        });

        unlockBtn.setOnAction(e ->
        {
            for (TimeEntry entry : DataStore.getInstance().getAllTimeEntries().values())
            {
                entry.setLocked(false);
                DatabaseManager.saveOrUpdateTimeEntry(entry);
            }
            feedbackLabel.setTextFill(Color.web("#334155"));
            feedbackLabel.setText("Employees can now submit hours for the new week.");
        });

        backBtn.setOnAction(e -> stage.setScene(new AdminDashboardView().createScene(stage)));

        return new Scene(root, 720, 480);
    }
}
