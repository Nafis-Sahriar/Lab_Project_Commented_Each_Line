package controller; // Places this controller class in the controller package.

import exception.BankException; // Imports the common custom exception type used by the project.
import model.account.Account; // Imports the Account model for registration feedback.
import model.account.AccountType; // Imports the AccountType enum for account selection during registration.
import model.user.Admin; // Imports the Admin model for role-based login routing.
import model.user.Customer; // Imports the Customer model for role-based login routing.
import model.user.User; // Imports the shared User parent type for login results.
import service.AuthService; // Imports the authentication service used by this controller.
import util.InputUtil; // Imports the helper used to read console input.

public class AuthController { // Declares the controller responsible for welcome, registration, and login flow.
    private final AuthService authService; // Stores the authentication service used for registration and login.
    private final AdminController adminController; // Stores the admin controller used after admin login.
    private final CustomerController customerController; // Stores the customer controller used after customer login.
    private final InputUtil inputUtil; // Stores the input helper used for reading user input.

    public AuthController( // Declares a constructor that receives all required dependencies.
        AuthService authService, // Receives the authentication service.
        AdminController adminController, // Receives the admin controller.
        CustomerController customerController, // Receives the customer controller.
        InputUtil inputUtil // Receives the input helper.
    ) { // Starts the constructor body.
        this.authService = authService; // Saves the authentication service into the field.
        this.adminController = adminController; // Saves the admin controller into the field.
        this.customerController = customerController; // Saves the customer controller into the field.
        this.inputUtil = inputUtil; // Saves the input helper into the field.
    } // Ends the constructor.

    public void start() { // Declares the method that runs the welcome loop.
        boolean running = true; // Creates a flag that keeps the menu loop running.

        while (running) { // Starts the welcome menu loop.
            printWelcomeMenu(); // Prints the main welcome menu.
            int choice = inputUtil.readIntInRange("Choose an option: ", 1, 3); // Reads a valid menu choice from the user.

            switch (choice) { // Starts a switch block to handle the selected menu option.
                case 1: // Handles the customer registration option.
                    handleRegister(); // Starts the registration flow.
                    break; // Leaves the switch after handling registration.
                case 2: // Handles the login option.
                    handleLogin(); // Starts the login flow.
                    break; // Leaves the switch after handling login.
                case 3: // Handles the exit option.
                    running = false; // Stops the welcome loop.
                    break; // Leaves the switch after setting the exit flag.
                default: // Handles any unexpected value defensively.
                    break; // Does nothing because valid input is already enforced.
            } // Ends the switch block.
        } // Ends the welcome loop.

        System.out.println("Thank you for using the Bank Management System."); // Shows a goodbye message after the loop ends.
    } // Ends the start method.

    private void printWelcomeMenu() { // Declares a helper method that prints the main menu.
        System.out.println(); // Prints a blank line for readability.
        System.out.println("========== Welcome =========="); // Prints the welcome heading.
        System.out.println("1. Register as Customer"); // Prints the registration option.
        System.out.println("2. Login"); // Prints the login option.
        System.out.println("3. Exit"); // Prints the exit option.
        System.out.println("Default admin login: username = admin, password = admin123"); // Prints the default admin credentials for convenience.
        System.out.println("============================="); // Prints the menu footer line.
    } // Ends the printWelcomeMenu method.

    private void handleRegister() { // Declares a helper method that handles customer registration input and output.
        System.out.println(); // Prints a blank line for readability.
        System.out.println("----- Customer Registration -----"); // Prints the registration heading.

        String fullName = inputUtil.readNonEmptyString("Enter full name: "); // Reads the customer's full name.
        String username = inputUtil.readNonEmptyString("Choose a username: "); // Reads the chosen username.
        String password = inputUtil.readNonEmptyString("Choose a password: "); // Reads the chosen password.
        String phone = inputUtil.readNonEmptyString("Enter phone number: "); // Reads the customer's phone number.
        String address = inputUtil.readNonEmptyString("Enter address: "); // Reads the customer's address.
        AccountType accountType = readAccountType(); // Reads the selected account type.
        double initialDeposit = inputUtil.readDouble("Enter initial deposit: "); // Reads the initial deposit amount.

        try { // Starts a try block because registration may fail.
            AuthService.RegistrationResult result = authService.registerCustomer( // Calls the service to register the customer and create the account.
                fullName, // Passes the full name to the service.
                username, // Passes the username to the service.
                password, // Passes the password to the service.
                phone, // Passes the phone number to the service.
                address, // Passes the address to the service.
                accountType, // Passes the chosen account type to the service.
                initialDeposit // Passes the initial deposit to the service.
            ); // Ends the service call.

            Customer customer = result.getCustomer(); // Extracts the created customer object from the result.
            Account account = result.getAccount(); // Extracts the created account object from the result.

            System.out.println("Registration successful."); // Shows a success message.
            System.out.println("Customer ID: " + customer.getUserId()); // Prints the generated customer ID.
            System.out.println("Account Number: " + account.getAccountNumber()); // Prints the generated account number.
            System.out.println("Account Type: " + account.getAccountType()); // Prints the created account type.
        } catch (BankException | IllegalArgumentException exception) { // Catches business and validation errors.
            System.out.println("Registration failed: " + exception.getMessage()); // Shows the failure reason to the user.
        } // Ends the catch block.
    } // Ends the handleRegister method.

    private AccountType readAccountType() { // Declares a helper method that asks the user which account type to create.
        System.out.println("Choose account type:"); // Prints the account-type prompt.
        System.out.printf("1. Savings Account (minimum balance %.2f)%n", authService.getDefaultSavingsMinimumBalance()); // Prints the savings option and its minimum balance.
        System.out.printf("2. Current Account (overdraft limit %.2f)%n", authService.getDefaultCurrentOverdraftLimit()); // Prints the current option and its overdraft limit.

        int choice = inputUtil.readIntInRange("Enter your choice: ", 1, 2); // Reads a valid account-type choice.
        return choice == 1 ? AccountType.SAVINGS : AccountType.CURRENT; // Returns the matching enum based on the chosen number.
    } // Ends the readAccountType method.

    private void handleLogin() { // Declares a helper method that handles login input and routing.
        System.out.println(); // Prints a blank line for readability.
        System.out.println("----- Login -----"); // Prints the login heading.
        String username = inputUtil.readNonEmptyString("Username: "); // Reads the username from the user.
        String password = inputUtil.readNonEmptyString("Password: "); // Reads the password from the user.

        try { // Starts a try block because login may fail.
            User user = authService.login(username, password); // Calls the service to authenticate the user.
            System.out.println("Login successful."); // Shows a success message when login works.

            if (user instanceof Admin) { // Checks whether the logged-in user is an admin.
                adminController.start((Admin) user); // Casts the user to Admin and opens the admin menu.
            } else { // Handles the customer case.
                customerController.start((Customer) user); // Casts the user to Customer and opens the customer menu.
            } // Ends the role check.
        } catch (BankException exception) { // Catches authentication-related errors.
            System.out.println("Login failed: " + exception.getMessage()); // Shows the failure reason to the user.
        } // Ends the catch block.
    } // Ends the handleLogin method.
} // Ends the AuthController class.
