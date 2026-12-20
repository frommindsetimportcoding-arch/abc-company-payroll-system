package models;

public class HourlyPaymentStrategy implements PaymentStrategy
{
    @Override
    public double calculateGrossPay(Employee employee, TimeEntry entry)
    {
        double rate = employee.getBaseSalary();
        double regularHours = 0.0;
        double overtimeHours = 0.0;
        double[] hours = entry.getDailyHours();

        for (int day = 0; day < 7; day++)
        {
            double h = hours[day];
            if (day == 5)
            { // 5 = Saturday >> overtime hours.
                overtimeHours += h;
            }
            else if (h > 8.0)
            {
                regularHours += 8.0;
                overtimeHours += (h - 8.0);
            }
            else
            {
                regularHours += h;
            }
        }
        regularHours += entry.getPtoHours();
        return (regularHours * rate) + (overtimeHours * rate * 1.5);
    }
}
