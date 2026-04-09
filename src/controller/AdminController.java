package controller; // Places this controller class in the controller package.

import java.util.List; // Imports List so groups of records can be handled.
import java.util.Optional; // Imports Optional so optional account lookups can be handled.

import exception.BankException; // Imports the common custom exception type used by the project.
import model.account.Account; // Imports the Account model for admin account displays.
import model.account.CurrentAccount; // Imports the CurrentAccount model for displaying current-specific details.
import model.account.SavingsAccount; // Imports the SavingsAccount model for displaying savings-specific details.
import model.transaction.Transaction; // Imports the Transaction model for admin transaction displays.
import model.user.Admin; // Imports the Admin model for the logged-in admin.
import model.user.Customer; // Imports the Customer model for admin customer displays.
import service.AdminService; // Imports the admin service used by this controller.
import util.InputUtil; // Imports the helper used to read console input.

public class AdminController { // Declares the controller responsible for admin menu flow.
    private final AdminService adminService; // Stores the admin service used for data retrieval.
    private final InputUtil inputUtil; // Stores the input helper used for reading menu choices and text.

    public AdminController(AdminService adminService, InputUtil inputUtil) { // Declares a constructor that receives required dependencies.
        this.adminService = adminService; // Saves the admin service into the field.
        this.inputUtil = inputUtil; // Saves the input helper into the field.
    } // Ends the constructor.

    public void start(Admin admin) { // Declares the method that runs the admin menu loop.
        boolean running = true; // Creates a flag that keeps the menu loop running.

        while (running) { // Starts the admin menu loop.
            System.out.println(); // Prints a blank line for readability.
            System.out.println("========== Admin Menu =========="); // Prints the admin menu heading.
            System.out.println("Welcome, " + admin.getFullName()); // Prints the admin's name.
            System.out.println("1. View all customers with account details"); // Prints option 1.
            System.out.println("2. View all accounts"); // Prints option 2.
            System.out.println("3. View one customer with full details"); // Prints option 3.
            System.out.println("4. View transactions for an account"); // Prints option 4.
            System.out.println("5. Logout"); // Prints option 5.
            System.out.println("================================"); // Prints the menu footer line.

            int choice = inputUtil.readIntInRange("Choose an option: ", 1, 5); // Reads a valid menu choice from the user.

            switch (choice) { // Starts a switch block to handle the selected menu option.
                case 1: // Handles the all-customers view.
                    showAllCustomersWithAccounts(); // Shows every customer and their account details.
                    break; // Leaves the switch after handling option 1.
                case 2: // Handles the all-accounts view.
                    showAllAccounts(); // Shows every account.
                    break; // Leaves the switch after handling option 2.
                case 3: // Handles the single-customer full-details view.
                    showCustomerFullDetails(); // Shows one customer's details and transactions.
                    break; // Leaves the switch after handling option 3.
                case 4: // Handles the transactions-by-account view.
                    showTransactionsForAccount(); // Shows transactions for a chosen account number.
                    break; // Leaves the switch after handling option 4.
                case 5: // Handles logout.
                    running = false; // Stops the admin loop.
                    break; // Leaves the switch after setting the exit flag.
                default: // Handles any unexpected value defensively.
                    break; // Does nothing because valid input is already enforced.
            } // Ends the switch block.
        } // Ends the admin loop.

        System.out.println("Admin logged out."); // Shows a logout message after the loop ends.
    } // Ends the start method.

    private void showAllCustomersWithAccounts() { // Declares a helper method that prints every customer with account details.
        List<Customer> customers = adminService.getAllCustomers(); // Loads all customers through the service.

        if (customers.isEmpty()) { // Checks whether there are no customers to show.
            System.out.println("No customers found."); // Prints a message when the customer list is empty.
            return; // Stops the method early because there is nothing to display.
        } // Ends the empty-list check.

        for (Customer customer : customers) { // Loops through every customer in the list.
            printCustomer(customer); // Prints the customer's basic details.
            Optional<Account> account = adminService.findAccountForCustomer(customer.getUserId()); // Looks up the account for the current customer.
            if (account.isPresent()) { // Checks whether the customer has an account.
                printAccount(account.get()); // Prints the account details when one exists.
            } else { // Handles the case where the customer has no account.
                System.out.println("Account: Not found"); // Prints a message when the account is missing.
            } // Ends the account-present check.
            System.out.println("--------------------------------"); // Prints a separator after each customer block.
        } // Ends the loop.
    } // Ends the showAllCustomersWithAccounts method.

    private void showAllAccounts() { // Declares a helper method that prints every account.
        List<Account> accounts = adminService.getAllAccounts(); // Loads all accounts through the service.

        if (accounts.isEmpty()) { // Checks whether there are no accounts to show.
            System.out.println("No accounts found."); // Prints a message when the account list is empty.
            return; // Stops the method early because there is nothing to display.
        } // Ends the empty-list check.

        for (Account account : accounts) { // Loops through every account in the list.
            printAccount(account); // Prints the current account's details.
            System.out.println("--------------------------------"); // Prints a separator after each account block.
        } // Ends the loop.
    } // Ends the showAllAccounts method.

