package util; // Places this helper class in the util package.

import java.util.Scanner; // Imports Scanner so the program can read console input.

public class InputUtil { // Declares a helper class for reading validated CLI input.
    private final Scanner scanner; // Stores the Scanner object used to read from the console.

    public InputUtil(Scanner scanner) { // Declares a constructor that accepts a Scanner dependency.
        this.scanner = scanner; // Saves the provided Scanner into the field.
    } // Ends the constructor.

    public String readString(String prompt) { // Declares a helper method that reads one trimmed line of text.
        System.out.print(prompt); // Shows the prompt message to the user without moving to a new line.
        return scanner.nextLine().trim(); // Reads the line from the console, trims spaces, and returns it.
    } // Ends the readString method.

    public String readNonEmptyString(String prompt) { // Declares a helper method that keeps asking until text is entered.
        String value; // Creates a variable to hold the user's input.
        do { // Starts a loop that runs at least once.
            value = readString(prompt); // Reads one line of text from the user.
        } while (value.isEmpty()); // Repeats the loop if the entered text is empty.
        return value; // Returns the non-empty text.
    } // Ends the readNonEmptyString method.

    public double readDouble(String prompt) { // Declares a helper method that reads a decimal number safely.
        while (true) { // Starts an infinite loop that ends only when valid input is entered.
            try { // Starts a try block because number conversion can fail.
                return Double.parseDouble(readString(prompt)); // Reads text, converts it to double, and returns it.
            } catch (NumberFormatException exception) { // Catches invalid number input.
                System.out.println("Please enter a valid number."); // Shows an error message and repeats the loop.
            } // Ends the catch block.
        } // Ends the loop.
    } // Ends the readDouble method.

    public int readInt(String prompt) { // Declares a helper method that reads a whole number safely.
        while (true) { // Starts an infinite loop that ends only when valid input is entered.
            try { // Starts a try block because number conversion can fail.
                return Integer.parseInt(readString(prompt)); // Reads text, converts it to int, and returns it.
            } catch (NumberFormatException exception) { // Catches invalid number input.
                System.out.println("Please enter a valid whole number."); // Shows an error message and repeats the loop.
            } // Ends the catch block.
        } // Ends the loop.
    } // Ends the readInt method.

    public int readIntInRange(String prompt, int min, int max) { // Declares a helper method that accepts only numbers inside a range.
        while (true) { // Starts an infinite loop that ends only when valid input is entered.
            int value = readInt(prompt); // Reads one integer from the user.
            if (value >= min && value <= max) { // Checks whether the number is inside the allowed range.
                return value; // Returns the number when it is valid.
            } // Ends the range check.

            System.out.printf("Please enter a number between %d and %d.%n", min, max); // Shows a message when the number is outside the allowed range.
        } // Ends the loop.
    } // Ends the readIntInRange method.

    public void close() { // Declares a helper method that closes the Scanner.
        scanner.close(); // Releases the Scanner resource.
    } // Ends the close method.
} // Ends the InputUtil class.
