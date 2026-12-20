package controllers;

import models.DataStore;
import models.DatabaseManager;
import models.Employee;

public class SalaryController
{

    public Employee findById(String empId)
    {
        if (empId == null || empId.trim().isEmpty())
            return null;
        for (Employee emp : DataStore.getInstance().getEmployees())
        {
            if (emp.getEmployeeId().equalsIgnoreCase(empId.trim()))
            {
                return emp;
            }
        }
        return null;
    }

    public String updateCompensation(Employee emp, String payType, String basePayStr,
            String medicalTier, String dependentsStr)
    {
        if (emp == null)
        {
            return "Please search and load an employee.";
        }

        double basePay;
        int dependents;

        try
        {
            basePay = Double.parseDouble(basePayStr.trim());
            if (basePay < 0)
            {
                return "Base compensation cannot be negative.";
            }
        }
        catch (NumberFormatException e)
        {
            return "Invalid base compensation. Enter a valid number (e.g., 30.00 or 65000).";
        }

        try
        {
            dependents = Integer.parseInt(dependentsStr.trim());
            if (dependents < 0)
            {
                return "Dependents count cannot be negative.";
            }
        }
        catch (NumberFormatException e)
        {
            return "Please enter a whole number for number of dependents.";
        }

        emp.setPayType(payType);
        emp.setBaseSalary(basePay);
        emp.setMedicalCoverage(medicalTier);
        emp.setDependents(dependents);

        DatabaseManager.saveOrUpdateEmployee(emp);

        return null; // Null means update succeeded!
    }
}
