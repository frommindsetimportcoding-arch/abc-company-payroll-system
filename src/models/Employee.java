package models;

public class Employee
{
    private String employeeId;
    private String firstName;
    private String lastName;
    private String surname;
    private String department;
    private String jobTitle;
    private String status;
    private String dob; // Format: YYYY-MM-DD
    private String gender;
    private String payType; // Salary or hourly
    private String companyEmail;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String zip;
    private String dateHired;
    private double baseSalary;
    private String medicalCoverage; // Single or family
    private int dependents;
    private String passwordHash;

    public Employee(String employeeId, String firstName, String lastName, String surname,
            String department, String jobTitle, String status, String dob,
            String gender, String payType, String companyEmail,
            String addressLine1, String addressLine2, String city, String state,
            String zip, String dateHired, double baseSalary,
            String medicalCoverage, int dependents, String passwordHash)
    {
        this.employeeId = employeeId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.surname = surname;
        this.department = department;
        this.jobTitle = jobTitle;
        this.status = status;
        this.dob = dob;
        this.gender = gender;
        this.payType = payType;
        this.companyEmail = companyEmail;
        this.addressLine1 = addressLine1;
        this.addressLine2 = addressLine2;
        this.city = city;
        this.state = state;
        this.zip = zip;
        this.dateHired = dateHired;
        this.baseSalary = baseSalary;
        this.medicalCoverage = medicalCoverage;
        this.dependents = dependents;
        this.passwordHash = passwordHash;
    }

    // Converts date format into a number string (e.g. 1991-12-20 >> "19911220") for
    // default employee login

    public String getDefaultPassword()
    {
        return dob != null ? dob.replace("-", "") : "";
    }

    // Getters and Setters

    public String getEmployeeId()
    {
        return employeeId;
    }

    public void setEmployeeId(String employeeId)
    {
        this.employeeId = employeeId;
    }

    public String getFirstName()
    {
        return firstName;
    }

    public void setFirstName(String firstName)
    {
        this.firstName = firstName;
    }

    public String getLastName()
    {
        return lastName;
    }

    public void setLastName(String lastName)
    {
        this.lastName = lastName;
    }

    public String getSurname()
    {
        return surname;
    }

    public void setSurname(String surname)
    {
        this.surname = surname;
    }

    public String getDepartment()
    {
        return department;
    }

    public void setDepartment(String department)
    {
        this.department = department;
    }

    public String getJobTitle()
    {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle)
    {
        this.jobTitle = jobTitle;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getDob()
    {
        return dob;
    }

    public void setDob(String dob)
    {
        this.dob = dob;
    }

    public String getGender()
    {
        return gender;
    }

    public void setGender(String gender)
    {
        this.gender = gender;
    }

    public String getPayType()
    {
        return payType;
    }

    public void setPayType(String payType)
    {
        this.payType = payType;
    }

    public String getCompanyEmail()
    {
        return companyEmail;
    }

    public void setCompanyEmail(String companyEmail)
    {
        this.companyEmail = companyEmail;
    }

    public String getAddressLine1()
    {
        return addressLine1;
    }

    public void setAddressLine1(String addressLine1)
    {
        this.addressLine1 = addressLine1;
    }

    public String getAddressLine2()
    {
        return addressLine2;
    }

    public void setAddressLine2(String addressLine2)
    {
        this.addressLine2 = addressLine2;
    }

    public String getCity()
    {
        return city;
    }

    public void setCity(String city)
    {
        this.city = city;
    }

    public String getState()
    {
        return state;
    }

    public void setState(String state)
    {
        this.state = state;
    }

    public String getZip()
    {
        return zip;
    }

    public void setZip(String zip)
    {
        this.zip = zip;
    }

    public String getDateHired()
    {
        return dateHired;
    }

    public void setDateHired(String dateHired)
    {
        this.dateHired = dateHired;
    }

    public double getBaseSalary()
    {
        return baseSalary;
    }

    public void setBaseSalary(double baseSalary)
    {
        this.baseSalary = baseSalary;
    }

    public String getMedicalCoverage()
    {
        return medicalCoverage;
    }

    public void setMedicalCoverage(String medicalCoverage)
    {
        this.medicalCoverage = medicalCoverage;
    }

    public int getDependents()
    {
        return dependents;
    }

    public void setDependents(int dependents)
    {
        this.dependents = dependents;
    }

    public String getPasswordHash()
    {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash)
    {
        this.passwordHash = passwordHash;
    }
}
