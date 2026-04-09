package util; // Places this helper class in the util package.

import java.util.UUID; // Imports UUID so unique random identifiers can be generated.

public final class IdGenerator { // Declares a utility class for creating IDs.
    private IdGenerator() { // Creates a private constructor to stop anyone from making IdGenerator objects.
    } // Ends the private constructor.

    public static String generateUserId() { // Declares a helper method that creates a user ID.
        return "USR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(); // Builds a user ID prefix plus part of a random UUID.
    } // Ends the generateUserId method.

    public static String generateAccountNumber() { // Declares a helper method that creates an account number.
        return "ACC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(); // Builds an account ID prefix plus part of a random UUID.
    } // Ends the generateAccountNumber method.

    public static String generateTransactionId() { // Declares a helper method that creates a transaction ID.
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(); // Builds a transaction ID prefix plus part of a random UUID.
    } // Ends the generateTransactionId method.
} // Ends the IdGenerator class.
