# ABC Company Payroll System — User Guide

## System Requirements

- **Runtime Environment:** Java Development Kit (JDK) 25 LTS with JavaFX 25 SDK.
- **Database:** Embedded SQLite (`payroll.db`)
- **Launching the Application:** Run `App.java` via IDE or execute the compiled `.jar` package.

---

## Login Credentials

### Administrator Login

- **Admin ID:** `HR0001`
- **Authentication:** Passwords are validated against SHA-256 hashes stored in the database.

### Employee Login

- **Username:** Assigned company email address (e.g., `itsme@abccompany.com`).
- **Default Password:** Date of birth formatted as `YYYYMMDD`.

---

## Administrator Guide (`HR0001`)

### Managing Employee Demographics

1. Log in as Administrator and select **Manage Employee Demographics**.
2. Enter employee personal details (Name, DOB, Department, Job Title, Address, Status, and Pay Type).
3. **Validation Rule:** The system automatically verifies age using the employee's Date of Birth and blocks any record under 18.

### Configuring Salary and Benefits

1. Select **Manage Salary and Benefits** and search for an employee ID.
2. Choose **Hourly** or **Salary** compensation and enter the base rate.
3. Select Medical Coverage tier:
   - **Single Coverage:** `$50.00` pre-tax deduction per pay period.
   - **Family Coverage:** `$100.00` pre-tax deduction per pay period.
4. Enter the number of dependents to apply the **`$45.00` per-dependent** pre-tax stipend.

### Running Payroll and Generating Reports

1. Select **Run Payroll Processing** from the admin main menu.
2. Confirm batch execution—this **locks all active time cards** to prevent edits during processing.
3. Review calculated gross pay, pre-tax adjustments, tax withholdings, and net pay.
4. Click **Export HR Report** to generate the printable payroll summary and sign-off file.

---

## Employee Guide

### Weekly Time Card Entry

1. Log in with your company email and DOB, then select **Weekly Time Card Entry**.
2. **Hourly Employees:** Enter daily hours worked from Monday through Sunday.
3. **Salary Employees:** Standard Monday–Friday shifts auto-populate at `8.0` hours/day. Use the **PTO** field to log paid time off.

### Paycheck Estimator

1. Click **Calculate Estimated Paycheck** on the time clock screen.
2. View an itemized breakdown of gross pay, medical/dependent adjustments, Indiana state tax (`3.15%`), federal tax (`7.65%`), social security (`6.2%`), medicare (`1.45%`), and estimated net pay.
