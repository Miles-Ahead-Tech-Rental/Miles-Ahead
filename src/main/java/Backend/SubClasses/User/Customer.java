package Backend.SubClasses.User;

import Backend.Entity.User;
import Backend.Enumeration.ReservationStatus;
import Backend.Enumeration.UserRole;

public class Customer extends User {
    private String address;
    private UserRole userRole;
    private ReservationStatus reservationStatus;

    public Customer(String userId, String firstName, String lastName, String email, String username, String password, String address)  {
        super(userId, firstName, lastName, email, username,  password);
        this.address = address;
        this.userRole = UserRole.CUSTOMER;
        this.reservationStatus = ReservationStatus.NONE;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @Override public UserRole getRole() { return UserRole.CUSTOMER; }
    public UserRole getUserRole() {
        return userRole;
    }

    public void setUserRole(UserRole userRole) {
        this.userRole = userRole;
    }

    public ReservationStatus getReservationStatus() {
        return reservationStatus;
    }

    public void setReservationStatus(ReservationStatus reservationStatus) {
        this.reservationStatus = reservationStatus;
    }
}
