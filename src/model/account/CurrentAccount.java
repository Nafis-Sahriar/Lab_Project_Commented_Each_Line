package model.account; // Places this class in the model.account package.

import exception.InsufficientBalanceException; // Imports the exception used when withdrawal exceeds the overdraft rule.

public class CurrentAccount extends Account // Declares a CurrentAccount class that inherits from Account.
{ // Starts the CurrentAccount class body.
    private final double overdraftLimit; // Stores how far below zero this account is allowed to go.

    public CurrentAccount(String accountNumber, String ownerUserId, double balance, String createdAt, double overdraftLimit) // Creates a current account with shared and current-specific data.
    { // Starts the constructor body.
        super(accountNumber, ownerUserId, AccountType.CURRENT, balance, createdAt); // Calls the parent constructor and fixes the account type as CURRENT.
        this.overdraftLimit = overdraftLimit; // Saves the overdraft limit into the field.
    } // Ends the constructor.

    @Override // Marks this method as the current-account-specific version of withdraw.
    public void withdraw(double amount) // Declares the withdrawal logic for current accounts.
    { // Starts the withdraw method body.
        if (getBalance() + overdraftLimit < amount) // Checks whether the withdrawal would go beyond the allowed overdraft limit.
        { // Starts the validation block.
            throw new InsufficientBalanceException("Current account overdraft limit exceeded."); // Stops the operation by throwing a custom exception.
        } // Ends the validation block.

        balance -= amount; // Reduces the balance when the withdrawal is valid.
    } // Ends the withdraw method.

    public double getOverdraftLimit() // Declares a getter method for the overdraft limit.
    { // Starts the getter body.
        return overdraftLimit; // Returns the stored overdraft limit.
    } // Ends the getter.
} // Ends the CurrentAccount class.
