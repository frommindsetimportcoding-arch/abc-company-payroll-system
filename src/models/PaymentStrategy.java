package models;

public interface PaymentStrategy
{
    double calculateGrossPay(Employee employee, TimeEntry entry);
}
