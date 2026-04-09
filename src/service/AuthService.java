package service; // Places this service class in the service package.

import java.time.LocalDateTime; // Imports LocalDateTime so the current date and time can be captured.
import java.time.format.DateTimeFormatter; // Imports DateTimeFormatter so timestamps can be formatted consistently.

import exception.AuthenticationException; // Imports the custom exception used for login failures.
import model.account.Account; // Imports the shared Account parent type.
import model.account.AccountType; // Imports the AccountType enum so account choices can be checked.
import model.account.CurrentAccount; // Imports the CurrentAccount model for current account creation.
import model.account.SavingsAccount; // Imports the SavingsAccount model for savings account creation.
import model.user.Admin; // Imports the Admin model for default admin creation.
import model.user.Customer; // Imports the Customer model for registration.
import model.user.User; // Imports the shared User parent type.
import repository.AccountRepository; // Imports the account repository so accounts can be saved.
import repository.UserRepository; // Imports the user repository so users can be saved and searched.
import util.IdGenerator; // Imports the helper used to generate IDs.
import util.ValidationUtil; // Imports the helper used to validate registration input.

public class AuthService { // Declares a service class that handles registration and login logic.
    private static final double DEFAULT_SAVINGS_MINIMUM_BALANCE = 500.0; // Stores the minimum balance required for savings accounts.
    private static final double DEFAULT_CURRENT_OVERDRAFT_LIMIT = 1000.0; // Stores the default overdraft limit for current accounts.
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"); // Stores the timestamp format used for account creation dates.

    public static class RegistrationResult { // Declares a small helper class to return both the customer and account after registration.
        private final Customer customer; // Stores the newly created customer object.
        private final Account account; // Stores the newly created account object.

        public RegistrationResult(Customer customer, Account account) { // Declares a constructor for the registration result object.
            this.customer = customer; // Saves the created customer into the field.
            this.account = account; // Saves the created account into the field.
        } // Ends the constructor.

        public Customer getCustomer() { // Declares a getter method for the created customer.
            return customer; // Returns the stored customer.
        } // Ends the getter.

        public Account getAccount() { // Declares a getter method for the created account.
            return account; // Returns the stored account.
        } // Ends the getter.
    } // Ends the RegistrationResult class.

    private final UserRepository userRepository; // Stores the repository used for reading and writing users.
    private final AccountRepository accountRepository; // Stores the repository used for reading and writing accounts.

    public AuthService(UserRepository userRepository, AccountRepository accountRepository) { // Declares a constructor that accepts repository dependencies.
        this.userRepository = userRepository; // Saves the user repository into the field.
        this.accountRepository = accountRepository; // Saves the account repository into the field.
    } // Ends the constructor.

    public RegistrationResult registerCustomer( // Declares the method that handles customer registration.
        String fullName, // Receives the customer's full name.
        String username, // Receives the chosen username.
        String password, // Receives the chosen password.
        String phone, // Receives the customer's phone number.
        String address, // Receives the customer's address.
        AccountType accountType, // Receives the chosen account type.
        double initialDeposit // Receives the initial deposit amount.
    ) { // Starts the registration method body.
        ValidationUtil.validateFullName(fullName); // Validates the full name.
        ValidationUtil.validateUsername(username); // Validates the username.
        ValidationUtil.validatePassword(password); // Validates the password.
        ValidationUtil.validatePhone(phone); // Validates the phone number.
        ValidationUtil.validateAddress(address); // Validates the address.
        ValidationUtil.validatePositiveAmount(initialDeposit); // Validates that the initial deposit is positive.

        if (userRepository.usernameExists(username)) { // Checks whether the chosen username is already taken.
            throw new IllegalArgumentException("Username already exists. Please choose another one."); // Stops registration when the username already exists.
        } // Ends the username-exists check.

        if (accountType == AccountType.SAVINGS && initialDeposit < DEFAULT_SAVINGS_MINIMUM_BALANCE) { // Checks whether a savings account deposit is below the required minimum.
            throw new IllegalArgumentException( // Starts building the validation exception.
                String.format("Savings account requires at least %.2f as the initial deposit.", DEFAULT_SAVINGS_MINIMUM_BALANCE) // Creates a clear message that includes the required minimum.
            ); // Ends the exception creation.
        } // Ends the savings-minimum-balance check.

        String userId = IdGenerator.generateUserId(); // Generates a unique user ID for the new customer.
        Customer customer = new Customer(userId, username, password, fullName, phone, address); // Creates the new customer object.
        Account account = createAccount(accountType, userId, initialDeposit); // Creates the account chosen during registration.

        userRepository.save(customer); // Saves the new customer into the users file.
        accountRepository.save(account); // Saves the new account into the accounts file.

        return new RegistrationResult(customer, account); // Returns both created objects to the caller.
    } // Ends the registerCustomer method.

