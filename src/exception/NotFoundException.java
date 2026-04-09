package exception; // Places this custom exception in the exception package.

public class NotFoundException extends BankException { // Creates a specific exception for missing records like users or accounts.
    public NotFoundException(String message) { // Defines a constructor that accepts a not-found error message.
        super(message); // Sends the message to the parent BankException class.
    } // Ends the constructor.
} // Ends the NotFoundException class.
