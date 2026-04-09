package service; // Places this service class in the service package.

import java.time.LocalDateTime; // Imports LocalDateTime so transaction timestamps can be created.
import java.util.List; // Imports List so transaction history can be returned.

import exception.NotFoundException; // Imports the custom exception used when accounts are missing.
import model.account.Account; // Imports the shared Account parent type.
import model.transaction.Transaction; // Imports the Transaction model for recording account activity.
import model.transaction.TransactionType; // Imports the TransactionType enum for labeling transaction records.
import repository.AccountRepository; // Imports the repository that stores accounts.
import repository.TransactionRepository; // Imports the repository that stores transactions.
import util.IdGenerator; // Imports the helper used to generate transaction IDs.
import util.ValidationUtil; // Imports the helper used to validate amounts.

public class AccountService { // Declares a service class that contains account operation logic.
    private final AccountRepository accountRepository; // Stores the repository used for account data.
    private final TransactionRepository transactionRepository; // Stores the repository used for transaction data.

    public AccountService(AccountRepository accountRepository, TransactionRepository transactionRepository) { // Declares a constructor that accepts repository dependencies.
        this.accountRepository = accountRepository; // Saves the account repository into the field.
        this.transactionRepository = transactionRepository; // Saves the transaction repository into the field.
    } // Ends the constructor.

    public void deposit(String accountNumber, double amount) { // Declares the method that deposits money into an account.
        ValidationUtil.validatePositiveAmount(amount); // Validates that the amount is greater than zero.
        Account account = getAccount(accountNumber); // Loads the target account from storage.
        account.deposit(amount); // Updates the in-memory account balance.
        accountRepository.update(account); // Saves the updated account back to the file.

        transactionRepository.save(new Transaction( // Creates and saves a deposit transaction record.
            IdGenerator.generateTransactionId(), // Supplies a unique transaction ID.
            account.getAccountNumber(), // Supplies the account number that received the deposit.
            TransactionType.DEPOSIT, // Labels the transaction as a deposit.
            amount, // Supplies the deposited amount.
            LocalDateTime.now().toString(), // Supplies the current timestamp as text.
            null, // Supplies no related account because deposits are not transfers.
            account.getBalance() // Supplies the balance after the deposit.
        )); // Ends the constructor call.
    } // Ends the deposit method.

    public void withdraw(String accountNumber, double amount) { // Declares the method that withdraws money from an account.
        ValidationUtil.validatePositiveAmount(amount); // Validates that the amount is greater than zero.
        Account account = getAccount(accountNumber); // Loads the target account from storage.
        account.withdraw(amount); // Applies the account-specific withdrawal logic.
        accountRepository.update(account); // Saves the updated account back to the file.

        transactionRepository.save(new Transaction( // Creates and saves a withdrawal transaction record.
            IdGenerator.generateTransactionId(), // Supplies a unique transaction ID.
            account.getAccountNumber(), // Supplies the account number that was charged.
            TransactionType.WITHDRAW, // Labels the transaction as a withdrawal.
            amount, // Supplies the withdrawn amount.
            LocalDateTime.now().toString(), // Supplies the current timestamp as text.
            null, // Supplies no related account because withdrawals are not transfers.
            account.getBalance() // Supplies the balance after the withdrawal.
        )); // Ends the constructor call.
    } // Ends the withdraw method.

    public void transfer(String fromAccountNumber, String toAccountNumber, double amount) { // Declares the method that transfers money between two accounts.
        ValidationUtil.validatePositiveAmount(amount); // Validates that the amount is greater than zero.
        if (fromAccountNumber.equalsIgnoreCase(toAccountNumber)) { // Checks whether the source and destination accounts are the same.
            throw new IllegalArgumentException("Source and destination accounts must be different."); // Stops the transfer when both account numbers are the same.
        } // Ends the same-account check.

        Account sender = getAccount(fromAccountNumber); // Loads the sender account from storage.
        Account receiver = getAccount(toAccountNumber); // Loads the receiver account from storage.

        sender.withdraw(amount); // Removes the money from the sender account.
        receiver.deposit(amount); // Adds the money to the receiver account.

        accountRepository.update(sender); // Saves the updated sender account to the file.
        accountRepository.update(receiver); // Saves the updated receiver account to the file.

        transactionRepository.save(new Transaction( // Creates and saves the sender-side transfer record.
            IdGenerator.generateTransactionId(), // Supplies a unique transaction ID.
            sender.getAccountNumber(), // Supplies the sender account number.
            TransactionType.TRANSFER_OUT, // Labels the transaction as money leaving the account.
            amount, // Supplies the transferred amount.
            LocalDateTime.now().toString(), // Supplies the current timestamp as text.
            receiver.getAccountNumber(), // Supplies the receiver account number as the related account.
            sender.getBalance() // Supplies the sender balance after the transfer.
        )); // Ends the constructor call.

        transactionRepository.save(new Transaction( // Creates and saves the receiver-side transfer record.
            IdGenerator.generateTransactionId(), // Supplies a unique transaction ID.
            receiver.getAccountNumber(), // Supplies the receiver account number.
            TransactionType.TRANSFER_IN, // Labels the transaction as money entering the account.
            amount, // Supplies the transferred amount.
            LocalDateTime.now().toString(), // Supplies the current timestamp as text.
            sender.getAccountNumber(), // Supplies the sender account number as the related account.
            receiver.getBalance() // Supplies the receiver balance after the transfer.
        )); // Ends the constructor call.
    } // Ends the transfer method.

    public double checkBalance(String accountNumber) { // Declares a method that returns the current balance of an account.
        return getAccount(accountNumber).getBalance(); // Loads the account and returns its balance.
    } // Ends the checkBalance method.

    public List<Transaction> getTransactionHistory(String accountNumber) { // Declares a method that returns all transactions for an account.
        return transactionRepository.findByAccountNumber(accountNumber); // Delegates the work to the transaction repository and returns the result.
    } // Ends the getTransactionHistory method.

    public Account getAccountByNumber(String accountNumber) { // Declares a method that returns an account by its account number.
        return getAccount(accountNumber); // Reuses the shared account lookup helper and returns the result.
    } // Ends the getAccountByNumber method.

    public Account getAccountByOwnerUserId(String userId) { // Declares a method that returns the account owned by a specific user.
        return accountRepository.findByOwnerUserId(userId) // Searches the account repository using the owner's user ID.
            .orElseThrow(() -> new NotFoundException("Account not found.")); // Throws an error when the user has no account.
    } // Ends the getAccountByOwnerUserId method.

    private Account getAccount(String accountNumber) { // Declares a helper method that loads one account by account number.
        return accountRepository.findByAccountNumber(accountNumber) // Searches the account repository using the account number.
            .orElseThrow(() -> new NotFoundException("Account not found.")); // Throws an error when the account does not exist.
    } // Ends the getAccount helper method.
} // Ends the AccountService class.
