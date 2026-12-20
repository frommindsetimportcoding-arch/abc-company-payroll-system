package models;

public class TimeEntry
{
    private String employeeId;
    private double[] dailyHours; // An array where 0 = Monday, 1 = Tuesday, etc.
    private double ptoHours;
    private boolean locked;

    public TimeEntry(String employeeId)
    {
        this.employeeId = employeeId;
        this.dailyHours = new double[7];
        this.ptoHours = 0.0;
        this.locked = false;
    }

    public String getEmployeeId()
    {
        return employeeId;
    }

    public double[] getDailyHours()
    {
        return dailyHours;
    }

    public void setDailyHours(double[] dailyHours)
    {
        this.dailyHours = dailyHours;
    }

    public double getPtoHours()
    {
        return ptoHours;
    }

    public void setPtoHours(double ptoHours)
    {
        this.ptoHours = ptoHours;
    }

    public boolean isLocked()
    {
        return locked;
    }

    public void setLocked(boolean locked)
    {
        this.locked = locked;
    }

    public double getTotalHours()
    {
        double sum = ptoHours;
        for (double h : dailyHours)
        {
            sum += h;
        }
        return sum;
    }
}
