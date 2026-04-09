package model.transaction; // Places this class in the model.transaction package.

public class Transaction { // Declares a class that stores one transaction record.
    private final String transactionId; // Stores the unique ID of the transaction.
    private final String accountNumber; // Stores the account number that this transaction belongs to.
    private final TransactionType type; // Stores the type of transaction such as DEPOSIT or TRANSFER_OUT.
    private final double amount; // Stores the amount of money involved in the transaction.
    private final String dateTime; // Stores the date and time when the transaction happened.
    private final String relatedAccountNumber; // Stores the other account involved during transfers.
    private final double balanceAfterTransaction; // Stores the balance after this transaction was completed.

    public Transaction( // Declares the constructor used to create a transaction object.
        String transactionId, // Receives the transaction ID.
        String accountNumber, // Receives the account number.
        TransactionType type, // Receives the transaction type.
        double amount, // Receives the transaction amount.
        String dateTime, // Receives the transaction date and time.
        String relatedAccountNumber, // Receives the related account number for transfers.
        double balanceAfterTransaction // Receives the balance after the transaction.
    ) { // Starts the constructor body.
        this.transactionId = transactionId; // Saves the transaction ID into the field.
        this.accountNumber = accountNumber; // Saves the account number into the field.
        this.type = type; // Saves the transaction type into the field.
        this.amount = amount; // Saves the transaction amount into the field.
        this.dateTime = dateTime; // Saves the transaction timestamp into the field.
        this.relatedAccountNumber = relatedAccountNumber; // Saves the related account number into the field.
        this.balanceAfterTransaction = balanceAfterTransaction; // Saves the balance-after-transaction value into the field.
    } // Ends the constructor.

    public String getTransactionId() { // Declares a getter method for the transaction ID.
        return transactionId; // Returns the stored transaction ID.
    } // Ends the getter.

    public String getAccountNumber() { // Declares a getter method for the account number.
        return accountNumber; // Returns the stored account number.
    } // Ends the getter.

    public TransactionType getType() { // Declares a getter method for the transaction type.
        return type; // Returns the stored transaction type.
    } // Ends the getter.

    public double getAmount() { // Declares a getter method for the transaction amount.
        return amount; // Returns the stored transaction amount.
    } // Ends the getter.

    public String getDateTime() { // Declares a getter method for the date and time.
        return dateTime; // Returns the stored transaction timestamp.
    } // Ends the getter.

    public String getRelatedAccountNumber() { // Declares a getter method for the related account number.
        return relatedAccountNumber; // Returns the stored related account number.
    } // Ends the getter.

    public double getBalanceAfterTransaction() { // Declares a getter method for the balance after the transaction.
        return balanceAfterTransaction; // Returns the stored balance-after-transaction value.
    } // Ends the getter.
} // Ends the Transaction class.
