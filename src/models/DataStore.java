package models;

import java.util.List;
import java.util.Map;

public class DataStore
{
    private static DataStore instance;
    private final List<Employee> employees;
    private final Map<String, TimeEntry> timeEntries;

    private DataStore()
    {
        DatabaseManager.initializeDatabase();
        if (DatabaseManager.isDatabaseEmpty())
        {
            seedAll12Employees();
        }
        employees = DatabaseManager.loadAllEmployees();
        timeEntries = DatabaseManager.loadAllTimeEntries();
    }

    // This is a singleton object

    public static DataStore getInstance()
    {
        if (instance == null)
        {
            instance = new DataStore();
        }
        return instance;
    }

    public List<Employee> getEmployees()
    {
        return employees;
    }

    public TimeEntry getOrCreateTimeEntry(Employee emp)
    {
        return timeEntries.computeIfAbsent(emp.getEmployeeId(), id ->
        {
            TimeEntry entry = new TimeEntry(id);
            // Salary employees default to 8 hours, Monday through Friday.
            if ("Salary".equalsIgnoreCase(emp.getPayType()))
            {
                entry.setDailyHours(new double[] { 8.0, 8.0, 8.0, 8.0, 8.0, 0.0, 0.0 });
            }
            DatabaseManager.saveOrUpdateTimeEntry(entry);
            return entry;
        });
    }

    public Map<String, TimeEntry> getAllTimeEntries()
    {
        return timeEntries;
    }

    private void seedAll12Employees()
    {
        Employee[] initial12 = {
                new Employee("EMP0001", "Amanda", "Wilson", "Grace", "Marketing", "Media Specialist", "Active",
                        "1998-05-19", "Female", "Salary", "awilson@abccompany.com", "902 Birch Blvd", "Suite 4",
                        "Bloomington", "IN", "47401", "2024-02-15", 55000.00, "Single", 0,
                        SecurityUtil.hashPassword("19980519")),
                new Employee("EMP0002", "Rebecca", "Smith", "Ann", "HR", "HR Generalist", "Active", "1988-11-23",
                        "Female", "Salary", "jsmith@abccompany.com", "554 Oak Ridge Ln", "", "Greenwood", "IN", "46142",
                        "2020-01-10", 62000.00, "Family", 2, SecurityUtil.hashPassword("19881123")),
                new Employee("EMP0003", "Robert", "Johnson", "Ray", "Finance", "Accountant", "Active", "1975-08-05",
                        "Male", "Salary", "rjohnson@abccompany.com", "789 Pine Rd", "", "Carmel", "IN", "46032",
                        "2018-11-01", 75000.00, "Single", 1, SecurityUtil.hashPassword("19750805")),
                new Employee("EMP0004", "Emily", "Davis", "Mae", "Operations", "Warehouse Supervisor", "Active",
                        "1993-01-30", "Female", "Hourly", "edavis@abccompany.com", "321 Maple St", "", "Fishers", "IN",
                        "46038", "2022-04-18", 24.50, "Family", 3, SecurityUtil.hashPassword("19930130")),
                new Employee("EMP0005", "Michael", "Brown", "Allen", "Operations", "Logistics Clerk", "Active",
                        "1995-07-14", "Male", "Hourly", "mbrown@abccompany.com", "654 Cedar Ct", "", "Noblesville",
                        "IN", "46060", "2023-09-01", 19.00, "Single", 0, SecurityUtil.hashPassword("19950714")),
                new Employee("EMP0006", "John", "Davis", "Lee", "IT", "Software Engineer", "Active", "1990-04-12",
                        "Male", "Salary", "jdoe@abccompany.com", "101 Alpine Way", "Apt 2B", "Indianapolis", "IN",
                        "46201", "2021-06-15", 85000.00, "Single", 0, SecurityUtil.hashPassword("19900412")),
                new Employee("EMP0007", "David", "Martinez", "Cruz", "IT", "Helpdesk Technician", "Active",
                        "2001-10-03", "Male", "Hourly", "dmartinez@abccompany.com", "112 Walnut Dr", "", "Lafayette",
                        "IN", "47905", "2024-07-22", 21.00, "Single", 1, SecurityUtil.hashPassword("20011003")),
                new Employee("EMP0008", "Sarah", "Miller", "Lynn", "HR", "Recruiting Coordinator", "Active",
                        "1992-03-27", "Female", "Hourly", "smiller@abccompany.com", "445 Spruce Ave", "", "Kokomo",
                        "IN", "46901", "2022-11-05", 22.00, "Family", 2, SecurityUtil.hashPassword("19920327")),
                new Employee("EMP0009", "James", "Taylor", "Dean", "Operations", "Machinist", "Active", "1982-12-11",
                        "Male", "Hourly", "jtaylor@abccompany.com", "887 Cherry Ln", "", "Muncie", "IN", "47304",
                        "2015-05-20", 26.00, "Family", 4, SecurityUtil.hashPassword("19821211")),
                new Employee("EMP0010", "Jessica", "Anderson", "Rose", "Sales", "Account Executive", "Active",
                        "1996-09-08", "Female", "Salary", "janderson@abccompany.com", "223 Poplar Rd", "",
                        "Terre Haute", "IN", "47802", "2023-01-15", 50000.00, "Single", 0,
                        SecurityUtil.hashPassword("19960908")),
                new Employee("EMP0011", "William", "Thomas", "Paul", "Operations", "Delivery Driver", "Active",
                        "1989-02-14", "Male", "Hourly", "wthomas@abccompany.com", "509 Willow Way", "", "Evansville",
                        "IN", "47711", "2019-08-30", 18.50, "Family", 1, SecurityUtil.hashPassword("19890214")),
                new Employee("EMP0012", "Elizabeth", "Jackson", "Claire", "Finance", "Payroll Clerk", "Terminated",
                        "1978-06-21", "Female", "Salary", "ejackson@abccompany.com", "671 Elm St", "", "South Bend",
                        "IN", "46601", "2017-03-12", 48000.00, "Single", 2, SecurityUtil.hashPassword("19780621"))
        };
        for (Employee emp : initial12)
        {
            DatabaseManager.saveOrUpdateEmployee(emp);
        }
    }
}
