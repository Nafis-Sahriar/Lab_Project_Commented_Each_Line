package model.user; // Places this class in the model.user package.

public class Customer extends User // Declares the Customer class as a child of User.
{ // Starts the Customer class body.
    private String phone; // Stores the phone number of the customer.
    private String address; // Stores the address of the customer.

    public Customer(String userId, String username, String password, String fullName, String phone, String address) // Creates a customer object with login and profile data.
    { // Starts the constructor body.
        super(userId, username, password, fullName, Role.CUSTOMER); // Calls the parent constructor and fixes the role as CUSTOMER.
        this.phone = phone; // Saves the provided phone number into the field.
        this.address = address; // Saves the provided address into the field.
    } // Ends the constructor.

    public String getPhone() // Declares a getter method for the phone number.
    { // Starts the getter body.
        return phone; // Returns the stored phone number.
    } // Ends the getter.

    public void setPhone(String phone) // Declares a setter method for the phone number.
    { // Starts the setter body.
        this.phone = phone; // Replaces the current phone number with the new one.
    } // Ends the setter.

    public String getAddress() // Declares a getter method for the address.
    { // Starts the getter body.
        return address; // Returns the stored address.
    } // Ends the getter.

    public void setAddress(String address) // Declares a setter method for the address.
    { // Starts the setter body.
        this.address = address; // Replaces the current address with the new one.
    } // Ends the setter.
} // Ends the Customer class.
