package controller; // Places this controller class in the controller package.

import java.util.List; // Imports List so transaction history can be handled.

import exception.BankException; // Imports the common custom exception type used by the project.
import model.account.Account; // Imports the Account model for customer account actions.
import model.account.CurrentAccount; // Imports the CurrentAccount model for displaying current-specific details.
import model.account.SavingsAccount; // Imports the SavingsAccount model for displaying savings-specific details.
import model.transaction.Transaction; // Imports the Transaction model for customer transaction history.
import model.user.Customer; // Imports the Customer model for the logged-in customer.
import service.AccountService; // Imports the account service used by this controller.
import util.InputUtil; // Imports the helper used to read console input.

public class CustomerController { // Declares the controller responsible for customer menu flow.
    private final AccountService accountService; // Stores the account service used for account operations.
    private final InputUtil inputUtil; // Stores the input helper used for reading menu choices and text.

    public CustomerController(AccountService accountService, InputUtil inputUtil) { // Declares a constructor that receives required dependencies.
        this.accountService = accountService; // Saves the account service into the field.
        this.inputUtil = inputUtil; // Saves the input helper into the field.
    } // Ends the constructor.

    public void start(Customer customer) { // Declares the method that runs the customer menu loop.
        boolean running = true; // Creates a flag that keeps the menu loop running.

        while (running) { // Starts the customer menu loop.
            Account account; // Declares a variable to hold the customer's account.

            try { // Starts a try block because account lookup may fail.
                account = accountService.getAccountByOwnerUserId(customer.getUserId()); // Loads the customer's account from storage.
            } catch (BankException exception) { // Catches lookup-related business errors.
                System.out.println("Could not load your account: " + exception.getMessage()); // Shows the failure reason to the customer.
                return; // Stops the controller because customer actions require an account.
            } // Ends the catch block.

            printCustomerMenu(customer, account); // Prints the customer menu with current account details.
            int choice = inputUtil.readIntInRange("Choose an option: ", 1, 7); // Reads a valid menu choice from the user.

            try { // Starts a try block because account operations may fail.
                switch (choice) { // Starts a switch block to handle the selected menu option.
                    case 1: // Handles deposit.
                        handleDeposit(account); // Runs the deposit flow.
                        break; // Leaves the switch after handling option 1.
                    case 2: // Handles withdrawal.
                        handleWithdraw(account); // Runs the withdrawal flow.
                        break; // Leaves the switch after handling option 2.
                    case 3: // Handles transfer.
                        handleTransfer(account); // Runs the transfer flow.
                        break; // Leaves the switch after handling option 3.
                    case 4: // Handles balance check.
                        showBalance(account); // Shows the current balance.
                        break; // Leaves the switch after handling option 4.
                    case 5: // Handles transaction history view.
                        showTransactions(account); // Shows the transaction history.
                        break; // Leaves the switch after handling option 5.
                    case 6: // Handles account details view.
                        showAccountInfo(account); // Shows the account details.
                        break; // Leaves the switch after handling option 6.
                    case 7: // Handles logout.
                        running = false; // Stops the customer loop.
                        break; // Leaves the switch after setting the exit flag.
                    default: // Handles any unexpected value defensively.
                        break; // Does nothing because valid input is already enforced.
                } // Ends the switch block.
            } catch (BankException | IllegalArgumentException exception) { // Catches business and validation errors.
                System.out.println("Operation failed: " + exception.getMessage()); // Shows the failure reason to the customer.
            } // Ends the catch block.
        } // Ends the customer loop.

        System.out.println("Customer logged out."); // Shows a logout message after the loop ends.
    } // Ends the start method.

    private void printCustomerMenu(Customer customer, Account account) { // Declares a helper method that prints the customer menu.
        System.out.println(); // Prints a blank line for readability.
        System.out.println("========= Customer Menu ========="); // Prints the customer menu heading.
        System.out.println("Welcome, " + customer.getFullName()); // Prints the customer's name.
        System.out.println("Account Number: " + account.getAccountNumber()); // Prints the customer's account number.
        System.out.println("Account Type: " + account.getAccountType()); // Prints the account type.
        System.out.printf("Current Balance: %.2f%n", account.getBalance()); // Prints the current account balance.
        System.out.println("1. Deposit"); // Prints option 1.
        System.out.println("2. Withdraw"); // Prints option 2.
        System.out.println("3. Transfer"); // Prints option 3.
        System.out.println("4. Check balance"); // Prints option 4.
        System.out.println("5. View previous transactions"); // Prints option 5.
        System.out.println("6. View account details"); // Prints option 6.
        System.out.println("7. Logout"); // Prints option 7.
        System.out.println("================================="); // Prints the menu footer line.
    } // Ends the printCustomerMenu method.

