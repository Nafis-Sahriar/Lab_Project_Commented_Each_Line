package repository; // Places this repository class in the repository package.

import java.util.ArrayList; // Imports ArrayList so mutable transaction lists can be created.
import java.nio.file.Path; // Imports Path so file locations can be stored safely.
import java.nio.file.Paths; // Imports Paths so default file paths can be built easily.
import java.util.List; // Imports List so methods can return groups of transactions.

import model.transaction.Transaction; // Imports the Transaction model for transaction records.
import model.transaction.TransactionType; // Imports the TransactionType enum for parsing transaction types.
import util.FileUtil; // Imports FileUtil so this repository can read and write files.

public class TransactionRepository { // Declares a repository class that manages transaction records in a text file.
    private final Path filePath; // Stores the path to the transactions data file.
    private static final String DELIMITER = "|"; // Stores the separator used between fields in the file.
    private static final String SPLIT_REGEX = "\\|"; // Stores the escaped separator used when splitting lines.

    public TransactionRepository() { // Declares the default constructor for the repository.
        this(Paths.get("data", "transactions.txt")); // Calls the other constructor with the default transactions file path.
    } // Ends the default constructor.

    public TransactionRepository(Path filePath) { // Declares a constructor that accepts a custom file path.
        this.filePath = filePath; // Saves the provided file path into the field.
        FileUtil.ensureFileExists(filePath); // Makes sure the transactions file exists before the repository is used.
    } // Ends the constructor.

    public void save(Transaction transaction) { // Declares a method that appends one transaction record to the file.
        FileUtil.appendLine(filePath, serializeTransaction(transaction)); // Converts the transaction to text and appends it to the transactions file.
    } // Ends the save method.

    public List<Transaction> findByAccountNumber(String accountNumber) { // Declares a method that returns transactions for a specific account.
        List<Transaction> transactions = new ArrayList<>(); // Creates an empty list to collect matching transactions.

        for (Transaction transaction : loadAllTransactions()) { // Loops through every saved transaction.
            if (transaction.getAccountNumber().equalsIgnoreCase(accountNumber)) { // Checks whether the current transaction belongs to the searched account.
                transactions.add(transaction); // Adds the matching transaction to the result list.
            } // Ends the account-number-match check.
        } // Ends the loop.

        return transactions; // Returns the list of matching transactions.
    } // Ends the findByAccountNumber method.

    public List<Transaction> findAll() { // Declares a method that returns every saved transaction.
        return loadAllTransactions(); // Loads all transactions from the file and returns them.
    } // Ends the findAll method.

    public Path getFilePath() { // Declares a getter method for the repository file path.
        return filePath; // Returns the stored transactions file path.
    } // Ends the getter.

    private List<Transaction> loadAllTransactions() { // Declares a helper method that reads all transactions from the file.
        List<Transaction> transactions = new ArrayList<>(); // Creates an empty list to hold parsed transaction objects.

        for (String line : FileUtil.readAllLines(filePath)) { // Loops through every line in the transactions file.
            if (!line.isBlank()) { // Skips empty lines in the file.
                transactions.add(parseTransaction(line)); // Converts the text line into a Transaction object and stores it.
            } // Ends the blank-line check.
        } // Ends the loop.

        return transactions; // Returns the full list of parsed transactions.
    } // Ends the loadAllTransactions method.

    private Transaction parseTransaction(String line) { // Declares a helper method that converts one text line into a Transaction object.
        String[] parts = line.split(SPLIT_REGEX, -1); // Splits the line into fields using the saved delimiter.
        if (parts.length != 7) { // Checks whether the line contains the expected number of fields.
            throw new IllegalStateException("Malformed transaction record: " + line); // Stops execution when the file record is invalid.
        } // Ends the record-length check.

        return new Transaction( // Builds and returns a Transaction object from the parsed fields.
            parts[0], // Supplies the transaction ID.
            parts[1], // Supplies the account number.
            TransactionType.valueOf(parts[2]), // Converts and supplies the transaction type.
            Double.parseDouble(parts[3]), // Converts and supplies the transaction amount.
            parts[4], // Supplies the transaction timestamp.
            parts[5].isBlank() ? null : parts[5], // Supplies the related account number or null when the field is empty.
            Double.parseDouble(parts[6]) // Converts and supplies the balance-after-transaction value.
        ); // Ends the constructor call.
    } // Ends the parseTransaction method.

    private String serializeTransaction(Transaction transaction) { // Declares a helper method that converts a Transaction object into one text line.
        return String.join( // Joins all fields into one delimited line.
            DELIMITER, // Supplies the separator used between fields.
            sanitize(transaction.getTransactionId()), // Adds the sanitized transaction ID field.
            sanitize(transaction.getAccountNumber()), // Adds the sanitized account number field.
            transaction.getType().name(), // Adds the transaction type field.
            Double.toString(transaction.getAmount()), // Adds the amount field.
            sanitize(transaction.getDateTime()), // Adds the sanitized transaction timestamp field.
            sanitize(transaction.getRelatedAccountNumber()), // Adds the sanitized related account number field.
            Double.toString(transaction.getBalanceAfterTransaction()) // Adds the balance-after-transaction field.
        ); // Ends the join call and returns the finished line.
    } // Ends the serializeTransaction method.

    private String sanitize(String value) { // Declares a helper method that makes a field safe for text-file storage.
        if (value == null) { // Checks whether the provided value is missing.
            return ""; // Returns an empty string for null values.
        } // Ends the null check.

        return value.replace("|", "/").replace("\r", " ").replace("\n", " ").trim(); // Replaces unsafe characters and trims extra spaces.
    } // Ends the sanitize method.
} // Ends the TransactionRepository class.
