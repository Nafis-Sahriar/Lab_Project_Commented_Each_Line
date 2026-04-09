package model.user; // Places this abstract model in the model.user package.

public abstract class User // Declares a base class that stores shared data for all users.
{ // Starts the User class body.
    private final String userId; // Stores the unique ID of the user.
    private final String username; // Stores the username used for login.
    private String password; // Stores the password for the user.
    private final String fullName; // Stores the full name of the user.
    private final Role role; // Stores the role of the user such as ADMIN or CUSTOMER.

    protected User(String userId, String username, String password, String fullName, Role role) // Creates a constructor for shared user fields.
    { // Starts the constructor body.
        this.userId = userId; // Saves the provided user ID into the field.
        this.username = username; // Saves the provided username into the field.
        this.password = password; // Saves the provided password into the field.
        this.fullName = fullName; // Saves the provided full name into the field.
        this.role = role; // Saves the provided role into the field.
    } // Ends the constructor.

    public String getUserId() // Declares a getter method for the user ID.
    { // Starts the getter body.
        return userId; // Returns the stored user ID.
    } // Ends the getter.

    public String getUsername() // Declares a getter method for the username.
    { // Starts the getter body.
        return username; // Returns the stored username.
    } // Ends the getter.

    public String getPassword() // Declares a getter method for the password.
    { // Starts the getter body.
        return password; // Returns the stored password.
    } // Ends the getter.

    public void setPassword(String password) // Declares a setter method to update the password.
    { // Starts the setter body.
        this.password = password; // Replaces the current password with the new one.
    } // Ends the setter.

    public String getFullName() // Declares a getter method for the full name.
    { // Starts the getter body.
        return fullName; // Returns the stored full name.
    } // Ends the getter.

    public Role getRole() // Declares a getter method for the role.
    { // Starts the getter body.
        return role; // Returns the stored role.
    } // Ends the getter.
} // Ends the User class.
