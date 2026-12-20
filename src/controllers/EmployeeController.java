package controllers;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;
import java.util.List;
import models.DataStore;
import models.Employee;
import models.SecurityUtil;
import models.DatabaseManager;

public class EmployeeController
{

    public List<Employee> getAllEmployees()
    {
        return DataStore.getInstance().getEmployees();
    }

    // Linear search by employee id
    public Employee findById(String empId)
    {
        if (empId == null || empId.trim().isEmpty())
            return null;
        for (Employee emp : getAllEmployees())
        {
            if (emp.getEmployeeId().equalsIgnoreCase(empId.trim()))
            {
                return emp;
            }
        }
        return null;
    }

    // Auto-increment logic for employee id
    public String generateNextEmployeeId()
    {
        int maxNum = 0;
        for (Employee emp : getAllEmployees())
        {
            String id = emp.getEmployeeId().toUpperCase().replace("EMP", "");
            try
            {
                int num = Integer.parseInt(id);
                if (num > maxNum)
                    maxNum = num;
            }
            catch (NumberFormatException ignored)
            {
            }
        }
        return String.format("EMP%04d", maxNum + 1);
    }

    // Input validation logic. All required fields and 18+ age.
    public String validateEmployeeData(String firstName, String lastName, String department,
            String jobTitle, String dobStr, String address1,
            String city, String state, String zip)
    {
        if (isBlank(firstName) || isBlank(lastName) || isBlank(department) ||
                isBlank(jobTitle) || isBlank(dobStr) || isBlank(address1) ||
                isBlank(city) || isBlank(state) || isBlank(zip))
        {
            return "All required fields must be filled out.";
        }

        // Using java LocalDate library to calculate age.
        try
        {
            LocalDate dob = LocalDate.parse(dobStr.trim());
            int age = Period.between(dob, LocalDate.now()).getYears();
            if (age < 18)
            {
                return "Employee must be at least 18 years old (Calculated age: " + age + ").";
            }
        }
        catch (DateTimeParseException e)
        {
            return "Invalid Date of Birth format. Please use YYYY-MM-DD (e.g., 1995-05-15).";
        }

        return null; // Null means all validations passed!
    }

    public void addEmployee(Employee newEmp)
    {
        getAllEmployees().add(newEmp);
        DatabaseManager.saveOrUpdateEmployee(newEmp);
    }

    public boolean deleteEmployee(String empId)
    {
        Employee target = findById(empId);
        if (target != null)
        {
            DatabaseManager.deleteEmployee(empId);
            return getAllEmployees().remove(target);
        }
        return false;
    }

    public String generateCompanyEmail(String firstName, String lastName)
    {
        String firstInitial = firstName.trim().substring(0, 1).toLowerCase();
        String cleanLast = lastName.trim().toLowerCase().replaceAll("\\s+", "");
        return firstInitial + cleanLast + "@abccompany.com";
    }

    private boolean isBlank(String val)
    {
        return val == null || val.trim().isEmpty();
    }
}
