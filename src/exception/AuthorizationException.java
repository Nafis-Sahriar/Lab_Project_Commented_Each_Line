package exception; // Places this custom exception in the exception package.

public class AuthorizationException extends BankException { // Creates a specific exception for role or permission problems.
    public AuthorizationException(String message) { // Defines a constructor that accepts an authorization error message.
        super(message); // Sends the message to the parent BankException class.
    } // Ends the constructor.
} // Ends the AuthorizationException class.
