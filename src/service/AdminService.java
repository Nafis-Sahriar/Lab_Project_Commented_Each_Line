package service; // Places this service class in the service package.

import java.util.List; // Imports List so groups of customers, accounts, and transactions can be returned.
import java.util.Optional; // Imports Optional so account lookup can represent found or not found.

import exception.NotFoundException; // Imports the custom exception used when records are missing.
import model.account.Account; // Imports the Account model for admin account views.
import model.transaction.Transaction; // Imports the Transaction model for admin transaction views.
import model.user.Customer; // Imports the Customer model for admin customer views.
import model.user.User; // Imports the shared User parent type for username lookup.
import repository.AccountRepository; // Imports the repository that stores accounts.
import repository.TransactionRepository; // Imports the repository that stores transactions.
import repository.UserRepository; // Imports the repository that stores users.

public class AdminService { // Declares a service class that contains admin-specific business logic.
    private final UserRepository userRepository; // Stores the repository used for user data.
    private final AccountRepository accountRepository; // Stores the repository used for account data.
    private final TransactionRepository transactionRepository; // Stores the repository used for transaction data.

    public AdminService( // Declares a constructor that accepts repository dependencies.
        UserRepository userRepository, // Receives the user repository.
        AccountRepository accountRepository, // Receives the account repository.
        TransactionRepository transactionRepository // Receives the transaction repository.
    ) { // Starts the constructor body.
        this.userRepository = userRepository; // Saves the user repository into the field.
        this.accountRepository = accountRepository; // Saves the account repository into the field.
        this.transactionRepository = transactionRepository; // Saves the transaction repository into the field.
    } // Ends the constructor.

    public List<Customer> getAllCustomers() { // Declares a method that returns all customers.
        return userRepository.findAllCustomers(); // Delegates the work to the user repository and returns the result.
    } // Ends the getAllCustomers method.

    public List<Account> getAllAccounts() { // Declares a method that returns all accounts.
        return accountRepository.findAll(); // Delegates the work to the account repository and returns the result.
    } // Ends the getAllAccounts method.

    public List<Transaction> getTransactionsForAccount(String accountNumber) { // Declares a method that returns all transactions for an account.
        return transactionRepository.findByAccountNumber(accountNumber); // Delegates the work to the transaction repository and returns the result.
    } // Ends the getTransactionsForAccount method.

    public Optional<Account> findAccountForCustomer(String userId) { // Declares a method that finds the account belonging to a customer.
        return accountRepository.findByOwnerUserId(userId); // Delegates the work to the account repository and returns the result.
    } // Ends the findAccountForCustomer method.

    public Customer getCustomerByUsername(String username) { // Declares a method that loads one customer by username.
        User user = userRepository.findByUsername(username) // Searches the users repository for the provided username.
            .orElseThrow(() -> new NotFoundException("Customer not found.")); // Throws an error when no matching user exists.

        if (!(user instanceof Customer)) { // Checks whether the found user is actually a customer.
            throw new NotFoundException("Customer not found."); // Throws an error when the found user is not a customer.
        } // Ends the customer-type check.

        return (Customer) user; // Casts the User to Customer and returns it.
    } // Ends the getCustomerByUsername method.
} // Ends the AdminService class.
