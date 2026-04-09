package repository; // Places this repository class in the repository package.

import java.util.ArrayList; // Imports ArrayList so mutable user lists can be created.
import java.nio.file.Path; // Imports Path so file locations can be stored safely.
import java.nio.file.Paths; // Imports Paths so default file paths can be built easily.
import java.util.List; // Imports List so methods can return groups of users.
import java.util.Optional; // Imports Optional so search methods can represent found or not found.

import model.user.Role; // Imports the Role enum for parsing user role values.
import model.user.Admin; // Imports the Admin model for admin records.
import model.user.Customer; // Imports the Customer model for customer records.
import model.user.User; // Imports the shared User parent type.
import util.FileUtil; // Imports FileUtil so this repository can read and write files.

public class UserRepository { // Declares a repository class that manages user records in a text file.
    private final Path filePath; // Stores the path to the users data file.
    private static final String DELIMITER = "|"; // Stores the separator used between fields in the file.
    private static final String SPLIT_REGEX = "\\|"; // Stores the escaped separator used when splitting lines.

    public UserRepository() { // Declares the default constructor for the repository.
        this(Paths.get("data", "users.txt")); // Calls the other constructor with the default users file path.
    } // Ends the default constructor.

    public UserRepository(Path filePath) { // Declares a constructor that accepts a custom file path.
        this.filePath = filePath; // Saves the provided file path into the field.
        FileUtil.ensureFileExists(filePath); // Makes sure the users file exists before the repository is used.
    } // Ends the constructor.

    public void save(User user) { // Declares a method that inserts or updates a user record.
        List<User> users = loadAllUsers(); // Loads every saved user from the file.
        boolean updated = false; // Tracks whether an existing user was replaced.

        for (int index = 0; index < users.size(); index++) { // Loops through the list using indexes.
            if (users.get(index).getUserId().equalsIgnoreCase(user.getUserId())) { // Checks whether the current list item has the same user ID.
                users.set(index, user); // Replaces the old user with the updated user object.
                updated = true; // Marks that an update happened.
                break; // Stops the loop because the matching user was found.
            } // Ends the matching-user check.
        } // Ends the loop.

        if (!updated) { // Checks whether no existing user matched the given ID.
            users.add(user); // Adds the user as a brand-new record.
        } // Ends the add-new-user check.

        writeAllUsers(users); // Writes the full updated user list back to the file.
    } // Ends the save method.

    public Optional<User> findByUsername(String username) { // Declares a method that searches for a user by username.
        for (User user : loadAllUsers()) { // Loops through every saved user.
            if (user.getUsername().equalsIgnoreCase(username)) { // Checks whether the current user's username matches the search value.
                return Optional.of(user); // Returns the matching user wrapped in Optional.
            } // Ends the username-match check.
        } // Ends the loop.

        return Optional.empty(); // Returns an empty Optional when no user matches.
    } // Ends the findByUsername method.

    public Optional<User> findByUserId(String userId) { // Declares a method that searches for a user by ID.
        for (User user : loadAllUsers()) { // Loops through every saved user.
            if (user.getUserId().equalsIgnoreCase(userId)) { // Checks whether the current user's ID matches the search value.
                return Optional.of(user); // Returns the matching user wrapped in Optional.
            } // Ends the user-ID-match check.
        } // Ends the loop.

        return Optional.empty(); // Returns an empty Optional when no user matches.
    } // Ends the findByUserId method.

    public Optional<Customer> findCustomerById(String userId) { // Declares a method that searches for a customer by user ID.
        Optional<User> user = findByUserId(userId); // Reuses the generic user search to look up the record.
        if (user.isPresent() && user.get() instanceof Customer) { // Checks whether a matching record exists and is a Customer object.
            return Optional.of((Customer) user.get()); // Casts the user to Customer and returns it.
        } // Ends the customer-type check.

        return Optional.empty(); // Returns an empty Optional when the user is missing or not a customer.
    } // Ends the findCustomerById method.

    public List<Customer> findAllCustomers() { // Declares a method that returns all customers.
        List<Customer> customers = new ArrayList<>(); // Creates an empty list to collect customers.
        for (User user : loadAllUsers()) { // Loops through every saved user.
            if (user instanceof Customer) { // Checks whether the current user object is a customer.
                customers.add((Customer) user); // Casts the user to Customer and adds it to the result list.
            } // Ends the customer-type check.
        } // Ends the loop.

        return customers; // Returns the list of customers.
    } // Ends the findAllCustomers method.

