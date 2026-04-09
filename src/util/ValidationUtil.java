package util; // Places this helper class in the util package.

public final class ValidationUtil { // Declares a utility class for validating input values.
    private ValidationUtil() { // Creates a private constructor to stop anyone from making ValidationUtil objects.
    } // Ends the private constructor.

    public static void validateFullName(String fullName) { // Declares a helper method that checks whether a full name is valid.
        if (fullName == null || fullName.isBlank()) { // Checks whether the provided full name is missing or blank.
            throw new IllegalArgumentException("Full name cannot be blank."); // Stops the operation by throwing a clear validation error.
        } // Ends the validation check.
    } // Ends the validateFullName method.

    public static void validatePositiveAmount(double amount) { // Declares a helper method that checks whether an amount is greater than zero.
        if (amount <= 0) { // Checks whether the provided amount is zero or negative.
            throw new IllegalArgumentException("Amount must be greater than zero."); // Stops the operation by throwing a clear validation error.
        } // Ends the validation check.
    } // Ends the validatePositiveAmount method.

    public static void validateUsername(String username) { // Declares a helper method that checks whether a username is valid.
        if (username == null || username.isBlank()) { // Checks whether the provided username is missing or blank.
            throw new IllegalArgumentException("Username cannot be blank."); // Stops the operation by throwing a clear validation error.
        } // Ends the validation check.
    } // Ends the validateUsername method.

    public static void validatePassword(String password) { // Declares a helper method that checks whether a password is valid.
        if (password == null || password.length() < 4) { // Checks whether the provided password is missing or too short.
            throw new IllegalArgumentException("Password must contain at least 4 characters."); // Stops the operation by throwing a clear validation error.
        } // Ends the validation check.
    } // Ends the validatePassword method.

    public static void validatePhone(String phone) { // Declares a helper method that checks whether a phone number is valid.
        if (phone == null || phone.isBlank()) { // Checks whether the provided phone number is missing or blank.
            throw new IllegalArgumentException("Phone number cannot be blank."); // Stops the operation by throwing a clear validation error.
        } // Ends the validation check.
    } // Ends the validatePhone method.

    public static void validateAddress(String address) { // Declares a helper method that checks whether an address is valid.
        if (address == null || address.isBlank()) { // Checks whether the provided address is missing or blank.
            throw new IllegalArgumentException("Address cannot be blank."); // Stops the operation by throwing a clear validation error.
        } // Ends the validation check.
    } // Ends the validateAddress method.
} // Ends the ValidationUtil class.
