package exception; // Places this custom exception in the exception package.

public class BankException extends RuntimeException { // Creates a common parent exception for bank-related errors.
    public BankException(String message) { // Defines a constructor that accepts an error message.
        super(message); // Passes the message to RuntimeException so Java can store it.
    } // Ends the constructor.
} // Ends the BankException class.
