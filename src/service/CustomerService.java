package service; // Places this service class in the service package.

import exception.NotFoundException; // Imports the custom exception used when a customer is missing.
import model.user.Customer; // Imports the Customer model for customer operations.
import repository.UserRepository; // Imports the repository that stores users.

public class CustomerService { // Declares a service class for customer-related operations.
    private final UserRepository userRepository; // Stores the repository used for customer data.

    public CustomerService(UserRepository userRepository) { // Declares a constructor that accepts the user repository.
        this.userRepository = userRepository; // Saves the user repository into the field.
    } // Ends the constructor.

    public Customer getCustomerByUserId(String userId) { // Declares a method that loads a customer by user ID.
        return userRepository.findCustomerById(userId) // Searches the user repository for the matching customer.
            .orElseThrow(() -> new NotFoundException("Customer not found.")); // Throws an error when the customer does not exist.
    } // Ends the getCustomerByUserId method.

    public void saveCustomer(Customer customer) { // Declares a method that saves customer data.
        userRepository.save(customer); // Delegates the save operation to the user repository.
    } // Ends the saveCustomer method.
} // Ends the CustomerService class.
