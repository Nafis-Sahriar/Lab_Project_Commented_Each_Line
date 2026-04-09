package model.account; // Places this class in the model.account package.

import exception.InsufficientBalanceException; // Imports the exception used when withdrawal breaks the minimum balance rule.

public class SavingsAccount extends Account { // Declares a SavingsAccount class that inherits from Account.
    private final double minimumBalance; // Stores the minimum balance that must remain in the account.

    public SavingsAccount(String accountNumber, String ownerUserId, double balance, String createdAt, double minimumBalance) { // Creates a savings account with shared and savings-specific data.
        super(accountNumber, ownerUserId, AccountType.SAVINGS, balance, createdAt); // Calls the parent constructor and fixes the account type as SAVINGS.
        this.minimumBalance = minimumBalance; // Saves the required minimum balance into the field.
    } // Ends the constructor.

    @Override // Marks this method as the savings-specific version of withdraw.
    public void withdraw(double amount) { // Declares the withdrawal logic for savings accounts.
        if (getBalance() - amount < minimumBalance) { // Checks whether the withdrawal would reduce the balance below the allowed minimum.
            throw new InsufficientBalanceException("Savings account minimum balance would be violated."); // Stops the operation by throwing a custom exception.
        } // Ends the validation block.

        balance -= amount; // Reduces the balance when the withdrawal is valid.
    } // Ends the withdraw method.

    public double getMinimumBalance() { // Declares a getter method for the minimum balance.
        return minimumBalance; // Returns the stored minimum balance.
    } // Ends the getter.
} // Ends the SavingsAccount class.
