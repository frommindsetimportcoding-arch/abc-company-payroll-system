package models;

public class SessionManager
{
    private static SessionManager instance;
    private Employee currentUser;
    private boolean isAdmin;

    private SessionManager()
    {
    }

    public static SessionManager getInstance()
    {
        if (instance == null)
        {
            instance = new SessionManager();
        }
        return instance;
    }

    public void loginAdmin()
    {
        this.currentUser = null;
        this.isAdmin = true;
    }

    public void loginEmployee(Employee employee)
    {
        this.currentUser = employee;
        this.isAdmin = false;
    }

    public void logout()
    {
        this.currentUser = null;
        this.isAdmin = false;
    }

    public Employee getCurrentUser()
    {
        return currentUser;
    }

    public boolean isAdmin()
    {
        return isAdmin;
    }
}
