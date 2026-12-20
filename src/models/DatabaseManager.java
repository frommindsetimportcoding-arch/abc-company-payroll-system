package models;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatabaseManager
{
    private static final String DB_URL = "jdbc:sqlite:payroll.db";

    public static Connection connect() throws SQLException
    {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDatabase()
    {
        String createEmployeesTable = """
                    CREATE TABLE IF NOT EXISTS employees (
                        employee_id TEXT PRIMARY KEY,
                        first_name TEXT NOT NULL,
                        last_name TEXT NOT NULL,
                        surname TEXT,
                        department TEXT NOT NULL,
                        job_title TEXT NOT NULL,
                        status TEXT NOT NULL,
                        dob TEXT NOT NULL,
                        gender TEXT,
                        company_email TEXT NOT NULL,
                        address_line1 TEXT,
                        address_line2 TEXT,
                        city TEXT,
                        state TEXT,
                        zip TEXT,
                        date_hired TEXT,
                        password_hash TEXT NOT NULL
                    );
                """;

        String createSalariesTable = """
                    CREATE TABLE IF NOT EXISTS salaries (
                        employee_id TEXT PRIMARY KEY,
                        pay_type TEXT NOT NULL,
                        base_salary REAL NOT NULL,
                        medical_coverage TEXT NOT NULL,
                        dependents_count INTEGER NOT NULL,
                        FOREIGN KEY (employee_id) REFERENCES employees(employee_id) ON DELETE CASCADE
                    );
                """;

        String createTimeEntriesTable = """
                    CREATE TABLE IF NOT EXISTS time_entries (
                        employee_id TEXT PRIMARY KEY,
                        mon REAL, tue REAL, wed REAL, thu REAL, fri REAL, sat REAL, sun REAL,
                        pto_hours REAL,
                        is_locked INTEGER,
                        FOREIGN KEY (employee_id) REFERENCES employees(employee_id) ON DELETE CASCADE
                    );
                """;

        try (Connection conn = connect(); Statement stmt = conn.createStatement())
        {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute(createEmployeesTable);
            stmt.execute(createSalariesTable);
            stmt.execute(createTimeEntriesTable);
        }
        catch (SQLException e)
        {
            System.err.println("Database init error: " + e.getMessage());
        }
    }

    public static boolean isDatabaseEmpty()
    {
        // SELECT COUNT(*) returns a row with count(*). rs.next() moves the cursor into
        // the first
        // row if exists. rs.getInt(1) grabs the integer residing in the row that was
        // output
        // by COUNT(*).
        String sql = "SELECT COUNT(*) FROM employees";
        try (Connection conn = connect();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql))
        {
            if (rs.next())
            {
                return rs.getInt(1) == 0;
            }
        }
        catch (SQLException e)
        {
            System.err.println("Count check error: " + e.getMessage());
        }
        return true;
    }

    public static void saveOrUpdateEmployee(Employee emp)
    { // utilizing upsert method combining insert and update sql statements.
      // on conflict checks for clashing PKs in a set.
      // if one exists, instead of creating a new row, we can update the old row with
      // the
      // recently excluded INSERT.
        String empSql = """
                    INSERT INTO employees (employee_id, first_name, last_name, surname, department, job_title,
                        status, dob, gender, company_email, address_line1, address_line2, city, state, zip, date_hired, password_hash)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    ON CONFLICT(employee_id) DO UPDATE SET
                        first_name=excluded.first_name, last_name=excluded.last_name, surname=excluded.surname,
                        department=excluded.department, job_title=excluded.job_title, status=excluded.status,
                        dob=excluded.dob, gender=excluded.gender, company_email=excluded.company_email,
                        address_line1=excluded.address_line1, address_line2=excluded.address_line2,
                        city=excluded.city, state=excluded.state, zip=excluded.zip;
                """;

        String salSql = """
                    INSERT INTO salaries (employee_id, pay_type, base_salary, medical_coverage, dependents_count)
                    VALUES (?, ?, ?, ?, ?)
                    ON CONFLICT(employee_id) DO UPDATE SET
                        pay_type=excluded.pay_type, base_salary=excluded.base_salary,
                        medical_coverage=excluded.medical_coverage, dependents_count=excluded.dependents_count;
                """;

        try (Connection conn = connect())
        {
            conn.setAutoCommit(false);
            try (PreparedStatement empStmt = conn.prepareStatement(empSql);
                    PreparedStatement salStmt = conn.prepareStatement(salSql))
            {

                empStmt.setString(1, emp.getEmployeeId());
                empStmt.setString(2, emp.getFirstName());
                empStmt.setString(3, emp.getLastName());
                empStmt.setString(4, emp.getSurname());
                empStmt.setString(5, emp.getDepartment());
                empStmt.setString(6, emp.getJobTitle());
                empStmt.setString(7, emp.getStatus());
                empStmt.setString(8, emp.getDob());
                empStmt.setString(9, emp.getGender());
                empStmt.setString(10, emp.getCompanyEmail());
                empStmt.setString(11, emp.getAddressLine1());
                empStmt.setString(12, emp.getAddressLine2());
                empStmt.setString(13, emp.getCity());
                empStmt.setString(14, emp.getState());
                empStmt.setString(15, emp.getZip());
                empStmt.setString(16, emp.getDateHired());
                empStmt.setString(17, emp.getPasswordHash());
                empStmt.executeUpdate();

                salStmt.setString(1, emp.getEmployeeId());
                salStmt.setString(2, emp.getPayType());
                salStmt.setDouble(3, emp.getBaseSalary());
                salStmt.setString(4, emp.getMedicalCoverage());
                salStmt.setInt(5, emp.getDependents());
                salStmt.executeUpdate();

                conn.commit();
            }
            catch (SQLException ex)
            {
                conn.rollback();
                throw ex;
            }
        }
        catch (SQLException e)
        {
            System.err.println("Save employee error: " + e.getMessage());
        }
    }

    public static void deleteEmployee(String empId)
    {
        try (Connection conn = connect(); Statement stmt = conn.createStatement())
        {
            stmt.execute("PRAGMA foreign_keys = ON;");
            try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM employees WHERE employee_id = ?"))
            {
                pstmt.setString(1, empId);
                pstmt.executeUpdate();
            }
        }
        catch (SQLException e)
        {
            System.err.println("Delete employee error: " + e.getMessage());
        }
    }

    public static void saveOrUpdateTimeEntry(TimeEntry entry)
    {
        String sql = """
                    INSERT INTO time_entries (employee_id, mon, tue, wed, thu, fri, sat, sun, pto_hours, is_locked)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    ON CONFLICT(employee_id) DO UPDATE SET
                        mon=excluded.mon, tue=excluded.tue, wed=excluded.wed, thu=excluded.thu,
                        fri=excluded.fri, sat=excluded.sat, sun=excluded.sun,
                        pto_hours=excluded.pto_hours, is_locked=excluded.is_locked;
                """;
        double[] h = entry.getDailyHours();
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setString(1, entry.getEmployeeId());
            for (int i = 0; i < 7; i++)
            {
                pstmt.setDouble(i + 2, h[i]);
            }
            pstmt.setDouble(9, entry.getPtoHours());
            pstmt.setInt(10, entry.isLocked() ? 1 : 0);
            pstmt.executeUpdate();
        }
        catch (SQLException e)
        {
            System.err.println("Save time entry error: " + e.getMessage());
        }
    }

    public static List<Employee> loadAllEmployees()
    {
        List<Employee> list = new ArrayList<>();
        String sql = """
                    SELECT e.*, s.pay_type, s.base_salary, s.medical_coverage, s.dependents_count
                    FROM employees e
                    JOIN salaries s ON e.employee_id = s.employee_id
                    ORDER BY e.employee_id;
                """;
        try (Connection conn = connect();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql))
        {
            while (rs.next())
            {
                list.add(new Employee(
                        rs.getString("employee_id"), rs.getString("first_name"), rs.getString("last_name"),
                        rs.getString("surname"), rs.getString("department"), rs.getString("job_title"),
                        rs.getString("status"), rs.getString("dob"), rs.getString("gender"),
                        rs.getString("pay_type"), rs.getString("company_email"),
                        rs.getString("address_line1"), rs.getString("address_line2"),
                        rs.getString("city"), rs.getString("state"), rs.getString("zip"),
                        rs.getString("date_hired"), rs.getDouble("base_salary"),
                        rs.getString("medical_coverage"), rs.getInt("dependents_count"),
                        rs.getString("password_hash")));
            }
        }
        catch (SQLException e)
        {
            System.err.println("Load employees error: " + e.getMessage());
        }
        return list;
    }

    public static Map<String, TimeEntry> loadAllTimeEntries()
    {
        Map<String, TimeEntry> map = new HashMap<>();
        String sql = "SELECT * FROM time_entries";
        try (Connection conn = connect();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql))
        {
            while (rs.next())
            {
                String id = rs.getString("employee_id");
                TimeEntry entry = new TimeEntry(id);
                entry.setDailyHours(new double[] {
                        rs.getDouble("mon"), rs.getDouble("tue"), rs.getDouble("wed"),
                        rs.getDouble("thu"), rs.getDouble("fri"), rs.getDouble("sat"), rs.getDouble("sun")
                });
                entry.setPtoHours(rs.getDouble("pto_hours"));
                entry.setLocked(rs.getInt("is_locked") == 1);
                map.put(id, entry);
            }
        }
        catch (SQLException e)
        {
            System.err.println("Load time entries error: " + e.getMessage());
        }
        return map;
    }
}