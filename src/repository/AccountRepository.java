package repository; // Places this repository class in the repository package.

import java.util.ArrayList; // Imports ArrayList so mutable account lists can be created.
import java.nio.file.Path; // Imports Path so file locations can be stored safely.
import java.nio.file.Paths; // Imports Paths so default file paths can be built easily.
import java.util.List; // Imports List so methods can return groups of accounts.
import java.util.Optional; // Imports Optional so search methods can represent found or not found.

import model.account.Account; // Imports the shared Account parent type.
import model.account.AccountType; // Imports the AccountType enum for parsing account types.
import model.account.CurrentAccount; // Imports the CurrentAccount model for current-account records.
import model.account.SavingsAccount; // Imports the SavingsAccount model for savings-account records.
import util.FileUtil; // Imports FileUtil so this repository can read and write files.

public class AccountRepository { // Declares a repository class that manages account records in a text file.
    private final Path filePath; // Stores the path to the accounts data file.
    private static final String DELIMITER = "|"; // Stores the separator used between fields in the file.
    private static final String SPLIT_REGEX = "\\|"; // Stores the escaped separator used when splitting lines.

    public AccountRepository() { // Declares the default constructor for the repository.
        this(Paths.get("data", "accounts.txt")); // Calls the other constructor with the default accounts file path.
    } // Ends the default constructor.

    public AccountRepository(Path filePath) { // Declares a constructor that accepts a custom file path.
        this.filePath = filePath; // Saves the provided file path into the field.
        FileUtil.ensureFileExists(filePath); // Makes sure the accounts file exists before the repository is used.
    } // Ends the constructor.

    public void save(Account account) { // Declares a method that inserts or updates an account record.
        List<Account> accounts = loadAllAccounts(); // Loads every saved account from the file.
        boolean updated = false; // Tracks whether an existing account was replaced.

        for (int index = 0; index < accounts.size(); index++) { // Loops through the list using indexes.
            if (accounts.get(index).getAccountNumber().equalsIgnoreCase(account.getAccountNumber())) { // Checks whether the current list item has the same account number.
                accounts.set(index, account); // Replaces the old account with the updated account object.
                updated = true; // Marks that an update happened.
                break; // Stops the loop because the matching account was found.
            } // Ends the matching-account check.
        } // Ends the loop.

        if (!updated) { // Checks whether no existing account matched the given number.
            accounts.add(account); // Adds the account as a brand-new record.
        } // Ends the add-new-account check.

        writeAllAccounts(accounts); // Writes the full updated account list back to the file.
    } // Ends the save method.

    public void update(Account account) { // Declares a method that updates an account record.
        save(account); // Reuses save because save already handles both insert and update logic.
    } // Ends the update method.

    public Optional<Account> findByAccountNumber(String accountNumber) { // Declares a method that searches for an account by account number.
        for (Account account : loadAllAccounts()) { // Loops through every saved account.
            if (account.getAccountNumber().equalsIgnoreCase(accountNumber)) { // Checks whether the current account number matches the search value.
                return Optional.of(account); // Returns the matching account wrapped in Optional.
            } // Ends the account-number-match check.
        } // Ends the loop.

        return Optional.empty(); // Returns an empty Optional when no account matches.
    } // Ends the findByAccountNumber method.

    public Optional<Account> findByOwnerUserId(String ownerUserId) { // Declares a method that searches for an account by the owner's user ID.
        for (Account account : loadAllAccounts()) { // Loops through every saved account.
            if (account.getOwnerUserId().equalsIgnoreCase(ownerUserId)) { // Checks whether the current account belongs to the searched user.
                return Optional.of(account); // Returns the matching account wrapped in Optional.
            } // Ends the owner-ID-match check.
        } // Ends the loop.

        return Optional.empty(); // Returns an empty Optional when no account matches.
    } // Ends the findByOwnerUserId method.

    public List<Account> findAll() { // Declares a method that returns every saved account.
        return loadAllAccounts(); // Loads all accounts from the file and returns them.
    } // Ends the findAll method.

    public Path getFilePath() { // Declares a getter method for the repository file path.
        return filePath; // Returns the stored accounts file path.
    } // Ends the getter.

    private List<Account> loadAllAccounts() { // Declares a helper method that reads all accounts from the file.
        List<Account> accounts = new ArrayList<>(); // Creates an empty list to hold parsed account objects.

        for (String line : FileUtil.readAllLines(filePath)) { // Loops through every line in the accounts file.
            if (!line.isBlank()) { // Skips empty lines in the file.
                accounts.add(parseAccount(line)); // Converts the text line into an Account object and stores it.
            } // Ends the blank-line check.
        } // Ends the loop.

        return accounts; // Returns the full list of parsed accounts.
    } // Ends the loadAllAccounts method.

