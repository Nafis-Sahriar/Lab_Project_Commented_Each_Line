package model.transaction; // Places this enum in the model.transaction package.

public enum TransactionType { // Declares an enum to represent the supported transaction actions.
    DEPOSIT, // Represents money being added to an account.
    WITHDRAW, // Represents money being taken out of an account.
    TRANSFER_IN, // Represents money arriving from another account.
    TRANSFER_OUT // Represents money being sent to another account.
} // Ends the TransactionType enum.
