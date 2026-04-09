package exception; // Places this custom exception in the exception package.

public class InsufficientBalanceException extends BankException { // Creates a specific exception for balance-related failures.
    public InsufficientBalanceException(String message) { // Defines a constructor that accepts a balance error message.
        super(message); // Sends the message to the parent BankException class.
    } // Ends the constructor.
} // Ends the InsufficientBalanceException class.