    public User login(String username, String password) { // Declares the method that handles user login.
        User user = userRepository.findByUsername(username) // Searches the users file for the provided username.
            .orElseThrow(() -> new AuthenticationException("User not found.")); // Throws an authentication error when no user matches.

        if (!user.getPassword().equals(password)) { // Checks whether the entered password matches the saved password.
            throw new AuthenticationException("Invalid password."); // Stops login when the password is incorrect.
        } // Ends the password-match check.

        return user; // Returns the logged-in user when authentication succeeds.
    } // Ends the login method.

    public boolean ensureDefaultAdmin() { // Declares the method that creates a default admin when none exists.
        if (userRepository.findAllAdmins().isEmpty()) { // Checks whether the system currently has no admin accounts.
            userRepository.save(new Admin("ADMIN-001", "admin", "admin123", "Default Admin")); // Creates and saves the default admin account.
            return true; // Returns true to show that the default admin was created now.
        } // Ends the no-admin check.

        return false; // Returns false when an admin already existed.
    } // Ends the ensureDefaultAdmin method.

    public double getDefaultSavingsMinimumBalance() { // Declares a getter method for the configured savings minimum balance.
        return DEFAULT_SAVINGS_MINIMUM_BALANCE; // Returns the stored savings minimum balance.
    } // Ends the getter.

    public double getDefaultCurrentOverdraftLimit() { // Declares a getter method for the configured current-account overdraft limit.
        return DEFAULT_CURRENT_OVERDRAFT_LIMIT; // Returns the stored overdraft limit.
    } // Ends the getter.

    private Account createAccount(AccountType accountType, String ownerUserId, double initialDeposit) { // Declares a helper method that creates the correct account subclass.
        String accountNumber = IdGenerator.generateAccountNumber(); // Generates a unique account number.
        String createdAt = LocalDateTime.now().format(DATE_TIME_FORMATTER); // Captures the current time and formats it as text.

        if (accountType == AccountType.SAVINGS) { // Checks whether the requested account type is savings.
            return new SavingsAccount( // Creates and returns a savings account object.
                accountNumber, // Supplies the generated account number.
                ownerUserId, // Supplies the owner user ID.
                initialDeposit, // Supplies the starting balance.
                createdAt, // Supplies the creation timestamp.
                DEFAULT_SAVINGS_MINIMUM_BALANCE // Supplies the configured minimum balance.
            ); // Ends the constructor call.
        } // Ends the savings-account check.

        return new CurrentAccount( // Creates and returns a current account object.
            accountNumber, // Supplies the generated account number.
            ownerUserId, // Supplies the owner user ID.
            initialDeposit, // Supplies the starting balance.
            createdAt, // Supplies the creation timestamp.
            DEFAULT_CURRENT_OVERDRAFT_LIMIT // Supplies the configured overdraft limit.
        ); // Ends the constructor call.
    } // Ends the createAccount method.
} // Ends the AuthService class.
