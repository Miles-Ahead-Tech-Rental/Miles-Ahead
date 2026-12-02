package Backend.SubClasses.User;

import Backend.Entity.User;
import Backend.Enumeration.UserRole;

public class Staff extends User {
    private String employeeId;
    private UserRole userRole;

    public Staff(String userId, String firstName, String lastName, String email, String username, String password, String employeeId)  {
        super(userId, firstName, lastName, email, username,  password);
        this.employeeId = employeeId;
        this.userRole = UserRole.STAFF;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    @Override public UserRole getRole() { return UserRole.STAFF; }
    public UserRole getUserRole() {
        return userRole;
    }

    public void setUserRole(UserRole userRole) {
        this.userRole = userRole;
    }

}
