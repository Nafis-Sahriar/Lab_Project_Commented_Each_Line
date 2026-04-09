package model.user; // Places this class in the model.user package.

public class Admin extends User // Declares the Admin class as a child of User.
{ // Starts the Admin class body.
    public Admin(String userId, String username, String password, String fullName) // Creates an admin object with the required user information.
    { // Starts the constructor body.
        super(userId, username, password, fullName, Role.ADMIN); // Calls the parent constructor and fixes the role as ADMIN.
    } // Ends the constructor.
} // Ends the Admin class.
