package controllers;

import models.*;

public class PayrollController
{

    public static class PayStub
    {
        public double regularHours;
        public double overtimeHours;
        public double regularPay;
        public double overtimePay;
        public double grossPay;
        public double medicalDeduction;
        public double dependentStipend;
        public double taxableIncome;
        public double stateTax;
        public double federalTax;
        public double socialSecurity;
        public double medicare;
        public double netPay;
    }

    public PayStub calculatePayStub(Employee emp, TimeEntry entry)
    {
        PayStub stub = new PayStub();

        boolean isSalary = "Salary".equalsIgnoreCase(emp.getPayType());

        // Select Strategy dynamically based on PayType
        PaymentStrategy strategy = "Salary".equalsIgnoreCase(emp.getPayType())
                ? new SalaryPaymentStrategy()
                : new HourlyPaymentStrategy();

        // First branch processes hourly paystub variable calculations. Second branch
        // processes salary.
        // Separating overtime and regular hours for a clearer pay stub and proof of
        // overtime calculations.
        if (!isSalary)
        {
            double[] hours = entry.getDailyHours();
            for (int day = 0; day < 7; day++)
            {
                double h = hours[day];
                if (day == 5)
                {
                    stub.overtimeHours += h;
                }
                else if (h > 8.0)
                {
                    stub.regularHours += 8.0;
                    stub.overtimeHours += (h - 8.0);
                }
                else
                {
                    stub.regularHours += h;
                }
            }
            stub.regularHours += entry.getPtoHours();
            stub.regularPay = stub.regularHours * emp.getBaseSalary();
            stub.overtimePay = stub.overtimeHours * emp.getBaseSalary() * 1.5;
        }
        else
        {
            stub.regularHours = entry.getTotalHours();
            stub.overtimeHours = 0.0;
            stub.regularPay = emp.getBaseSalary() / 52.0;
            stub.overtimePay = 0.0;
        }

        stub.grossPay = strategy.calculateGrossPay(emp, entry);
        stub.medicalDeduction = "Family".equalsIgnoreCase(emp.getMedicalCoverage()) ? 100.0 : 50.0;
        stub.dependentStipend = emp.getDependents() * 45.0;

        // Pre-tax adjustment before calculating taxes
        stub.taxableIncome = Math.max(0.0, stub.grossPay - stub.medicalDeduction + stub.dependentStipend);

        stub.stateTax = stub.taxableIncome * 0.0315; // 3.15% Indiana State Tax
        stub.federalTax = stub.taxableIncome * 0.0765; // 7.65% Federal Tax
        stub.socialSecurity = stub.taxableIncome * 0.062; // 6.20% Social Security
        stub.medicare = stub.taxableIncome * 0.0145; // 1.45% Medicare

        double totalTaxes = stub.stateTax + stub.federalTax + stub.socialSecurity + stub.medicare;
        stub.netPay = stub.taxableIncome - totalTaxes;

        return stub;
    }

    public String validateHours(double[] dailyHours, double ptoHours)
    {
        for (double h : dailyHours)
        {
            if (h < 0.0 || h > 24.0)
            {
                return "Daily hours must be between 0.0 and 24.0.";
            }
        }
        if (ptoHours < 0.0 || ptoHours > 40.0)
        {
            return "PTO hours must be between 0.0 and 40.0.";
        }
        return null;
    }
}