    public List<Admin> findAllAdmins() { // Declares a method that returns all admins.
        List<Admin> admins = new ArrayList<>(); // Creates an empty list to collect admins.
        for (User user : loadAllUsers()) { // Loops through every saved user.
            if (user instanceof Admin) { // Checks whether the current user object is an admin.
                admins.add((Admin) user); // Casts the user to Admin and adds it to the result list.
            } // Ends the admin-type check.
        } // Ends the loop.

        return admins; // Returns the list of admins.
    } // Ends the findAllAdmins method.

    public boolean usernameExists(String username) { // Declares a method that checks whether a username is already taken.
        return findByUsername(username).isPresent(); // Returns true when a user with that username exists.
    } // Ends the usernameExists method.

    public Path getFilePath() { // Declares a getter method for the repository file path.
        return filePath; // Returns the stored users file path.
    } // Ends the getter.

    private List<User> loadAllUsers() { // Declares a helper method that reads all users from the file.
        List<User> users = new ArrayList<>(); // Creates an empty list to hold parsed user objects.

        for (String line : FileUtil.readAllLines(filePath)) { // Loops through every line in the users file.
            if (!line.isBlank()) { // Skips empty lines in the file.
                users.add(parseUser(line)); // Converts the text line into a User object and stores it.
            } // Ends the blank-line check.
        } // Ends the loop.

        return users; // Returns the full list of parsed users.
    } // Ends the loadAllUsers method.

    private void writeAllUsers(List<User> users) { // Declares a helper method that writes all users back to the file.
        List<String> lines = new ArrayList<>(); // Creates an empty list to hold serialized text lines.
        for (User user : users) { // Loops through every user object.
            lines.add(serializeUser(user)); // Converts the user object into a text line and stores it.
        } // Ends the loop.

        FileUtil.writeAllLines(filePath, lines); // Writes all serialized lines to the users file.
    } // Ends the writeAllUsers method.

    private User parseUser(String line) { // Declares a helper method that converts one text line into a User object.
        String[] parts = line.split(SPLIT_REGEX, -1); // Splits the line into fields using the saved delimiter.
        if (parts.length != 7) { // Checks whether the line contains the expected number of fields.
            throw new IllegalStateException("Malformed user record: " + line); // Stops execution when the file record is invalid.
        } // Ends the record-length check.

        Role role = Role.valueOf(parts[4]); // Converts the role text into the matching Role enum.
        if (role == Role.ADMIN) { // Checks whether the record belongs to an admin.
            return new Admin(parts[0], parts[1], parts[2], parts[3]); // Builds and returns an Admin object from the parsed values.
        } // Ends the admin-role check.

        return new Customer(parts[0], parts[1], parts[2], parts[3], parts[5], parts[6]); // Builds and returns a Customer object from the parsed values.
    } // Ends the parseUser method.

    private String serializeUser(User user) { // Declares a helper method that converts a User object into one text line.
        String phone = ""; // Starts with an empty phone field.
        String address = ""; // Starts with an empty address field.

        if (user instanceof Customer) { // Checks whether the given user is a customer.
            Customer customer = (Customer) user; // Casts the user to Customer so customer-specific fields can be read.
            phone = sanitize(customer.getPhone()); // Reads and sanitizes the customer's phone number.
            address = sanitize(customer.getAddress()); // Reads and sanitizes the customer's address.
        } // Ends the customer-type check.

        return String.join( // Joins all fields into one delimited line.
            DELIMITER, // Supplies the separator used between fields.
            sanitize(user.getUserId()), // Adds the sanitized user ID field.
            sanitize(user.getUsername()), // Adds the sanitized username field.
            sanitize(user.getPassword()), // Adds the sanitized password field.
            sanitize(user.getFullName()), // Adds the sanitized full name field.
            user.getRole().name(), // Adds the role name field.
            phone, // Adds the phone field.
            address // Adds the address field.
        ); // Ends the join call and returns the finished line.
    } // Ends the serializeUser method.

    private String sanitize(String value) { // Declares a helper method that makes a field safe for text-file storage.
        if (value == null) { // Checks whether the provided value is missing.
            return ""; // Returns an empty string for null values.
        } // Ends the null check.

        return value.replace("|", "/").replace("\r", " ").replace("\n", " ").trim(); // Replaces unsafe characters and trims extra spaces.
    } // Ends the sanitize method.
} // Ends the UserRepository class.
