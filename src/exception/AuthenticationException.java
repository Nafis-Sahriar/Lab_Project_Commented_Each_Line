package exception; // Places this custom exception in the exception package.

public class AuthenticationException extends BankException { // Creates a specific exception for login and authentication failures.
    public AuthenticationException(String message) { // Defines a constructor that accepts an authentication error message.
        super(message); // Sends the message to the parent BankException class.
    } // Ends the constructor.
} // Ends the AuthenticationException class.