    private void writeAllAccounts(List<Account> accounts) { // Declares a helper method that writes all accounts back to the file.
        List<String> lines = new ArrayList<>(); // Creates an empty list to hold serialized text lines.
        for (Account account : accounts) { // Loops through every account object.
            lines.add(serializeAccount(account)); // Converts the account object into a text line and stores it.
        } // Ends the loop.

        FileUtil.writeAllLines(filePath, lines); // Writes all serialized lines to the accounts file.
    } // Ends the writeAllAccounts method.

    private Account parseAccount(String line) { // Declares a helper method that converts one text line into an Account object.
        String[] parts = line.split(SPLIT_REGEX, -1); // Splits the line into fields using the saved delimiter.
        if (parts.length != 7) { // Checks whether the line contains the expected number of fields.
            throw new IllegalStateException("Malformed account record: " + line); // Stops execution when the file record is invalid.
        } // Ends the record-length check.

        String accountNumber = parts[0]; // Reads the account number field from the parsed array.
        String ownerUserId = parts[1]; // Reads the owner user ID field from the parsed array.
        AccountType accountType = AccountType.valueOf(parts[2]); // Converts the account-type text into the matching enum.
        double balance = Double.parseDouble(parts[3]); // Converts the balance text into a double value.
        String createdAt = parts[4]; // Reads the creation timestamp field from the parsed array.
        double minimumBalance = parseDouble(parts[5]); // Converts the minimum-balance field into a double value.
        double overdraftLimit = parseDouble(parts[6]); // Converts the overdraft-limit field into a double value.

        if (accountType == AccountType.SAVINGS) { // Checks whether this record is for a savings account.
            return new SavingsAccount(accountNumber, ownerUserId, balance, createdAt, minimumBalance); // Builds and returns a SavingsAccount object.
        } // Ends the savings-account check.

        return new CurrentAccount(accountNumber, ownerUserId, balance, createdAt, overdraftLimit); // Builds and returns a CurrentAccount object.
    } // Ends the parseAccount method.

    private String serializeAccount(Account account) { // Declares a helper method that converts an Account object into one text line.
        String minimumBalance = ""; // Starts with an empty minimum-balance field.
        String overdraftLimit = ""; // Starts with an empty overdraft-limit field.

        if (account instanceof SavingsAccount) { // Checks whether the given account is a savings account.
            minimumBalance = Double.toString(((SavingsAccount) account).getMinimumBalance()); // Reads the savings minimum balance and converts it to text.
        } else if (account instanceof CurrentAccount) { // Checks whether the given account is a current account.
            overdraftLimit = Double.toString(((CurrentAccount) account).getOverdraftLimit()); // Reads the overdraft limit and converts it to text.
        } // Ends the account-type checks.

        return String.join( // Joins all fields into one delimited line.
            DELIMITER, // Supplies the separator used between fields.
            sanitize(account.getAccountNumber()), // Adds the sanitized account number field.
            sanitize(account.getOwnerUserId()), // Adds the sanitized owner user ID field.
            account.getAccountType().name(), // Adds the account type field.
            Double.toString(account.getBalance()), // Adds the balance field.
            sanitize(account.getCreatedAt()), // Adds the sanitized creation timestamp field.
            minimumBalance, // Adds the minimum-balance field.
            overdraftLimit // Adds the overdraft-limit field.
        ); // Ends the join call and returns the finished line.
    } // Ends the serializeAccount method.

    private double parseDouble(String value) { // Declares a helper method that safely converts optional numeric text into a double.
        if (value == null || value.isBlank()) { // Checks whether the value is missing or empty.
            return 0.0; // Returns zero when there is no numeric text to parse.
        } // Ends the missing-value check.

        return Double.parseDouble(value); // Converts the provided text into a double value and returns it.
    } // Ends the parseDouble method.

    private String sanitize(String value) { // Declares a helper method that makes a field safe for text-file storage.
        if (value == null) { // Checks whether the provided value is missing.
            return ""; // Returns an empty string for null values.
        } // Ends the null check.

        return value.replace("|", "/").replace("\r", " ").replace("\n", " ").trim(); // Replaces unsafe characters and trims extra spaces.
    } // Ends the sanitize method.
} // Ends the AccountRepository class.