    private void handleDeposit(Account account) { // Declares a helper method that handles customer deposits.
        double amount = inputUtil.readDouble("Enter deposit amount: "); // Reads the deposit amount from the customer.
        accountService.deposit(account.getAccountNumber(), amount); // Calls the service to deposit money into the account.
        double updatedBalance = accountService.checkBalance(account.getAccountNumber()); // Loads the updated balance after the deposit.
        System.out.printf("Deposit successful. Updated balance: %.2f%n", updatedBalance); // Prints the new balance after a successful deposit.
    } // Ends the handleDeposit method.

    private void handleWithdraw(Account account) { // Declares a helper method that handles customer withdrawals.
        double amount = inputUtil.readDouble("Enter withdrawal amount: "); // Reads the withdrawal amount from the customer.
        accountService.withdraw(account.getAccountNumber(), amount); // Calls the service to withdraw money from the account.
        double updatedBalance = accountService.checkBalance(account.getAccountNumber()); // Loads the updated balance after the withdrawal.
        System.out.printf("Withdrawal successful. Updated balance: %.2f%n", updatedBalance); // Prints the new balance after a successful withdrawal.
    } // Ends the handleWithdraw method.

    private void handleTransfer(Account account) { // Declares a helper method that handles customer transfers.
        String receiverAccountNumber = inputUtil.readNonEmptyString("Enter receiver account number: "); // Reads the destination account number.
        double amount = inputUtil.readDouble("Enter transfer amount: "); // Reads the transfer amount.
        accountService.transfer(account.getAccountNumber(), receiverAccountNumber, amount); // Calls the service to transfer money.
        double updatedBalance = accountService.checkBalance(account.getAccountNumber()); // Loads the updated balance after the transfer.
        System.out.printf("Transfer successful. Updated balance: %.2f%n", updatedBalance); // Prints the new balance after a successful transfer.
    } // Ends the handleTransfer method.

    private void showBalance(Account account) { // Declares a helper method that prints the current balance.
        double balance = accountService.checkBalance(account.getAccountNumber()); // Loads the latest account balance.
        System.out.printf("Your current balance is %.2f%n", balance); // Prints the current balance to the customer.
    } // Ends the showBalance method.

    private void showTransactions(Account account) { // Declares a helper method that prints the transaction history.
        List<Transaction> transactions = accountService.getTransactionHistory(account.getAccountNumber()); // Loads all transactions for the account.

        if (transactions.isEmpty()) { // Checks whether there are no transactions to show.
            System.out.println("No transactions found."); // Prints a message when the transaction list is empty.
            return; // Stops the method early because there is nothing to display.
        } // Ends the empty-list check.

        System.out.println("----- Transaction History -----"); // Prints the transaction-history heading.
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
    } // Ends the showTransactions method.

    private void showAccountInfo(Account account) { // Declares a helper method that prints full account details.
        System.out.println("----- Account Details -----"); // Prints the account-details heading.
        System.out.println("Account Number: " + account.getAccountNumber()); // Prints the account number.
        System.out.println("Account Type: " + account.getAccountType()); // Prints the account type.
        System.out.printf("Balance: %.2f%n", account.getBalance()); // Prints the current balance.
        System.out.println("Created At: " + account.getCreatedAt()); // Prints the account creation time.

        if (account instanceof SavingsAccount) { // Checks whether the account is a savings account.
            SavingsAccount savingsAccount = (SavingsAccount) account; // Casts the account to SavingsAccount.
            System.out.printf("Minimum Balance: %.2f%n", savingsAccount.getMinimumBalance()); // Prints the savings minimum balance.
        } else if (account instanceof CurrentAccount) { // Checks whether the account is a current account.
            CurrentAccount currentAccount = (CurrentAccount) account; // Casts the account to CurrentAccount.
            System.out.printf("Overdraft Limit: %.2f%n", currentAccount.getOverdraftLimit()); // Prints the current-account overdraft limit.
        } // Ends the account-type checks.
    } // Ends the showAccountInfo method.
} // Ends the CustomerController class.
