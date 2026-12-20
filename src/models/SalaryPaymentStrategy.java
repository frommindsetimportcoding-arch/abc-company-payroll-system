package models;

public class SalaryPaymentStrategy implements PaymentStrategy
{
    @Override
    public double calculateGrossPay(Employee employee, TimeEntry entry)
    {
        // Caclulates weekly pay for yearly salary.
        return employee.getBaseSalary() / 52.0;
    }
}
