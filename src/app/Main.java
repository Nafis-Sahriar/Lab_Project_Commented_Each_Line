package app; // Places this entry-point class in the app package.

import java.util.Scanner; // Imports Scanner so the application can read console input.

import controller.AdminController; // Imports the admin controller for admin menu flow.
import controller.AuthController; // Imports the auth controller for welcome, login, and registration flow.
import controller.CustomerController; // Imports the customer controller for customer menu flow.
import repository.AccountRepository; // Imports the account repository for account storage access.
import repository.TransactionRepository; // Imports the transaction repository for transaction storage access.
import repository.UserRepository; // Imports the user repository for user storage access.
import service.AccountService; // Imports the account service for account operations.
import service.AdminService; // Imports the admin service for admin operations.
import service.AuthService; // Imports the auth service for login and registration logic.
import util.InputUtil; // Imports the input helper that wraps console reading.

public class Main { // Declares the main application class.
    public static void main(String[] args) // Declares the program entry point method.
    { // Starts the main method body.
        InputUtil inputUtil = new InputUtil(new Scanner(System.in)); // Creates the shared input helper using a Scanner attached to the console.

        UserRepository userRepository = new UserRepository(); // Creates the repository that manages user data.
        AccountRepository accountRepository = new AccountRepository(); // Creates the repository that manages account data.
        TransactionRepository transactionRepository = new TransactionRepository(); // Creates the repository that manages transaction data.

        AuthService authService = new AuthService(userRepository, accountRepository); // Creates the auth service and gives it the repositories it needs.
        AdminService adminService = new AdminService(userRepository, accountRepository, transactionRepository); // Creates the admin service and gives it the repositories it needs.
        AccountService accountService = new AccountService(accountRepository, transactionRepository); // Creates the account service and gives it the repositories it needs.

        AdminController adminController = new AdminController(adminService, inputUtil); // Creates the admin controller and gives it the admin service and input helper.
        CustomerController customerController = new CustomerController(accountService, inputUtil); // Creates the customer controller and gives it the account service and input helper.
        AuthController authController = new AuthController(authService, adminController, customerController, inputUtil); // Creates the auth controller and wires in all routing dependencies.

        boolean defaultAdminCreated = authService.ensureDefaultAdmin(); // Ensures a default admin exists and stores whether one was created now.

        System.out.println("===================================="); // Prints the application banner line.
        System.out.println("      BANK MANAGEMENT SYSTEM"); // Prints the application title.
        System.out.println("===================================="); // Prints the application banner line again.

        if (defaultAdminCreated) { // Checks whether the default admin account was just created.
            System.out.println("Default admin account created."); // Informs the user that the admin account was created automatically.
            System.out.println("Username: admin"); // Prints the default admin username.
            System.out.println("Password: admin123"); // Prints the default admin password.
        } // Ends the default-admin-created check.

        try { // Starts a try block so the input helper can be closed safely afterward.
            authController.start(); // Starts the main welcome flow of the application.
        } finally { // Starts a finally block that always runs at the end.
            inputUtil.close(); // Closes the Scanner through the input helper.
        } // Ends the finally block.
    } // Ends the main method.
} // Ends the Main class.
