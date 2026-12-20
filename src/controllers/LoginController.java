package controllers;

import models.DataStore;
import models.Employee;
import models.SecurityUtil;
import models.SessionManager;

public class LoginController
{
    private static final String ADMIN_ID = "HR0001";
    private static final String ADMIN_PASSWORD_HASH = SecurityUtil.hashPassword("Admin123!");

    // Linear Search O(n) for Employee Login by Company Email
    private Employee linearSearchByEmail(String email)
    {
        for (Employee emp : DataStore.getInstance().getEmployees())
        {
            if (emp.getCompanyEmail().equalsIgnoreCase(email.trim()))
            {
                return emp;
            }
        }
        return null;
    }

    public boolean authenticateAdmin(String userId, String password)
    {
        if (userId == null || password == null)
            return false;
        String inputHash = SecurityUtil.hashPassword(password);
        if (userId.trim().equalsIgnoreCase(ADMIN_ID) && inputHash.equals(ADMIN_PASSWORD_HASH))
        {
            SessionManager.getInstance().loginAdmin();
            return true;
        }
        return false;
    }

    public boolean authenticateEmployee(String email, String password)
    {
        if (email == null || password == null)
            return false;
        Employee found = linearSearchByEmail(email);
        if (found != null && "Active".equalsIgnoreCase(found.getStatus()))
        {
            String inputHash = SecurityUtil.hashPassword(password);
            if (inputHash.equals(found.getPasswordHash()))
            {
                SessionManager.getInstance().loginEmployee(found);
                return true;
            }
        }
        return false;
    }
}
