package model.account; // Places this abstract model in the model.account package.

public abstract class Account // Declares a base class that stores shared data for all account types.
{ // Starts the Account class body.
    private final String accountNumber; // Stores the unique account number.
    private final String ownerUserId; // Stores the ID of the customer who owns the account.
    private final AccountType accountType; // Stores whether the account is SAVINGS or CURRENT.
    protected double balance; // Stores the current balance and lets subclasses update it.
    private final String createdAt; // Stores the creation date and time of the account.

    protected Account(String accountNumber, String ownerUserId, AccountType accountType, double balance, String createdAt) { // Creates a constructor for shared account fields.
        this.accountNumber = accountNumber; // Saves the provided account number into the field.
        this.ownerUserId = ownerUserId; // Saves the provided owner user ID into the field.
        this.accountType = accountType; // Saves the provided account type into the field.
        this.balance = balance; // Saves the provided starting balance into the field.
        this.createdAt = createdAt; // Saves the provided creation time into the field.
    } // Ends the constructor.

    public void deposit(double amount) // Declares a method that adds money to the account.
    { // Starts the deposit method body.
        balance += amount; // Increases the balance by the deposit amount.
    } // Ends the deposit method.

    public abstract void withdraw(double amount); // Forces each child account type to define its own withdrawal rule.

    public String getAccountNumber() // Declares a getter method for the account number.
    { // Starts the getter body.
        return accountNumber; // Returns the stored account number.
    } // Ends the getter.

    public String getOwnerUserId() // Declares a getter method for the owner user ID.
    { // Starts the getter body.
        return ownerUserId; // Returns the stored owner user ID.
    } // Ends the getter.

    public AccountType getAccountType() // Declares a getter method for the account type.
    { // Starts the getter body.
        return accountType; // Returns the stored account type.
    } // Ends the getter.

    public double getBalance() // Declares a getter method for the current balance.
    { // Starts the getter body.
        return balance; // Returns the stored balance.
    } // Ends the getter.

    public String getCreatedAt() // Declares a getter method for the creation timestamp.
    { // Starts the getter body.
        return createdAt; // Returns the stored creation time.
    } // Ends the getter.
} // Ends the Account class.