    private void showCustomerFullDetails() { // Declares a helper method that prints one customer's full details.
        String username = inputUtil.readNonEmptyString("Enter customer username: "); // Reads the username of the customer to inspect.

        try { // Starts a try block because the lookup may fail.
            Customer customer = adminService.getCustomerByUsername(username); // Loads the customer by username.
            printCustomer(customer); // Prints the customer's basic details.

            Optional<Account> account = adminService.findAccountForCustomer(customer.getUserId()); // Looks up the account for that customer.
            if (account.isEmpty()) { // Checks whether the customer has no saved account.
                System.out.println("Account: Not found"); // Prints a message when the account is missing.
                return; // Stops the method early because no account details can be shown.
            } // Ends the empty-account check.

            printAccount(account.get()); // Prints the account details when one exists.
            List<Transaction> transactions = adminService.getTransactionsForAccount(account.get().getAccountNumber()); // Loads all transactions for the customer's account.
            printTransactions(transactions); // Prints the transaction history.
        } catch (BankException exception) { // Catches lookup-related business errors.
            System.out.println("Could not load customer details: " + exception.getMessage()); // Shows the failure reason to the admin.
        } // Ends the catch block.
    } // Ends the showCustomerFullDetails method.

    private void showTransactionsForAccount() { // Declares a helper method that prints transactions for a chosen account.
        String accountNumber = inputUtil.readNonEmptyString("Enter account number: "); // Reads the account number from the admin.
        List<Transaction> transactions = adminService.getTransactionsForAccount(accountNumber); // Loads all transactions for that account.
        printTransactions(transactions); // Prints the transaction list.
    } // Ends the showTransactionsForAccount method.

    private void printCustomer(Customer customer) { // Declares a helper method that prints one customer's details.
        System.out.println("Customer ID: " + customer.getUserId()); // Prints the customer ID.
        System.out.println("Name: " + customer.getFullName()); // Prints the customer's full name.
        System.out.println("Username: " + customer.getUsername()); // Prints the customer's username.
        System.out.println("Phone: " + customer.getPhone()); // Prints the customer's phone number.
        System.out.println("Address: " + customer.getAddress()); // Prints the customer's address.
    } // Ends the printCustomer method.

    private void printAccount(Account account) { // Declares a helper method that prints one account's details.
        System.out.println("Account Number: " + account.getAccountNumber()); // Prints the account number.
        System.out.println("Account Type: " + account.getAccountType()); // Prints the account type.
        System.out.printf("Balance: %.2f%n", account.getBalance()); // Prints the current balance with two decimal places.
        System.out.println("Created At: " + account.getCreatedAt()); // Prints the account creation time.

        if (account instanceof SavingsAccount) { // Checks whether the account is a savings account.
            SavingsAccount savingsAccount = (SavingsAccount) account; // Casts the account to SavingsAccount.
            System.out.printf("Minimum Balance: %.2f%n", savingsAccount.getMinimumBalance()); // Prints the savings minimum balance.
        } else if (account instanceof CurrentAccount) { // Checks whether the account is a current account.
            CurrentAccount currentAccount = (CurrentAccount) account; // Casts the account to CurrentAccount.
            System.out.printf("Overdraft Limit: %.2f%n", currentAccount.getOverdraftLimit()); // Prints the current-account overdraft limit.
        } // Ends the account-type checks.
    } // Ends the printAccount method.

    private void printTransactions(List<Transaction> transactions) { // Declares a helper method that prints a transaction list.
        if (transactions.isEmpty()) { // Checks whether there are no transactions to show.
            System.out.println("No transactions found."); // Prints a message when the transaction list is empty.
            return; // Stops the method early because there is nothing to display.
        } // Ends the empty-list check.

        System.out.println("----- Transactions -----"); // Prints the transaction-history heading.
        for (Transaction transaction : transactions) { // Loops through every transaction in the list.
            System.out.printf( // Starts printing the main transaction summary on one line.
                "%s | %s | Amount: %.2f | Balance After: %.2f", // Defines the display format.
                transaction.getDateTime(), // Supplies the transaction timestamp.
                transaction.getType(), // Supplies the transaction type.
                transaction.getAmount(), // Supplies the transaction amount.
                transaction.getBalanceAfterTransaction() // Supplies the balance after the transaction.
            ); // Ends the formatted print call.

            if (transaction.getRelatedAccountNumber() != null && !transaction.getRelatedAccountNumber().isBlank()) { // Checks whether a related account number exists.
                System.out.print(" | Related Account: " + transaction.getRelatedAccountNumber()); // Prints the related account number for transfer transactions.
            } // Ends the related-account check.

            System.out.println(); // Finishes the transaction line.
        } // Ends the loop.
    } // Ends the printTransactions method.
} // Ends the AdminController class.
